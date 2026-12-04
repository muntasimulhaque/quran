package io.github.muntasimulhaque.quran.ui.reader

import io.github.muntasimulhaque.quran.playback.ListenFetch
import io.github.muntasimulhaque.quran.playback.PlaybackUiState
import io.github.muntasimulhaque.quran.ui.playback.PillMenu

/**
 * What the reading's page answers when it is tapped, and what the phone's own
 * Back answers, at the foot of the reading.
 *
 * The pill's close is gone (owner decision, 9.4), so a raised
 * control is put away the way every other raised control in this app is put
 * away: a tap on the page, or Back. That makes the table below the pill's
 * whole dismissal rule, which is why it is a pure function beside the screen
 * rather than a chain of conditions inside it: the rule is what the
 * [PageTapTest] pins, and a rule that lives in a lambda can only be read.
 *
 * Three lines hold it:
 *
 * 1. **Sound coming out is never silenced by a stray tap.** A playing
 *    recitation answers nothing; the page is a tap surface the size of the
 *    screen, and the reader's thumb rests on it while they read.
 * 2. **A package on its way is left to its own X.** Its abort is the one
 *    thing a stray tap must never do, and the X is the app's only remaining
 *    close, so the page and Back send nothing.
 * 3. **Everything else is put away and its state cleared with it.** A paused
 *    recitation carries the reading's own mark, so hiding the capsule alone
 *    would strand that mark with no control left to clear it; a failure and
 *    an unavailable answer are cleared the same way; a fetch that failed is
 *    put away the same way, and a fetch still on its way is left to its own X.
 *
 * A word's own voice is not one of these: it is a sample, not a session, it
 * raises no capsule of its own, and it ends itself. A recitation that waited
 * for the word is still the reader's, so a tap on the page while a word sounds
 * puts nothing away: the word finishes its clip and the recitation is given
 * back where it stood (owner decision, 18.0).
 */
internal enum class RaisedAnswer {

    /** Nothing is raised that a tap or Back should put away. */
    Nothing,

    /** Put the recitation away, whether it stands paused or failed. */
    StopRecitation,

    /** Abort the package on its way, and forget the surah it was for. */
    CancelDownload,

    /** Put a failed fetch away, and forget the surah it was for. */
    CancelListen,
}

/**
 * The answer the foot of the page gives, in the order the pill wears its
 * voices: the fetch bar first, because it replaces the capsule while it
 * stands, then the failure, the transfer, the download the pill carries
 * itself, the unavailable answer, and the transport.
 */
internal fun raisedAnswer(
    state: PlaybackUiState,
    fetch: ListenFetch?,
): RaisedAnswer = when {
    // The fetch bar speaks for the whole foot while it is up: a transfer is
    // left to its own X, and a failure is put away like any other.
    fetch != null -> if (fetch.progress == null) {
        RaisedAnswer.CancelListen
    } else {
        RaisedAnswer.Nothing
    }
    // A sample is a word's own voice, not a session: nothing at the foot
    // answers it, and it ends with its own clip
    // (owner decision, 18.0).
    state.sample != null -> RaisedAnswer.Nothing
    state.error -> RaisedAnswer.StopRecitation
    state.downloadFailed -> RaisedAnswer.CancelDownload
    state.downloadProgress != null -> RaisedAnswer.Nothing
    state.pendingDownloadSurah != null -> RaisedAnswer.CancelDownload
    state.unavailable -> RaisedAnswer.StopRecitation
    // Nothing was ever asked for: a fresh install, or a stop already taken.
    state.ayahNumber == null -> RaisedAnswer.Nothing
    state.isPlaying -> RaisedAnswer.Nothing
    else -> RaisedAnswer.StopRecitation
}

/**
 * Whether the foot of the page is composed at all: the player has something
 * to show, a fetch is on its way, or the pill's panel is open. The panel is
 * the reader's and outlives the player's state, so a recitation that has
 * ended while its panel is open keeps its pill on the page as the panel's
 * anchor, wearing the last place it heard and no transport, until the panel
 * closes (owner decision, 1.8).
 */
internal fun footIsRaised(
    state: PlaybackUiState,
    fetch: ListenFetch?,
    menu: PillMenu?,
): Boolean = state.isAnything() || fetch != null || menu != null
