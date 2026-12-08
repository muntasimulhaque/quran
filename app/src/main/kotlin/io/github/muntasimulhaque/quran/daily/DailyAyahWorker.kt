package io.github.muntasimulhaque.quran.daily

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.muntasimulhaque.quran.data.SettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/**
 * One morning of the reminder: the run the system starts at the reader's
 * hour, which reads the day's ayah and puts it in the shade.
 *
 * The reader tapped nothing to get here, so the notification carries the
 * whole thought: the Arabic, the translation when they read with one, and
 * the place, with the tap opening that ayah in the reading. Every failure is
 * a skipped morning rather than a crash, with one exception: a shade that
 * will not take the notification is asked again on WorkManager's own
 * backoff, because the reminder is the one surface a reader who never opens
 * the app sees (owner decision, 2.5). A switch the reader turned off while
 * the phone slept is honored here too: a run the system held from a day the
 * reminder was still on must not speak for a reader who has since turned it
 * off.
 */
class DailyAyahWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val application = applicationContext
        // The reader can revoke notifications at any moment; a reminder must
        // never throw at the system door.
        if (!mayNotify(application)) return Result.success()
        val settings = quietly { SettingsStore(application).settings.first() }
            ?: return Result.success()
        if (!settings.dailyAyah) return Result.success()
        val content = quietly { DailyAyahContent.load(application) } ?: return Result.success()
        val title = notificationTitle(application, settings.uiLanguage, content)
        val notification = quietly { dailyNotification(application, title, content) }
            ?: return Result.success()
        return try {
            post(application, notification)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "the reminder could not be posted", e)
            Result.retry()
        }
    }

    /**
     * The post itself. The permission is read once at the top of [doWork],
     * before the read of the day's ayah, so a reader who turned the app's
     * notifications off costs the phone no work. Lint cannot follow that
     * guard across a method, so it is answered here rather than repeated, and
     * a revocation in the seconds between the read and the shade throws and
     * is caught above as a retry, which is the behavior the guard is for.
     */
    @SuppressLint("MissingPermission")
    private fun post(context: Context, notification: Notification) {
        NotificationManagerCompat.from(context)
            .notify(DailyAyahScheduler.NOTIFICATION_ID, notification)
    }

    /** True when the phone will show this app's notifications. */
    private fun mayNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    /**
     * [block] with every failure logged and answered with null, which the
     * caller reads as a skipped morning. Cancellation is the one thing that is
     * never swallowed: WorkManager stops a worker by cancelling it, and a
     * reminder that ignored its own stop would post after the reader turned
     * it off.
     */
    private suspend fun <T> quietly(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "the reminder's read failed", e)
        null
    }

    private companion object {
        const val TAG = "DailyAyahWorker"
    }
}
