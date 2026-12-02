package anhiutangerinee.kittisu.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Stable
object CardConfig {
    // 卡片透明度
    private var _cardAlpha by mutableFloatStateOf(1f)

    var cardAlpha: Float
        get() = run {
            if (isCustomBackgroundEnabled || isFullScreenBackgroundEnabled)
                _cardAlpha
            else
                1f
        }
        set(value) {
            _cardAlpha = value.coerceIn(0f, 1f)
        }

    // 卡片阴影
    var cardElevation by mutableStateOf(0.dp)
        internal set

    // 功能开关
    var isShadowEnabled by mutableStateOf(true)
        internal set
    var isCustomBackgroundEnabled by mutableStateOf(false)
        internal set
    var isFullScreenBackgroundEnabled by mutableStateOf(false)
        internal set

    var isCustomAlphaSet by mutableStateOf(false)
        internal set
    var isUserDarkModeEnabled by mutableStateOf(false)
        internal set
    var isUserLightModeEnabled by mutableStateOf(false)
        internal set

    // 配置键名
    private object Keys {
        const val CARD_ALPHA = "card_alpha"
        const val CUSTOM_BACKGROUND_ENABLED = "custom_background_enabled"
        const val FULL_SCREEN_BACKGROUND_ENABLED = "full_screen_background_enabled"
        const val IS_SHADOW_ENABLED = "is_shadow_enabled"
        const val IS_CUSTOM_ALPHA_SET = "is_custom_alpha_set"
        const val IS_USER_DARK_MODE_ENABLED = "is_user_dark_mode_enabled"
        const val IS_USER_LIGHT_MODE_ENABLED = "is_user_light_mode_enabled"
    }

    fun updateAlpha(alpha: Float, isCustom: Boolean = true) {
        cardAlpha = alpha.coerceIn(0f, 1f)
        if (isCustom) isCustomAlphaSet = true
    }

    fun updateShadow(enabled: Boolean, elevation: Dp = cardElevation) {
        isShadowEnabled = enabled
        cardElevation = if (enabled) elevation else cardElevation
    }

    fun updateBackground(enabled: Boolean) {
        isCustomBackgroundEnabled = enabled
        // 自定义背景时自动禁用阴影以获得更好的视觉效果
        if (enabled) {
            updateShadow(false)
        }
    }

    fun updateFullScreenBackground(enabled: Boolean) {
        isFullScreenBackgroundEnabled = enabled
        // 全屏背景时同样禁用阴影
        if (enabled) {
            updateShadow(false)
        }
    }

    fun updateThemePreference(darkMode: Boolean?, lightMode: Boolean?) {
        isUserDarkModeEnabled = darkMode ?: false
        isUserLightModeEnabled = lightMode ?: false
    }

    fun reset() {
        cardAlpha = 1f
        cardElevation = 0.dp
        isShadowEnabled = true
        isCustomBackgroundEnabled = false
        isFullScreenBackgroundEnabled = false
        isCustomAlphaSet = false
        isUserDarkModeEnabled = false
        isUserLightModeEnabled = false
    }

    fun setThemeDefaults(isDarkMode: Boolean) {
        if (!isCustomAlphaSet) {
            updateAlpha(if (isDarkMode) 0.88f else 1f, false)
        }
        // M3 uses tonal surface containers rather than drop shadows for routine cards
        if (!isCustomBackgroundEnabled) {
            updateShadow(false, 0.dp)
        }
    }

    fun save(context: Context) {
        val prefs = context.getSharedPreferences("card_settings", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat(Keys.CARD_ALPHA, cardAlpha)
            putBoolean(Keys.CUSTOM_BACKGROUND_ENABLED, isCustomBackgroundEnabled)
            putBoolean(Keys.FULL_SCREEN_BACKGROUND_ENABLED, isFullScreenBackgroundEnabled)
            putBoolean(Keys.IS_SHADOW_ENABLED, isShadowEnabled)
            putBoolean(Keys.IS_CUSTOM_ALPHA_SET, isCustomAlphaSet)
            putBoolean(Keys.IS_USER_DARK_MODE_ENABLED, isUserDarkModeEnabled)
            putBoolean(Keys.IS_USER_LIGHT_MODE_ENABLED, isUserLightModeEnabled)
            apply()
        }
    }

