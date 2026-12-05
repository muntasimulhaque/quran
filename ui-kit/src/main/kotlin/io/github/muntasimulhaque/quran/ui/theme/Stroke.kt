package io.github.muntasimulhaque.quran.ui.theme

import androidx.compose.ui.unit.dp

/**
 * The thickness of the lines the app draws for itself, named once.
 *
 * [Space] names the room between things and [Radii] their corners; these
 * are the lines themselves. A hairline is the rail a scale's stops sit on,
 * the anchor a popup hangs from, and the resting edge of a swatch: one dp,
 * the thinnest line the glass draws. A rule is a progress line, the mark
 * under the time tape, a chosen swatch's ring, and the focus ring a round
 * control lights: two dp, one step up, thick enough to read as a mark and
 * not as the edge of a shape. A divider keeps `outline` and is the theme's,
 * not a stroke (owner decision, 1.9).
 */
object Stroke {

    /** A rail, an anchor, a resting edge: the thinnest line the glass draws. */
    val Hairline = 1.dp

    /** A progress line, a chosen ring, a focus ring: a mark, not an edge. */
    val Rule = 2.dp
}
