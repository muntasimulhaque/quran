package io.github.muntasimulhaque.quran.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * The measure of the app's panels, and of the anchor the pill hangs one from.
 *
 * A popup takes its own edge from the anchor it was given, so an anchor of
 * another measure would stand the menu beside the control's middle rather than
 * on it. The pill's anchor is this wide and centered, and the menu is this
 * wide, so the two land on one center whatever the pill's own width is (owner
 * report, 13.2). It is the reciter menu's old maximum and the listening menu's
 * own need: the five paces at their 48 dp target with the padding around them,
 * which is the measure the listener has to get and the widest the two ever
 * were.
 *
 * It is the default width, not the only one. The reading's ayah menu takes a
 * narrower measure of its own: five one-word rows do not need the panel's
 * width, and the air the shared measure left on their right was paid for by
 * covering the page. The shape, the row rhythm, the leading rail, the lift,
 * and the behavior stay shared; the width follows the content (owner
 * decision, 13.6: one menu family, not one measure).
 */
val PopupMeasure = 288.dp

/**
 * The room a popup keeps from its own edge at the top and the foot.
 *
 * The popup's corner is 20 dp, so content left at its edge sat hard against the
 * curve and the first and last highlights read as touching the menu they hang
 * in (owner report, 13.2). Ten dp keeps the first and last rows off the curve
 * above and below them; the rows keep their ring on the app's gutter at the
 * sides, so a menu's list stands on the same line as the sheet it opened from.
 */
val PopupGutter = Space.Rim

/**
 * The ground a popup keeps between its own foot and the anchor's edge.
 *
 * The popup wears the floating family's own paper, the same
 * `surfaceContainerHigh` the pill, the offer, and the snackbar wear, and its
 * own lift as well (owner decision, 17.2). It used to wear the reading page's
 * tone, so a menu over the page was held by a hairline and a 10% shadow rather
 * than by a surface of its own; in the night theme the shadow is invisible and
 * the menu read as a hole in the page while the pill above it stood a full step
 * away (owner report, 17.2).
 *
 * A menu is never raised over the plain page: the ayah whose menu is open
 * paints its own block in [PagePalette.selected], the accent's own chosen
 * tone, so the menu's edge is read against that block. The day's block is
 * L* 92.9 and the floating paper is the sheet's white at 100.0, dE76 8.8
 * apart, so the menu is a card laid on the wash with no border. The night's
 * block is L* 15.4 and the floating paper is #322E2A at 19.2, dE76 8.6 apart;
 * the night's shadow is invisible, so that fill step is the whole edge. Both
 * grounds use the highest paper, never a shade of the page (owner
 * decision, 19.1). The ground
 * between the two silhouettes is the page, not a seam: the popup's foot and
 * the capsule's own top never meet, and ten dp keeps the capsule's lift from
 * reaching the popup's foot.
 */
val PopupGap = Space.Rim

/**
 * How much of a popup's edge fades when its content is taller than the safe
 * band.
 *
 * The fade is the popup's own way of saying that a cut row is not a broken
 * row: the content dissolves into the surface it stands on, so the reader
 * sees that there is more rather than a row that stopped halfway. It sits
 * over the gutter and the very edge of the first or last row, where no word
 * lives, so the cue costs no legibility.
 */
private val PopupFade = 20.dp

/**
 * The least air between a popup and the edge of the glass.
 *
 * It is the app's one floating gutter, the same 16 dp a bar keeps from the
 * glass, so a menu over the page reads as a control over it rather than as a
 * sheet the app forgot to inset. It is a floor, not a measure: a window wide
 * enough keeps the popup on its anchor, and a window too narrow moves it in
 * until the gutter holds.
 */
val PopupEdge = 16.dp

/**
 * How a popup stands over its anchor.
 *
 * [Center] is a capsule's answer: the pill is a centered thing, and its menu
 * takes the same middle. [Start] is a door's answer: the ayah's number is a
 * leading mark, and its menu hangs from that edge the way a list under a
 * field does, so the menu's first line lands on the door's own line instead
 * of being pushed half off the glass by a center it never had (owner
 * decision, 13.3).
 */
