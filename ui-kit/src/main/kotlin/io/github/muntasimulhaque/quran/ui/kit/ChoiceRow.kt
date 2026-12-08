package io.github.muntasimulhaque.quran.ui.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.muntasimulhaque.quran.ui.glyph.GlyphGrid
import io.github.muntasimulhaque.quran.ui.glyph.GlyphSize
import io.github.muntasimulhaque.quran.ui.glyph.Icon
import io.github.muntasimulhaque.quran.ui.glyph.IconGlyph
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space

/** The room the capsule keeps from the row's own edge, so stacked rows read
 * as a list and the first and last stay clear of the sheet. */
internal val CapsuleGutter = 6.dp

/** The capsule's own vertical inset: the chip's own 8 dp. */
internal val CapsulePad = 8.dp

/** The room from the row's edge to the capsule: 8 plus the row's own 12
 * stands the mark's own edge on the app's 20 dp gutter, so a choice's ring
 * lands on the same line as the words of the row above it. The 8 is the press
 * card a sheet row already wears, so the shape a finger gets and the shape a
 * ring stands on are one inset (owner decision, 17.6). */
internal val RowGutter = 8.dp

/**
 * The mark's own measure: the ring every choice row wears, and the column a
 * row that is not a choice reserves for it. One number, because a chosen
 * pack that is not on the device draws the mark in the same column a choice
 * row draws it (owner decision, 14.8).
 */
val ChoiceMarkSize = 22.dp

/**
 * Where the name of a choice row begins, from the row's own edge: the gutter,
 * the row's own inset, the mark, and the gap to the name. A block that lives
 * under a choice row (a reciter's own surahs) starts on this line, so it
 * reads as belonging to the name above it.
 */
val ChoiceRowNameInset = RowGutter + 12.dp + ChoiceMarkSize + 16.dp

/**
 * The rail a choice row's trailing action ends on: the row's own gutter plus
 * the capsule's padding.
 *
 * A pill that ends here stands on the page's [Space.Gutter] with its word
 * inside it, where a bare mark may reach further out. A choice row's Remove
 * and the Add that takes its place on a pack row end on this one line, so a
 * pack does not change its right edge with its file (owner decision, 17.6).
 */
val ChoiceRowTrailingInset = RowGutter + Space.Row

/**
 * One thing a reader chooses from a list: the app's one selectable row,
 * wherever the choice appears.
 *
 * The mark comes before the name, so the eye lands on the state first and the
 * name reads as the thing it belongs to, and the whole row is one control. The
 * mark and the name keep a clear gap between them: a mark set against the word
 * it selects reads as one crowded glyph, and the reader has to look twice to
 * see which mark belongs to which name. A row that also carries an action
 * keeps it at the far end, after the name.
 *
 * One mark per kind, learned once, so the same choice wears the same shape
 * whichever door opened its list:
 *
 * - [radio] true is one answer among several: a ring with a dot, the shape of
 *   "the one".
 * - [radio] false is any number on: the same ring with a check, the shape of
 *   "this one too". The ring stays drawn in both states, so the container
 *   never changes shape and an off row is never read as an off radio.
 *
 * The measurements are the app's one rhythm, so a list in the settings sheet
 * and the same list in the playback pill's menu cannot drift: a 22 dp mark, 16
 * dp from it to the name, an 8 dp inset inside the capsule the reader presses,
 * and the 48 dp minimum target every row owes a finger. The capsule keeps 8 dp
 * from the row's own edge and 6 dp over and under itself, so the ring's outer
 * edge lands on the page's gutter, stacked rows read as a list, and the first
 * and last capsules never meet the sheet they stand on (owner report, 17.6: the
 * capsule had carried the row's own room and met the
 * popup's edge). [bottomPadding] closes the foot of a row that has a block
 * under it. The ripple is drawn on the capsule inside that target, so a row
 * that answers a tap wears the same shape the chips and the doors wear,
 * wherever it stands (owner decision, 7.4: the row's press was a rectangle
 * while the app's other controls were capsules). The action slot is drawn only
 * where a row has an action, so a row that is only a mark and a name keeps its
 * whole width for the name. An unselected ring is a control boundary, so it
 * holds the 3:1 a control owes: 0.6 of the accent was measured at 3.0:1 and up
 * on all four grounds, where a lighter ring read as nothing.
 *
 * The mark carries a test tag, because it is the anchor a test reads to prove
 * that the mark still leads the name on both surfaces.
 */
