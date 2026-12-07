package io.github.muntasimulhaque.quran.ui.reading

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.sp
import io.github.muntasimulhaque.quran.data.ReadingMetrics
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * The one sentence that says what an ayah's number opens, drawn under the
 * number of the ayah the reader is on, until one door has been opened
 * (owner decision, 2.2).
 *
 * Three releases taught the door by shape alone, and the teaching never
 * reached a reader who had not met the pill. The sentence says it in the
 * reader's own language, once, and the door itself is the answer that takes
 * it away: it is type and not a control, so it answers no tap.
 *
 * It wears the reading's own prose size, so it never looks like a second
 * book on the page, and the quiet tone, so it never reads as the Quran's
 * own words. A screen reader hears it as part of the verse it stands under,
 * where [AyahBlock] appends it to the verse's spoken shape; the visible line
 * itself carries only the tag a test reads.
 */
@Composable
internal fun DoorTeach(
    sentence: String,
    metrics: ReadingMetrics,
    modifier: Modifier = Modifier,
) {
    Text(
        text = sentence,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = metrics.translationSp.sp,
            lineHeight = metrics.translationLineSp.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .padding(top = Space.Line)
            .clearAndSetSemantics { testTag = "door-teach" },
    )
}
