package anhiutangerinee.kittisu.ui.theme

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import java.io.File

enum class ButtonCornerStyle(val prefValue: String) {
    DEFAULT("default"),
    PILL("pill"),
    ROUNDED("rounded"),
    SOFT("soft"),
    SHARP("sharp");

    fun toShape(): Shape = when (this) {
        DEFAULT -> RoundedCornerShape(16.dp)
        PILL -> CircleShape
        ROUNDED -> RoundedCornerShape(16.dp)
        SOFT -> RoundedCornerShape(10.dp)
        SHARP -> RoundedCornerShape(4.dp)
    }

    fun toFabShape(): Shape = when (this) {
        DEFAULT -> RoundedCornerShape(16.dp)
        PILL -> CircleShape
        ROUNDED -> RoundedCornerShape(18.dp)
        SOFT -> RoundedCornerShape(12.dp)
        SHARP -> RoundedCornerShape(6.dp)
    }

    companion object {
        fun fromPref(value: String?): ButtonCornerStyle =
            entries.find { it.prefValue.equals(value, ignoreCase = true) } ?: DEFAULT
    }
}

enum class ButtonFillStyle(val prefValue: String) {
    FILLED("filled"),
    TONAL("tonal"),
    OUTLINED("outlined");

    companion object {
        fun fromPref(value: String?): ButtonFillStyle =
            entries.find { it.prefValue.equals(value, ignoreCase = true) } ?: FILLED
    }
}

/**
 * Extended SovaSU customization state covering:
 * - Active FinaSU / local theme metadata
 * - Custom seed color (including exact ARGB seeds from FinaSU `.fpt` themes)
 * - Custom button corner style, fill style, and accent color
 * - Dynamic card corner radius & full-screen wallpaper blur radius
 * - Fine-grained visibility toggles for Home / Working Card / Navigation elements
 * - Display-only Background Music (BGM) metadata (no intrusive auto-playback; round-trips in `.fpt`)
 */
@Stable
object CustomThemeConfig {
    private const val PREFS_NAME = "custom_theme_prefs"

    // Active Theme Metadata
    var activeThemeId by mutableStateOf<String?>(null)
    var activeThemeName by mutableStateOf("")
    var activeThemeAuthor by mutableStateOf("")
    var activeThemeVersion by mutableStateOf("1.0")
    var activeThemeDescription by mutableStateOf("")

    // Color & Surface Overrides
    /** Exact ARGB seed color (0 = disabled, fall back to ThemeColors / Monet). */
    var customSeedColorArgb by mutableIntStateOf(0)

    /** Card corner radius override in dp (-1 = use canonical M3 AppShapes). */
    var cardCornerRadiusDp by mutableIntStateOf(-1)

    /** Blur radius in dp for full-screen background (Android 12+). */
    var fullScreenBackgroundBlurDp by mutableFloatStateOf(0f)

    // Button Customization
    var buttonCornerStyle by mutableStateOf(ButtonCornerStyle.DEFAULT)
    var buttonFillStyle by mutableStateOf(ButtonFillStyle.FILLED)

    /** Exact ARGB button accent color (0 = follow MaterialTheme primary/secondary). */
    var customButtonColorArgb by mutableIntStateOf(0)

    // Displayable UI Element Toggles
    var showWorkingCardIcon by mutableStateOf(true)
    var showWorkingCardText by mutableStateOf(true)
    var showWorkingCardMode by mutableStateOf(true)
    var showHomeSubtitle by mutableStateOf(true)
    var showInfoCard by mutableStateOf(true)
    var showDonateCard by mutableStateOf(true)
    var showLearnMoreCard by mutableStateOf(true)
    var showBottomBarLabels by mutableStateOf(true)
    var showBgmIndicator by mutableStateOf(true)

    // Background Music Metadata (Display-Only — preserved for FinaSU .fpt compatibility)
    var bgmEnabled by mutableStateOf(false)
    var bgmTrackName by mutableStateOf("")
    var bgmFilename by mutableStateOf<String?>(null)
    var bgmLooping by mutableStateOf(true)
    var bgmVolume by mutableFloatStateOf(0.8f)
    var bgmAutoPlayMeta by mutableStateOf(false)

    fun effectiveButtonShape(): Shape = buttonCornerStyle.toShape()

    fun effectiveFabShape(): Shape = buttonCornerStyle.toFabShape()

