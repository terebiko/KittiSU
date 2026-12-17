package anhiutangerinee.kittisu.ui.theme

import android.R
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.zIndex
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import anhiutangerinee.kittisu.ui.theme.util.BackgroundTransformation
import anhiutangerinee.kittisu.ui.theme.util.cropAndSaveImage
import anhiutangerinee.kittisu.ui.theme.util.saveTransformedBackground
import anhiutangerinee.kittisu.ui.util.LocalBlurState
import anhiutangerinee.kittisu.ui.webui.MonetColorsProvider
import com.kieronquinn.monetcompat.core.MonetCompat
import com.kieronquinn.monetcompat.interfaces.MonetColorsChangedListener
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.score.Score
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import java.io.File
import java.io.FileOutputStream
import dev.kdrag0n.monet.theme.ColorScheme as MonetCompatColorScheme

enum class AppUiTheme(val prefValue: String) {
    DEFAULT("default"),
    BAKASU("bakasu"),
    NOVA("sukisu_nova");

    companion object {
        fun fromPref(value: String?): AppUiTheme =
            entries.find { it.prefValue.equals(value, ignoreCase = true) } ?: DEFAULT
    }
}

@Stable
object ThemeConfig {
    // 主题状态
    var uiTheme by mutableStateOf(AppUiTheme.DEFAULT)
    val isBakaSuTheme: Boolean
        get() = uiTheme == AppUiTheme.BAKASU
    val isNovaTheme: Boolean
        get() = uiTheme == AppUiTheme.NOVA

    var customBackgroundUri by mutableStateOf<Uri?>(null)
    var backgroundDim by mutableFloatStateOf(0f)
    var forceDarkMode by mutableStateOf<Boolean?>(null)
    var currentTheme by mutableStateOf<ThemeColors>(ThemeColors.Default)
    var useDynamicColor by mutableStateOf(false)
    var monetCompatSeedColor by mutableIntStateOf(ThemeColors.Default.primaryLight.toArgb())
    var dynamicColorSpec by mutableStateOf(ColorSpec.SpecVersion.SPEC_2021)
    var dynamicPaletteStyle by mutableStateOf(PaletteStyle.TonalSpot)

    // 背景状态
    var backgroundImageLoaded by mutableStateOf(false)
    var backgroundRefreshTick by mutableIntStateOf(0)
    var isThemeChanging by mutableStateOf(false)
    var preventBackgroundRefresh by mutableStateOf(false)
    var isHighContrastMode by mutableStateOf(false)
    var isEnableBlur by mutableStateOf(false)
    var isEnableBlurExp by mutableStateOf(false)
    var isUseBackgroundSeedColor by mutableStateOf(false)
    var isClassicHomeUi by mutableStateOf(false)
    var showSwitchIcon by mutableStateOf(true)

    // Full-screen 9:16 background state
    var fullScreenBackgroundUri by mutableStateOf<Uri?>(null)
    var fullScreenRefreshTick by mutableIntStateOf(0)
    var fullScreenBackgroundDim by mutableFloatStateOf(0f)
    var fullScreenBackgroundBlur by mutableStateOf(false)
    var isFullScreenBackgroundEnabled by mutableStateOf(false)
    var fullScreenBackgroundImageLoaded by mutableStateOf(false)

    // 主题变化检测
    private var lastDarkModeState: Boolean? = null

    fun detectThemeChange(currentDarkMode: Boolean): Boolean {
        val hasChanged = lastDarkModeState != null && lastDarkModeState != currentDarkMode
        lastDarkModeState = currentDarkMode
        return hasChanged
    }

    fun resetBackgroundState() {
        if (!preventBackgroundRefresh) {
            backgroundImageLoaded = false
        }
        isThemeChanging = true
    }

    fun updateTheme(
        theme: ThemeColors? = null,
        dynamicColor: Boolean? = null,
        darkMode: Boolean? = null
    ) {
        theme?.let { currentTheme = it }
        dynamicColor?.let { useDynamicColor = it }
        darkMode?.let { forceDarkMode = it }
    }

