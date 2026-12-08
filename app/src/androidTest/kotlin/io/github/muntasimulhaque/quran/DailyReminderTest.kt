package io.github.muntasimulhaque.quran

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import io.github.muntasimulhaque.quran.daily.DailyAyahBootReceiver
import io.github.muntasimulhaque.quran.daily.DailyAyahScheduler
import io.github.muntasimulhaque.quran.daily.DailyAyahWorker
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.FileInputStream
import java.util.Calendar
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * The reminder's way out of the app: the system starts the worker, the
 * worker reads the day's ayah, and the shade holds it. Every step of that
 * can be true while the reader sees nothing, and nothing else in the app
 * would show it to them, so the path is walked here end to end.
 *
 * The reminder is deferred work that the system's own scheduler holds, at an
 * hour the reader chose, and the page says the ayah arrives around it
 * (owner decision, 2.5). It needs no special access and no exact permission,
 * so what is pinned here is that the held work waits for the reader's
 * moment, that the switch cancels it, and that the boot receiver puts it
 * back. The shade's record is read through 'dumpsys', which is the only
 * public way a test can see it.
 *
 * WorkManager answers from its database and the system starts a worker in
 * its own time, so the waits are minutes rather than seconds: a slow emulator
 * is not a failing reminder.
 */
@RunWith(AndroidJUnit4::class)
class DailyReminderTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        // The permission is asked for at the two acts of setting, and a
        // reader who has set the reminder has granted it. A worker that
        // finds it ungranted returns in silence, which is the correct
        // behavior and useless as a test of the rest of the path.
        //
        // The reminder is turned on here too, and this is its own doing: the
        // worker reads the reader's settings and a run whose switch is off
        // stays silent, which is right and means a test that inherits an off
        // switch from an earlier class is testing the switch and not the
        // path.
        InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
            context.packageName,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        PackStore(context).install("translation-saheeh-en")
        LanguagePreference(context).set("en")
        runBlocking {
            SettingsStore(context).apply {
                setUiLanguage("en")
                setTranslationPacks(setOf("translation-saheeh-en"))
                setDailyAyah(true)
            }
        }
        DailyAyahScheduler.createChannel(context)
        clearShade()
    }

    @Test
    fun theWorkerPutsTheAyahInTheShade() {
        val channel = context.getSystemService(android.app.NotificationManager::class.java)
            .getNotificationChannel(DailyAyahScheduler.CHANNEL_ID)
        assertTrue("the reminder speaks through a channel of its own", channel != null)

        // The worker the daily schedule runs, started at once under a name of
        // its own so the daily schedule is left where it is. The system starts
        // it through the same road it starts the morning's run.
        WorkManager.getInstance(context).enqueueUniqueWork(
            TEST_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<DailyAyahWorker>().build(),
        )

        val record = awaitRecord() ?: throw AssertionError(
            "the reminder never reached the shade. The phone is holding:\n" + shadeDump()
        )
        assertTrue(
            "and it is this app's own record, on the reminder's own channel",
            record.contains("pkg=" + context.packageName),
        )
        WorkManager.getInstance(context).cancelUniqueWork(TEST_WORK)
    }

    /**
     * The reminder's work is waiting for the reader's own moment, and it is
     * one schedule. The moment is half an hour out, so the work is one the
     * system is holding rather than one it is about to run, and the reader's
     * own minute is not the moment this test happens to run in.
     */
    @Test
    fun theReminderIsHeldForTheReadersMoment() {
        val minute = halfAnHourOut()
        DailyAyahScheduler.apply(context, enabled = true, minuteOfDay = minute)
        try {
            val held = awaitHeld() ?: throw AssertionError(
                "the reminder holds no work. The schedule names:\n" + workNames()
            )
            val at = DailyAyahScheduler.nextOccurrence(minute)
            assertTrue(
                "the work waits for the reader's moment: next=" +
                    held.nextScheduleTimeMillis + ", wanted " + at,
                Math.abs(held.nextScheduleTimeMillis - at) < 60_000L,
            )
            assertEquals("and it is one schedule, not one per launch", 1, held().size)
        } finally {
            DailyAyahScheduler.apply(context, enabled = false, minuteOfDay = minute)
        }
    }

    @Test
    fun turningTheReminderOffCancelsTheWork() {
        val minute = halfAnHourOut()
        DailyAyahScheduler.apply(context, enabled = true, minuteOfDay = minute)
        try {
            awaitHeld() ?: throw AssertionError("the reminder holds no work before the switch")
        } finally {
            DailyAyahScheduler.apply(context, enabled = false, minuteOfDay = minute)
        }
        assertTrue("the switch off must cancel the work", awaitNoneHeld())
    }

    /**
     * The declarations the reminder rests on, read back from the merged
     * manifest. The boot receiver puts the work back after a restart, and no
     * exact alarm is declared: the daily ayah is an inexact nudge, and Play
     * accepts exact alarms for an alarm clock or a calendar only (owner
     * decision, 23.8).
     */
    @Test
    @Suppress("DEPRECATION")
    fun theBootReceiverIsDeclaredAndNoExactAlarmIs() {
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            .orEmpty()
            .toSet()
        assertTrue(
            "the exact alarm must never be declared: the reminder is an inexact nudge",
            !requested.contains("android.permission.SCHEDULE_EXACT_ALARM"),
        )
        assertTrue(
            "USE_EXACT_ALARM must never be declared: Play accepts it for an alarm clock or a " +
                "calendar only, and rejected 3.9 for it (owner decision, 3.9)",
            !requested.contains("android.permission.USE_EXACT_ALARM"),
        )
        assertEquals(
            "a reboot must not cost a morning",
            PackageManager.PERMISSION_GRANTED,
            context.packageManager.checkPermission(
                "android.permission.RECEIVE_BOOT_COMPLETED",
                context.packageName,
            ),
        )
        runCatching {
            context.packageManager.getReceiverInfo(
                ComponentName(context, DailyAyahBootReceiver::class.java),
                0,
            )
        }.onFailure {
            throw AssertionError("the boot receiver is missing from the merged manifest")
        }
    }

    /**
     * A restart, an update, or a new clock moves the hour, and the boot
     * receiver is what puts it back. The broadcast itself cannot be sent from
     * a test (the platform takes BOOT_COMPLETED only from the system), so the
     * receiver's own work is called here directly, after clearing everything
     * the reminder holds, which is what the receiver starts from.
     */
    @Test
    fun theBootReArmPutsTheWorkBack() {
        val minute = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 +
            Calendar.getInstance().get(Calendar.MINUTE) + 45) % (24 * 60)
        runBlocking {
            SettingsStore(context).apply {
                setDailyAyah(true)
                setDailyAyahTime(minute)
            }
        }
        DailyAyahScheduler.apply(context, enabled = false, minuteOfDay = minute)
        assertTrue(
            "the reminder holds no work before the re-arm",
            awaitNoneHeld(),
        )
        val finished = CountDownLatch(1)
        DailyAyahScheduler.rearm(context) { finished.countDown() }
        assertTrue(
            "the re-arm must report back once the work is held",
            finished.await(60, TimeUnit.SECONDS),
        )
        val held = awaitHeld() ?: throw AssertionError(
            "the re-arm holds no work. The schedule names:\n" + workNames()
        )
        val at = DailyAyahScheduler.nextOccurrence(minute)
        assertTrue(
            "the work is put back on the reader's hour: next=" +
                held.nextScheduleTimeMillis + ", wanted " + at,
            Math.abs(held.nextScheduleTimeMillis - at) < 60_000L,
        )
        // Leave nothing behind for the next test or the next run.
        DailyAyahScheduler.apply(context, enabled = false, minuteOfDay = minute)
    }

    /** A minute of the day half an hour from now, in the reader's own time. */
    private fun halfAnHourOut(): Int =
        (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 +
            Calendar.getInstance().get(Calendar.MINUTE) + 30) % (24 * 60)

    /** The reminder's work that is waiting or running, which is what a launch finds. */
    private fun held(): List<WorkInfo> =
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(DailyAyahScheduler.WORK_NAME)
            .get()
            .filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }

    /** The first work the system holds for the reminder, or null after 30 seconds. */
    private fun awaitHeld(): WorkInfo? {
        val deadline = System.currentTimeMillis() + 30_000L
        while (System.currentTimeMillis() < deadline) {
            held().firstOrNull()?.let { return it }
            Thread.sleep(500)
        }
        return null
    }

    /** True once the reminder holds no waiting or running work at all. */
    private fun awaitNoneHeld(): Boolean {
        val deadline = System.currentTimeMillis() + 30_000L
        while (System.currentTimeMillis() < deadline) {
            if (held().isEmpty()) return true
            Thread.sleep(500)
        }
        return false
    }

    /** What WorkManager holds under the reminder's name, for a failure message. */
    private fun workNames(): String =
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(DailyAyahScheduler.WORK_NAME)
            .get()
            .joinToString("\n") { "${it.state} next=${it.nextScheduleTimeMillis}" }

    /**
     * The phone's own line for a notification it is holding, or null while
     * there is none. Only this app's own records are counted, so another app's
     * notification in the shade cannot pass for the reminder.
     */
    private fun awaitRecord(): String? {
        val deadline = System.currentTimeMillis() + 120_000L
        while (System.currentTimeMillis() < deadline) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            val records = shadeDump()
                .lineSequence()
                .filter { it.trimStart().startsWith("NotificationRecord(") }
                .filter { it.contains("pkg=" + context.packageName) }
                .toList()
            if (records.isNotEmpty()) return records.joinToString("\n")
            Thread.sleep(500)
        }
        return null
    }

    private fun clearShade() {
        runCatching {
            context.getSystemService(android.app.NotificationManager::class.java)
                .cancel(DailyAyahScheduler.NOTIFICATION_ID)
        }
    }

    private fun shadeDump(): String = shell("dumpsys notification --noredact")

    private fun shell(command: String): String = runCatching {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand(command)
            .use { stream ->
                FileInputStream(stream.fileDescriptor).bufferedReader().use { it.readText() }
            }
    }.getOrDefault("")

    private companion object {
        /** The test's own name for a worker started at once, apart from the daily schedule. */
        const val TEST_WORK = "daily_ayah_test"
    }
}
