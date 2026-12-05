package io.github.muntasimulhaque.quran.ui.reading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muntasimulhaque.quran.data.AppSettings
import io.github.muntasimulhaque.quran.data.MAX_NOTE_LENGTH
import io.github.muntasimulhaque.quran.feature.reading.R
import io.github.muntasimulhaque.quran.ui.kit.AppSheet
import io.github.muntasimulhaque.quran.ui.kit.RoundedSelectionColors
import io.github.muntasimulhaque.quran.ui.kit.SheetHead
import io.github.muntasimulhaque.quran.ui.kit.TextButton
import io.github.muntasimulhaque.quran.ui.kit.rememberExpandedSheetState
import io.github.muntasimulhaque.quran.ui.kit.roundedSelection
import io.github.muntasimulhaque.quran.ui.kit.sheetHeadActionInset
import io.github.muntasimulhaque.quran.ui.kit.sheetVerticalScroll
import io.github.muntasimulhaque.quran.ui.theme.LocalReadingVoice
import io.github.muntasimulhaque.quran.ui.theme.prose
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.uikit.R as UiKitR
import kotlinx.coroutines.delay

/**
 * The reader's note, written on its own: a quiet sheet raised from the More
 * pill's note action. The note is not drawn anywhere else, because a note is
 * something the reader writes, not a block repeated at the foot of a card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahNoteSheet(
    note: String?,
    settings: AppSettings,
    /** True while the write is in flight, so a second tap cannot start one. */
    saving: Boolean,
    /** True after a failed write; the draft stays in the field. */
    failed: Boolean,
    onSave: (String?) -> Unit,
    /** The draft as it changes, so closing the sheet never loses it. */
    onDraftChange: (String) -> Unit,
    /** The reader is still writing: the page stays awake for another window. */
    onInteraction: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val sheetState = rememberExpandedSheetState()
    AppSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        name = stringResource(R.string.reading_note_sheet_name),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                // The gate rides with the scroll, so an upward flick on the
                // note never bounces the sheet on its top anchor.
                .sheetVerticalScroll(rememberScrollState())
                .padding(bottom = Space.SheetFoot)
                .testTag("note-sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NoteEditor(
                initial = note,
                settings = settings,
                saving = saving,
                failed = failed,
                onSave = onSave,
                onClear = { if (!saving) onSave(null) },
                onDraftChange = onDraftChange,
                onInteraction = onInteraction,
            )
        }
    }
}

/** The note's own editor: the reader's words, or the quiet door to writing them. */
@Composable
private fun NoteEditor(
    initial: String?,
    settings: AppSettings,
    saving: Boolean,
    failed: Boolean,
    onSave: (String?) -> Unit,
    onClear: () -> Unit,
    onDraftChange: (String) -> Unit,
    onInteraction: () -> Unit,
) {
    // The draft survives a theme change, a language change, and the window
    // being rebuilt while the reader is still writing. `remember` alone
    // threw the words away with the old composition. It is a TextFieldValue
    // so the app can draw the rounded wash under the reader's selection.
    var draft by rememberSaveable(initial, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(
                initial.orEmpty(),
                selection = TextRange(initial.orEmpty().length),
            ),
        )
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val hint = stringResource(R.string.card_note_hint)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(160)
        focus.requestFocus()
    }
    // The head's Clear and Save are a 48 dp target on a 26 dp name line.
    // The scroll's top edge owes the target the same room the word sheet's
    // speaker gets, so the two action heads start on the same line (owner
    // decision, 18.2).
    val headInset = sheetHeadActionInset()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Space.Gutter, end = Space.Gutter, top = headInset, bottom = Space.Rim),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The words at the left name the sheet by what the reader is
            // about to do: a fresh sheet invites the note, an existing one
            // edits what is already written. The two at the right wear the
            // app's button shape, so the name and the buttons are never
            // mistaken for the same kind of word, and they hang from the
            // head's line rather than making it taller
            // (owner decision, 18.1).
            SheetHead(
                text = stringResource(
                    if (initial.isNullOrBlank()) R.string.card_note_take else R.string.card_note_edit,
                ),
                action = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!initial.isNullOrBlank()) {
                            TextButton(
                                label = stringResource(R.string.action_clear),
                                onClick = {
                                    onInteraction()
                                    onClear()
                                },
                                modifier = Modifier.padding(start = Space.Row),
                                enabled = !saving,
                                quiet = true,
                            )
                        }
                        TextButton(
                            label = stringResource(
                                if (saving) R.string.reading_note_saving else R.string.reading_note_save,
                            ),
                            onClick = {
                                onInteraction()
                                onSave(draft.text.trim().takeIf { it.isNotEmpty() })
                            },
                            // Save and Clear are two standalone actions, so they stand
                            // the action gap apart (owner decision, 13.5). Save
                            // is the one act the sheet exists for, so it is the app's
                            // one prominent shape (owner decision, 16.4). It is
                            // disabled while the write is in flight, and while an empty
                            // draft has nothing to write and no note to clear.
                            modifier = Modifier.padding(start = Space.Action),
                            enabled = !saving && (draft.text.isNotBlank() || !initial.isNullOrBlank()),
                            prominent = true,
                        )
                    }
                },
            )
        }
        RoundedSelectionColors {
            BasicTextField(
                value = draft,
                onValueChange = { next ->
                    onInteraction()
                    val text = next.text.take(MAX_NOTE_LENGTH)
                    val previous = draft.text
                    draft = if (text.length == next.text.length) {
                        next
                    } else {
                        TextFieldValue(text, selection = TextRange(text.length))
                    }
                    if (text != previous) onDraftChange(text)
                },
                // The reader writes their note in the reading's own voice at the
                // size they read at, not at a fixed point: it is one voice, the
                // reader's own, and it follows the choice they made for the
                // translation (owner decision, 10.0: the fixed 16 sp is
                // out, the reading voice is in).
                textStyle = LocalReadingVoice.current.prose(
                    settings.translationSp,
                    settings.translationLineSp,
                    MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                onTextLayout = { layout = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp)
                    .padding(top = Space.Rim)
                    .focusRequester(focus)
                    .roundedSelection(layout, draft.selection)
                    // The field keeps its name whether or not it holds words:
                    // a screen reader hears "Write a note for this ayah" and
                    // then the text, where it used to hear only the text once
                    // the reader had typed (owner decision, 15.0).
                    .semantics { contentDescription = hint },
                decorationBox = { inner ->
                    Box {
                        if (draft.text.isEmpty()) {
                            Text(
                                text = hint,
                                style = LocalReadingVoice.current.prose(
                                    settings.translationSp,
                                    settings.translationLineSp,
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                // The hint is the one thing in an empty field, so it
                                // has to be read to be a hint at all. The theme's
                                // secondary tone measures 6.1:1 and up on every
                                // ground; the 0.5 alpha it wore measured 2.2:1
                                // and is closed here. The field's own node speaks it
                                // once; the drawn copy is not a second stop.
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics { },
                            )
                        }
                        inner()
                    }
                },
            )
        }
        if (failed) {
            Text(
                text = stringResource(UiKitR.string.failure_save),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = Space.Line),
            )
        }
    }
}