    fun reset() {
        customBackgroundUri = null
        fullScreenBackgroundUri = null
        forceDarkMode = null
        currentTheme = ThemeColors.Default
        useDynamicColor = false
        monetCompatSeedColor = ThemeColors.Default.primaryLight.toArgb()
        dynamicColorSpec = ColorSpec.SpecVersion.SPEC_2021
        dynamicPaletteStyle = PaletteStyle.TonalSpot
        backgroundImageLoaded = false
        fullScreenBackgroundImageLoaded = false
        isThemeChanging = false
        preventBackgroundRefresh = false
        lastDarkModeState = null
    }
}

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"

    fun saveThemeMode(context: Context, forceDark: Boolean?) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(
                "theme_mode", when (forceDark) {
                    true -> "dark"
                    false -> "light"
                    null -> "system"
                }
            )
        }
        ThemeConfig.forceDarkMode = forceDark
    }

    fun loadThemeMode(context: Context) {
        val mode = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("theme_mode", "system")

        ThemeConfig.forceDarkMode = when (mode) {
            "dark" -> true
            "light" -> false
            else -> null
        }
    }

    fun saveThemeColors(context: Context, themeName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("theme_colors", themeName)
        }
        ThemeConfig.currentTheme = ThemeColors.fromName(themeName)
        if (CustomThemeConfig.customSeedColorArgb != 0) {
            CustomThemeConfig.customSeedColorArgb = 0
            CustomThemeConfig.save(context)
        }
    }

    fun loadThemeColors(context: Context) {
        val themeName = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("theme_colors", "default") ?: "default"
        ThemeConfig.currentTheme = ThemeColors.fromName(themeName)
    }

    fun saveDynamicColorState(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean("use_dynamic_color", enabled)
        }
        ThemeConfig.useDynamicColor = enabled
    }


    fun loadDynamicColorState(context: Context) {
        val enabled = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("use_dynamic_color", true)
        ThemeConfig.useDynamicColor = enabled
    }

    fun saveDynamicColorSpec(context: Context, spec: ColorSpec.SpecVersion) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("dynamic_color_spec", spec.name)
        }
        ThemeConfig.dynamicColorSpec = spec
    }

    fun loadDynamicColorSpec(context: Context) {
        val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("dynamic_color_spec", ColorSpec.SpecVersion.SPEC_2021.name)
        ThemeConfig.dynamicColorSpec = parseDynamicColorSpec(name)
    }

    fun saveDynamicPaletteStyle(context: Context, style: PaletteStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("dynamic_palette_style", style.name)
        }
        ThemeConfig.dynamicPaletteStyle = style
    }

    fun loadDynamicPaletteStyle(context: Context) {
        val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("dynamic_palette_style", PaletteStyle.TonalSpot.name)
        ThemeConfig.dynamicPaletteStyle = parseDynamicPaletteStyle(name)
    }

    fun saveUiTheme(context: Context, theme: AppUiTheme) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("app_ui_theme", theme.prefValue)
        }
        ThemeConfig.uiTheme = theme
    }

    fun loadUiTheme(context: Context) {
        val value = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("app_ui_theme", AppUiTheme.DEFAULT.prefValue)
        ThemeConfig.uiTheme = AppUiTheme.fromPref(value)
    }
}

internal fun parseDynamicColorSpec(name: String?): ColorSpec.SpecVersion =
    ColorSpec.SpecVersion.entries.find { it.name == name } ?: ColorSpec.SpecVersion.SPEC_2021

internal fun parseDynamicPaletteStyle(name: String?): PaletteStyle =
    PaletteStyle.entries.find { it.name == name } ?: PaletteStyle.TonalSpot

object BackgroundManager {
    private const val TAG = "BackgroundManager"

