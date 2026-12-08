package io.github.muntasimulhaque.quran.ui.playback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import io.github.muntasimulhaque.quran.feature.playback.R
import io.github.muntasimulhaque.quran.playback.PlaybackUiState
import io.github.muntasimulhaque.quran.ui.kit.GlyphButton
import io.github.muntasimulhaque.quran.ui.kit.TextButton
import io.github.muntasimulhaque.quran.ui.glyph.GlyphSize
import io.github.muntasimulhaque.quran.ui.glyph.Icon
import io.github.muntasimulhaque.quran.ui.glyph.IconGlyph

/**
 * One control in the pill's own row: a glyph the app drew by hand, or a word
 * that answers a tap.
 *
 * They are one list because the row's shape is a function of how many of them
 * there are (owner report, 3.4): the words either share the row with the
 * controls or take a line of their own, and a count read from a second `when`
 * beside this one is a number that drifts from the row it measures.
 */
internal sealed interface PillControl

/**
 * A glyph control: the shape, what TalkBack says, what it does, and the
 * actions TalkBack offers beside the tap.
 *
 * [actions] exists for the one thing the pill does that has no shape any
 * more: stopping the recitation. The close that used to carry it was a mark
 * the capsule paid for with its own width, and it has been taken off the
 * glass, so the stop now lives where a screen reader already is when it
 * reaches the transport (owner decision, 9.4).
 */
internal class GlyphControl(
    val kind: Transport,
    val description: String,
    val onClick: () -> Unit,
    val actions: List<CustomAccessibilityAction> = emptyList(),
) : PillControl

/** A word control: the app's own `TextButton`, for the answers that are words. */
internal class WordControl(
    val label: String,
    val onClick: () -> Unit,
) : PillControl

/**
 * The two popups the pill opens, named so the capsule can say which one is
 * standing. A recitation opens the whole listening panel, the voices, the
 * pace, the end of the audio, and whether the page follows, because a
 * recitation exists to answer all four. A voice that is not a recitation
 * opens the voices alone: a failure, an unavailable answer, and a download
 * request ask one question, which voice is chosen, and a pace, an ending, and
 * a page's following over a recitation that is not there are answers before
 * the question (owner decision, 9.5).
 *
 * Which one is open is the view model's state and not the capsule's, so a
 * panel outlives the ayah, the surah, the voice, and the end of the
 * recitation, and closes on an answer, on the page, or when the pill itself
 * is put away (owner decision, 1.8, overriding 9.7).
 *
 * The capsule draws both, from one anchor on its own center, so the reader's
 * eye is sent to one place on the control rather than to two (owner report,
 * 3.6).
 */
enum class PillMenu { Reciters, Listening }

/**
 * What the pill offers in the state it is in.
 *
 * Downloading only ever starts from the reader's own tap, the offer states
 * answer with a word, and only a recitation being heard carries the
 * transport. That count is what the words have to share the row with, so it
 * is read from here rather than counted a second time.
 *
 * **The transport carries no close** (owner decision, 9.4). The
 * close was one mark with four meanings in one place, Stop, Close, Close,
 * and Cancel download, and the three that were not the transfer were already
 * answered by a tap on the page. What is left is one X on the one surface
 * that aborts something in flight: a package on its way, where a stray tap
 * on the page must never throw away the reader's data. So an X in this app
 * means "abort what is in flight", never "put this panel away", and the
 * panel is put away by the page, by Back, or by the state answering itself.
 *
 * The recitation's own stop is a TalkBack action on Play or pause: it is the
 * one thing the close did that nothing else on the glass does, and a reader
 * who cannot use the page tap must not be left without it. A reader who can
 * use the page tap pauses, then taps the page, which is the app's one
 * dismissal for everything it raises.
 *
 * **The recitation's transport is one mark, and two more live on it** (owner
 * decision, 17.0). The playing pill used to draw three circles, and
 * the one-row shape cannot hold them beside the place: the three targets take
 * 144 dp of the capsule's 328, which leaves the words a 148 dp block and 140
 * dp of type, and the longest place with its key and its turn needs 149 dp in
 * Bangla at the default type and 174 at the top step. Three marks therefore cut
 * the place, which the pill never does, so the playing pill draws play or pause
 * alone, the one act a recitation is asked for all the time, and Previous ayah
 * and Next ayah are the two actions it offers beside the tap, where Stop
 * already stands. A screen-reader reader keeps all three in the pill; the media
 * notification keeps them for everyone (owner decision, 17.0: the
 * measurement settled it, and the shape is the transfer's own, one mark at its
 * trailing end).
 *
 * The words and the answer stand in their row with the app's air between them,
 * and the words' own end keeps the larger air the shoulder asks for, so no
 * press shape touches another or the capsule (owner decision, 9.5).
 */
