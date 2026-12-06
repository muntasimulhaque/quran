package io.github.muntasimulhaque.quran.ui.reading

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.muntasimulhaque.quran.ui.kit.ReferenceLabel
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * The ayah's reference: its number at the head of the verse, bare type in
 * the app's action color, and nothing else (owner decision, 2.1).
 *
 * The number was the ayah's door from 16.7, wore the app's chevron from 16.8
 * to say it opened, and wore the quiet pill from 19.5 so it would read as a
 * control before the tap. The actions stand under the verse now, so the
 * number opens nothing, and the app's own law is the quiet button's: a
 * heading, a name, or a label is bare type, and a shape is for a control. A
 * shape around a number that answers no tap would be a button that lies. The
 * ink stays the action color the number has worn since 16.4, so the eye still
 * finds the head of each verse down the page.
 *
 * The label stands [Space.Line] over the verse's first line, so the head hugs
 * the verse it names (owner decision, 19.1). On the page that draws the Quran
 * alone the head is not drawn at all: the verse's printed medallion is its
 * number (owner decision, 19.5).
 *
 * [key] is the verse's key in the app's own digits, for the tag a test reads.
 */
@Composable
internal fun AyahReference(
    reference: String,
    key: String = reference,
    modifier: Modifier = Modifier,
) {
    ReferenceLabel(
        text = reference,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(bottom = Space.Line)
            .testTag("ayah-reference-$key"),
    )
}