    fun saveBackgroundDim(context: Context, dim: Float) {
        ThemeConfig.backgroundDim = dim
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putFloat("background_dim", dim)
        }
    }

    fun saveEnableBlur(context: Context, enable: Boolean) {
        ThemeConfig.isEnableBlur = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("enable_blur", enable)
        }
    }

    fun saveEnableBlurExp(context: Context, enable: Boolean) {
        ThemeConfig.isEnableBlurExp = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("enable_blur_exp", enable)
        }
    }

    fun saveUseBackgroundSeedColor(context: Context, enable: Boolean) {
        ThemeConfig.isUseBackgroundSeedColor = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("use_background_seed_color", enable)
        }
    }

    fun saveEnableHighContrastMode(context: Context, enable: Boolean) {
        ThemeConfig.isHighContrastMode = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("high_contrast_mode", enable)
        }
    }

    fun saveClassicHomeUi(context: Context, enable: Boolean) {
        ThemeConfig.isClassicHomeUi = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("classic_home_ui", enable)
        }
    }

    fun saveShowSwitchIcon(context: Context, enable: Boolean) {
        ThemeConfig.showSwitchIcon = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("show_switch_icon", enable)
        }
    }

    fun saveAndApplyCustomBackground(
        context: Context,
        uri: Uri,
        transformation: BackgroundTransformation? = null
    ) {
        try {
            val finalUri = copyImageToInternalStorage(context, uri, transformation)

            saveBackgroundUri(context, finalUri)
            ThemeConfig.customBackgroundUri = finalUri
            ThemeConfig.backgroundRefreshTick++
            CardConfig.updateBackground(true)
            resetBackgroundState(context)

        } catch (e: Exception) {
            Log.e(TAG, "保存背景失败: ${e.message}", e)
        }
    }

    fun clearCustomBackground(context: Context) {
        saveBackgroundUri(context, null)
        ThemeConfig.customBackgroundUri = null
        CardConfig.updateBackground(false)
        resetBackgroundState(context)
    }

    fun loadCustomBackground(context: Context) {
        val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        val uriString = prefs.getString("custom_background", null)

        val newUri = uriString?.toUri()
        val preventRefresh = prefs.getBoolean("prevent_background_refresh", false)

        ThemeConfig.preventBackgroundRefresh = preventRefresh

        if (!preventRefresh || ThemeConfig.customBackgroundUri?.toString() != newUri?.toString()) {
            Log.d(TAG, "加载自定义背景: $uriString")
            ThemeConfig.customBackgroundUri = newUri
            ThemeConfig.backgroundImageLoaded = false
            CardConfig.updateBackground(newUri != null)
        }

        ThemeConfig.backgroundDim = prefs.getFloat("background_dim", 0f).coerceIn(0f, 1f)
        ThemeConfig.isEnableBlur = prefs.getBoolean("enable_blur", false)
        ThemeConfig.isEnableBlurExp = prefs.getBoolean("enable_blur_exp", false)
        ThemeConfig.isUseBackgroundSeedColor = prefs.getBoolean("use_background_seed_color", true)
        ThemeConfig.isHighContrastMode = prefs.getBoolean("high_contrast_mode", false)
        ThemeConfig.isClassicHomeUi = prefs.getBoolean("classic_home_ui", false)
        ThemeConfig.showSwitchIcon = prefs.getBoolean("show_switch_icon", true)
    }

    fun saveFullScreenBackground(
        context: Context,
        uri: Uri?,
        transformation: BackgroundTransformation? = null
    ) {
        val finalUri = uri?.let { copyFullScreenImageToInternalStorage(context, it, transformation) }
        val enabled = finalUri != null
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putString("full_screen_background", finalUri?.toString())
        }
        ThemeConfig.fullScreenBackgroundUri = finalUri
        ThemeConfig.fullScreenRefreshTick++
        ThemeConfig.isFullScreenBackgroundEnabled = enabled
        CardConfig.updateFullScreenBackground(enabled)
        if (enabled && !CardConfig.isCustomAlphaSet) {
            CardConfig.updateAlpha(0.74f, isCustom = false)
        }
        CardConfig.save(context)
    }

    private fun copyFullScreenImageToInternalStorage(
        context: Context,
        uri: Uri,
        transformation: BackgroundTransformation? = null
    ): Uri? {
        return try {
            val fileName = "fullscreen_background.jpg"
            val file = File(context.filesDir, fileName)
            val dm = context.resources.displayMetrics
            val screenW = dm.widthPixels.coerceAtLeast(720)
            val screenH = dm.heightPixels.coerceAtLeast(1280)
            val cropped = context.cropAndSaveImage(
                uri = uri,
                destFile = file,
                aspectX = screenW,
                aspectY = screenH,
                maxWidth = screenW,
                maxHeight = screenH,
                transformation = transformation
            )
            if (cropped != null) {
                return Uri.fromFile(file)
            }

            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(8 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
            inputStream.close()

            Uri.fromFile(file)
        } catch (e: Exception) {
            Log.e(TAG, "复制全屏背景图片失败: ${e.message}", e)
            null
        }
    }

    fun saveFullScreenBackgroundDim(context: Context, dim: Float) {
        val safeDim = dim.coerceIn(0f, 0.9f)
        ThemeConfig.fullScreenBackgroundDim = safeDim
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putFloat("full_screen_background_dim", safeDim)
        }
    }

    fun saveFullScreenBackgroundBlur(context: Context, enable: Boolean) {
        ThemeConfig.fullScreenBackgroundBlur = enable
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit(commit = true) {
            putBoolean("full_screen_background_blur", enable)
        }
    }

    fun loadFullScreenBackground(context: Context) {
        val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        val uriString = prefs.getString("full_screen_background", null)
        val enabled = uriString != null
        ThemeConfig.fullScreenBackgroundUri = uriString?.toUri()
        ThemeConfig.isFullScreenBackgroundEnabled = enabled
        ThemeConfig.fullScreenBackgroundDim = prefs.getFloat("full_screen_background_dim", 0f).coerceIn(0f, 0.9f)
        ThemeConfig.fullScreenBackgroundBlur = prefs.getBoolean("full_screen_background_blur", false)
        ThemeConfig.fullScreenBackgroundImageLoaded = false
        CardConfig.updateFullScreenBackground(enabled)
        if (enabled && !CardConfig.isCustomAlphaSet && CardConfig.cardAlpha >= 0.98f) {
            CardConfig.updateAlpha(0.74f, isCustom = false)
        }
    }

    fun clearFullScreenBackground(context: Context) {
        saveFullScreenBackground(context, null)
    }

    private fun saveBackgroundUri(context: Context, uri: Uri?) {
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putString("custom_background", uri?.toString())
            putBoolean("prevent_background_refresh", false)
        }
    }

    private fun resetBackgroundState(context: Context) {
        ThemeConfig.backgroundImageLoaded = false
        ThemeConfig.preventBackgroundRefresh = false
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("prevent_background_refresh", false)
        }
    }

    private fun copyImageToInternalStorage(
        context: Context,
        uri: Uri,
        transformation: BackgroundTransformation? = null
    ): Uri? {
        return try {
            val fileName = "custom_background.jpg"
            val file = File(context.filesDir, fileName)
            val dm = context.resources.displayMetrics
            val screenW = dm.widthPixels.coerceAtLeast(1080)
            val cropped = context.cropAndSaveImage(
                uri = uri,
                destFile = file,
                aspectX = 16,
                aspectY = 9,
                maxWidth = screenW,
                maxHeight = (screenW * 9) / 16,
                transformation = transformation
            )
            if (cropped != null) {
                return Uri.fromFile(file)
            }

            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(8 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
            inputStream.close()

            Uri.fromFile(file)
        } catch (e: Exception) {
            Log.e(TAG, "复制图片失败: ${e.message}", e)
            null
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KernelSUTheme(
    dpi: Int = 0,
    darkTheme: Boolean = isInDarkTheme(ThemeConfig.forceDarkMode),
    dynamicColor: Boolean = ThemeConfig.useDynamicColor,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemIsDark = isSystemInDarkTheme()

    // 初始化主题
    ThemeInitializer(context = context, systemIsDark = systemIsDark)

    // 创建颜色方案
    val colorScheme = rememberColorScheme(darkTheme, dynamicColor)

    // 系统栏样式
    SystemBarController(darkTheme)

    val systemDensity = LocalDensity.current

    val density = remember(systemDensity, dpi) {
        if (dpi <= 0f) {
            systemDensity
        } else {
            val targetDensity = dpi / 160f
            Density(density = targetDensity, fontScale = systemDensity.fontScale)
        }
    }

    val motionScheme = remember { MotionScheme.expressive() }
    val typography = generateTypography()

    CompositionLocalProvider(
        LocalDensity provides density
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = CustomThemeConfig.effectiveShapes(),
            typography = typography
        ) {
            MonetColorsProvider.UpdateCss()
            Box(modifier = Modifier.fillMaxSize()) {
                BackgroundLayer()
                content()
            }
        }
    }
}

@Composable
private fun ThemeInitializer(context: Context, systemIsDark: Boolean) {
    val themeChanged = ThemeConfig.detectThemeChange(systemIsDark)
    val scope = rememberCoroutineScope()

    // 处理系统主题变化
    LaunchedEffect(systemIsDark, themeChanged) {
        if (ThemeConfig.forceDarkMode == null && themeChanged) {
            Log.d("ThemeSystem", "系统主题变化: $systemIsDark")
            ThemeConfig.resetBackgroundState()

            if (!ThemeConfig.preventBackgroundRefresh) {
                BackgroundManager.loadCustomBackground(context)
            }

            CardConfig.apply {
                load(context)
                setThemeDefaults(systemIsDark)
                save(context)
            }
        }
    }

    // 初始加载配置
    LaunchedEffect(Unit) {
        // These are all SharedPreferences reads; keep them off the main thread so
        // the first frame is not delayed by theme loading.
        scope.launch(Dispatchers.IO) {
            ThemeManager.loadUiTheme(context)
            ThemeManager.loadThemeMode(context)
            ThemeManager.loadThemeColors(context)
            ThemeManager.loadDynamicColorState(context)
            ThemeManager.loadDynamicColorSpec(context)
            ThemeManager.loadDynamicPaletteStyle(context)
            CustomThemeConfig.load(context)
            CardConfig.load(context)
            BackgroundManager.loadFullScreenBackground(context)

            if (!ThemeConfig.backgroundImageLoaded && !ThemeConfig.preventBackgroundRefresh) {
                BackgroundManager.loadCustomBackground(context)
            }
        }
    }

    PreSMonetSeed(context)
}

@Composable
private fun PreSMonetSeed(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return

    val scope = rememberCoroutineScope()
    val fallbackSeed = ThemeConfig.currentTheme.primaryLight.toArgb()

    DisposableEffect(context, fallbackSeed) {
        val monet = MonetCompat.setup(context).apply {
            defaultPrimaryColor = fallbackSeed
            defaultSecondaryColor = fallbackSeed
            defaultAccentColor = fallbackSeed
        }
        val listener = object : MonetColorsChangedListener {
            override fun onMonetColorsChanged(
                monet: MonetCompat,
                monetColors: MonetCompatColorScheme,
                isInitialChange: Boolean
            ) {
                scope.launch {
                    ThemeConfig.monetCompatSeedColor =
                        monet.getSelectedWallpaperColor() ?: fallbackSeed
                }
            }
        }
        monet.addMonetColorsChangedListener(listener, notifySelf = true)
        onDispose { monet.removeMonetColorsChangedListener(listener) }
    }

    LaunchedEffect(ThemeConfig.useDynamicColor, fallbackSeed) {
        if (!ThemeConfig.useDynamicColor) return@LaunchedEffect
        MonetCompat.setup(context).apply {
            defaultPrimaryColor = fallbackSeed
            defaultSecondaryColor = fallbackSeed
            defaultAccentColor = fallbackSeed
            updateConfiguration(context)
            ThemeConfig.monetCompatSeedColor = getSelectedWallpaperColor() ?: fallbackSeed
            updateMonetColors()
        }
    }
}

@Composable
private fun BackgroundLayer() {
    val backgroundUri = rememberSaveable { mutableStateOf(ThemeConfig.customBackgroundUri) }
    val fullScreenUri = rememberSaveable { mutableStateOf(ThemeConfig.fullScreenBackgroundUri) }
    val prefs =
        LocalContext.current
            .getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    LaunchedEffect(ThemeConfig.customBackgroundUri) {
        backgroundUri.value = ThemeConfig.customBackgroundUri
        if (backgroundUri.value == null) {
            backgroundImagePainter = null
        }
    }

    LaunchedEffect(ThemeConfig.fullScreenBackgroundUri) {
        fullScreenUri.value = ThemeConfig.fullScreenBackgroundUri
        if (fullScreenUri.value == null) {
            fullScreenBackgroundPainter = null
            backgroundSeedColor = 0
            prefs.edit {
                remove("cached_seed_color")
                remove("cached_seed_key")
            }
        }
    }

    // 默认背景
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(-2f)
            .background(
                MaterialTheme.colorScheme.surfaceContainer
            )
    )

    // 全屏自定义背景
    fullScreenUri.value?.let { uri ->
        FullScreenBackgroundInitializer(uri = uri)
    }

    // 自定义背景
    backgroundUri.value?.let { uri ->
        BackgroundInitializer(uri = uri)
    }
}

var backgroundImagePainter: AsyncImagePainter? by mutableStateOf(null)
var fullScreenBackgroundPainter: AsyncImagePainter? by mutableStateOf(null)
var backgroundSeedColor by mutableIntStateOf(0)

/**
 * Captures background content for blurEffect child nodes,
 * It will only work when blurState available
 * @return modified modifier
 */
@Composable
fun Modifier.blurSource(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this

    return LocalBlurState.current?.let {
        this.then(Modifier.layerBackdrop(it))
    } ?: this
}

/**
 * Render blur when backdrop available
 * @return modified modifier
 */
@Composable
fun Modifier.blurEffect(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this

    return LocalBlurState.current?.let { backdrop ->
        val blendColor =
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f)

        this.then(
            Modifier.textureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                blurRadius = 25f,
                colors = BlurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = blendColor)
                    )
                )
            )
        )
    } ?: this
}