enum class PopupAlignment { Center, Start }

/**
 * The app's one popup: a menu over the page, on the floating paper the pill
 * and the offer wear, and hung from the control it answers.
 *
 * Material's own dropdown takes the left edge of the box it is given and puts
 * itself where that box's left edge stands, so on the pill the reciter chooser
 * stood at one end of the capsule and the listening answers at the other, and a
 * reader's eye went to two ends of one control for two questions (owner report,
 * 13.2). The placement is therefore the app's own, and it is arithmetic:
 * [AppPopupPosition] is the one rule, and a JVM test pins it because a popup's
 * place on the glass cannot be read back through a compose test.
 *
 * **It prefers the side with more room, but the whole safe band is the
 * limit** (owner decision, 13.6). A pill at the foot of the page has
 * no room below it, so its menu still rises exactly as it always has; a door
 * in the middle of the page opens downward, the way a menu under a field
 * does, and one near the foot flips above. When the roomier side cannot hold
 * the whole menu, the menu slides inside the window's safe band, so no action
 * is hidden behind a scroll the reader did not ask for. **A door's menu does
 * not cover the door while it does that**: if the clamped menu would cross the
 * door, and the window has room beside it, the menu stands beside the door
 * instead, centered on it, so the number the reader tapped stays in sight with
 * every action (owner decision, 13.9). A capsule's menu (the pill's)
 * has no beside to stand on without leaving the capsule's middle, so it keeps
 * the band's clamp. The ground between the popup and the anchor yields before
 * an action does. What does not fit even the whole band still scrolls, and the
 * popup fades at the edge that has more.
 *
 * The popup takes `width` wide, [PopupMeasure] by default, the popup's own
 * corners and lift, the floating paper and no drawn border, and [PopupGutter]
 * at the head and foot, so the first and last rows stay clear of the curve. A
 * menu over the reading is the app's floating paper, the pill's own tone
 * unfolded: the sheet's paper on the day and the one-step night paper, held by
 * the same lift (owner decision, 17.5).
 * [name] is its pane title, spoken and never drawn, the same shape the share
 * sheet's announcement already wears: a reader who cannot see the menu hears
 * what it belongs to before its first row. The panel takes the focus once it
 * has settled, so the first row never opens looking chosen, and a tap
 * outside, Back, or a scroll of the page puts it away (owner decision, 13.6:
 * the popup goes with the page, because an anchor that moves under a
 * hanging menu leaves it pointing at nothing).
 */
