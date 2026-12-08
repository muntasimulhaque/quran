package io.github.muntasimulhaque.quran.daily

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.text.Layout
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AlignmentSpan
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import io.github.muntasimulhaque.quran.R
import io.github.muntasimulhaque.quran.core.DailyReminder
import io.github.muntasimulhaque.quran.data.LAST_MINUTE_OF_DAY
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.uikit.R as UiKitR
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * The daily reminder: one quiet notification a day, carrying one ayah of the
 * Book and, when the reader reads with a translation, its first translation.
 *
 * The reminder is the only thing in the app that has a life outside it, so
 * it is built to be counted, not trusted. It is held by the system's own
 * scheduler: WorkManager keeps the schedule in its own database and hands
 * each run to JobScheduler as deferred work whose minimum latency is the
 * time until the reader's hour, and the system starts the run once that
 * latency has passed and the phone is awake (owner decision, 2.5). Until 2.5
 * the app armed the platform's batched alarm itself, which the platform
 * documents as deliverable up to an hour after its moment on Android 12 and
 * later; it arrived a quarter of an hour late and later, morning after
 * morning, beside apps on the same phone that were on time by this road.
 * The exact alarm and its permission stay out: a nudge is not an
 * appointment, and Play rejected 3.9 over USE_EXACT_ALARM (owner decision,
 * 23.8). The reminder still wears no alarm icon (owner report, 3.9), and the
 * page still says the ayah arrives around the hour, because the system may
 * still hold a run for a phone that is dozing. Nothing here fetches anything:
 * the ayah is read from the content database that already ships on the
 * device, and the translation from a pack the reader installed themselves.
 *
 * The schedule is one unit of periodic work under [WORK_NAME], put back on
 * the reader's hour at every launch and after a boot, a clock change, a time
 * zone change, or an app update through [DailyAyahBootReceiver]. WorkManager
 * counts each period from the moment the last run finished, so a morning the
 * phone deferred would otherwise push every later morning later, and the
 * re-anchor is what puts the hour back. The re-anchor replaces the work, and
 * replacing cancels whatever it replaces, so it stands back from two things:
 * a worker that is running right now, and a morning the system still owes, a
 * run whose hour has passed and that the phone has not yet delivered. Either
 * would be lost to the re-anchor, which is the failure the day-numbered alarm
 * slots once prevented (owner report, 1.5), so a launch leaves them where
 * they are. The reader's own acts, the switch and the hour, always replace:
 * what the reader has just chosen wins over a morning that is late.
 *
 * A reader who force-stops the app loses the schedule until the next launch,
 * which is platform law and nothing here can change (owner decision, 3.8).
 */
object DailyAyahScheduler {

    /** The channel the reminder uses, created by the app's first launch. */
    const val CHANNEL_ID = "daily_ayah"

    /**
     * The one notification the reminder posts under. It is a single number for
     * the whole life of the app, so a run that lands twice in one morning (a
     * retry after a failure, say) updates the one line in the shade instead of
     * leaving two.
     */
    const val NOTIFICATION_ID = 2

    /**
     * The name the reminder's work stands under. WorkManager keeps one
     * schedule per name, which is what makes every re-anchor a replacement
     * rather than a second reminder.
     */
    internal const val WORK_NAME = "daily_ayah_reminder"

    private const val TAG = "DailyAyahScheduler"

    /**
     * The reminder's own worker, one per process. WorkManager's calls block
     * until its database has answered, so they run here, off the main thread,
     * one at a time and in the order they were asked, so a cancel and a
     * re-anchor can never overtake one another.
     */
    private val workers = CoroutineScope(
        SupervisorJob() + Dispatchers.IO.limitedParallelism(1),
    )