private suspend fun Bitmap.extractSeedColor(
    maxColors: Int = 128,
    fallbackColorArgb: Int = -12417548
): Int = withContext(Dispatchers.IO) {
    val scaledBitmap = this@extractSeedColor.scale(128, 128)

    val width = scaledBitmap.width
    val height = scaledBitmap.height
    val pixels = IntArray(width * height)
    scaledBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val colorToCountMap: Map<Int, Int> = QuantizerCelebi.quantize(pixels, maxColors)
    val sortedColors: List<Int> = Score.score(colorToCountMap, 10, fallbackColorArgb, true)

    if (scaledBitmap != this@extractSeedColor) {
        scaledBitmap.recycle()
    }

    sortedColors.firstOrNull() ?: fallbackColorArgb
}

@Composable
private fun BackgroundInitializer(uri: Uri) {
    val context = LocalContext.current
    val tick = ThemeConfig.backgroundRefreshTick
    val cacheKey = remember(uri, tick) {
        if (uri.scheme == "file" && uri.path != null) {
            val f = File(uri.path!!)
            "${f.absolutePath}_${f.lastModified()}_${f.length()}_$tick"
        } else {
            "${uri}_$tick"
        }
    }
    LaunchedEffect(uri, tick) {
        ThemeConfig.backgroundImageLoaded = true
        ThemeConfig.isThemeChanging = false
        if (ThemeConfig.fullScreenBackgroundUri == null) {
            val fallbackSeed = ThemeConfig.currentTheme.primaryLight.toArgb()
            val seed = withContext(Dispatchers.IO) {
                val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
                val cachedKey = prefs.getString("cached_seed_key", null)
                val cachedSeed = prefs.getInt("cached_seed_color", 0)
                if (cachedKey == cacheKey && cachedSeed != 0) {
                    return@withContext cachedSeed
                }
                val extracted = runCatching {
                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                    val bmp = if (uri.scheme == "file" && uri.path != null) {
                        android.graphics.BitmapFactory.decodeFile(uri.path, opts)
                    } else {
                        context.contentResolver.openInputStream(uri)?.use {
                            android.graphics.BitmapFactory.decodeStream(it, null, opts)
                        }
                    }
                    bmp?.let {
                        val color = it.extractSeedColor(fallbackColorArgb = fallbackSeed)
                        it.recycle()
                        color
                    }
                }.getOrNull()
                if (extracted != null && extracted != 0) {
                    prefs.edit {
                        putInt("cached_seed_color", extracted)
                        putString("cached_seed_key", cacheKey)
                    }
                }
                extracted
            }
            if (seed != null && seed != 0) {
                backgroundSeedColor = seed
            }
        }
    }
}