@Composable
fun AppPopup(
    /** The anchor's own place on the screen, measured by the box it hangs in. */
    anchor: IntRect,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    /** The popup's own measure; the panels take [PopupMeasure], the ayah menu its own. */
    width: Dp = PopupMeasure,
    alignment: PopupAlignment = PopupAlignment.Center,
    /** What the menu belongs to, for a screen reader. Never drawn. */
    name: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The rule is arithmetic in pixels, so the app's dp are converted once,
    // here, where the density and the window are known.
    val density = LocalDensity.current
    val gap = with(density) { PopupGap.roundToPx() }
    val edge = with(density) { PopupEdge.roundToPx() }
    // The window is the app's own, edge to edge, so the system's bars are
    // part of it and the popup must keep out of them itself.
    val status = with(density) {
        // A menu keeps out of the phone's bar and the camera: on a landscape
        // glass from Android 15 the cutout is a side inset that the top band
        // does not report, and a first row under a lens is a row unread
        // (owner decision, 22.8).
        WindowInsets.statusBars.union(WindowInsets.displayCutout)
            .asPaddingValues()
            .calculateTopPadding()
            .roundToPx()
    }
    val navigation = with(density) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().roundToPx()
    }
    val windowHeight = LocalView.current.height.coerceAtLeast(1)
    // The safe band is the whole window the popup may use, with the system's
    // own bars cleared. The menu is capped to it rather than to one side's
    // room, so a short window can still show every row; the side is only the
    // preference that decides which way the menu opens first.
    val topLimit = status
    val bottomLimit = (windowHeight - navigation).coerceAtLeast(topLimit)
    val band = (bottomLimit - topLimit).coerceAtLeast(0)
    val above = popupRoomAbove(anchor, status, gap)
    val below = popupRoomBelow(anchor, windowHeight, navigation, gap)
    val side = popupSide(above = above, below = below)
    val room = with(density) { band.toDp() }
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh
    val scroll = rememberScrollState()
    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
        popupPositionProvider = AppPopupPosition(
            anchor = anchor,
            gap = gap,
            edge = edge,
            alignment = alignment,
            side = side,
            topLimit = topLimit,
            bottomLimit = bottomLimit,
        ),
    ) {
        // The popup's window hands the focus to its first focusable child, and
        // Material draws that focus as a state layer over the first row: the
        // panel opened with the first row looking chosen before the reader had
        // touched it (owner report, 13.3). The panel itself is the
        // first focus target and takes the focus once it has settled, so it
        // opens quiet; the rows keep their focus, reached with Tab, and the
        // panel's target draws nothing and carries no semantics.
        val openingFocus = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            repeat(3) { withFrameNanos { } }
            openingFocus.requestFocus()
        }
        Column(
            modifier = modifier
                .width(width)
                .heightIn(max = room)
                .floatingLift(Radii.Popup)
                .clip(Radii.Popup)
                .background(surface)
                .drawWithContent {
                    drawContent()
                    // The fade is on the viewport, not on the scrolling
                    // content, so it stays at the menu's edge. It covers the
                    // gutter and the very edge of the next row, where no
                    // word lives, and it is drawn only at an edge that has
                    // more behind it.
                    val fade = PopupFade.toPx()
                    if (scroll.canScrollBackward) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(surface, surface.copy(alpha = 0f)),
                                startY = 0f,
                                endY = fade,
                            ),
                            size = Size(size.width, fade),
                        )
                    }
                    if (scroll.canScrollForward) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(surface.copy(alpha = 0f), surface),
                                startY = size.height - fade,
                                endY = size.height,
                            ),
                            topLeft = Offset(0f, size.height - fade),
                            size = Size(size.width, fade),
                        )
                    }
                }
                .padding(vertical = PopupGutter)
                .testTag("app-popup")
                .semantics { if (name != null) paneTitle = name }
                .focusRequester(openingFocus)
                .focusTarget()
                .sheetVerticalScroll(scroll),
            content = content,
        )
    }
}

/** The side of its anchor a popup stands on. */
internal enum class PopupSide { Below, Above }

/**
 * The room above an anchor: the ground between the window's top and the line
 * the popup keeps above the anchor, with the system's own bar cleared first.
 */
internal fun popupRoomAbove(anchor: IntRect, reserveTop: Int, gap: Int): Int =
    (anchor.top - reserveTop - gap).coerceAtLeast(0)

/**
 * The room below an anchor: the ground between the anchor's foot and the
 * window's foot, with the system's own bar cleared and the gap kept.
 */
internal fun popupRoomBelow(
    anchor: IntRect,
    windowHeight: Int,
    reserveBottom: Int,
    gap: Int,
): Int = (windowHeight - reserveBottom - anchor.bottom - gap).coerceAtLeast(0)

/**
 * The side a popup takes: the roomier one, because the larger ground is the
 * one that can hold the menu. A tie goes below, which is the direction a menu
 * under a mark already reads in. The pill's capsule sits at the foot of the
 * page, so below is no room at all and its menu rises, exactly as it always
 * has (owner decision, 13.3).
 */
internal fun popupSide(above: Int, below: Int): PopupSide =
    if (below >= above) PopupSide.Below else PopupSide.Above

