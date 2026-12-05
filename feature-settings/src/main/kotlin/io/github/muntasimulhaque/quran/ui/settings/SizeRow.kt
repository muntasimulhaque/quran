package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muntasimulhaque.quran.data.TextSize
import io.github.muntasimulhaque.quran.data.TypeRole
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.ScaleRow
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.rememberHafs

/**
 * The size of one kind of text: its name on one line, and its scale under it,
 * with the ends showing the smallest and the largest the kind can be and the
 * chosen stop filled. The sample above the rows is the reader's own ayah, so a
 * change is judged on the page it is about to change.
 *
 * **The name stands over its rail** (owner decision, 18.8). It used to
 * keep a fixed 120 dp column beside the rail, and the two end marks a fixed
 * slot each: at 200 percent on a phone the column took half the row, the name
 * ellipsized, and on a narrow glass the marks were dropped to keep the rail
 * alive, which took away the one thing that says which way the scale runs.
 * Over the rail, the name has the page's whole width and the rail has what is
 * left after its two marks at every text size. The pace in the listening menu
 * already draws its label over the same [ScaleRow] (owner decision, 18.8), so
 * this is one control learned once in both places,
 * not a second shape.
 *
 * **The rails are one length.** Each one starts on the gutter plus its mark and
 * ends on the mirror, whatever its name says, so two controls on one page read
 * as one measure. The name is a row's name and wears the same voice as every
 * other row's name; it is silent to a screen reader, because the rail already
 * speaks it, and the drawn text would otherwise be read twice.
 */
private val SizeMarkSlot = 24.dp

@Composable
fun SizeRow(
    role: TypeRole,
    step: Float,
    /** The room the block keeps from its surface's edges, the app's one gutter. */
    gutter: Dp = Space.Gutter,
    onChange: (Float) -> Unit,
) {
    val label = stringResource(
        when (role) {
            TypeRole.Arabic -> R.string.settings_size_arabic
            TypeRole.Translation -> R.string.settings_size_translation
            TypeRole.Tafsir -> R.string.settings_size_tafsir
        },
    )
    val scale = if (role == TypeRole.Arabic) 0.75f else 1f
    val markSlot = SizeMarkSlot * LocalDensity.current.fontScale
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = gutter, end = gutter, top = Space.Block),
    ) {
        Text(
            text = label,
            // A control's name wears the same words every other row's name
            // wears, so the sheet reads as one voice. The rail under it speaks
            // the same name, so the drawn line is silent to a screen reader.
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics { testTag = "size-label" },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ScaleRow(
            label = label,
            steps = TextSize.STEPS,
            value = step,
            onSelect = onChange,
            startMark = {
                SizeMark(role, TextSize.STEPS.first(), scale, Modifier.width(markSlot))
            },
            endMark = {
                SizeMark(role, TextSize.STEPS.last(), scale, Modifier.width(markSlot))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Space.Line),
        )
    }
}

/**
 * One end of a size scale: the letter at the size that end offers, in the
 * script it is read in. The Arabic is drawn at three quarters, so the largest
 * still fits the row; the others at their own size, as the sample ayah above
 * is drawn. [modifier] is the fixed mark slot, and the letter stands on its
 * middle so two marks of different scripts read on one line.
 */
@Composable
private fun SizeMark(
    role: TypeRole,
    step: Float,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val size = (TextSize.sp(role, step) * scale).sp
    Text(
        text = if (role == TypeRole.Arabic) "ا" else "A",
        // The Arabic mark is drawn in the Quran's own face, the way the sample
        // above it is: the letter the reader is sizing is the letter they
        // read (owner decision, 13.9).
        style = if (role == TypeRole.Arabic) {
            TextStyle(fontFamily = rememberHafs(), fontSize = size)
        } else {
            MaterialTheme.typography.titleMedium.copy(
                fontSize = size,
                lineHeight = (size.value * 1.2f).sp,
            )
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}
