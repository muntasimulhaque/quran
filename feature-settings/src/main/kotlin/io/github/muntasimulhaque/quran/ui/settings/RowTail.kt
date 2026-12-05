package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.muntasimulhaque.quran.ui.kit.AppChevron
import io.github.muntasimulhaque.quran.ui.kit.ChevronRole
import io.github.muntasimulhaque.quran.ui.theme.ControlMetrics

/**
 * The mark a settings row ends with: the chevron, when the row opens a page.
 *
 * The chevron is a picture of where a tap goes and not a control of its own.
 * The whole row is the door, so the row is one stop to a screen reader and the
 * mark takes no name. A row that also carried a switch used to read as a pair
 * of marks; the hub carries no switch now, so a row's last mark is either the
 * chevron or the switch, never both (owner decision, 15.2).
 *
 * The slot is 48 dp wide and a width and not a height: a square tail is taller
 * than the line of text beside it, and a Row takes the height of its tallest
 * child, so a square stretched every plain row and turned the hub into a ladder
 * (owner report, 15.1). The row owes the finger its 48 dp from its own target.
 *
 * The mark stands at the end of its slot, so its right edge is the row's own
 * margin: that is exactly where a switch's right edge stands in the row below
 * it, and the two kinds of tail keep one line down the sheet.
 */
@Composable
internal fun RowTail(chevron: Boolean) {
    if (!chevron) return
    Box(
        modifier = Modifier
            .width(ControlMetrics.Target)
            // The slot, not the mark: a mark is centered in its slot, so the
            // slot's edges are what a row's alignment is about. The tag is on a
            // row that draws a chevron only, so a count of them is a count of
            // the rows that have a door (owner report, 9.9).
            .testTag("chevron-slot"),
        contentAlignment = Alignment.CenterEnd,
    ) {
        AppChevron(
            role = ChevronRole.Next,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("row-chevron"),
        )
    }
}
