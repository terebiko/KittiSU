package anhiutangerinee.kittisu.ui.activity.util

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.provider.Settings
import androidx.core.content.edit
import anhiutangerinee.kittisu.ui.MainActivity
import anhiutangerinee.kittisu.ui.theme.CardConfig
import anhiutangerinee.kittisu.ui.theme.ThemeConfig
import kotlinx.coroutines.flow.MutableStateFlow

class ThemeChangeContentObserver(
    handler: Handler,
    private val onThemeChanged: () -> Unit
) : ContentObserver(handler) {
    override fun onChange(selfChange: Boolean) {
        super.onChange(selfChange)
        onThemeChanged()
    }
}

object ThemeUtils {

    fun initializeThemeSettings(activity: MainActivity, settingsStateFlow: MutableStateFlow<MainActivity.SettingsState>) {
        val prefs = activity.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("is_first_run", true)

        settingsStateFlow.value = MainActivity.SettingsState(
            isHideOtherInfo = prefs.getBoolean("is_hide_other_info", false),
            dpi = prefs.getInt("app_dpi", 0),
            predictiveBackAnimation = MainActivity.PredictiveBackAnimation.fromValueOrDefault(
                prefs.getString(
                    "predictive_back_animation",
                    ""
                )!!
            ),
            predictiveBackExitDirection = MainActivity.PredictiveBackExitDirection.fromValueOrDefault(
                prefs.getString("predictive_back_exit_direction", "")!!
            ),
        )

        if (isFirstRun) {
            ThemeConfig.preventBackgroundRefresh = false
            activity.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
                putBoolean("prevent_background_refresh", false)
            }
            prefs.edit { putBoolean("is_first_run", false) }
        }

        // Load persisted theme, custom studio config, and background URIs synchronously
        // before setContent() so frame #1 has exact colors, shapes, and wallpaper with zero pop-in.
        val appCtx = activity.applicationContext
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadUiTheme(appCtx)
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadThemeMode(appCtx)
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadThemeColors(appCtx)
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadDynamicColorState(appCtx)
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadDynamicColorSpec(appCtx)
        anhiutangerinee.kittisu.ui.theme.ThemeManager.loadDynamicPaletteStyle(appCtx)
        anhiutangerinee.kittisu.ui.theme.CustomThemeConfig.load(appCtx)
        CardConfig.load(appCtx)
        anhiutangerinee.kittisu.ui.theme.BackgroundManager.loadFullScreenBackground(appCtx)
        anhiutangerinee.kittisu.ui.theme.BackgroundManager.loadCustomBackground(appCtx)
    }

    fun registerThemeChangeObserver(activity: MainActivity): ThemeChangeContentObserver {
        val contentObserver = ThemeChangeContentObserver(Handler(activity.mainLooper)) {
            activity.runOnUiThread {
                if (!ThemeConfig.preventBackgroundRefresh) {
                    ThemeConfig.backgroundImageLoaded = false
                    loadCustomBackground()
                }
            }
        }

        activity.contentResolver.registerContentObserver(
            Settings.System.getUriFor("ui_night_mode"),
            false,
            contentObserver
        )

        return contentObserver
    }

    fun unregisterThemeChangeObserver(activity: MainActivity, observer: ThemeChangeContentObserver) {
        activity.contentResolver.unregisterContentObserver(observer)
    }

    fun onActivityPause(activity: MainActivity) {
        CardConfig.save(activity.applicationContext)
        activity.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit {
            putBoolean("prevent_background_refresh", true)
        }
        ThemeConfig.preventBackgroundRefresh = true
    }

    fun onActivityResume() {
        if (!ThemeConfig.backgroundImageLoaded && !ThemeConfig.preventBackgroundRefresh) {
            loadCustomBackground()
        }
    }

    private fun loadThemeMode() {
    }

    private fun loadThemeColors() {
    }

    private fun loadDynamicColorState() {
    }

    private fun loadCustomBackground() {
    }
}