@Composable
private fun FullScreenBackgroundInitializer(uri: Uri) {
    val context = LocalContext.current
    val tick = ThemeConfig.fullScreenRefreshTick

    val dynamicColorFromSystem =
        if (Build.VERSION.SDK_INT >= 31)
            colorResource(id = R.color.system_accent1_500).toArgb()
        else -12417548

    val cacheKey = remember(uri, tick) {
        if (uri.scheme == "file" && uri.path != null) {
            val f = File(uri.path!!)
            "${f.absolutePath}_${f.lastModified()}_${f.length()}_$tick"
        } else {
            "${uri}_$tick"
        }
    }

    LaunchedEffect(uri, tick) {
        ThemeConfig.fullScreenBackgroundImageLoaded = true
        val seed = withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
            val cachedKey = prefs.getString("cached_seed_key", null)
            val cachedSeed = prefs.getInt("cached_seed_color", 0)
            if (cachedKey == cacheKey && cachedSeed != 0) {
                return@withContext cachedSeed
            }
            val fallback = if (cachedSeed != 0) cachedSeed else dynamicColorFromSystem
            val extracted = runCatching {
                val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                val bmp = if (uri.scheme == "file" && uri.path != null) {
                    android.graphics.BitmapFactory.decodeFile(uri.path, opts)
                } else {
                    context.contentResolver.openInputStream(uri)?.use {
                        android.graphics.BitmapFactory.decodeStream(it, null, opts)
                    }
                }
                bmp?.let {
                    val color = it.extractSeedColor(fallbackColorArgb = fallback)
                    it.recycle()
                    color
                }
            }.getOrNull()
            if (extracted != null && extracted != 0) {
                prefs.edit {
                    putInt("cached_seed_color", extracted)
                    putString("cached_seed_key", cacheKey)
                }
            }
            extracted ?: fallback
        }
        if (seed != 0) {
            backgroundSeedColor = seed
        }
    }
}