@Composable
internal fun pillControls(
    state: PlaybackUiState,
    downloading: Boolean,
    needsDownload: Boolean,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onDownload: () -> Unit,
    onStop: () -> Unit,
    onCancelDownload: () -> Unit,
): List<PillControl> = when {
    // A player that could not play and a download that could not land are two
    // failures of the same shape: one sentence and the one action that can
    // help. The reader is never left with a silent pill, and neither state
    // wears a close: a page tap, or Back, puts a failure away (owner
    // decision, 9.4).
    state.error -> listOf(
        WordControl(stringResource(R.string.playback_retry), onDownload),
    )
    state.downloadFailed -> listOf(
        WordControl(stringResource(R.string.playback_retry), onDownload),
    )
    // The one X the app keeps: a transfer in flight is the one thing a stray
    // tap must not end, so its abort keeps a shape of its own (owner
    // decision, 9.4).
    downloading -> listOf(
        GlyphControl(
            Transport.Close,
            stringResource(R.string.playback_cancel_download),
            onCancelDownload,
        ),
    )
    // A request the reader has not answered is not a trap: a page tap, or
    // Back, answers it with "not now", so the offer needs no mark of its own
    // (owner decision, 9.4).
    needsDownload -> listOf(
        WordControl(
            stringResource(
                if (state.pendingIsContinuation) {
                    R.string.playback_continue
                } else {
                    R.string.playback_download
                },
            ),
            onDownload,
        ),
    )
    state.unavailable -> emptyList()
    // A recitation that has ended while its panel is open leaves the pill on
    // the page as the panel's anchor, and that pill has nothing left to
    // control: no Play that would answer nothing (owner decision, 1.8).
    state.ayahNumber == null -> emptyList()
    // One mark, and the two skips it cannot carry as shapes are the actions it
    // offers beside the tap. Three targets would take 144 dp of the capsule's
    // 328, and the place the pill never cuts needs more than the 148 that are
    // left at the top text step (owner decision, 17.0: see the note
    // above).
    else -> listOf(
        GlyphControl(
            kind = if (state.isPlaying) Transport.Pause else Transport.Play,
            description = stringResource(R.string.playback_play_pause),
            onClick = onToggle,
            actions = listOf(
                CustomAccessibilityAction(stringResource(R.string.playback_previous_ayah)) {
                    onPrevious()
                    true
                },
                CustomAccessibilityAction(stringResource(R.string.playback_next_ayah)) {
                    onNext()
                    true
                },
                // The pill's own stop, offered to a screen reader where the
                // mark used to stand: the same word, the same act, and no shape
                // for a reader who has the page (owner decision, 17.0).
                CustomAccessibilityAction(stringResource(R.string.playback_stop)) {
                    onStop()
                    true
                },
            ),
        ),
    )
}

/**
 * The pill's controls, in the order a reader's hand expects them.
 *
 * The transport is a cluster of same-kind small controls, so the circles it
 * draws stand the app's [PillAir] apart. The targets stand `[TransportAir]`
 * apart, which is no air at all, because each circle is [TransportInset]
 * inside its own target: the air belongs between the shapes the reader sees,
 * and a finger that slides from one control to the next finds no dead pixel
 * between them (owner decision, 9.6).
 */
@Composable
internal fun PillControls(
    controls: List<PillControl>,
    modifier: Modifier = Modifier,
    arrangement: Arrangement.Horizontal = Arrangement.spacedBy(TransportAir),
) {
    Row(
        modifier = modifier,
        horizontalArrangement = arrangement,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        controls.forEach { control ->
            when (control) {
                is GlyphControl -> TransportButton(
                    kind = control.kind,
                    description = control.description,
                    onClick = control.onClick,
                    actions = control.actions,
                )
                is WordControl -> TextButton(
                    label = control.label,
                    onClick = control.onClick,
                    prominent = true,
                )
            }
        }
    }
}

/** The glyphs the pill draws: one shape each, the app's own weight. */
internal enum class Transport { Play, Pause, Close }

/**
 * The app's one drawing for each transport mark. The pill used to carry a
 * second hand-drawn set beside `IconGlyph`, so the same Play was two
 * triangles and the Close was two strokes; every mark now comes from the one
 * set the whole app draws (owner decision, 7.6).
 */
private val Transport.icon: Icon
    get() = when (this) {
        Transport.Play -> Icon.Play
        Transport.Pause -> Icon.Pause
        Transport.Close -> Icon.Close
    }

/** Hand-drawn transport controls, one shape each, on the app's one round control. */
@Composable
internal fun TransportButton(
    kind: Transport,
    description: String,
    onClick: () -> Unit,
    /** What TalkBack offers beside the tap, where a gesture has no shape. */
    actions: List<CustomAccessibilityAction> = emptyList(),
) {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    // The app's one round control: [GlyphTarget] of touch, [GlyphPress] of
    // press, and the glyph inside it at [GlyphSize.Control]. The press is a
    // circle the size of the app's icon button rather than the whole target,
    // so three of them stand edge to edge with the app's air between the
    // circles (owner decision, 11.5). The mark is the control's size
    // and not the press's: the press must not flash a dot inside the target
    // the finger hit (owner report, 11.5).
    GlyphButton(
        description = description,
        onClick = onClick,
        tint = tint,
        actions = actions,
    ) {
        IconGlyph(
            icon = kind.icon,
            tint = tint,
            modifier = Modifier.size(GlyphSize.Control),
        )
    }
}