    fun load(context: Context) {
        val prefs = context.getSharedPreferences("card_settings", Context.MODE_PRIVATE)
        cardAlpha = prefs.getFloat(Keys.CARD_ALPHA, 1f).coerceIn(0f, 1f)
        isCustomBackgroundEnabled = prefs.getBoolean(Keys.CUSTOM_BACKGROUND_ENABLED, false)
        isFullScreenBackgroundEnabled = prefs.getBoolean(Keys.FULL_SCREEN_BACKGROUND_ENABLED, false)
        isShadowEnabled = prefs.getBoolean(Keys.IS_SHADOW_ENABLED, true)
        isCustomAlphaSet = prefs.getBoolean(Keys.IS_CUSTOM_ALPHA_SET, false)
        isUserDarkModeEnabled = prefs.getBoolean(Keys.IS_USER_DARK_MODE_ENABLED, false)
        isUserLightModeEnabled = prefs.getBoolean(Keys.IS_USER_LIGHT_MODE_ENABLED, false)

        // 应用阴影设置
        updateShadow(isShadowEnabled, if (isShadowEnabled) cardElevation else 0.dp)
    }

    @Deprecated("使用 updateShadow 替代", ReplaceWith("updateShadow(enabled)"))
    fun updateShadowEnabled(enabled: Boolean) {
        updateShadow(enabled)
    }
}

object CardStyleProvider {

    @Composable
    fun getCardColors(originalColor: Color) = CardDefaults.cardColors(
        containerColor = originalColor.copy(alpha = CardConfig.cardAlpha),
        contentColor = determineContentColor(originalColor),
        disabledContainerColor = originalColor.copy(alpha = CardConfig.cardAlpha * 0.38f),
        disabledContentColor = determineContentColor(originalColor).copy(alpha = 0.38f)
    )

    @Composable
    fun getCardElevation() = CardDefaults.cardElevation(
        defaultElevation = CardConfig.cardElevation,
        pressedElevation = if (CardConfig.isShadowEnabled) {
            (CardConfig.cardElevation.value + 0).dp
        } else 0.dp,
        focusedElevation = if (CardConfig.isShadowEnabled) {
            (CardConfig.cardElevation.value + 0).dp
        } else 0.dp,
        hoveredElevation = if (CardConfig.isShadowEnabled) {
            (CardConfig.cardElevation.value + 0).dp
        } else 0.dp,
        draggedElevation = if (CardConfig.isShadowEnabled) {
            (CardConfig.cardElevation.value + 0).dp
        } else 0.dp,
        disabledElevation = 0.dp
    )

    @Composable
    private fun determineContentColor(originalColor: Color): Color {
        val isDarkTheme = isInDarkTheme(ThemeConfig.forceDarkMode)

        return when {
            ThemeConfig.isThemeChanging -> {
                if (isDarkTheme) Color.White else Color.Black
            }
            CardConfig.isUserLightModeEnabled -> Color.Black
            CardConfig.isUserDarkModeEnabled -> Color.White
            else -> {
                val m3ContentColor = androidx.compose.material3.MaterialTheme.colorScheme.let { scheme ->
                    when (originalColor) {
                        scheme.surfaceContainerHighest,
                        scheme.surfaceContainerHigh,
                        scheme.surfaceContainer,
                        scheme.surfaceContainerLow,
                        scheme.surfaceContainerLowest,
                        scheme.surface -> scheme.onSurface
                        scheme.secondaryContainer -> scheme.onSecondaryContainer
                        scheme.primaryContainer -> scheme.onPrimaryContainer
                        scheme.errorContainer -> scheme.onErrorContainer
                        else -> Color.Unspecified
                    }
                }
                if (m3ContentColor != Color.Unspecified) {
                    m3ContentColor
                } else {
                    val luminance = originalColor.luminance()
                    if (luminance > 0.5f) Color.Black else Color.White
                }
            }
        }
    }
}

// 向后兼容
@Composable
fun getCardColors(originalColor: Color) = CardStyleProvider.getCardColors(originalColor)

@Composable
fun getCardElevation() = CardStyleProvider.getCardElevation()

/**
 * Material 3 Expressive surface role for routine cards and segmented list items:
 * crisp elevated white (`surfaceContainerLowest`) on a tinted `surfaceContainer` canvas
 * in light theme, and lifted `surfaceContainerHigh` in dark theme.
 */
@Composable
fun m3CardContainerColor(): Color {
    if (ThemeConfig.isBakaSuTheme) {
        return androidx.compose.material3.MaterialTheme.colorScheme.surfaceBright
    }
    val isDark = isInDarkTheme(ThemeConfig.forceDarkMode)
    return if (isDark) {
        androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLowest
    }
}