@Composable
private fun generateTypography(): androidx.compose.material3.Typography {
    val typography = MaterialTheme.typography
    if (!ThemeConfig.isHighContrastMode) return typography
    val darkMode = isInDarkTheme(ThemeConfig.forceDarkMode)

    return remember(typography, darkMode) {
        fun generateShadow(originalShadow: Shadow?): Shadow {
            val shadow = originalShadow ?: Shadow(
                offset = Offset(1.5f, 1.5f),
                blurRadius = 0f
            )
            return shadow.copy(
                color = if (darkMode) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f)
            )
        }

        fun TextStyle.applyShadow() = this.copy(shadow = generateShadow(shadow))

        typography.copy(
            displayLarge = typography.displayLarge.applyShadow(),
            displayMedium = typography.displayMedium.applyShadow(),
            displaySmall = typography.displaySmall.applyShadow(),
            headlineLarge = typography.headlineLarge.applyShadow(),
            headlineMedium = typography.headlineMedium.applyShadow(),
            headlineSmall = typography.headlineSmall.applyShadow(),
            titleLarge = typography.titleLarge.applyShadow(),
            titleMedium = typography.titleMedium.applyShadow(),
            titleSmall = typography.titleSmall.applyShadow(),
            bodyLarge = typography.bodyLarge.applyShadow(),
            bodyMedium = typography.bodyMedium.applyShadow(),
            bodySmall = typography.bodySmall.applyShadow(),
            labelLarge = typography.labelLarge.applyShadow(),
            labelMedium = typography.labelMedium.applyShadow(),
            labelSmall = typography.labelSmall.applyShadow(),
            displayLargeEmphasized = typography.displayLargeEmphasized.applyShadow(),
            displayMediumEmphasized = typography.displayMediumEmphasized.applyShadow(),
            displaySmallEmphasized = typography.displaySmallEmphasized.applyShadow(),
            headlineLargeEmphasized = typography.headlineLargeEmphasized.applyShadow(),
            headlineMediumEmphasized = typography.headlineMediumEmphasized.applyShadow(),
            headlineSmallEmphasized = typography.headlineSmallEmphasized.applyShadow(),
            titleLargeEmphasized = typography.titleLargeEmphasized.applyShadow(),
            titleMediumEmphasized = typography.titleMediumEmphasized.applyShadow(),
            titleSmallEmphasized = typography.titleSmallEmphasized.applyShadow(),
            bodyLargeEmphasized = typography.bodyLargeEmphasized.applyShadow(),
            bodyMediumEmphasized = typography.bodyMediumEmphasized.applyShadow(),
            bodySmallEmphasized = typography.bodySmallEmphasized.applyShadow(),
            labelLargeEmphasized = typography.labelLargeEmphasized.applyShadow(),
            labelMediumEmphasized = typography.labelMediumEmphasized.applyShadow(),
            labelSmallEmphasized = typography.labelSmallEmphasized.applyShadow(),
        )
    }
}

