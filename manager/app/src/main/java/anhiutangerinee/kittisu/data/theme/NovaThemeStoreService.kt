package anhiutangerinee.kittisu.data.theme

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.util.Log
import androidx.core.content.edit
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.CustomThemeConfig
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
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Client & package service for the SukiSU-Nova Theme Store (`https://themes.oddnexus.top/` and mirrors).
 *
 * Supports:
 * - Built-in international & mainland mirrors + user-configured custom mirror URL
 * - Automatic device access token issuance/refresh (`/client/access`, `/client/refresh`)
 * - SukiSU-Nova account sign-in (`/account/api/auth/login`) or manual token / credential JSON import
 * - Live mirror health probe (`/health`) and offline catalog caching (`/catalog.json`)
 * - SHA-256 verified `.sukisu` package download directly into SovaSU's unified local library
 * - Applying `.sukisu` packages (both plain and light/dark adaptive) onto SovaSU's live theme engine
 */
object NovaThemeStoreService {
    private const val TAG = "NovaThemeStoreService"
    private const val PREFS_NAME = "nova_theme_store_prefs"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_MANUAL_TOKEN = "manual_token"
    private const val KEY_ACCOUNT_TOKEN = "account_token"
    private const val KEY_ACCOUNT_USER = "account_user"
    private const val KEY_DEVICE_CREDS_PREFIX = "device_cred_"

    const val TOKEN_HEADER = "X-Sukisu-Theme-Token"
    const val CSRF_HEADER = "X-Requested-With"
    const val CSRF_VALUE = "SukiSUThemeAdmin"
    const val SOURCE_LABEL = "SukiSU-Nova"

    const val MIRROR_INTERNATIONAL = "https://themes.oddnexus.top/"
    const val MIRROR_MAINLAND_PRIMARY = "https://themes.neko.shirkneko.top:8443/"
    const val MIRROR_MAINLAND_SECONDARY = "https://themes.zako.shirkneko.top:20005/"

    val BUILT_IN_MIRRORS: List<Pair<String, String>> = listOf(
        "Global (oddnexus.top)" to MIRROR_INTERNATIONAL,
        "CN Primary (neko)" to MIRROR_MAINLAND_PRIMARY,
        "CN Backup (zako)" to MIRROR_MAINLAND_SECONDARY,
    )

    private val applyMutex = Mutex()
    private val tokenLock = Any()
    private val activeTokenCache = ConcurrentHashMap<String, String>()

    data class StoreHealth(
        val ok: Boolean,
        val themesCount: Int,
        val maintenance: Boolean,
        val latencyMs: Long,
    )

    data class CatalogResult(
        val catalog: NovaThemeCodec.NovaStoreCatalog,
        val activeToken: String,
        val fromCache: Boolean,
    )

    data class AccountInfo(
        val username: String,
        val displayName: String,
        val token: String,
    )

    class DeviceLimitReachedException(message: String) : IOException(message)
    class UnauthorizedStoreException(message: String) : IOException(message)