    fun effectiveShapes(): Shapes {
        if (ThemeConfig.isBakaSuTheme) {
            return Shapes()
        }
        val radius = cardCornerRadiusDp
        if (radius < 0) return AppShapes
        val clamped = radius.coerceIn(0, 32)
        val sm = (clamped * 0.5f).toInt().coerceAtLeast(2)
        val md = (clamped * 0.75f).toInt().coerceAtLeast(4)
        val lg = clamped
        val xl = (clamped + 6).coerceAtMost(36)
        return Shapes(
            extraSmall = RoundedCornerShape((sm / 2).coerceAtLeast(2).dp),
            small = RoundedCornerShape(sm.dp),
            medium = RoundedCornerShape(md.dp),
            large = RoundedCornerShape(lg.dp),
            largeIncreased = RoundedCornerShape((lg + 2).coerceAtMost(34).dp),
            extraLarge = RoundedCornerShape(xl.dp),
            extraLargeIncreased = RoundedCornerShape((xl + 2).coerceAtMost(36).dp),
            extraExtraLarge = RoundedCornerShape((xl + 4).coerceAtMost(36).dp),
        )
    }

    fun getBgmDir(context: Context): File {
        val dir = File(context.filesDir, "theme_bgm")
        if (!dir.isDirectory) {
            if (dir.exists()) dir.delete()
            dir.mkdirs()
        }
        return dir
    }

    fun getBgmFile(context: Context): File? {
        val name = bgmFilename?.takeIf { it.isNotBlank() } ?: return null
        val file = File(getBgmDir(context), name)
        return if (file.isFile && file.length() > 0L) file else null
    }

    fun displayBgmTitle(): String {
        val explicit = bgmTrackName.trim()
        if (explicit.isNotEmpty()) return explicit
        return bgmFilename?.substringBeforeLast('.')?.trim().orEmpty()
    }

    fun load(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        activeThemeId = prefs.getString("active_theme_id", null)
        activeThemeName = prefs.getString("active_theme_name", "") ?: ""
        activeThemeAuthor = prefs.getString("active_theme_author", "") ?: ""
        activeThemeVersion = prefs.getString("active_theme_version", "1.0") ?: "1.0"
        activeThemeDescription = prefs.getString("active_theme_description", "") ?: ""

        customSeedColorArgb = prefs.getInt("custom_seed_color_argb", 0)
        cardCornerRadiusDp = prefs.getInt("card_corner_radius_dp", -1)
        fullScreenBackgroundBlurDp = prefs.getFloat("full_screen_bg_blur_dp", 0f).coerceIn(0f, 25f)

        buttonCornerStyle = ButtonCornerStyle.fromPref(prefs.getString("button_corner_style", null))
        buttonFillStyle = ButtonFillStyle.fromPref(prefs.getString("button_fill_style", null))
        customButtonColorArgb = prefs.getInt("custom_button_color_argb", 0)

        showWorkingCardIcon = prefs.getBoolean("show_working_card_icon", true)
        showWorkingCardText = prefs.getBoolean("show_working_card_text", true)
        showWorkingCardMode = prefs.getBoolean("show_working_card_mode", true)
        showHomeSubtitle = prefs.getBoolean("show_home_subtitle", true)
        showInfoCard = prefs.getBoolean("show_info_card", true)
        showDonateCard = prefs.getBoolean("show_donate_card", true)
        showLearnMoreCard = prefs.getBoolean("show_learn_more_card", true)
        showBottomBarLabels = prefs.getBoolean("show_bottom_bar_labels", true)
        showBgmIndicator = prefs.getBoolean("show_bgm_indicator", true)

        bgmEnabled = prefs.getBoolean("bgm_enabled", false)
        bgmTrackName = prefs.getString("bgm_track_name", "") ?: ""
        bgmFilename = prefs.getString("bgm_filename", null)
        bgmLooping = prefs.getBoolean("bgm_looping", true)
        bgmVolume = prefs.getFloat("bgm_volume", 0.8f).coerceIn(0f, 1f)
        bgmAutoPlayMeta = prefs.getBoolean("bgm_auto_play_meta", false)
    }

