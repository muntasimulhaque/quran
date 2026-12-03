package io.github.muntasimulhaque.quran.daily

/**
 * The day slots a sweep replaces when the reminder is armed for [day].
 *
 * The sweep is the day itself and two days either side, because a clock or a
 * time zone that moved can leave an alarm under a day number the new clock
 * never produces. One slot is spared: when [day] is not [today], today's
 * alarm may still be waiting for the platform's deferred delivery, and
 * cancelling it would throw away a morning the reader is still owed. An
 * inexact alarm can arrive hours late, and a launch in the afternoon arms
 * tomorrow while today is still pending.
 *
 * A sweep centered on today, which is the shape the switch being turned off
 * uses, spares nothing: after it there is no delivery owed for any slot.
 */
internal fun reminderSlotsToCancel(day: Int, today: Int = day): List<Int> =
    (day - 2..day + 2).filterNot { candidate ->
        day != today && candidate == today
    }
