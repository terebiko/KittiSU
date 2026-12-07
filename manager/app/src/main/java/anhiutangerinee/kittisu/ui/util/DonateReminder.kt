package anhiutangerinee.kittisu.ui.util

import android.content.Context
import androidx.core.content.edit
import kotlin.random.Random

/**
 * Polite, infrequent, randomized Donate reminder scheduler.
 *
 * Rules:
 * - Never shows if the user tapped "Don't remind again".
 * - Never shows on the first 3 launches ([MIN_APP_OPENS] = 4).
 * - Respects a minimum cooldown of [COOLDOWN_MS] (3 days) between reminders.
 * - Evaluates at most once per app process session and rolls a 1-in-4 (25%) chance
 *   so reminders feel genuinely occasional and non-intrusive.
 */
object DonateReminder {
    private const val PREFS_NAME = "settings"
    private const val KEY_OPEN_COUNT = "donate_reminder_open_count"
    private const val KEY_LAST_SHOWN_MS = "donate_reminder_last_shown_ms"
    private const val KEY_DISMISSED = "donate_reminder_dismissed"

    const val MIN_APP_OPENS = 4
    const val COOLDOWN_MS = 3L * 24L * 60L * 60L * 1000L
    const val RANDOM_BOUND = 4 // 1-in-4 chance (25%)

    @Volatile
    private var evaluatedThisSession = false

    internal fun shouldShowReminder(
        openCount: Int,
        lastShownMs: Long,
        dismissed: Boolean,
        nowMs: Long,
        randomRoll: Int,
    ): Boolean {
        if (dismissed) return false
        if (openCount < MIN_APP_OPENS) return false
        if (lastShownMs > 0L && (nowMs - lastShownMs) < COOLDOWN_MS) return false
        return randomRoll == 0
    }

    fun evaluateOnHomeOpened(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default,
    ): Boolean {
        if (evaluatedThisSession) return false
        evaluatedThisSession = true

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dismissed = prefs.getBoolean(KEY_DISMISSED, false)
        val newOpenCount = prefs.getInt(KEY_OPEN_COUNT, 0) + 1
        val lastShownMs = prefs.getLong(KEY_LAST_SHOWN_MS, 0L)

        val shouldShow = shouldShowReminder(
            openCount = newOpenCount,
            lastShownMs = lastShownMs,
            dismissed = dismissed,
            nowMs = nowMs,
            randomRoll = random.nextInt(RANDOM_BOUND),
        )

        prefs.edit {
            putInt(KEY_OPEN_COUNT, newOpenCount)
            if (shouldShow) {
                putLong(KEY_LAST_SHOWN_MS, nowMs)
            }
        }
        return shouldShow
    }

    fun dismissPermanently(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(KEY_DISMISSED, true)
        }
    }
}
