package anhiutangerinee.kittisu.ui.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DonateReminderTest {

    @Test
    fun `never shows when permanently dismissed`() {
        assertFalse(
            DonateReminder.shouldShowReminder(
                openCount = 20,
                lastShownMs = 0L,
                dismissed = true,
                nowMs = 1_000_000_000L,
                randomRoll = 0,
            )
        )
    }

    @Test
    fun `never shows before minimum open count`() {
        assertFalse(
            DonateReminder.shouldShowReminder(
                openCount = DonateReminder.MIN_APP_OPENS - 1,
                lastShownMs = 0L,
                dismissed = false,
                nowMs = 1_000_000_000L,
                randomRoll = 0,
            )
        )
    }

    @Test
    fun `respects 3 day cooldown after last shown`() {
        val last = 1_700_000_000_000L
        assertFalse(
            DonateReminder.shouldShowReminder(
                openCount = 10,
                lastShownMs = last,
                dismissed = false,
                nowMs = last + DonateReminder.COOLDOWN_MS - 1_000L,
                randomRoll = 0,
            )
        )
        assertTrue(
            DonateReminder.shouldShowReminder(
                openCount = 10,
                lastShownMs = last,
                dismissed = false,
                nowMs = last + DonateReminder.COOLDOWN_MS,
                randomRoll = 0,
            )
        )
    }

    @Test
    fun `triggers only when random roll hits zero`() {
        val now = 1_700_000_000_000L
        assertTrue(
            DonateReminder.shouldShowReminder(
                openCount = DonateReminder.MIN_APP_OPENS,
                lastShownMs = 0L,
                dismissed = false,
                nowMs = now,
                randomRoll = 0,
            )
        )
        assertFalse(
            DonateReminder.shouldShowReminder(
                openCount = DonateReminder.MIN_APP_OPENS,
                lastShownMs = 0L,
                dismissed = false,
                nowMs = now,
                randomRoll = 2,
            )
        )
    }
}
