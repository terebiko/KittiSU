package anhiutangerinee.kittisu.data.theme

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import anhiutangerinee.kittisu.ui.theme.BackgroundManager
import anhiutangerinee.kittisu.ui.theme.ButtonCornerStyle
import anhiutangerinee.kittisu.ui.theme.ButtonFillStyle
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeColors
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import anhiutangerinee.kittisu.ui.theme.ThemeManager
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Manages SovaSU's FinaSU-compatible `.fpt` theme ecosystem:
 * - Fetching online themes from FinaSU's public store (`https://folk.mysqil.com/api/themes`)
 * - Downloading `.fpt` theme packages + preview images with mirror fallback & SHA-256 verification
 * - Importing local `.fpt` files, listing/deleting local library themes
 * - Applying `.fpt` packages onto SovaSU's live theme state (colors, full-screen wallpaper,
 *   working card background, buttons, card shapes, visibility flags, and display-only BGM info)
 * - Exporting SovaSU's current customizations as a FinaSU-compatible `.fpt` package
 */
object FptThemeService {
    private const val TAG = "FptThemeService"
    private const val THEMES_DIR = "finasu_themes"
    private const val PASSTHROUGH_DIR = "theme_passthrough"
    private const val USER_AGENT = "SovaSU-Manager/1.0"
    private val applyMutex = Mutex()

    private val paletteStyleMap: Map<String, PaletteStyle> =
        PaletteStyle.entries.associateBy { style ->
            style.name.replace(Regex("([a-z])([A-Z])"), "$1_$2").uppercase()
        }