    /**
     * Creates the reminder's channel at app start, so it is visible in the
     * system's own settings before it ever speaks, and refreshes its words when
     * the app's own wording has changed since the install was made.
     *
     * Silent on purpose: a reminder waits in the shade without making a sound,
     * and a reader who wants to hear it can raise the channel themselves.
     */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val name = context.getString(R.string.daily_channel_name)
        val words = context.getString(R.string.daily_channel_description)
        val existing = manager.notificationChannels?.firstOrNull { it.id == CHANNEL_ID }
        if (existing != null && existing.name.toString() == name && existing.description == words) {
            return
        }
        // Re-creating a channel that is already there is the platform's own
        // way to change its words: the system keeps whatever the reader chose
        // in its settings and takes only the name and the description from
        // what the app passes. That is what carries a renamed or reworded
        // channel to an install that has had it since before the words
        // changed (owner decision, 2.3), and it is why the call is made here
        // rather than once, ever.
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW).apply {
                description = words
            },
        )
    }

    /**
     * Holds or clears the reminder: [enabled] false cancels the work, and true
     * puts it back on the next occurrence of [minuteOfDay].
     *
     * This is also the launch re-arm, and it is safe to call at any moment. A
     * launch passes [preserveOwedMorning] true, so a morning the system still
     * owes is left where it is; the reader's own acts leave it false, so what
     * the reader has just chosen always wins.
     *
     * The call returns at once and the work is done on the reminder's own
     * worker, so no caller waits on a database. A hold that cannot be made is
     * logged and left for the next launch; it must never take the process down.
     */
    fun apply(
        context: Context,
        enabled: Boolean,
        minuteOfDay: Int,
        preserveOwedMorning: Boolean = false,
    ) {
        val application = context.applicationContext
        workers.launch {
            runCatching {
                hold(application, enabled, minuteOfDay, preserveOwedMorning)
            }.onFailure {
                Log.w(TAG, "the reminder could not be held", it)
            }
        }
    }

    /**
     * The reminder's re-arm after the phone's own events: a boot, an app
     * update, a clock change, or a time zone change. WorkManager reschedules
     * its own work after a boot, but from the moment the last run finished
     * and not from the reader's hour on the clock the phone has now, so this
     * puts the schedule back exactly as the app's own launch puts it back,
     * and a morning still owed is left where it is.
     *
     * A receiver has seconds to live, so the work runs on the reminder's own
     * worker and [onFinished] is called when it is done, which is what lets
     * the caller hold its process with `goAsync` until the work is really
     * held. Every failure is logged and nothing more: a boot is not a place
     * to show anyone a crash, and the next launch of the app holds the work
     * again anyway.
     */
    internal fun rearm(context: Context, onFinished: () -> Unit = {}) {
        val application = context.applicationContext
        workers.launch {
            try {
                val settings = runCatching { SettingsStore(application).settings.first() }
                    .getOrNull() ?: return@launch
                runCatching {
                    hold(
                        application,
                        settings.dailyAyah,
                        settings.dailyAyahMinute,
                        preserveOwedMorning = true,
                    )
                }.onFailure {
                    Log.w(TAG, "the reminder could not be put back", it)
                }
            } finally {
                onFinished()
            }
        }
    }

    /**
     * True when the work already under [WORK_NAME] must be left where it is:
     * a worker that is running, or a run whose moment has passed and that the
     * system has not yet delivered. A re-anchor cancels what it replaces, and
     * either of those would be a morning lost to the app being opened
     * (owner report, 1.5).
     */
    internal fun heldWorkKeepsTheMorning(infos: List<WorkInfo>, now: Long): Boolean =
        infos.any { it.state == WorkInfo.State.RUNNING } ||
            infos.any {
                it.state == WorkInfo.State.ENQUEUED && it.nextScheduleTimeMillis <= now
            }

    /**
     * The hold itself, on the reminder's worker: WorkManager's database
     * answers each call, and the caller has already left.
     */
    private fun hold(
        context: Context,
        enabled: Boolean,
        minuteOfDay: Int,
        preserveOwedMorning: Boolean,
    ) {
        val manager = WorkManager.getInstance(context)
        if (!enabled) {
            manager.cancelUniqueWork(WORK_NAME).result.get()
            return
        }
        if (preserveOwedMorning &&
            heldWorkKeepsTheMorning(
                manager.getWorkInfosForUniqueWork(WORK_NAME).get(),
                System.currentTimeMillis(),
            )
        ) {
            return
        }
        val now = System.currentTimeMillis()
        val delay = DailyReminder.nextOccurrence(minuteOfDay, now, LAST_MINUTE_OF_DAY) - now
        // REPLACE, not UPDATE: UPDATE keeps the old enqueue time, so the new
        // delay would be counted from the last launch instead of from now.
        // REPLACE counts from now, which is the whole point of the re-anchor.
        val request = PeriodicWorkRequestBuilder<DailyAyahWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        manager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.REPLACE, request)
            .result.get()
    }

    /**
     * The next moment the reminder should come, in the reader's own local
     * time. The hour and the minute are theirs, read off the one number the
     * picker writes, and the arithmetic lives in `core` so the JVM suite can
     * pin it without a scheduler.
     */
    internal fun nextOccurrence(minuteOfDay: Int, now: Long = System.currentTimeMillis()): Long =
        DailyReminder.nextOccurrence(
            minuteOfDay = minuteOfDay,
            now = now,
            lastMinuteOfDay = LAST_MINUTE_OF_DAY,
        )
}

