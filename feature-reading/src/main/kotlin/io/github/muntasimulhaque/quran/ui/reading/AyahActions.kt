package io.github.muntasimulhaque.quran.ui.reading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.testTag
import io.github.muntasimulhaque.quran.feature.reading.R
import io.github.muntasimulhaque.quran.ui.glyph.Icon
import io.github.muntasimulhaque.quran.ui.kit.IconButton

/**
 * What one ayah's row can do, in the reader's intent's order (owner decision,
 * 13.2): hear it and understand it lead, then the two that keep it, Save
 * before Note, and Share last, the one action that leaves the app.
 */
enum class AyahAction { Play, Tafsir, Save, Note, Share }

/**
 * The ayah's own actions, standing under the verse on every page (owner
 * decision, 2.1).
 *
 * The row is five of the app's round controls, edge to edge: Play, Tafsir,
 * Save, Note, and Share, in the reader's intent's order and not the
 * control's kind (owner decision, 13.2). The two reasons to open an ayah's
 * actions lead, hearing it and understanding it, the deep door this reading
 * is built around. Then the two that keep it, Save before Note, because the
 * keep is the lighter tap and the note is the writing. Share stands last:
 * it is the only action that leaves the app, and the one a stray tap costs
 * most, so it takes the far end. Tafsir stands in its slot for every reader,
 * because the packs are the setting and the card it opens is where a pack is
 * chosen: a reader with no tafsir on the device gets the card's own offer
 * rather than an action that is not there.
 *
 * Each control keeps the 48 dp target every control owes a finger, so the row
 * is 240 dp wide and fits the phone's words in either interface language, and
 * the marks are icon alone: a row of words under all 6,236 ayahs would be a
 * second reading on the page, and a mark reads the same in English and in
 * Bangla. The ink is the theme's quiet secondary tone at rest and the accent
 * when the action has a state: the Save mark fills and the Note mark colors
 * while the reader has kept or noted the verse. The verse speaks both states
 * as well, so a lit glyph is never the only way a reader learns that an ayah
 * is kept or noted (owner report, 17.7).
 *
 * **The row is not a stop for a screen reader** (owner decision, 2.1). Five
 * stops under every verse would make a page of four ayahs twenty swipes long.
 * Each control stands in a box that clears the semantics below it, so the
 * row is a shape and a target for a finger and nothing TalkBack walks
 * through, and the verse offers the same five acts, and the paper's own tap,
 * as its custom actions. A sighted reader and a blind reader reach the same
 * acts in one step.
 *
 * **The row replaced the door** (owner decision, 2.1). The number at each
 * ayah's head was the door from 16.7, it wore the app's chevron from 16.8 to
 * say it opened, and the quiet pill from 19.5 so it would read as a control
 * before the tap. Three releases taught one door, and the teaching was the
 * problem: a door has to be found before it can be opened. The actions now
 * stand where the reader's eye lands after the verse, and need no finding.
 * Muslim Pro and Greentech's Al Quran, two of the most installed Quran
 * readers, keep a row of actions under every ayah of their translated page. On
 * the page that draws the Quran alone the row stands too, where the printed
 * medallion used to be the door and the reader's note rode the first line in
 * a rail: the medallion closes the verse the way the print closes it and
 * answers nothing, and the note is said by its action.
 */
@Composable
internal fun AyahActions(
    /** The verse's key in the app's own digits, for the tags a test reads. */
    key: String,
    saved: Boolean,
    noted: Boolean,
    onAction: (AyahAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val play = stringResource(R.string.reading_action_play)
    val tafsir = stringResource(R.string.reading_action_tafsir)
    val save = stringResource(if (saved) R.string.reading_ayah_saved else R.string.reading_action_save)
    val note = stringResource(R.string.reading_action_note)
    val share = stringResource(R.string.reading_action_share)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Action(Icon.Play, play, quiet, "play", key) { onAction(AyahAction.Play) }
        Action(Icon.Tafsir, tafsir, quiet, "tafsir", key) { onAction(AyahAction.Tafsir) }
        Action(
            icon = if (saved) Icon.BookmarkFilled else Icon.Bookmark,
            name = save,
            tint = if (saved) accent else quiet,
            tag = "save",
            key = key,
        ) { onAction(AyahAction.Save) }
        Action(Icon.Note, note, if (noted) accent else quiet, "note", key) { onAction(AyahAction.Note) }
        Action(Icon.Share, share, quiet, "share", key) { onAction(AyahAction.Share) }
    }
}

/**
 * One action: the app's round control inside a box the screen reader never
 * stops on. The box carries the tag, clears the semantics below it, and hides
 * itself from accessibility, so the control is a shape and a target for a
 * finger and nothing a screen reader walks through; the verse offers the same
 * act as its own action (owner decision, 2.1).
 */
@Composable
private fun Action(
    icon: Icon,
    name: String,
    tint: Color,
    tag: String,
    key: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.clearAndSetSemantics {
            testTag = "action-$tag-$key"
            hideFromAccessibility()
        },
    ) {
        IconButton(icon = icon, description = name, onClick = onClick, tint = tint)
    }
}