    fun getThemesRootDir(context: Context): File {
        val dir = File(context.filesDir, THEMES_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun fetchOnlineThemes(): Result<List<FptThemeCodec.RemoteFinaTheme>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = openConnection(FptThemeCodec.FINASU_THEMES_API_URL)
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        throw IOException("HTTP $code from theme store")
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    FptThemeCodec.parseStoreThemesJson(body)
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun downloadOnlineTheme(
        context: Context,
        theme: FptThemeCodec.RemoteFinaTheme,
        onProgress: (Float) -> Unit = {},
    ): Result<FptThemeCodec.LocalFinaTheme> = withContext(Dispatchers.IO) {
        val safeDirName = "store_${FptThemeCodec.sanitizeFilename(theme.id)}_${FptThemeCodec.sanitizeFilename(theme.name)}"
        val themeDir = File(getThemesRootDir(context), safeDirName)
        if (!themeDir.exists()) themeDir.mkdirs()
        val fptTarget = File(themeDir, "theme.fpt")
        val tempFpt = File(themeDir, "theme.fpt.part")
        val previewTarget = File(themeDir, "preview.webp")

        try {
            var lastError: Exception? = null
            var downloaded = false
            for (rawUrl in theme.downloadMirrors) {
                val url = FptThemeCodec.normalizeStoreUrl(rawUrl)
                if (!url.startsWith("https://") && !url.startsWith("http://")) continue
                try {
                    downloadToFile(url, tempFpt) { frac -> onProgress(frac * 0.85f) }
                    if (theme.downloadSha256.isNotBlank()) {
                        val actual = FptThemeCodec.sha256Hex(tempFpt)
                        if (!actual.equals(theme.downloadSha256, ignoreCase = true)) {
                            throw IOException("SHA-256 mismatch (expected ${theme.downloadSha256.take(12)}, got ${actual.take(12)})")
                        }
                    }
                    if (fptTarget.exists()) fptTarget.delete()
                    if (!tempFpt.renameTo(fptTarget)) {
                        tempFpt.copyTo(fptTarget, overwrite = true)
                        tempFpt.delete()
                    }
                    downloaded = true
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Mirror failed ($url): ${e.message}")
                    lastError = e
                    tempFpt.delete()
                }
            }
            if (!downloaded) {
                throw lastError ?: IOException("No reachable download mirror for ${theme.name}")
            }

            if (theme.previewUrl.isNotBlank()) {
                runCatching {
                    val tempPreview = File(themeDir, "preview.part")
                    downloadToFile(theme.previewUrl, tempPreview) { frac ->
                        onProgress(0.85f + frac * 0.15f)
                    }
                    if (previewTarget.exists()) previewTarget.delete()
                    tempPreview.renameTo(previewTarget)
                }
            }
            onProgress(1f)

            // Inspect FPT briefly to extract BGM display title if embedded
            val bgmTitle = inspectBgmName(context, fptTarget)

            val local = FptThemeCodec.LocalFinaTheme(
                id = theme.id,
                name = theme.name,
                author = theme.author,
                description = theme.description,
                version = theme.version,
                fptPath = fptTarget.absolutePath,
                previewPath = previewTarget.takeIf { it.isFile && it.length() > 0L }?.absolutePath,
                source = theme.source,
                type = theme.type,
                bgmTrackName = bgmTitle,
            )
            writeLocalMeta(themeDir, local)
            Result.success(local)
        } catch (e: CancellationException) {
            tempFpt.delete()
            throw e
        } catch (e: Exception) {
            tempFpt.delete()
            Result.failure(e)
        }
    }

    suspend fun importFptToLibrary(
        context: Context,
        sourceUri: Uri,
        fallbackName: String = "Imported Theme",
    ): Result<FptThemeCodec.LocalFinaTheme> = withContext(Dispatchers.IO) {
        // Auto-detect SukiSU-Nova `.sukisu` encrypted packages by `SKTH` magic header
        val isNovaPkg = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val head = ByteArray(4)
                val n = input.read(head)
                n == 4 && NovaThemeCodec.hasValidHeader(head)
            } ?: false
        }.getOrDefault(false)
        if (isNovaPkg) {
            return@withContext NovaThemeStoreService.importSukisuToLibrary(context, sourceUri, fallbackName)
        }
        val extractTmp = File(context.cacheDir, "fpt-import-${UUID.randomUUID()}")
        try {
            val id = "local_${System.currentTimeMillis()}"
            val themeDir = File(getThemesRootDir(context), id)
            themeDir.mkdirs()
            val fptFile = File(themeDir, "theme.fpt")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(fptFile).use { output -> input.copyTo(output) }
            } ?: throw IOException("Cannot open selected .fpt file")

            val pkg = fptFile.inputStream().use { FptThemeCodec.read(it, extractTmp) }
            val previewSource = FptThemeCodec.findFileByStems(
                pkg.files,
                "background",
                "background_home",
                "grid_working_card_background",
                "working_card",
                "dashboard_hero_background",
            )
            val previewFile = previewSource?.let { src ->
                val ext = src.extension.ifBlank { "jpg" }
                File(themeDir, "preview.$ext").also { dst -> src.copyTo(dst, overwrite = true) }
            }
            val bgmTitle = extractBgmTitleFromJson(pkg.json)

            val local = FptThemeCodec.LocalFinaTheme(
                id = id,
                name = pkg.metadata.name.ifBlank { fallbackName },
                author = pkg.metadata.author.ifBlank { "Local" },
                description = pkg.metadata.description,
                version = pkg.metadata.version.ifBlank { "1.0" },
                fptPath = fptFile.absolutePath,
                previewPath = previewFile?.absolutePath,
                source = "local",
                type = pkg.metadata.type.ifBlank { "phone" },
                bgmTrackName = bgmTitle,
            )
            writeLocalMeta(themeDir, local)
            Result.success(local)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            extractTmp.deleteRecursively()
        }
    }

    suspend fun listLocalThemes(context: Context): List<FptThemeCodec.LocalFinaTheme> =
        withContext(Dispatchers.IO) {
            val root = getThemesRootDir(context)
            root.listFiles()
                ?.filter { it.isDirectory }
                ?.mapNotNull { dir -> readLocalMeta(dir) }
                ?.sortedByDescending { File(it.fptPath).lastModified() }
                ?: emptyList()
        }

    suspend fun deleteLocalTheme(theme: FptThemeCodec.LocalFinaTheme) = withContext(Dispatchers.IO) {
        val fpt = File(theme.fptPath)
        val parent = fpt.parentFile
        if (parent != null && parent.isDirectory) {
            parent.deleteRecursively()
        } else {
            fpt.delete()
        }
    }

    suspend fun applyLocalTheme(
        context: Context,
        theme: FptThemeCodec.LocalFinaTheme,
    ): Result<Unit> {
        val pkgFile = File(theme.fptPath)
        if (theme.fptPath.endsWith(".sukisu", ignoreCase = true) || NovaThemeCodec.hasValidHeader(pkgFile)) {
            return NovaThemeStoreService.applySukisuTheme(context, theme)
        }
        return applyFptFile(
            context = context,
            fptFile = pkgFile,
            fallbackMeta = FptThemeCodec.FptMetadata(
                name = theme.name,
                type = theme.type,
                version = theme.version,
                author = theme.author,
                description = theme.description,
            ),
            themeId = theme.id,
        )
    }

    suspend fun applyFptFile(
        context: Context,
        fptFile: File,
        fallbackMeta: FptThemeCodec.FptMetadata? = null,
        themeId: String? = null,
    ): Result<Unit> = applyMutex.withLock {
        withContext(Dispatchers.IO) {
            val extractDir = File(context.cacheDir, "fpt-apply-${UUID.randomUUID()}")
            try {
                require(fptFile.isFile && fptFile.length() > 0L) { "Theme file not found" }
                val pkg = fptFile.inputStream().use { FptThemeCodec.read(it, extractDir) }
                val json = pkg.json
                val files = pkg.files

                // 1. Night mode / Dark mode
                val forceDark: Boolean? = when {
                    json.has("nightModeFollowSys") || json.has("nightModeEnabled") -> {
                        when {
                            json.optBoolean("nightModeFollowSys", true) -> null
                            json.optBoolean("nightModeEnabled", false) -> true
                            else -> false
                        }
                    }
                    else -> ThemeConfig.forceDarkMode
                }

                // 2. Colors, PaletteStyle, ColorSpec
                val useSystemDynamic = if (json.has("useSystemDynamicColor")) {
                    json.optBoolean("useSystemDynamicColor", true)
                } else {
                    false
                }
                val resolvedSeedArgb: Int = when {
                    json.has(FptThemeCodec.KEY_FINASU_COLOR) -> json.optInt(FptThemeCodec.KEY_FINASU_COLOR, 0)
                    json.has(FptThemeCodec.KEY_LEGACY_FOLKSU_COLOR) -> json.optInt(FptThemeCodec.KEY_LEGACY_FOLKSU_COLOR, 0)
                    json.has("customColor") -> FptThemeCodec.FINASU_COLORS[json.optString("customColor")] ?: 0
                    else -> 0
                }
                val resolvedPalette = if (json.has("colorStyle")) {
                    paletteStyleMap[json.optString("colorStyle").uppercase()] ?: PaletteStyle.TonalSpot
                } else {
                    ThemeConfig.dynamicPaletteStyle
                }
                val resolvedSpec = if (json.has("colorStandard")) {
                    if (json.optString("colorStandard") == "M3E_2025") {
                        ColorSpec.SpecVersion.SPEC_2025
                    } else {
                        ColorSpec.SpecVersion.SPEC_2021
                    }
                } else {
                    ThemeConfig.dynamicColorSpec
                }

                // 3. Full-screen background image
                val mainBgSource = FptThemeCodec.findFileByStems(
                    files,
                    "background",
                    "background_home",
                    "background_kernel",
                )
                val bgEnabled = json.optBoolean("isBackgroundEnabled", mainBgSource != null)
                val newFullScreenUri: Uri? = if (bgEnabled && mainBgSource != null) {
                    val ext = mainBgSource.extension.ifBlank { "jpg" }
                    val dst = File(context.filesDir, "full_screen_background.$ext")
                    // Clean old full_screen_background.* files with different extension
                    context.filesDir.listFiles { _, name ->
                        name.startsWith("full_screen_background.") && name != dst.name
                    }?.forEach { it.delete() }
                    mainBgSource.copyTo(dst, overwrite = true)
                    Uri.fromFile(dst)
                } else {
                    null
                }
                val rawDim = json.optDouble("backgroundDim", 0.2).toFloat()
                val dualDim = json.optBoolean("isDualBackgroundDimEnabled", false)
                val effectiveRawDim = if (dualDim) {
                    val nightDim = json.optDouble("backgroundNightDim", rawDim.toDouble()).toFloat()
                    val dayDim = json.optDouble("backgroundDayDim", rawDim.toDouble()).toFloat()
                    if (forceDark == true) nightDim else if (forceDark == false) dayDim else maxOf(nightDim, dayDim)
                } else {
                    rawDim
                }
                // Keep dark themes over bright anime wallpapers legible by applying a gentle scrim floor.
                val bgDim = if (forceDark == true) {
                    effectiveRawDim.coerceIn(0.22f, 0.85f)
                } else {
                    effectiveRawDim.coerceIn(0f, 0.85f)
                }
                val bgBlurDp = json.optDouble("backgroundBlur", 0.0).toFloat().coerceIn(0f, 25f)
                // FinaSU themes often store very low backgroundOpacity (e.g. 0.03..0.25) assuming
                // native frosted blur layers; map low values onto a crisp readable glass range while
                // keeping full manual control in Customize Studio.
                val rawOpacity = json.optDouble("backgroundOpacity", 0.82).toFloat().coerceIn(0f, 1f)
                val bgOpacity = if (rawOpacity < 0.62f) {
                    (0.66f + rawOpacity * 0.25f).coerceIn(0.66f, 0.82f)
                } else {
                    rawOpacity.coerceIn(0.62f, 0.96f)
                }
                val useWallpaperSeed = json.optBoolean("wallpaper_use_color", mainBgSource != null && resolvedSeedArgb == 0)

                // 4. Working card background image
                val workingBgSource = FptThemeCodec.findFileByStems(
                    files,
                    "grid_working_card_background",
                    "working_card",
                    "work_card_background",
                    "dashboard_hero_background",
                    "focus_card_kernel",
                )
                val workingBgEnabled = when {
                    json.has("isGridWorkingCardBackgroundEnabled") ->
                        json.optBoolean("isGridWorkingCardBackgroundEnabled", workingBgSource != null)
                    else -> workingBgSource != null
                }
                val newWorkingBgUri: Uri? = if (workingBgEnabled && workingBgSource != null) {
                    val ext = workingBgSource.extension.ifBlank { "jpg" }
                    val dst = File(context.filesDir, "custom_background.$ext")
                    context.filesDir.listFiles { _, name ->
                        name.startsWith("custom_background.") && name != dst.name
                    }?.forEach { it.delete() }
                    workingBgSource.copyTo(dst, overwrite = true)
                    Uri.fromFile(dst)
                } else {
                    null
                }
                val workingBgDim = json.optDouble("gridWorkingCardBackgroundDim", 0.15).toFloat().coerceIn(0f, 0.85f)

                // 5. Display-only BGM metadata + file archive (never auto-played)
                val isMusicEnabled = json.optBoolean("isMusicEnabled", false)
                val rawMusicFilename = json.optString("musicFilename", "").trim()
                val musicSource = if (rawMusicFilename.isNotBlank()) {
                    files[rawMusicFilename] ?: files.entries.firstOrNull { (k, _) ->
                        k.equals(rawMusicFilename, ignoreCase = true) ||
                            FptThemeCodec.zipStem(k).equals("background_music", ignoreCase = true)
                    }?.value
                } else {
                    files.entries.firstOrNull { (k, _) ->
                        FptThemeCodec.zipStem(k).equals("background_music", ignoreCase = true)
                    }?.value
                }
                val savedBgmFilename: String? = if (musicSource != null && musicSource.isFile) {
                    val bgmDir = CustomThemeConfig.getBgmDir(context)
                    bgmDir.listFiles()?.forEach { it.delete() }
                    val safeName = FptThemeCodec.sanitizeFilename(musicSource.name.substringBeforeLast('.')) +
                        "." + musicSource.extension.ifBlank { "mp3" }
                    val dst = File(bgmDir, safeName)
                    musicSource.copyTo(dst, overwrite = true)
                    dst.name
                } else {
                    rawMusicFilename.takeIf { it.isNotBlank() }
                }
                val bgmDisplayTitle = json.optString("sovasu_bgmTrackName", "").ifBlank {
                    savedBgmFilename?.substringBeforeLast('.').orEmpty()
                }

                // 6. Save passthrough files for faithful re-export
                val passthrough = File(context.filesDir, PASSTHROUGH_DIR)
                if (passthrough.exists()) passthrough.deleteRecursively()
                passthrough.mkdirs()
                File(passthrough, "theme.json").writeText(json.toString())
                files.forEach { (name, f) ->
                    runCatching { f.copyTo(File(passthrough, name), overwrite = true) }
                }

                // 7. Commit all state atomically on Main
                withContext(Dispatchers.Main) {
                    ThemeManager.saveThemeMode(context, forceDark)
                    ThemeManager.saveDynamicColorState(context, useSystemDynamic || useWallpaperSeed)
                    ThemeManager.saveDynamicPaletteStyle(context, resolvedPalette)
                    ThemeManager.saveDynamicColorSpec(context, resolvedSpec)

                    val themePrefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
                    themePrefs.edit(commit = true) {
                        if (newFullScreenUri != null) {
                            putString("full_screen_background", newFullScreenUri.toString())
                        } else {
                            remove("full_screen_background")
                        }
                        putFloat("full_screen_background_dim", bgDim)
                        putBoolean("full_screen_background_blur", bgBlurDp > 0.5f)
                        if (newWorkingBgUri != null) {
                            putString("custom_background", newWorkingBgUri.toString())
                        } else {
                            remove("custom_background")
                        }
                        putFloat("background_dim", workingBgDim)
                        putBoolean("use_background_seed_color", useWallpaperSeed)
                        remove("cached_seed_color")
                        remove("cached_seed_key")
                    }

                    ThemeConfig.fullScreenBackgroundUri = newFullScreenUri
                    ThemeConfig.isFullScreenBackgroundEnabled = newFullScreenUri != null
                    ThemeConfig.fullScreenBackgroundDim = bgDim
                    ThemeConfig.fullScreenBackgroundBlur = bgBlurDp > 0.5f
                    ThemeConfig.fullScreenBackgroundImageLoaded = newFullScreenUri != null
                    ThemeConfig.fullScreenRefreshTick += 1

                    ThemeConfig.customBackgroundUri = newWorkingBgUri
                    ThemeConfig.backgroundDim = workingBgDim
                    ThemeConfig.backgroundImageLoaded = newWorkingBgUri != null
                    ThemeConfig.backgroundRefreshTick += 1
                    ThemeConfig.isUseBackgroundSeedColor = useWallpaperSeed

                    CardConfig.updateFullScreenBackground(newFullScreenUri != null)
                    CardConfig.updateBackground(newWorkingBgUri != null)
                    CardConfig.updateAlpha(if (newFullScreenUri != null) bgOpacity else 1f, isCustom = true)
                    CardConfig.save(context)

                    // Apply CustomThemeConfig fields (FinaSU + SovaSU extensions)
                    val meta = pkg.metadata
                    CustomThemeConfig.activeThemeId = themeId
                    CustomThemeConfig.activeThemeName = meta.name.ifBlank { fallbackMeta?.name.orEmpty() }
                    CustomThemeConfig.activeThemeAuthor = meta.author.ifBlank { fallbackMeta?.author.orEmpty() }
                    CustomThemeConfig.activeThemeVersion = meta.version.ifBlank { fallbackMeta?.version ?: "1.0" }
                    CustomThemeConfig.activeThemeDescription = meta.description.ifBlank { fallbackMeta?.description.orEmpty() }

                    CustomThemeConfig.customSeedColorArgb = if (!useSystemDynamic) resolvedSeedArgb else 0
                    CustomThemeConfig.fullScreenBackgroundBlurDp = bgBlurDp
                    CustomThemeConfig.cardCornerRadiusDp = json.optInt("sovasu_cardCornerRadiusDp", -1)
                    CustomThemeConfig.buttonCornerStyle = ButtonCornerStyle.fromPref(
                        json.optString("sovasu_buttonCornerStyle", ButtonCornerStyle.DEFAULT.prefValue)
                    )
                    CustomThemeConfig.buttonFillStyle = ButtonFillStyle.fromPref(
                        json.optString("sovasu_buttonFillStyle", ButtonFillStyle.FILLED.prefValue)
                    )
                    CustomThemeConfig.customButtonColorArgb = json.optInt("sovasu_buttonColorArgb", 0)

                    CustomThemeConfig.showWorkingCardIcon = !json.optBoolean("isGridWorkingCardCheckHidden", false)
                    CustomThemeConfig.showWorkingCardText = !json.optBoolean("isGridWorkingCardTextHidden", false)
                    CustomThemeConfig.showWorkingCardMode =
                        !json.optBoolean("isGridWorkingCardModeHidden", false) &&
                            !json.optBoolean("isListWorkingCardModeHidden", false)
                    CustomThemeConfig.showHomeSubtitle = json.optBoolean("sovasu_showHomeSubtitle", true)
                    CustomThemeConfig.showInfoCard = json.optBoolean("sovasu_showInfoCard", true)
                    CustomThemeConfig.showDonateCard = json.optBoolean("sovasu_showDonateCard", true)
                    CustomThemeConfig.showLearnMoreCard = json.optBoolean("sovasu_showLearnMoreCard", true)
                    CustomThemeConfig.showBottomBarLabels = json.optBoolean("sovasu_showBottomBarLabels", true)
                    CustomThemeConfig.showBgmIndicator = json.optBoolean("sovasu_showBgmIndicator", true)

                    CustomThemeConfig.bgmEnabled = isMusicEnabled || !savedBgmFilename.isNullOrBlank()
                    CustomThemeConfig.bgmFilename = savedBgmFilename
                    CustomThemeConfig.bgmTrackName = bgmDisplayTitle
                    CustomThemeConfig.bgmVolume = json.optDouble("musicVolume", 0.8).toFloat().coerceIn(0f, 1f)
                    CustomThemeConfig.bgmLooping = json.optBoolean("isLoopingEnabled", true)
                    CustomThemeConfig.bgmAutoPlayMeta = json.optBoolean("isAutoPlayEnabled", false)
                    CustomThemeConfig.save(context)
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to apply FPT theme", e)
                Result.failure(e)
            } finally {
                extractDir.deleteRecursively()
            }
        }
    }

    suspend fun exportCurrentTheme(
        context: Context,
        targetUri: Uri,
        metadata: FptThemeCodec.FptMetadata,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject()
            metadata.writeTo(json)

            // Colors & Interface (FinaSU protocol compatible)
            val seedArgb = CustomThemeConfig.customSeedColorArgb
                .takeIf { it != 0 }
                ?: ThemeConfig.currentTheme.primaryLight.toArgb()
            val namedColor = FptThemeCodec.FINASU_COLORS.entries
                .firstOrNull { it.value == seedArgb }?.key ?: "indigo"
            json.put("customColor", namedColor)
            json.put(FptThemeCodec.KEY_FINASU_COLOR, seedArgb)
            json.put("useSystemDynamicColor", ThemeConfig.useDynamicColor)
            json.put("colorGenerationMode", "custom")
            json.put(
                "colorStandard",
                if (ThemeConfig.dynamicColorSpec == ColorSpec.SpecVersion.SPEC_2025) "M3E_2025" else "MD3_2021"
            )
            json.put(
                "colorStyle",
                paletteStyleMap.entries.firstOrNull { it.value == ThemeConfig.dynamicPaletteStyle }?.key ?: "TONAL_SPOT"
            )
            json.put("colorContrast", "STANDARD")

            val forceDark = ThemeConfig.forceDarkMode
            json.put("nightModeFollowSys", forceDark == null)
            json.put("nightModeEnabled", forceDark == true)
            json.put("isListWorkingCardModeHidden", !CustomThemeConfig.showWorkingCardMode)
            json.put("isGridWorkingCardCheckHidden", !CustomThemeConfig.showWorkingCardIcon)
            json.put("isGridWorkingCardTextHidden", !CustomThemeConfig.showWorkingCardText)
            json.put("isGridWorkingCardModeHidden", !CustomThemeConfig.showWorkingCardMode)

            // Wallpapers & Surfaces
            val entries = linkedMapOf<String, File>()
            val fullScreenFile = resolveLocalUriFile(ThemeConfig.fullScreenBackgroundUri)
            val fullEnabled = ThemeConfig.isFullScreenBackgroundEnabled && fullScreenFile != null
            json.put("isBackgroundEnabled", fullEnabled)
            json.put("backgroundOpacity", CardConfig.cardAlpha.toDouble())
            json.put("backgroundBlur", CustomThemeConfig.fullScreenBackgroundBlurDp.toDouble())
            json.put("backgroundDim", ThemeConfig.fullScreenBackgroundDim.toDouble())
            json.put("wallpaper_use_color", ThemeConfig.isUseBackgroundSeedColor)
            if (fullEnabled && fullScreenFile != null) {
                val ext = fullScreenFile.extension.ifBlank { "jpg" }
                entries["background.$ext"] = fullScreenFile
            }

            val workingFile = resolveLocalUriFile(ThemeConfig.customBackgroundUri)
            val workingEnabled = workingFile != null
            json.put("isGridWorkingCardBackgroundEnabled", workingEnabled)
            json.put("gridWorkingCardBackgroundDim", ThemeConfig.backgroundDim.toDouble())
            if (workingEnabled && workingFile != null) {
                val ext = workingFile.extension.ifBlank { "jpg" }
                entries["grid_working_card_background.$ext"] = workingFile
            }

            // Display-only BGM metadata + optional bundled audio file
            val bgmFile = CustomThemeConfig.getBgmFile(context)
            json.put("isMusicEnabled", CustomThemeConfig.bgmEnabled)
            json.put("musicFilename", bgmFile?.name ?: CustomThemeConfig.bgmFilename.orEmpty())
            json.put("musicVolume", CustomThemeConfig.bgmVolume.toDouble())
            json.put("isLoopingEnabled", CustomThemeConfig.bgmLooping)
            json.put("isAutoPlayEnabled", CustomThemeConfig.bgmAutoPlayMeta)
            json.put("sovasu_bgmTrackName", CustomThemeConfig.bgmTrackName)
            if (CustomThemeConfig.bgmEnabled && bgmFile != null) {
                entries[bgmFile.name] = bgmFile
            }

            // SovaSU Extended Customizations
            json.put("sovasu_cardCornerRadiusDp", CustomThemeConfig.cardCornerRadiusDp)
            json.put("sovasu_buttonCornerStyle", CustomThemeConfig.buttonCornerStyle.prefValue)
            json.put("sovasu_buttonFillStyle", CustomThemeConfig.buttonFillStyle.prefValue)
            json.put("sovasu_buttonColorArgb", CustomThemeConfig.customButtonColorArgb)
            json.put("sovasu_showHomeSubtitle", CustomThemeConfig.showHomeSubtitle)
            json.put("sovasu_showInfoCard", CustomThemeConfig.showInfoCard)
            json.put("sovasu_showDonateCard", CustomThemeConfig.showDonateCard)
            json.put("sovasu_showLearnMoreCard", CustomThemeConfig.showLearnMoreCard)
            json.put("sovasu_showBottomBarLabels", CustomThemeConfig.showBottomBarLabels)
            json.put("sovasu_showBgmIndicator", CustomThemeConfig.showBgmIndicator)

            val output = context.contentResolver.openOutputStream(targetUri)
                ?: throw IOException("Cannot write exported .fpt file")
            output.use { FptThemeCodec.write(json, entries, it) }
        }
    }

    suspend fun resetAllThemeCustomizations(context: Context) = withContext(Dispatchers.Main) {
        BackgroundManager.clearFullScreenBackground(context)
        BackgroundManager.clearCustomBackground(context)
        ThemeManager.saveThemeMode(context, null)
        ThemeManager.saveDynamicColorState(context, true)
        ThemeManager.saveThemeColors(context, "default")
        ThemeManager.saveDynamicPaletteStyle(context, PaletteStyle.TonalSpot)
        ThemeManager.saveDynamicColorSpec(context, ColorSpec.SpecVersion.SPEC_2021)
        CardConfig.reset()
        CardConfig.save(context)
        CustomThemeConfig.reset(context)
        withContext(Dispatchers.IO) {
            runCatching { File(context.filesDir, PASSTHROUGH_DIR).deleteRecursively() }
        }
    }

    private fun resolveLocalUriFile(uri: Uri?): File? {
        if (uri == null || uri.scheme != "file") return null
        val path = uri.path ?: return null
        val f = File(path)
        return if (f.isFile && f.length() > 0L) f else null
    }

    private fun inspectBgmName(context: Context, fptFile: File): String? {
        val tmp = File(context.cacheDir, "fpt-inspect-${UUID.randomUUID()}")
        return try {
            val pkg = fptFile.inputStream().use { FptThemeCodec.read(it, tmp) }
            extractBgmTitleFromJson(pkg.json)
        } catch (_: Exception) {
            null
        } finally {
            tmp.deleteRecursively()
        }
    }

    private fun extractBgmTitleFromJson(json: JSONObject): String? {
        val explicit = json.optString("sovasu_bgmTrackName", "").trim()
        if (explicit.isNotEmpty()) return explicit
        val filename = json.optString("musicFilename", "").trim()
        if (filename.isNotEmpty() && json.optBoolean("isMusicEnabled", true)) {
            return filename.substringBeforeLast('.')
        }
        return null
    }

    private fun writeLocalMeta(dir: File, local: FptThemeCodec.LocalFinaTheme) {
        val obj = JSONObject().apply {
            put("id", local.id)
            put("name", local.name)
            put("author", local.author)
            put("description", local.description)
            put("version", local.version)
            put("fptPath", local.fptPath)
            put("previewPath", local.previewPath ?: "")
            put("source", local.source)
            put("type", local.type)
            put("bgmTrackName", local.bgmTrackName ?: "")
        }
        File(dir, "meta.json").writeText(obj.toString(2))
    }

    private fun readLocalMeta(dir: File): FptThemeCodec.LocalFinaTheme? {
        val metaFile = File(dir, "meta.json")
        val fptFile = File(dir, "theme.fpt")
        if (!fptFile.isFile) return null
        if (!metaFile.isFile) {
            return FptThemeCodec.LocalFinaTheme(
                id = dir.name,
                name = dir.name,
                author = "Local",
                description = "",
                version = "1.0",
                fptPath = fptFile.absolutePath,
                previewPath = dir.listFiles { _, n -> n.startsWith("preview.") }?.firstOrNull()?.absolutePath,
                source = "local",
                type = "phone",
                bgmTrackName = null,
            )
        }
        return runCatching {
            val obj = JSONObject(metaFile.readText())
            val preview = obj.optString("previewPath", "").takeIf { it.isNotBlank() && File(it).isFile }
            FptThemeCodec.LocalFinaTheme(
                id = obj.optString("id", dir.name),
                name = obj.optString("name", dir.name),
                author = obj.optString("author", "Unknown"),
                description = obj.optString("description", ""),
                version = obj.optString("version", "1.0"),
                fptPath = fptFile.absolutePath,
                previewPath = preview,
                source = obj.optString("source", "local"),
                type = obj.optString("type", "phone"),
                bgmTrackName = obj.optString("bgmTrackName", "").takeIf { it.isNotBlank() },
            )
        }.getOrNull()
    }

    private fun openConnection(urlString: String): HttpURLConnection {
        var current = urlString
        repeat(5) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "*/*")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IOException("Empty redirect location")
                current = URL(URL(current), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects for $urlString")
    }

    private fun downloadToFile(urlString: String, target: File, onProgress: (Float) -> Unit) {
        val conn = openConnection(urlString)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("HTTP $code downloading $urlString")
            }
            val total = conn.contentLengthLong
            var downloaded = 0L
            conn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        if (total > 0L) {
                            onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            }
            onProgress(1f)
        } finally {
            conn.disconnect()
        }
    }
}
