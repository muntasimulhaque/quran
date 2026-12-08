package io.github.muntasimulhaque.quran.daily

import androidx.work.WorkInfo
import io.github.muntasimulhaque.quran.daily.DailyAyahScheduler.heldWorkKeepsTheMorning
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * What a launch must leave where it finds it, decided without a scheduler.
 *
 * Replacing the reminder's work cancels whatever it replaces, so a launch
 * stands back from a worker that is running and from a morning the system
 * still owes. The failure this pins is the one the day-numbered alarm slots
 * were built for: a launch after the reader's minute that threw away the
 * morning the phone was still holding (owner report, 1.5).
 */
class DailyAyahHeldWorkTest {

    private val now = 1_000_000L

    @Test
    fun `a running worker is never replaced`() {
        assertTrue(
            heldWorkKeepsTheMorning(
                listOf(info(WorkInfo.State.RUNNING, next = now + 86_400_000)),
                now,
            ),
        )
    }

    @Test
    fun `a morning the system still owes is kept`() {
        assertTrue(
            "the hour has passed and the run has not landed",
            heldWorkKeepsTheMorning(
                listOf(info(WorkInfo.State.ENQUEUED, next = now - 1)),
                now,
            ),
        )
        assertTrue(
            "and the very moment is still owed",
            heldWorkKeepsTheMorning(
                listOf(info(WorkInfo.State.ENQUEUED, next = now)),
                now,
            ),
        )
    }

    @Test
    fun `a future run is replaced`() {
        assertFalse(
            heldWorkKeepsTheMorning(
                listOf(info(WorkInfo.State.ENQUEUED, next = now + 1)),
                now,
            ),
        )
    }

    @Test
    fun `an owed morning among finished work still counts`() {
        assertTrue(
            heldWorkKeepsTheMorning(
                listOf(
                    info(WorkInfo.State.CANCELLED),
                    info(WorkInfo.State.ENQUEUED, next = now - 60_000),
                ),
                now,
            ),
        )
    }

    @Test
    fun `finished work and no work are replaced`() {
        assertFalse(
            heldWorkKeepsTheMorning(
                listOf(
                    info(WorkInfo.State.CANCELLED),
                    info(WorkInfo.State.SUCCEEDED),
                ),
                now,
            ),
        )
        assertFalse(
            "nothing held is nothing to keep",
            heldWorkKeepsTheMorning(emptyList(), now),
        )
    }

    private fun info(state: WorkInfo.State, next: Long = Long.MAX_VALUE): WorkInfo =
        WorkInfo(UUID.randomUUID(), state, emptySet(), nextScheduleTimeMillis = next)
}
