package io.github.muntasimulhaque.quran.ui.playback

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muntasimulhaque.quran.core.EndOfAudio
import io.github.muntasimulhaque.quran.feature.playback.R
import io.github.muntasimulhaque.quran.playback.ListenOption
import io.github.muntasimulhaque.quran.ui.kit.ChoiceRow
import io.github.muntasimulhaque.quran.ui.kit.SectionHead
import io.github.muntasimulhaque.quran.ui.kit.ScaleRow
import io.github.muntasimulhaque.quran.ui.kit.SpeedSteps
import io.github.muntasimulhaque.quran.ui.kit.SwitchRow
import io.github.muntasimulhaque.quran.ui.kit.speedText
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * The whole of what a reader can change about the recitation, in one panel:
 * who is reading, how fast, what happens when the audio ends, and whether
 * the page follows the voice.
 *
 * The voices lead, because the block that opens the panel leads with the
 * reciter's name; the pace and the answers follow, in the order the listening
 * menu has always kept. One panel rather than two menus (owner decision, 9.5:
 * the block is one door, and the three questions are one subject).
 * The panel is only opened by a recitation that exists: an offer, a failure,
 * and an unavailable answer show the voice list alone, because the pace and
 * the end are answers to a recitation, and theirs has not begun (owner
 * decision, 9.5).
 *
 * It may stand taller than the two menus did apart, so the popup caps it to
 * the window's safe band and what does not fit scrolls, with the edge fade
 * saying there is more. It takes the whole band when the ground above the
 * capsule cannot hold it, so no answer is hidden behind a scroll the window
 * did not need. The voices keep the app's choice row, with the leading mark
 * and what that voice would still need for the surah at hand, so a reciter is
 * chosen with its price in view.
 *
 * **The page's switch is the fourth section** (owner decision, 2.6). Whether
 * the reading follows the reciter used to stand on the settings page that
 * chose the reciter, the one tenant of that page the pill did not have. The
 * page left, because it had become a second door to the pill's own voice
 * list and the two had drifted: the pill closes its list while a package is
 * on its way, since there is nothing to choose between, and the page stayed
 * open, so a voice chosen there during a fetch was overwritten by the voice
 * the fetch delivered when it landed. The switch stands here now, under the
 * head The page, in the pill's own cloth, and it puts the panel away like
 * every other answer, because the reading itself says whether the page
 * moved.
 *
 * **Every answer puts the panel away** (owner decision, 9.7). The voice list
 * has always closed on its choice, and the pace and the ending follow it. One
 * panel asked one question, and the tap answered it, so the reader is back on
 * the reading rather than in a panel they have to dismiss. The cost is that a
 * reader changing two things opens the door twice, and that the ending has no
 * read-back on the pill, which by a settled rule does not write the ending
 * down; the row's own mark was on screen when the tap landed. **The place is
 * the pill's, not the panel's** (owner decision, 16.9). The panel used to head
 * itself with the whole place in the same words and type the capsule under it
 * already wears, ten dp apart: the sentence was said twice, and the popup was
 * the one panel in the app that drew a title (`AppPopup`'s name is spoken and
 * never drawn). The place still reaches a screen reader as the popup's pane
 * title, and the panel opens on its first question. The voices lead, because
 * the block that opens the panel leads with the reciter's name; the pace and
 * the answers follow, in the order the listening menu has always kept. One
 * panel rather than two menus (owner decision, 16.9: the block is one door,
 * and the three questions are one subject).
 */
@Composable
internal fun ColumnScope.ListeningPanel(
    options: List<ListenOption>,
    /** The reciter in use, by id; null where none of them is. */
    selected: String?,
    onChoose: (String) -> Unit,
    speed: Float,
    end: EndOfAudio,
    onSpeed: (Float) -> Unit,
    onEndOfAudio: (EndOfAudio) -> Unit,
    /** Whether the page follows the reciter from ayah to ayah. */
    follow: Boolean,
    onFollow: (Boolean) -> Unit,
) {
    if (options.isNotEmpty()) {
        MenuLabel(stringResource(R.string.playback_reciter_label))
        ReciterChoices(options = options, selected = selected, onChoose = onChoose)
    }
    ListeningMenu(speed = speed, end = end, onSpeed = onSpeed, onEndOfAudio = onEndOfAudio)
    // The page's one answer, last because it is the one question in the
    // panel that is not about the audio: whether the reading moves to the
    // ayah being heard. It stands under a head of its own so it never reads
    // as a sixth answer to the end of the audio, and a screen reader jumps
    // to it as it does to the other three (owner decision, 2.6).
    MenuLabel(stringResource(R.string.playback_follow_label))
    SwitchRow(
        title = stringResource(R.string.playback_follow),
        checked = follow,
        onCheckedChange = onFollow,
        tag = "playback-follow",
    )
}

/**
 * One section's name inside a pill popup: the panel's first line, the label
 * over the pace, and the label over the answers.
 *
 * It wears the app's one head over a list, [SectionHead], so the panel's
 * sections read as groups of choices rather than as rows of their own: a label
 * at the size of the rows under it made the merged panel twelve lines of one
 * voice, with no hierarchy to lean the air between them on (owner report, 9.6).
 * It is a heading to a screen reader as well, so a reader who cannot
 * see the panel can jump from the voices to the pace to the ending.
 *
 * The air is this popup's own, not the settings sheet's: the panel keeps the
 * app's gutter for its labels and a line's room above it, where the hub opens
 * a group with a block's. The head still stands nearer the control it names
 * than the space above it.
 */