@Composable
fun ChoiceRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    radio: Boolean,
    onClick: () -> Unit,
    /**
     * Whether the choice can be made now. A row that cannot is still drawn,
     * and still says what it is: a list that hides the fifth translation
     * would be a list the reader has to guess about. The caller says why
     * where the reason belongs, and the row loses its press and its ink
     * (owner decision, 20.5).
     */
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    /** The room under the row; a row with a block beneath it keeps less. */
    bottomPadding: Dp = Space.Row,
) {
    val press = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                enabled = enabled,
                role = if (radio) Role.RadioButton else Role.Checkbox,
                interactionSource = press,
                indication = null,
                onClick = onClick,
            )
            // Inside the selectable, so the target the finger gets is the full
            // 48 dp the minimum holds and not the text's own shorter box.
            .minimumInteractiveComponentSize()
            // The gutter the capsule keeps from the row's own edge: the click
            // target still owns the whole row, and only the shape the eye sees
            // is inset, so stacked rows read as a list and the first and last
            // capsules stay clear of the sheet (owner report, 7.4).
            .padding(
                start = RowGutter,
                end = RowGutter,
                top = CapsuleGutter,
                bottom = (bottomPadding - CapsulePad).coerceAtLeast(0.dp),
            )
            // The ripple is drawn on the capsule inside the target, not on the
            // target itself: one shape for anything that answers a tap, so a
            // settings list and the pill's own menu cannot disagree.
            .clip(Radii.Pill)
            .focusRing(press, Radii.Pill)
            .indication(press, ripple())
            .padding(
                start = Space.Row,
                end = Space.Row,
                top = CapsulePad,
                bottom = CapsulePad,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChoiceMark(selected = selected, radio = radio)
        Column(
            Modifier
                .weight(1f)
                .padding(start = Space.Block),
        ) {
            Text(
                text = title,
                // A choice's name wears the row-name voice, so a settings
                // list and the pill's menus read as one hand (owner decision,
                // 13.3).
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    // A choice's second line is its value, so it wears the
                    // caption: 13 at Regular, under a 15 Medium name (owner
                    // decision, 13.3).
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Space.Tight),
                )
            }
        }
        if (trailing != null) {
            Box(Modifier.padding(start = Space.Row)) { trailing() }
        }
    }
}

/**
 * A switch in a choice list: the one row a list of the app's choice rows
 * draws for an answer that is on or off. The listening panel draws it for
 * whether the page follows the reciter, under the voices, the pace, and the
 * end of the audio, which are all choices (owner decision, 2.6).
 *
 * It is [ChoiceRow]'s own rhythm in every measure but the mark: the capsule
 * the row presses, its inset from the popup's edge, its room over and under
 * itself, the 48 dp target every row owes a finger, and the name in the
 * choice's voice. The mark is the app's switch, at the trailing end where a
 * choice row's action ends, because a switch is 44 wide and the column a
 * choice's name follows is 22. So the name stands on the row's own inset,
 * the popup's gutter, where the heads above the rows stand and where the
 * sheet's own switch rows stand, and not on the line a choice's name begins.
 *
 * The row is the control (see [AppSwitch]): a finger that lands on the words
 * flips it, and a screen reader hears one stop that says the setting, its
 * value, and that it is a switch. The switch drawn at the row's end is a
 * picture of the row's state, so the words and the mark can never answer
 * different taps.
 */
@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    /** The tag a test reads the row by, which is the control itself. */
    tag: String? = null,
) {
    val press = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                interactionSource = press,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .minimumInteractiveComponentSize()
            .padding(
                start = RowGutter,
                end = RowGutter,
                top = CapsuleGutter,
                bottom = Space.Row - CapsulePad,
            )
            .clip(Radii.Pill)
            .focusRing(press, Radii.Pill)
            .indication(press, ripple())
            .padding(start = Space.Row, end = Space.Row, top = CapsulePad, bottom = CapsulePad)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        AppSwitch(
            checked = checked,
            modifier = Modifier.padding(start = Space.Row),
        )
    }
}

/**
 * The app's own mark: a drawn ring, with a dot for the one answer kept and a
 * check for one more of several on. The ring is the container and never
 * changes shape, so the state is the inner glyph and the kind of choice is the
 * glyph itself, not a second row style to learn.
 *
 * The check is drawn inside the ring rather than in its place: a bare check
 * left the mark column alternating between circles and checks, and an off
 * row's empty ring was the same shape an off radio wears.
 *
 * The ring is drawn on the glyph set's own grid, at the set's one stroke and
 * its round keyline, so the ring and the check it holds carry one weight. It
 * had drawn its own 0.09 of the box, which made a "v" of a ring heavier than
 * every mark beside it (owner decision, 11.5).
 *
 * It is public for the one row that is not a choice but still has to carry
 * one: a pack the reader chose whose file is not on the device yet. The mark
 * says the choice stands while the row's action says the bytes are not here,
 * so a chosen translation can never look like one that was never chosen
 * (owner report, 14.8).
 */
@Composable
fun ChoiceMark(selected: Boolean, radio: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(ChoiceMarkSize)
            .testTag("choice-mark"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(ChoiceMarkSize)) {
            // The set's 24 unit box, its stroke for a mark of this size, and
            // the 10 unit radius of the choice ring, read at this mark's own
            // measure.
            val unit = size.width / GlyphGrid.Size
            val weight = GlyphGrid.strokeFor(size.width / density)
            // The unanswered ring wears the ground's muted voice, the same
            // tone the switch's off knob wears, so every unanswered control
            // in the app is one color and the chosen one differs by hue and
            // lightness rather than by a share of the accent (owner decision,
            // 20.1).
            drawCircle(
                color = if (selected) accent else quiet,
                radius = 10f * unit,
                style = Stroke(width = weight * unit),
            )
            if (selected && radio) {
                drawCircle(color = accent, radius = 5f * unit)
            }
        }
        if (selected && !radio) {
            IconGlyph(
                icon = Icon.Check,
                tint = accent,
                modifier = Modifier
                    .size(GlyphSize.Check)
                    .testTag("choice-check"),
            )
        }
    }
}
