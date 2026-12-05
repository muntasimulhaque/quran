package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.PageHead
import io.github.muntasimulhaque.quran.ui.kit.SheetTitle
import io.github.muntasimulhaque.quran.ui.theme.Space

/** The head of a page the reader opened: one way back, one name, and the
 * page's own switch when it has one. */
@Composable
fun PageHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    PageHead(
        onBack = onBack,
        backDescription = stringResource(R.string.settings_back),
    ) {
        SheetTitle(
            text = title,
            // The page's own name, in the app's one title voice; the air
            // beside the back mark belongs to this head, and the name takes
            // the room a trailing switch leaves.
            modifier = Modifier.padding(start = Space.Tight).weight(1f),
        )
        trailing?.invoke()
    }
}