    fun getConfiguredBaseUrl(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, "")
            .orEmpty()
        return NovaThemeCodec.normalizeBaseUrl(raw) ?: MIRROR_INTERNATIONAL
    }

    fun setConfiguredBaseUrl(context: Context, baseUrl: String) {
        val normalized = NovaThemeCodec.normalizeBaseUrl(baseUrl) ?: MIRROR_INTERNATIONAL
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_BASE_URL, normalized)
        }
    }

    fun getManualToken(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MANUAL_TOKEN, "")
            .orEmpty()

    fun setManualToken(context: Context, tokenOrJson: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_MANUAL_TOKEN, tokenOrJson.trim())
        }
        activeTokenCache.clear()
    }

    fun getSavedAccount(context: Context): AccountInfo? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val token = prefs.getString(KEY_ACCOUNT_TOKEN, null)?.takeIf { it.isNotBlank() } ?: return null
        val user = prefs.getString(KEY_ACCOUNT_USER, "").orEmpty()
        return AccountInfo(username = user, displayName = user, token = token)
    }

    fun signOutAccount(context: Context) {
        val base = getConfiguredBaseUrl(context)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            remove(KEY_ACCOUNT_TOKEN)
            remove(KEY_ACCOUNT_USER)
            remove(KEY_DEVICE_CREDS_PREFIX + sha256String(base))
        }
        activeTokenCache.remove(base)
    }

    fun cachedTokenForBase(baseUrl: String): String {
        val base = NovaThemeCodec.normalizeBaseUrl(baseUrl) ?: return ""
        return activeTokenCache[base].orEmpty()
    }

    fun accountWebUrl(baseUrl: String): String {
        val base = NovaThemeCodec.normalizeBaseUrl(baseUrl) ?: MIRROR_INTERNATIONAL
        return base + "account/"
    }

    suspend fun checkHealth(baseUrl: String): Result<StoreHealth> = withContext(Dispatchers.IO) {
        runCatching {
            val base = NovaThemeCodec.normalizeBaseUrl(baseUrl)
                ?: throw IOException("Invalid theme store URL")
            val started = System.nanoTime()
            val conn = openConnection(base + "health", connectTimeout = 6_000, readTimeout = 8_000)
            try {
                val code = conn.responseCode
                val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val latencyMs = ((System.nanoTime() - started) / 1_000_000L).coerceAtLeast(0L)
                if (code !in 200..299) throw IOException("HTTP $code")
                val obj = JSONObject(body)
                val themesCount = obj.optJSONObject("checks")
                    ?.optJSONObject("catalog")
                    ?.optInt("themes", 0) ?: 0
                StoreHealth(
                    ok = obj.optBoolean("ok", true),
                    themesCount = themesCount,
                    maintenance = obj.optBoolean("maintenance", false),
                    latencyMs = latencyMs,
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun loginAccount(
        context: Context,
        baseUrl: String,
        login: String,
        password: String,
    ): Result<AccountInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val base = NovaThemeCodec.normalizeBaseUrl(baseUrl)
                ?: throw IOException("Invalid theme store URL")
            val payload = JSONObject().apply {
                put("login", login.trim())
                put("password", password)
            }.toString()

            val conn = openConnection(base + "account/api/auth/login", method = "POST")
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty(CSRF_HEADER, CSRF_VALUE)
            conn.setRequestProperty("X-Client", "android")
            conn.doOutput = true
            try {
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val obj = runCatching { JSONObject(raw) }.getOrNull()
                if (code !in 200..299 || obj?.optBoolean("ok", false) != true) {
                    val err = obj?.optString("error")?.takeIf { it.isNotBlank() } ?: "HTTP $code"
                    throw IOException(err)
                }
                val token = obj.optString("token").takeIf { it.isNotBlank() }
                    ?: throw IOException("Missing account token in login response")
                val userObj = obj.optJSONObject("user")
                val displayName = userObj?.optString("displayName")?.takeIf { it.isNotBlank() }
                    ?: userObj?.optString("username")?.takeIf { it.isNotBlank() }
                    ?: login.trim()
                val info = AccountInfo(username = login.trim(), displayName = displayName, token = token)

                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                    putString(KEY_ACCOUNT_TOKEN, token)
                    putString(KEY_ACCOUNT_USER, displayName)
                    // Clear stale guest device credential so next fetch binds to this account
                    remove(KEY_DEVICE_CREDS_PREFIX + sha256String(base))
                }
                activeTokenCache.remove(base)
                info
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun fetchCatalog(
        context: Context,
        baseUrl: String = getConfiguredBaseUrl(context),
    ): Result<CatalogResult> = withContext(Dispatchers.IO) {
        val base = NovaThemeCodec.normalizeBaseUrl(baseUrl)
            ?: return@withContext Result.failure(IOException("Invalid theme store URL"))
        val cacheFile = catalogCacheFile(context, base)

        runCatching {
            val token = resolveAccessToken(context, base)
            val conn = openConnection(base + "catalog.json")
            if (token.isNotBlank()) {
                conn.setRequestProperty(TOKEN_HEADER, token)
            }
            try {
                val code = conn.responseCode
                if (code == 401 || code == 403) {
                    clearCachedDeviceCredential(context, base)
                    throw UnauthorizedStoreException("Store access token rejected (HTTP $code)")
                }
                if (code !in 200..299) {
                    throw IOException("HTTP $code from SukiSU-Nova Theme Store")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val catalog = NovaThemeCodec.parseCatalogJson(body)
                runCatching {
                    cacheFile.parentFile?.mkdirs()
                    cacheFile.writeText(body, Charsets.UTF_8)
                }
                CatalogResult(catalog = catalog, activeToken = token, fromCache = false)
            } finally {
                conn.disconnect()
            }
        }.recoverCatching { err ->
            if (err is CancellationException) throw err
            if (cacheFile.isFile && cacheFile.length() > 0L) {
                val cachedCatalog = NovaThemeCodec.parseCatalogJson(cacheFile.readText(Charsets.UTF_8))
                val cachedTok = activeTokenCache[base].orEmpty()
                CatalogResult(catalog = cachedCatalog, activeToken = cachedTok, fromCache = true)
            } else {
                throw err
            }
        }
    }

    /**
     * Downloads a `.sukisu` package from SukiSU-Nova Theme Store, verifies SHA-256 checksum,
     * saves it into SovaSU's unified theme library, and returns a [FptThemeCodec.LocalFinaTheme]
     * descriptor so it seamlessly appears in `My Themes`.
     */
    suspend fun downloadThemeToLibrary(
        context: Context,
        entry: NovaThemeCodec.NovaStoreEntry,
        baseUrl: String = getConfiguredBaseUrl(context),
        onProgress: (Float) -> Unit = {},
    ): Result<FptThemeCodec.LocalFinaTheme> = withContext(Dispatchers.IO) {
        val base = NovaThemeCodec.normalizeBaseUrl(baseUrl)
            ?: return@withContext Result.failure(IOException("Invalid theme store URL"))
        val pkgUrl = NovaThemeCodec.resolveAssetUrl(base, entry.path)
            ?: return@withContext Result.failure(IOException("Invalid theme package path"))

        val safeDirName = "nova_${FptThemeCodec.sanitizeFilename(entry.id)}_${FptThemeCodec.sanitizeFilename(entry.name)}"
        val themeDir = File(FptThemeService.getThemesRootDir(context), safeDirName)
        if (!themeDir.exists()) themeDir.mkdirs()
        val pkgTarget = File(themeDir, "theme.sukisu")
        val tempFile = File(themeDir, "theme.sukisu.part")
        val previewTarget = File(themeDir, "preview.webp")

        try {
            val token = resolveAccessToken(context, base)

            // Download .sukisu package with progress & SHA-256 verification
            downloadBinary(pkgUrl, token, tempFile) { frac -> onProgress(frac * 0.85f) }
            if (entry.size > 0L && tempFile.length() != entry.size) {
                throw IOException("Package size mismatch (${tempFile.length()} != ${entry.size})")
            }
            if (entry.sha256.length == 64) {
                val actualSha = FptThemeCodec.sha256Hex(tempFile)
                if (!actualSha.equals(entry.sha256, ignoreCase = true)) {
                    throw IOException("SHA-256 mismatch (expected ${entry.sha256.take(12)}, got ${actualSha.take(12)})")
                }
            }
            if (!NovaThemeCodec.hasValidHeader(tempFile)) {
                throw IOException("Downloaded file is not a valid .sukisu theme package")
            }

            if (pkgTarget.exists()) pkgTarget.delete()
            if (!tempFile.renameTo(pkgTarget)) {
                tempFile.copyTo(pkgTarget, overwrite = true)
                tempFile.delete()
            }

            // Download preview image if present
            val previewUrl = NovaThemeCodec.resolveAssetUrl(base, entry.previewPath)
            if (previewUrl != null) {
                runCatching {
                    val tempPreview = File(themeDir, "preview.part")
                    downloadBinary(previewUrl, token, tempPreview) { frac ->
                        onProgress(0.85f + frac * 0.15f)
                    }
                    if (previewTarget.exists()) previewTarget.delete()
                    if (!tempPreview.renameTo(previewTarget)) {
                        tempPreview.copyTo(previewTarget, overwrite = true)
                        tempPreview.delete()
                    }
                }
            }
            onProgress(1f)

            val local = FptThemeCodec.LocalFinaTheme(
                id = "nova_${entry.id}",
                name = entry.name,
                author = entry.author,
                description = entry.description,
                version = "v${entry.version}",
                fptPath = pkgTarget.absolutePath,
                previewPath = previewTarget.takeIf { it.isFile && it.length() > 0L }?.absolutePath,
                source = SOURCE_LABEL,
                type = if (entry.adaptive) "adaptive" else "phone",
                bgmTrackName = "",
            )
            writeLocalMeta(themeDir, local)
            Result.success(local)
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    suspend fun importSukisuToLibrary(
        context: Context,
        sourceUri: Uri,
        fallbackName: String = "Nova Theme",
    ): Result<FptThemeCodec.LocalFinaTheme> = withContext(Dispatchers.IO) {
        val extractTmp = File(context.cacheDir, "sukisu-import-${UUID.randomUUID()}")
        try {
            val id = "nova_local_${System.currentTimeMillis()}"
            val themeDir = File(FptThemeService.getThemesRootDir(context), id)
            themeDir.mkdirs()
            val pkgFile = File(themeDir, "theme.sukisu")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(pkgFile).use { output -> input.copyTo(output) }
            } ?: throw IOException("Cannot open selected .sukisu file")

            val parsed = pkgFile.inputStream().use { NovaThemeCodec.readPackage(it, extractTmp) }
            val previewSrc = parsed.backgroundFile
                ?: parsed.darkBackgroundFile
                ?: parsed.lightBackgroundFile
                ?: parsed.cardBackgroundFile
                ?: parsed.darkCardBackgroundFile
                ?: parsed.lightCardBackgroundFile
            val previewDst = if (previewSrc != null && previewSrc.isFile) {
                File(themeDir, "preview.img").also { previewSrc.copyTo(it, overwrite = true) }
            } else null

            val local = FptThemeCodec.LocalFinaTheme(
                id = id,
                name = parsed.data.customHomeTitle?.ifBlank { fallbackName } ?: fallbackName,
                author = SOURCE_LABEL,
                description = if (parsed.isAdaptive) "Adaptive Light/Dark SukiSU-Nova theme" else "SukiSU-Nova theme",
                version = "v${parsed.data.version}",
                fptPath = pkgFile.absolutePath,
                previewPath = previewDst?.absolutePath,
                source = SOURCE_LABEL,
                type = if (parsed.isAdaptive) "adaptive" else "phone",
                bgmTrackName = "",
            )
            writeLocalMeta(themeDir, local)
            Result.success(local)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            extractTmp.deleteRecursively()
        }
    }

    /**
     * Decrypts and applies a `.sukisu` package onto SovaSU's live theme engine.
     */
    suspend fun applySukisuTheme(
        context: Context,
        localTheme: FptThemeCodec.LocalFinaTheme,
    ): Result<Unit> = applyMutex.withLock {
        withContext(Dispatchers.IO) {
            val extractTmp = File(context.cacheDir, "sukisu-apply-${UUID.randomUUID()}")
            try {
                val pkgFile = File(localTheme.fptPath)
                if (!pkgFile.isFile) throw IOException("Theme package not found: ${pkgFile.name}")
                val parsed = pkgFile.inputStream().use { NovaThemeCodec.readPackage(it, extractTmp) }

                val systemNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
                val isDarkNow = ThemeConfig.forceDarkMode ?: systemNight
                val variant = parsed.effectiveVariant(isDarkNow)

                // 1. Theme mode (Light / Dark / System)
                variant.themeMode?.let { mode ->
                    val forceDark: Boolean? = when (mode) {
                        1, 4 -> false // Light / Monet Light
                        2, 5, 6 -> true // Dark / Monet Dark / Dark OLED
                        else -> null // System
                    }
                    withContext(Dispatchers.Main) {
                        ThemeManager.saveThemeMode(context, forceDark)
                    }
                }

                // 2. Monet seed color + palette style + color spec
                variant.keyColor?.takeIf { it != 0 }?.let { seed ->
                    withContext(Dispatchers.Main) {
                        CustomThemeConfig.customSeedColorArgb = seed
                        ThemeManager.saveDynamicColorState(context, true)
                    }
                }
                variant.colorStyle?.let { rawStyle ->
                    val parsedStyle = runCatching { PaletteStyle.valueOf(rawStyle) }.getOrNull()
                        ?: PaletteStyle.entries.find { it.name.equals(rawStyle.replace("_", ""), ignoreCase = true) }
                    if (parsedStyle != null) {
                        withContext(Dispatchers.Main) {
                            ThemeManager.saveDynamicPaletteStyle(context, parsedStyle)
                        }
                    }
                }
                variant.colorSpec?.let { rawSpec ->
                    val parsedSpec = runCatching { ColorSpec.SpecVersion.valueOf(rawSpec) }.getOrNull()
                    if (parsedSpec != null) {
                        withContext(Dispatchers.Main) {
                            ThemeManager.saveDynamicColorSpec(context, parsedSpec)
                        }
                    }
                }

                // 3. Full-screen wallpaper & Working Card background (atomic copy matching FptThemeService)
                val effectiveDarkAfterMode = when (variant.themeMode) {
                    1, 4 -> false
                    2, 5, 6 -> true
                    else -> isDarkNow
                }
                val bgSrc = parsed.effectiveBackground(effectiveDarkAfterMode)
                val newFullScreenUri: Uri? = if (bgSrc != null && bgSrc.isFile && bgSrc.length() > 0L) {
                    val dst = File(context.filesDir, "full_screen_background.jpg")
                    context.filesDir.listFiles { _, name ->
                        name.startsWith("full_screen_background.") && name != dst.name
                    }?.forEach { it.delete() }
                    bgSrc.copyTo(dst, overwrite = true)
                    Uri.fromFile(dst)
                } else {
                    null
                }

                val cardBgSrc = parsed.effectiveCardBackground(effectiveDarkAfterMode)
                val newWorkingBgUri: Uri? = if (cardBgSrc != null && cardBgSrc.isFile && cardBgSrc.length() > 0L) {
                    val dst = File(context.filesDir, "custom_background.jpg")
                    context.filesDir.listFiles { _, name ->
                        name.startsWith("custom_background.") && name != dst.name
                    }?.forEach { it.delete() }
                    cardBgSrc.copyTo(dst, overwrite = true)
                    Uri.fromFile(dst)
                } else {
                    null
                }

                // 4. Opacity, scrim, blur & Nova immersive layout
                val hasBg = newFullScreenUri != null || newWorkingBgUri != null
                val alphaFromPkg = variant.cardBackgroundAlphaPercent?.let { (it / 100f).coerceIn(0.15f, 1f) }
                val effectiveAlpha = when {
                    !hasBg -> 1f
                    alphaFromPkg != null -> alphaFromPkg.coerceAtLeast(0.76f)
                    else -> 0.84f
                }
                val effectiveScrim = variant.customBackgroundScrimPercent?.let {
                    (it / 100f).coerceIn(0f, 0.85f)
                } ?: if (hasBg) 0.28f else 0f
                val effectiveBlurDp = variant.customBackgroundBlurPercent?.let {
                    (it / 100f * 25f).coerceIn(0f, 25f)
                } ?: 0f
                val workingBgDim = (effectiveScrim * 0.7f).coerceIn(0f, 0.7f)
                val useWallpaperSeed = newFullScreenUri != null && (variant.keyColor == null || variant.keyColor == 0)

                withContext(Dispatchers.Main) {
                    val themePrefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
                    themePrefs.edit(commit = true) {
                        if (newFullScreenUri != null) {
                            putString("full_screen_background", newFullScreenUri.toString())
                        } else {
                            remove("full_screen_background")
                        }
                        putFloat("full_screen_background_dim", effectiveScrim)
                        putBoolean("full_screen_background_blur", effectiveBlurDp > 0.5f)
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
                    ThemeConfig.fullScreenBackgroundDim = effectiveScrim
                    ThemeConfig.fullScreenBackgroundBlur = effectiveBlurDp > 0.5f
                    ThemeConfig.fullScreenBackgroundImageLoaded = newFullScreenUri != null
                    ThemeConfig.fullScreenRefreshTick += 1

                    ThemeConfig.customBackgroundUri = newWorkingBgUri
                    ThemeConfig.backgroundDim = workingBgDim
                    ThemeConfig.backgroundImageLoaded = newWorkingBgUri != null
                    ThemeConfig.backgroundRefreshTick += 1
                    ThemeConfig.isUseBackgroundSeedColor = useWallpaperSeed

                    CardConfig.updateFullScreenBackground(newFullScreenUri != null)
                    CardConfig.updateBackground(newWorkingBgUri != null)
                    CardConfig.updateAlpha(effectiveAlpha, isCustom = hasBg)
                    CardConfig.save(context)

                    CustomThemeConfig.fullScreenBackgroundBlurDp = effectiveBlurDp
                    CustomThemeConfig.showWorkingCardText = variant.hideHomeCardStatusText != true
                    CustomThemeConfig.activeThemeId = localTheme.id
                    CustomThemeConfig.activeThemeName = localTheme.name
                    CustomThemeConfig.activeThemeAuthor = localTheme.author
                    CustomThemeConfig.activeThemeVersion = localTheme.version
                    CustomThemeConfig.activeThemeDescription = localTheme.description
                    CustomThemeConfig.save(context)

                    // Apply immersive status pill toggle if theme requested immersive home layout
                    variant.homeLayout?.let { layout ->
                        ThemeConfig.isClassicHomeUi = layout.equals("immersive", ignoreCase = true)
                    }
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to apply .sukisu theme ${localTheme.name}", e)
                Result.failure(e)
            } finally {
                extractTmp.deleteRecursively()
            }
        }
    }

    /**
     * Resolves an active `X-Sukisu-Theme-Token` for [base]:
     * 1. Manual non-JSON token (`sa_...` or custom mirror static token)
     * 2. Imported credential JSON (`{"token":"sa_...","refreshToken":"sr_...",...}`)
     * 3. Cached valid device credential in SharedPreferences (auto-refreshed via `/client/refresh`)
     * 4. Fresh device enrollment via `POST /client/access` (attaching Bearer account session if signed in)
     */
    internal fun resolveAccessToken(context: Context, base: String): String = synchronized(tokenLock) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val manual = prefs.getString(KEY_MANUAL_TOKEN, "").orEmpty().trim()
        if (manual.isNotEmpty() && !manual.startsWith("{")) {
            activeTokenCache[base] = manual
            return@synchronized manual
        }

        val credKey = KEY_DEVICE_CREDS_PREFIX + sha256String(base)
        val nowSec = System.currentTimeMillis() / 1000L

        var saved = prefs.getString(credKey, null)?.let { runCatching { JSONObject(it) }.getOrNull() }

        // If user pasted a device credential JSON, import it
        if (manual.startsWith("{")) {
            val imported = runCatching { JSONObject(manual) }.getOrNull()
            val tok = imported?.optString("token").orEmpty()
            val ref = imported?.optString("refreshToken").orEmpty()
            val exp = imported?.optLong("expiresAt", 0L) ?: 0L
            val refExp = imported?.optLong("refreshExpiresAt", 0L) ?: 0L
            if (tok.isNotBlank()) {
                val obj = JSONObject().apply {
                    put("accessToken", tok)
                    put("refreshToken", ref)
                    put("expiresAt", exp)
                    put("refreshExpiresAt", refExp)
                    put("refreshAfter", (exp - 120L).coerceAtLeast(0L))
                }
                prefs.edit { putString(credKey, obj.toString()) }
                saved = obj
            }
        }

        if (saved != null) {
            val accessToken = saved.optString("accessToken")
            val expiresAt = saved.optLong("expiresAt", 0L)
            val refreshAfter = saved.optLong("refreshAfter", expiresAt - 120L)
            if (accessToken.isNotBlank() && expiresAt > nowSec + 15L && refreshAfter > nowSec + 15L) {
                activeTokenCache[base] = accessToken
                return@synchronized accessToken
            }
            val refreshToken = saved.optString("refreshToken")
            val refreshExpiresAt = saved.optLong("refreshExpiresAt", 0L)
            if (refreshToken.isNotBlank() && refreshExpiresAt > nowSec + 15L) {
                val refreshed = runCatching { requestDeviceCredential(base, refreshToken = refreshToken, bearer = null) }.getOrNull()
                if (refreshed != null) {
                    prefs.edit { putString(credKey, refreshed.toString()) }
                    val tok = refreshed.optString("accessToken")
                    activeTokenCache[base] = tok
                    return@synchronized tok
                }
            }
        }

        // Request fresh device credential (with user's Bearer account token if signed in)
        val accountBearer = prefs.getString(KEY_ACCOUNT_TOKEN, null)?.takeIf { it.isNotBlank() }
        val issued = requestDeviceCredential(base, refreshToken = null, bearer = accountBearer)
        prefs.edit { putString(credKey, issued.toString()) }
        val tok = issued.optString("accessToken")
        activeTokenCache[base] = tok
        tok
    }

    private fun requestDeviceCredential(
        base: String,
        refreshToken: String?,
        bearer: String?,
    ): JSONObject {
        val rotating = !refreshToken.isNullOrBlank()
        val endpoint = base + if (rotating) "client/refresh" else "client/access"
        val payload = if (rotating) {
            JSONObject().put("refreshToken", refreshToken).toString()
        } else {
            JSONObject().put("name", "SovaSU Android").toString()
        }
        val conn = openConnection(endpoint, method = "POST")
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        conn.setRequestProperty(CSRF_HEADER, CSRF_VALUE)
        conn.setRequestProperty("Cache-Control", "no-store")
        if (!rotating && !bearer.isNullOrBlank()) {
            conn.setRequestProperty("Authorization", "Bearer $bearer")
        }
        conn.doOutput = true
        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val obj = runCatching { JSONObject(raw) }.getOrNull()
            if (code == 401 || code == 403) {
                throw UnauthorizedStoreException(obj?.optString("error")?.ifBlank { null } ?: "HTTP $code")
            }
            if (code !in 200..299) {
                val errMsg = obj?.optString("error").orEmpty()
                if (errMsg.contains("上限") || errMsg.contains("limit", ignoreCase = true)) {
                    throw DeviceLimitReachedException(errMsg)
                }
                throw IOException(errMsg.ifBlank { "Device access HTTP $code" })
            }
            if (obj == null || obj.optString("accessToken").isBlank()) {
                throw IOException("Invalid device access response")
            }
            return obj
        } finally {
            conn.disconnect()
        }
    }

    private fun clearCachedDeviceCredential(context: Context, base: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            remove(KEY_DEVICE_CREDS_PREFIX + sha256String(base))
        }
        activeTokenCache.remove(base)
    }

    private fun catalogCacheFile(context: Context, base: String): File =
        File(File(context.cacheDir, "nova_theme_store"), "catalog_${sha256String(base).take(16)}.json")

    private fun writeLocalMeta(themeDir: File, local: FptThemeCodec.LocalFinaTheme) {
        val json = JSONObject().apply {
            put("id", local.id)
            put("name", local.name)
            put("author", local.author)
            put("description", local.description)
            put("version", local.version)
            put("fptPath", local.fptPath)
            put("previewPath", local.previewPath ?: "")
            put("source", local.source)
            put("type", local.type)
            put("bgmTrackName", local.bgmTrackName)
        }
        File(themeDir, "meta.json").writeText(json.toString(2), Charsets.UTF_8)
    }

    private fun downloadBinary(
        urlStr: String,
        token: String,
        destination: File,
        onProgress: (Float) -> Unit,
    ) {
        val conn = openConnection(urlStr, connectTimeout = 15_000, readTimeout = 45_000)
        if (token.isNotBlank()) {
            conn.setRequestProperty(TOKEN_HEADER, token)
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IOException("HTTP $code downloading ${URL(urlStr).path}")
            }
            val total = conn.contentLengthLong
            var copied = 0L
            val buf = ByteArray(32 * 1024)
            conn.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        output.write(buf, 0, read)
                        copied += read
                        if (total > 0L) {
                            onProgress((copied.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openConnection(
        urlStr: String,
        method: String = "GET",
        connectTimeout: Int = 10_000,
        readTimeout: Int = 20_000,
    ): HttpURLConnection {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection)
        conn.requestMethod = method
        conn.connectTimeout = connectTimeout
        conn.readTimeout = readTimeout
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "SovaSU-Manager/1.0")
        return conn
    }

    private fun sha256String(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
