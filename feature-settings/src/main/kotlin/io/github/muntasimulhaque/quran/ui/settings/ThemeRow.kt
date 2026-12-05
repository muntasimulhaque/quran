package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.focusRing
import io.github.muntasimulhaque.quran.ui.theme.NightBackground
import io.github.muntasimulhaque.quran.ui.theme.NightText
import io.github.muntasimulhaque.quran.ui.theme.PaperBackground
import io.github.muntasimulhaque.quran.ui.theme.PaperInk
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.Stroke
import io.github.muntasimulhaque.quran.ui.theme.TypeLadder
import io.github.muntasimulhaque.quran.ui.theme.amiriDisplay
import io.github.muntasimulhaque.quran.ui.theme.controlEdge

/**
 * The three grounds, as swatches: Light, Dark, and System, which follows the
 * phone's own day and night. The ring stands on the stored choice, the same as
 * every other single choice in the sheet: tapping System rings System, and
 * Light and Dark carry no ring while it is chosen (owner decision, 6.1). The
 * phone following underneath is used only where the colors are picked, never
 * for any mark or label here.
 */
@Composable
fun ThemeRow(
    selected: AppTheme,
    onSelect: (AppTheme) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.Block, vertical = Space.Tight),
    ) {
        AppTheme.entries.forEach { theme ->
            val press = remember(theme) { MutableInteractionSource() }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(Radii.Card)
                    .focusRing(press, Radii.Card)
                    .selectable(
                        selected = theme == selected,
                        interactionSource = press,
                        // The press is drawn on the circle, not here: Material's
                        // own indication shapes itself to this column, which is
                        // a tall rounded rectangle around the swatch, its name,
                        // and the 48 dp target neither of them fills. Every
                        // other selectable in the app turns it off for the same
                        // reason and draws the ripple on the shape the reader
                        // sees; this row was the one that still let it through
                        // (owner report, 19.1).
                        indication = null,
                        role = Role.RadioButton,
                    ) {
                        onSelect(theme)
                    }
                    .padding(horizontal = 6.dp, vertical = Space.Line),
            ) {
                ThemeSwatch(theme = theme, chosen = theme == selected, press = press)
                Text(
                    text = theme.name(),
                    // A swatch's name is a label, not a row's value: it wears
                    // the label's Medium at 12, where the value under a row
                    // wears the caption's Regular (owner decision, 13.3).
                    style = MaterialTheme.typography.labelMedium,
                    color = if (theme == selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(top = Space.Line),
                )
            }
        }
    }
}

/**
 * One ground as a swatch. Light and Dark are the page they will paint, with
 * the ayah's own letter standing on it; System is the two halves of the
 * phone's own day and night, split down the middle, the mark the whole
 * industry uses for "follow the system" and the one thing a single filled
 * circle cannot say (owner decision, 6.0).
 *
 * The chosen swatch wears its halo outside the fill, with a gap: a ring on the
 * fill's own edge read as a border and ate the page's color where the eye looks
 * for it, and a ring around the fill reads as the choice (owner report, 6.0).
 * The edge is the app's control boundary, not a hairline: it clears 3:1 on the
 * page and on the sheet, so a pale page on a pale sheet and a dark page on a
 * dark sheet both keep their circle (owner report, 16.4; measured again).
 *
 * **The press is the circle** (owner report, 19.1). Material's own
 * indication draws on the selectable's box, which here is the swatch, its name
 * under it, and the invisible 48 dp target around both: a tall rounded
 * rectangle that belongs to nothing the reader can see, flashing where no
 * control is drawn. The row turns that indication off and paints the ripple on
 * the 54 dp circle instead, so a tap answers on the thing that was tapped, the
 * way a button's pill does. The name is part of the target and stays silent,
 * because the circle is the control and the word under it is its caption: that
 * is already the grammar of the row, since only the circle carries the chosen
 * ring.
 */
@Composable
private fun ThemeSwatch(
    theme: AppTheme,
    chosen: Boolean,
    press: MutableInteractionSource,
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .then(
                if (chosen) {
                    Modifier.border(
                        width = Stroke.Rule,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .indication(press, ripple(color = MaterialTheme.colorScheme.primary, bounded = true)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .border(
                    width = Stroke.Hairline,
                    color = controlEdge(),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(46.dp)) {
                val radius = size.minDimension / 2f
                when (theme) {
                    AppTheme.Light -> drawCircle(PaperBackground, radius = radius)
                    AppTheme.Dark -> drawCircle(NightBackground, radius = radius)
                    // The left half is the day page and the right half the
                    // night, so the swatch says "the phone decides" without
                    // a word. Angles run from three o'clock, clockwise: 90 to
                    // 270 is the left half, 270 to 90 the right.
                    AppTheme.System -> {
                        drawArc(PaperBackground, startAngle = 90f, sweepAngle = 180f, useCenter = true)
                        drawArc(NightBackground, startAngle = 270f, sweepAngle = 180f, useCenter = true)
                    }
                }
            }
            // The letter stands on a single ground, so it is drawn only where
            // there is one: on System the split is the mark and a letter
            // straddling both halves would read as neither.
            if (theme != AppTheme.System) {
                // The letter is drawn in the Quran's display hand, never in
                // the phone's default Arabic face: a swatch that names the
                // page must wear the page's own letter (owner decision, 13.2).
                Text(
                    text = "\u0627",
                    style = amiriDisplay(TypeLadder.SWATCH_SP),
                    color = if (theme == AppTheme.Dark) NightText else PaperInk,
                )
            }
        }
    }
}

@Composable
fun AppTheme.name(): String = stringResource(
    when (this) {
        AppTheme.Light -> R.string.settings_theme_light
        AppTheme.Dark -> R.string.settings_theme_dark
        AppTheme.System -> R.string.settings_theme_system
    },
)