@Composable
private fun rememberColorScheme(
    darkTheme: Boolean,
    dynamicColor: Boolean
): ColorScheme {
    val customSeed = CustomThemeConfig.customSeedColorArgb
    val seedColor = when {
        dynamicColor && ThemeConfig.isUseBackgroundSeedColor && backgroundSeedColor != 0 -> {
            backgroundSeedColor
        }
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            colorResource(id = R.color.system_accent1_500).toArgb()
        }
        dynamicColor -> ThemeConfig.monetCompatSeedColor
        customSeed != 0 -> customSeed
        else -> ThemeConfig.currentTheme.primaryLight.toArgb()
    }

    // dynamicColorScheme() runs the full HCT palette generation; caching it avoids
    // repeating that work on every recomposition of the theme wrapper.
    return remember(
        seedColor,
        darkTheme,
        ThemeConfig.dynamicPaletteStyle,
        ThemeConfig.dynamicColorSpec
    ) {
        dynamicColorScheme(
            seedColor = Color(seedColor),
            isDark = darkTheme,
            style = ThemeConfig.dynamicPaletteStyle,
            specVersion = ThemeConfig.dynamicColorSpec,
        )
    }
}

@Composable
private fun SystemBarController(darkMode: Boolean) {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    SideEffect {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb(),
            ) { darkMode },
            navigationBarStyle = if (darkMode) {
                SystemBarStyle.dark(Color.Transparent.toArgb())
            } else {
                SystemBarStyle.light(
                    Color.Transparent.toArgb(),
                    Color.Transparent.toArgb()
                )
            }
        )
    }
}

