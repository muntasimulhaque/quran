package io.github.muntasimulhaque.quran.ui.kit

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import io.github.muntasimulhaque.quran.ui.theme.Radii

/**
 * The one sheet every surface in the app is raised in: the footnote, the ayah
 * card, the note, the share, the remove question, Search, Browse, and
 * Settings.
 *
 * A sheet is the app's one page raised over the reading, so the page's width,
 * its ground, and its handle are decided once, here, instead of in every
 * caller. A new sheet gets the same still page as the rest, and a change to
 * the way a sheet behaves lands in one file.
 *
 * The handle is the app's own [SheetHandle], drawn as the first thing inside
 * the sheet rather than handed to Material's drag-handle slot. Material wraps
 * that slot in a focusable clickable of its own: from Material3 1.5 the sheet
 * hands its first focus to that clickable when it opens, and the clickable's
 * focus layer painted a gray square behind the hand-drawn bar in every sheet
 * (found in the store frames after the upgrade). The app's handle is a drag
 * mark, not a button, and its tap never took the sheet away (owner decision,
 * 9.1: the session); drawn here it stays outside Material's clickable, so it
 * has no stock state layer to show, and the surface still drags under it
 * because Material's draggable belongs to the whole sheet.
 *
 * The width is [rememberSheetWidth], which is the page and its two gutters: on
 * a phone and on the seven inch tablet standing up the glass is narrower than
 * that and the sheet is the glass, and on the ten inch screen the sheet is a
 * 640 dp page centered on it, with the reading's own 600 dp page behind and
 * the rest of the glass as margin. A sheet is always the page it holds and
 * never more, so a settings row's switch stays as close to the words that name
 * it on the ten inch screen as it is on the seven inch tablet (owner decision,
 * 12.7).
 *
 * The sheet's own name is spoken when the window opens and never drawn. A
 * modal surface has to name itself before its first row, or a screen reader
 * enters a page with no title; the caller hands the name it already has in
 * the reader's language, and a sheet with a visible title hands the same one
 * (owner decision, 13.8).
 *
 * **Back peels the sheet, and the library does it.** Material3 1.5's
 * `BottomSheet` registers its own `PredictiveBackHandler` and binds the
 * gesture's progress to the sheet's translation, so on Android 14 and later a
 * back swipe carries the sheet away under the finger and a cancelled swipe
 * puts it back, and on the releases before that it dismisses as it always did
 * (owner decision, 21.3: the one gesture this app must not reimplement). Two
 * rules follow, and both are the reason this paragraph is here. A sheet must
 * never be given an app-level `BackHandler` for its dismissal, which would
 * consume the gesture ahead of the library and bring back the jump; and an
 * app-level `BackHandler` inside a sheet is only for moving between pages of
 * that sheet, where nothing leaves the glass.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberExpandedSheetState(),
    /** The sheet's own name for a screen reader; never drawn. */
    name: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.then(
            if (name != null) {
                Modifier.semantics { paneTitle = name }
            } else {
                Modifier
            },
        ),
        sheetState = sheetState,
        dragHandle = null,
        shape = Radii.Sheet,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetMaxWidth = rememberSheetWidth(),
    ) {
        SheetHandle(Modifier.align(Alignment.CenterHorizontally))
        content()
    }
}
