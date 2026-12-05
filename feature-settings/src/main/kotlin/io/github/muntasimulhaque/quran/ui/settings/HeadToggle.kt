package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.muntasimulhaque.quran.ui.kit.AppSwitch
import io.github.muntasimulhaque.quran.ui.kit.focusRing
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * A switch in a page's head, for the page whose first row used to be its own
 * title with the switch beside it.
 *
 * The switch is a drawing (see [AppSwitch]); the target is this box, the same
 * 48 dp every control owes the finger, and the box is named because the page's
 * title beside it is a name and not a label for the switch. A round press, not
 * the sheet's row card: a head is not a row (owner decision, 16.6).
 */
@Composable
fun HeadToggle(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    description: String,
) {
    val press = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .padding(start = Space.Line)
            .minimumInteractiveComponentSize()
            .clip(Radii.Pill)
            .focusRing(press, Radii.Pill)
            .toggleable(
                value = checked,
                interactionSource = press,
                indication = ripple(bounded = false),
                role = Role.Switch,
                onValueChange = onChange,
            )
            .semantics { contentDescription = description }
            .padding(horizontal = Space.Line),
        contentAlignment = Alignment.Center,
    ) {
        AppSwitch(checked = checked)
    }
}