/**
 * Where the app's popup stands: on the roomier side of its anchor with
 * [gap] of the page's ground between when that side can hold it; otherwise
 * inside the window's safe band, beside a door's own edge when the band would
 * cross it and the window can hold it there, and over the anchor only when
 * neither side can; aligned the way its anchor asks, and never off the glass.
 *
 * The anchor is a box, and the box's own bounds are read here rather than
 * left to the library: this is the one place in the app that says where a
 * popup goes, and it says it about the control. The arithmetic is the whole
 * of it, which is why `AppPopupPositionTest` can pin it on a machine with no
 * screen.
 */
internal class AppPopupPosition(
    private val anchor: IntRect,
    /** [PopupGap] in pixels, converted where the density is known. */
    private val gap: Int,
    /** [PopupEdge] in pixels, converted where the density is known. */
    private val edge: Int,
    private val alignment: PopupAlignment,
    private val side: PopupSide,
    /** The first line the popup may use, with the system's top bar cleared. */
    private val topLimit: Int,
    /** The last line the popup may use, with the system's bottom bar cleared. */
    private val bottomLimit: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val width = popupContentSize.width
        val aligned = when (alignment) {
            // A capsule's answer: the menu takes the capsule's own middle.
            PopupAlignment.Center -> anchor.center.x - width / 2
            // A door's answer: the menu hangs from the door's leading edge,
            // which is its left edge in a left-to-right interface and its
            // right edge in a right-to-left one, so a menu under an Arabic
            // door cannot open off the side it grew from.
            PopupAlignment.Start -> if (layoutDirection == LayoutDirection.Ltr) {
                anchor.left
            } else {
                anchor.right - width
            }
        }
        // The room a narrower window leaves, and the app's own gutter inside
        // it. A popup wider than the window (a fixed measure on a tiny one)
        // keeps the window's own edge instead of a negative gutter, which is
        // the floor the rule had before the gutter was named.
        val lastLeft = (windowSize.width - width).coerceAtLeast(0)
        val x = if (lastLeft >= edge * 2) {
            aligned.coerceIn(edge, lastLeft - edge)
        } else {
            aligned.coerceIn(0, lastLeft)
        }
        // The side decides which way the menu opens when the ground allows
        // it. When the menu is taller than that side's room, it slides inside
        // the safe band instead of growing past the glass or hiding a row
        // behind a scroll.
        val preferred = when (side) {
            PopupSide.Below -> anchor.bottom + gap
            PopupSide.Above -> anchor.top - gap - popupContentSize.height
        }
        val lastTop = (bottomLimit - popupContentSize.height).coerceAtLeast(topLimit)
        var y = preferred.coerceIn(topLimit, lastTop)
        // A door's menu keeps the door in sight (owner decision, 13.9).
        // When the clamped menu would cross the door, it stands
        // beside the door instead: on the side with more room, centered on the
        // door's own middle, with every row still on the glass. The number the
        // reader tapped is the one thing the menu must not hide, because it is
        // what says which ayah the menu is about. A capsule's menu (Center)
        // keeps its own middle and the band's clamp: the pill has no leading
        // edge to stand beside.
        val crossesDoor = y < anchor.bottom && y + popupContentSize.height > anchor.top
        var placedX = x
        if (alignment == PopupAlignment.Start && crossesDoor) {
            val rightRoom = windowSize.width - edge - (anchor.right + gap)
            val leftRoom = (anchor.left - gap) - edge
            when {
                rightRoom >= width && rightRoom >= leftRoom -> {
                    placedX = anchor.right + gap
                    y = (anchor.center.y - popupContentSize.height / 2)
                        .coerceIn(topLimit, lastTop)
                }
                leftRoom >= width -> {
                    placedX = anchor.left - gap - width
                    y = (anchor.center.y - popupContentSize.height / 2)
                        .coerceIn(topLimit, lastTop)
                }
            }
        }
        return IntOffset(placedX, y)
    }
}