@Composable
private fun MenuLabel(text: String) {
    SectionHead(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Space.Gutter,
                top = Space.Row,
                end = Space.Gutter,
                bottom = Space.Tight,
            ),
    )
}

/**
 * The pace, and what happens at the end of the audio, as the list the pill
 * opens from its own middle, in the pill's own cloth: the same floating tone
 * and rounded shape the reciter chooser wears, so it reads as the pill opening
 * rather than a foreign sheet laid over it.
 *
 * The pace keeps the app's own step row: the label is a bare line at the
 * menu's left inset and the five paces stand centered under it, as the text
 * sizes do on their own page (owner decision, 7.1). The
 * row itself is [ScaleRow], the app's one step row, so one control is learned
 * once (owner decision, 7.1: the menu had carried a second copy and
 * the two had drifted).
 *
 * The answers are one value and one list (owner decision, 4.5): the five
 * answers are rows of the app's own [ChoiceRow], one radio mark leading each
 * name, so the exclusivity is the shape of the control rather than a rule the
 * reader has to learn, and the stop has its own row rather than living at the
 * off end of another. The order is the reader's own: what happens when the
 * ayah ends, then what happens when the surah ends. The five keep one gap and
 * the same leading mark the settings lists draw, so the same answer wears one
 * shape whichever door opened its list (owner decision, 4.6).
 */
@Composable
internal fun ColumnScope.ListeningMenu(
    speed: Float,
    end: EndOfAudio,
    onSpeed: (Float) -> Unit,
    onEndOfAudio: (EndOfAudio) -> Unit,
) {
    // The label is the popup's first line, so it keeps the top inset the
    // reciter chooser's first row already opens with. The room sits over the
    // leading, and the label still stands nearer the paces it names than the
    // top edge.
    MenuLabel(stringResource(R.string.playback_speed_label))
    // One row, five paces, the chosen one filled: the app's own step row, the
    // same the text sizes wear, so one control is learned once. It stands
    // centered on the menu rather than against its left edge, where it left
    // 10 dp of ground on one side and 28 on the other and read as a row that
    // had slipped (owner decision, 7.1). The row itself
    // came from the settings page's old copy and the two had drifted, one
    // filling its whole cell and this one hugging its text (owner decision,
    // 16.0: one ScaleRow, one shape).
    ScaleRow(
        label = stringResource(R.string.playback_speed_label),
        steps = SpeedSteps,
        value = speed,
        onSelect = onSpeed,
        startMark = { SpeedMark(SpeedSteps.first()) },
        endMark = { SpeedMark(SpeedSteps.last()) },
        valueText = { step -> speedText(step) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.Rim)
            .testTag("playback-speed"),
    )
    MenuLabel(stringResource(R.string.playback_end_label))
    // When the ayah ends: the normal continuation, saying it again, and the
    // stop, in the pill the reader is already holding.
    EndChoice(
        label = stringResource(R.string.playback_continue_ayah),
        choice = EndOfAudio.CONTINUE_AYAH,
        chosen = end,
        onEndOfAudio = onEndOfAudio,
    )
    EndChoice(
        label = stringResource(R.string.playback_repeat_ayah),
        choice = EndOfAudio.REPEAT_AYAH,
        chosen = end,
        onEndOfAudio = onEndOfAudio,
    )
    EndChoice(
        label = stringResource(R.string.playback_stop_after_ayah),
        choice = EndOfAudio.STOP_AFTER_AYAH,
        chosen = end,
        onEndOfAudio = onEndOfAudio,
    )
    // When the surah ends: the same two answers one unit larger. The next
    // surah is fetched with the reciter being heard and plays on. The five
    // stand in one list with one gap; the words carry the difference between
    // the contexts, not the spacing (owner decision, 4.6).
    EndChoice(
        label = stringResource(R.string.playback_continue_surah),
        choice = EndOfAudio.CONTINUE_SURAH,
        chosen = end,
        onEndOfAudio = onEndOfAudio,
    )
    EndChoice(
        label = stringResource(R.string.playback_repeat_surah),
        choice = EndOfAudio.REPEAT_SURAH,
        chosen = end,
        onEndOfAudio = onEndOfAudio,
    )
}

/**
 * One answer in the pill's one list: the same row the settings lists draw,
 * so the pill and the pages keep one shape, one leading mark, and one gap. A
 * radio row rather than a switch, because one answer is kept at a time; the
 * stop has its own row so the reader never learns it as the off position of
 * another.
 */
@Composable
private fun EndChoice(
    label: String,
    choice: EndOfAudio,
    chosen: EndOfAudio,
    onEndOfAudio: (EndOfAudio) -> Unit,
) {
    ChoiceRow(
        title = label,
        subtitle = null,
        selected = chosen == choice,
        radio = true,
        onClick = { onEndOfAudio(choice) },
    )
}

/** One end of the pace scale: the pace that end offers, in the meta voice. */
@Composable
private fun SpeedMark(step: Float) {
    Text(
        text = speedText(step),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