// 向后兼容
@OptIn(DelicateCoroutinesApi::class)
fun Context.saveAndApplyCustomBackground(
    uri: Uri,
    transformation: BackgroundTransformation? = null
) {
    GlobalScope.launch {
        BackgroundManager.saveAndApplyCustomBackground(
            this@saveAndApplyCustomBackground,
            uri,
            transformation
        )
    }
}

fun Context.saveCustomBackground(uri: Uri?) {
    if (uri != null) {
        saveAndApplyCustomBackground(uri)
    } else {
        BackgroundManager.clearCustomBackground(this)
    }
}

fun Context.saveThemeMode(forceDark: Boolean?) {
    ThemeManager.saveThemeMode(this, forceDark)
}


fun Context.saveThemeColors(themeName: String) {
    ThemeManager.saveThemeColors(this, themeName)
}


fun Context.saveDynamicColorState(enabled: Boolean) {
    ThemeManager.saveDynamicColorState(this, enabled)
}

fun Context.saveDynamicColorSpec(spec: ColorSpec.SpecVersion) {
    ThemeManager.saveDynamicColorSpec(this, spec)
}

fun Context.saveDynamicPaletteStyle(style: PaletteStyle) {
    ThemeManager.saveDynamicPaletteStyle(this, style)
}

@Composable
@ReadOnlyComposable
fun isInDarkTheme(themeMode: Boolean?): Boolean {
    return when (themeMode) {
        true -> true // 强制深色
        false -> false // 强制浅色
        null -> isSystemInDarkTheme() // 跟随系统
    }
}