    fun save(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("active_theme_id", activeThemeId)
            putString("active_theme_name", activeThemeName)
            putString("active_theme_author", activeThemeAuthor)
            putString("active_theme_version", activeThemeVersion)
            putString("active_theme_description", activeThemeDescription)

            putInt("custom_seed_color_argb", customSeedColorArgb)
            putInt("card_corner_radius_dp", cardCornerRadiusDp)
            putFloat("full_screen_bg_blur_dp", fullScreenBackgroundBlurDp.coerceIn(0f, 25f))

            putString("button_corner_style", buttonCornerStyle.prefValue)
            putString("button_fill_style", buttonFillStyle.prefValue)
            putInt("custom_button_color_argb", customButtonColorArgb)

            putBoolean("show_working_card_icon", showWorkingCardIcon)
            putBoolean("show_working_card_text", showWorkingCardText)
            putBoolean("show_working_card_mode", showWorkingCardMode)
            putBoolean("show_home_subtitle", showHomeSubtitle)
            putBoolean("show_info_card", showInfoCard)
            putBoolean("show_donate_card", showDonateCard)
            putBoolean("show_learn_more_card", showLearnMoreCard)
            putBoolean("show_bottom_bar_labels", showBottomBarLabels)
            putBoolean("show_bgm_indicator", showBgmIndicator)

            putBoolean("bgm_enabled", bgmEnabled)
            putString("bgm_track_name", bgmTrackName)
            putString("bgm_filename", bgmFilename)
            putBoolean("bgm_looping", bgmLooping)
            putFloat("bgm_volume", bgmVolume.coerceIn(0f, 1f))
            putBoolean("bgm_auto_play_meta", bgmAutoPlayMeta)
        }
    }

    fun reset(context: Context) {
        activeThemeId = null
        activeThemeName = ""
        activeThemeAuthor = ""
        activeThemeVersion = "1.0"
        activeThemeDescription = ""

        customSeedColorArgb = 0
        cardCornerRadiusDp = -1
        fullScreenBackgroundBlurDp = 0f

        buttonCornerStyle = ButtonCornerStyle.DEFAULT
        buttonFillStyle = ButtonFillStyle.FILLED
        customButtonColorArgb = 0

        showWorkingCardIcon = true
        showWorkingCardText = true
        showWorkingCardMode = true
        showHomeSubtitle = true
        showInfoCard = true
        showDonateCard = true
        showLearnMoreCard = true
        showBottomBarLabels = true
        showBgmIndicator = true

        bgmEnabled = false
        bgmTrackName = ""
        bgmFilename = null
        bgmLooping = true
        bgmVolume = 0.8f
        bgmAutoPlayMeta = false

        runCatching { getBgmDir(context).deleteRecursively() }
        save(context)
    }
}

/**
 * Adjusts a custom accent color so foreground text, icons, and outlines stay legible (>= 4.5:1)
 * on both light and dark surfaces even when the user picks a very dark or very bright seed color.
 */
@Composable
fun accessibleAccentForeground(accent: Color): Color {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val lum = accent.luminance()
    return when {
        isDarkSurface && lum < 0.35f -> lerp(accent, Color.White, 0.55f)
        !isDarkSurface && lum > 0.62f -> lerp(accent, Color.Black, 0.48f)
        else -> accent
    }
}

/**
 * Resolves a button container/content color pair honoring [CustomThemeConfig.customButtonColorArgb]
 * when configured, falling back to MaterialTheme primary/secondary roles.
 */
@Composable
fun themedButtonColors(fillStyle: ButtonFillStyle = CustomThemeConfig.buttonFillStyle): ButtonColors {
    val customArgb = CustomThemeConfig.customButtonColorArgb
    if (customArgb == 0) {
        return when (fillStyle) {
            ButtonFillStyle.FILLED -> ButtonDefaults.buttonColors()
            ButtonFillStyle.TONAL -> ButtonDefaults.filledTonalButtonColors()
            ButtonFillStyle.OUTLINED -> ButtonDefaults.outlinedButtonColors()
        }
    }
    val accent = Color(customArgb)
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF121212) else Color.White
    val legibleFg = accessibleAccentForeground(accent)
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (fillStyle) {
        ButtonFillStyle.FILLED -> ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = onAccent,
        )
        ButtonFillStyle.TONAL -> ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isDarkSurface) legibleFg.copy(alpha = 0.22f) else accent.copy(alpha = 0.18f),
            contentColor = legibleFg,
        )
        ButtonFillStyle.OUTLINED -> ButtonDefaults.outlinedButtonColors(
            contentColor = legibleFg,
        )
    }
}

/**
 * Action button that adapts its shape, fill style, and accent color to [CustomThemeConfig].
 */
@Composable
fun ThemedActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    val shape = CustomThemeConfig.effectiveButtonShape()
    val fill = CustomThemeConfig.buttonFillStyle
    val colors = themedButtonColors(fill)
    val customArgb = CustomThemeConfig.customButtonColorArgb
    when (fill) {
        ButtonFillStyle.FILLED -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            colors = colors,
            contentPadding = contentPadding,
            content = content,
        )
        ButtonFillStyle.TONAL -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            colors = colors,
            contentPadding = contentPadding,
            content = content,
        )
        ButtonFillStyle.OUTLINED -> {
            val borderColor = if (customArgb != 0) {
                accessibleAccentForeground(Color(customArgb)).copy(alpha = if (enabled) 0.72f else 0.30f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = if (enabled) 1f else 0.38f)
            }
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                colors = colors,
                border = BorderStroke(1.dp, borderColor),
                contentPadding = contentPadding,
                content = content,
            )
        }
    }
}
