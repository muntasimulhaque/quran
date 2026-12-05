package io.github.muntasimulhaque.quran.playback

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.UiLanguage
import java.util.Locale

/**
 * Keeps recitation playing with the screen off. Media3 owns the notification
 * and the foreground service; the app only hands it a player and a session.
 *
 * The one thing the controller cannot reach on its own is the player's
 * pause-at-end, which the stop answer needs: `setPauseAtEndOfMediaItems` is an
 * `ExoPlayer` method and not one the `Player` interface a `MediaController`
 * speaks carries. It therefore travels as a custom session command that the
 * session advertises to the controller on connect, and answers in
 * `onCustomCommand` (owner decision, 4.2).
 *
 * A word's own voice is not here at all: one word is its own file on the
 * reader's own sample player, which no session and no notification carry, so
 * nothing at this level ever watches a position or stops a verse at a
 * millisecond (owner decision, 18.0).
 */
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null

    /** The service's player, held so the pause timeout can look at it. */
    private var player: ExoPlayer? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * The reader paused and stepped away. The notification and the service are
     * kept for [PAUSE_TIMEOUT_MS], so a return finds the same controls, and
     * then they are put away: the place is already written, and a paused
     * player that stays in the shade forever is a small cost the reader never
     * asked for. Thirty minutes is the length of a reading session, but still
     * short enough that a paused player is not a permanent shade entry (owner
     * decision, 14.7: five minutes took the controls away while the
     * reader was still on the page).
     */
    private val pauseTimeout = Runnable {
        val player = player ?: return@Runnable
        if (!player.playWhenReady && player.playbackState != Player.STATE_ENDED) {
            // Releasing the session first is what lets the app's controller
            // let go. A stopSelf alone leaves the service alive while that
            // controller is bound, and a notification that never leaves is
            // the thing this timeout exists to put away
            // (owner decision, 10.2).
            session?.release()
            session = null
            player.release()
            this.player = null
            stopSelf()
        }
    }

    /**
     * The service's own words follow the reader's language too. The media
     * library names the notification's channel and its transport controls,
     * and those strings resolve against the context the service carries; it
     * carries the reader's own locale, the same way the activity does, so a
     * Bangla reading gets a Bangla notification even on a phone whose system
     * language is English (owner decision, 8.8).
     */
    override fun attachBaseContext(newBase: Context) {
        // A fresh install has no tag yet; the phone's own language seeds the
        // service's notification, and an unsupported phone takes the English
        // fallback, as the Activity does (owner decision, 19.7).
        val tag = LanguagePreference(newBase).tag() ?: UiLanguage.ofSystem().tag
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val configuration = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate() {
        super.onCreate()
        // The notification wears the app's own mark in the status bar, the
        // same silhouette the daily reminder wears, and its transport actions
        // are the app's own drawings too, never the library's stock marks
        // (owner decision, 11.1). The channel is left as the library names
        // it: a new channel id would leave every reader who already has the
        // old one with two entries in the phone's settings.
        setMediaNotificationProvider(AppMediaNotificationProvider(this))
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            // Media3 defaults the wake mode to LOCAL when its stuck-playback
            // detection is on, and that lock is held for the whole recitation.
            // Every file here is already on the device, and the audio system's
            // own AudioMix lock keeps the output alive with the screen off, so
            // the player asks for no lock of its own. The lock it would
            // otherwise take is the one that keeps the processor awake while
            // the DSP is playing, which is the whole of what audio offload is
            // for (owner decision, 10.2).
            .setWakeMode(C.WAKE_MODE_NONE)
            .build()
        // The recitation is speech, and the phone has a decoder for it. Offload
        // hands the compressed frames to the audio DSP when the device can
        // play them, so the application processor can sleep through a surah
        // instead of decoding every frame itself. Gapless and the reader's own
        // pace stay required: a device or a speed that cannot honor them keeps
        // the software path, and the reading sounds exactly as it did (owner
        // decision, 10.2).
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setAudioOffloadPreferences(
                TrackSelectionParameters.AudioOffloadPreferences.Builder()
                    .setAudioOffloadMode(
                        TrackSelectionParameters.AudioOffloadPreferences
                            .AUDIO_OFFLOAD_MODE_ENABLED,
                    )
                    .setIsGaplessSupportRequired(true)
                    .setIsSpeedChangeSupportRequired(true)
                    .build(),
            )
            .build()
        this.player = player
        player.addListener(
            object : Player.Listener {
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (playWhenReady) {
                        mainHandler.removeCallbacks(pauseTimeout)
                    } else if (player.playbackState == Player.STATE_READY) {
                        mainHandler.removeCallbacks(pauseTimeout)
                        mainHandler.postDelayed(pauseTimeout, PAUSE_TIMEOUT_MS)
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY && !player.playWhenReady) {
                        mainHandler.removeCallbacks(pauseTimeout)
                        mainHandler.postDelayed(pauseTimeout, PAUSE_TIMEOUT_MS)
                    } else if (playbackState == Player.STATE_ENDED) {
                        mainHandler.removeCallbacks(pauseTimeout)
                    }
                }
            },
        )
        val callback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
            ): MediaSession.ConnectionResult {
                // Only this app and the phone's trusted controllers receive
                // the write command. A notification listener or another
                // ordinary controller gets the read-only set, and never the
                // app's own pause-at-end.
                val commands = if (controller.isTrusted || controller.packageName == packageName) {
                    MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                        .buildUpon()
                        .add(SessionCommand(COMMAND_PAUSE_AT_END, Bundle.EMPTY))
                        .build()
                } else {
                    MediaSession.ConnectionResult.DEFAULT_UNTRUSTED_SESSION_AND_LIBRARY_COMMANDS
                }
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session, controller)
                    .setAvailableSessionCommands(commands)
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle,
            ): ListenableFuture<SessionResult> {
                if (customCommand.customAction == COMMAND_PAUSE_AT_END) {
                    if (!controller.isTrusted && controller.packageName != packageName) {
                        return Futures.immediateFuture(
                            SessionResult(SessionResult.RESULT_ERROR_PERMISSION_DENIED),
                        )
                    }
                    player.setPauseAtEndOfMediaItems(args.getBoolean(ARG_PAUSE_AT_END))
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
                return super.onCustomCommand(session, controller, customCommand, args)
            }
        }
        session = MediaSession.Builder(this, player).setCallback(callback).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(pauseTimeout)
        session?.run {
            player.release()
            release()
        }
        player = null
        session = null
        super.onDestroy()
    }

    companion object {
        /** The custom action that carries the stop answer to the player. */
        const val COMMAND_PAUSE_AT_END = "io.github.muntasimulhaque.quran.PAUSE_AT_END"

        /** The command's one argument: true to stop at the end of each ayah. */
        const val ARG_PAUSE_AT_END = "pause_at_end"

        /**
         * How long a paused recitation keeps its notification and its service.
         * Thirty minutes covers a reading session and still puts a forgotten
         * player away; the task can be swiped sooner
         * (owner decision, 14.7).
         */
        const val PAUSE_TIMEOUT_MS = 30 * 60 * 1000L
    }
}
