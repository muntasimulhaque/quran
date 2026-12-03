package io.github.muntasimulhaque.quran.daily

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The sweep around an armed reminder, without an alarm manager.
 *
 * The failure this pins was a launch after the reader's minute: it armed
 * tomorrow and then cancelled today, which the platform was still holding for
 * a late delivery. The slots are arithmetic, so they are counted here.
 */
class DailyReminderSlotsTest {

    @Test
    fun armingTomorrowPreservesTodaysPendingSlot() {
        assertEquals(
            "the untested today keeps its slot",
            listOf(19_999, 20_001, 20_002, 20_003),
            reminderSlotsToCancel(day = 20_001, today = 20_000),
        )
    }

    @Test
    fun sameDaySweepsStillCancelTheirOwnSlot() {
        val whole = (19_998..20_002).toList()
        assertEquals(
            "arming today replaces today's own slot",
            whole,
            reminderSlotsToCancel(day = 20_000, today = 20_000),
        )
        assertEquals(
            "turning the reminder off preserves nothing",
            whole,
            reminderSlotsToCancel(day = 20_000),
        )
    }
}