/**
 * The reminder as the shade draws it: the app's mark, the ayah centered with
 * its translation under it, and the tap that opens the ayah in the reading.
 */
internal fun dailyNotification(
    context: Context,
    title: String,
    content: DailyAyahContent,
): Notification =
    NotificationCompat.Builder(context, DailyAyahScheduler.CHANNEL_ID)
        // The reminder wears the app's mark, the book on its stand, drawn
        // here as the sturdy silhouette: the shade reads only the alpha
        // channel and paints the shape in the notification color, so a ground
        // and an outline would both be thrown away, and at the status bar's
        // size the outline drawing's lines would turn to dust (owner
        // decision, 5.2). The mark lives in ui-kit so the recitation's own
        // notification wears it too.
        .setSmallIcon(UiKitR.drawable.ic_book_mark)
        .setContentTitle(title)
        .setContentText(centered(content.arabic))
        .setStyle(
            NotificationCompat.BigTextStyle().bigText(
                centered(
                    buildString {
                        append(content.arabic)
                        content.translation?.takeIf { it.isNotBlank() }?.let {
                            append("\n\n")
                            append(it)
                        }
                    },
                ),
            ),
        )
        .setContentIntent(content.pendingIntent(context))
        .setAutoCancel(true)
        // A reminder is not an alarm: no sound of its own beyond the
        // channel, no ongoing flag.
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

/**
 * The reminder's title in the reader's own language: the surah's name, the
 * word for an ayah, and the ayah's own number inside its surah, in the
 * reader's own digits. The reminder is built on the Application's context,
 * which wears the phone's language rather than the reader's, so a context is
 * derived for this one string: the chosen language's word and the chosen
 * language's digits both come from it (owner decision, 8.3).
 */
internal fun notificationTitle(
    context: Context,
    language: String?,
    content: DailyAyahContent,
): String {
    val locale = Locale.forLanguageTag(language ?: "en")
    val configuration = Configuration(context.resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
    val localized = context.createConfigurationContext(configuration)
    return localized.getString(
        R.string.daily_notification_title,
        content.surahName,
        content.ayahInSurah,
    )
}

/**
 * The reminder's text, centered. The reading draws Arabic centered on the
 * manuscript page, and a notification that left-aligned it read as English
 * wearing Arabic letters. Center is direction-neutral, so it needs no bidi mark
 * and cannot turn the translation's closing punctuation around. If the system
 * ignores paragraph spans, the text is exactly what it was before this (owner
 * decision, 3.4).
 */
private fun centered(text: CharSequence): CharSequence {
    if (text.isEmpty()) return text
    return SpannableString(text).apply {
        setSpan(
            AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER),
            0,
            length,
            Spannable.SPAN_INCLUSIVE_INCLUSIVE,
        )
    }
}
