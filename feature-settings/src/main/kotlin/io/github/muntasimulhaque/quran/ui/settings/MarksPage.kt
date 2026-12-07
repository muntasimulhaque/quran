package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import io.github.muntasimulhaque.quran.core.PageMark
import io.github.muntasimulhaque.quran.core.PageMarkGroup
import io.github.muntasimulhaque.quran.data.Ayah
import io.github.muntasimulhaque.quran.data.TextSize
import io.github.muntasimulhaque.quran.data.TypeRole
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.SheetDragGate
import io.github.muntasimulhaque.quran.ui.kit.sheetDragGate
import io.github.muntasimulhaque.quran.ui.theme.LocalPagePalette
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.arabicStyle
import io.github.muntasimulhaque.quran.ui.theme.rememberHafs
import io.github.muntasimulhaque.quran.ui.theme.TypeLadder

/**
 * The signs the printed page carries beside its words: the quarter hizb, the
 * sajda, the six stop signs, and the saktah, each named, explained, and shown
 * on a word from the reading.
 *
 * The marks live on one page of their own, next to the Tajweed colors, and the
 * sajda is one of them (owner decision, 2.4). It does not belong on the
 * Tajweed page, because that page is about how a letter is pronounced and a
 * sajda is an act; and it is not opened by a press on the sign itself, because
 * the sign is one letter wide and stands between a word that answers a hold
 * and the verse's end, so a hold would mostly miss the sign and reach the
 * word. The page is where a reader who asks "what is this mark" is answered,
 * and the verse of prostration is also spoken to TalkBack where it stands.
 *
 * Every sample is cut out of an ayah of the audited text, the way the Tajweed
 * legend cuts its words, so the page can never show a word the reading does
 * not draw. The ayahs are named by [PageMark], and `checkdb` proves each sign
 * still stands on the ayah the page reads.
 *
 * The sajda sentence does not say that a prostration is required or optional.
 * The schools count these verses differently, from eleven to fifteen, and the
 * page says so and leaves the reader to the reading they were taught rather
 * than turning one school's ruling into the app's.
 *
 * The last sentence names the marks the page does not explain. The print
 * carries a handful of rare signs on one or two words, and a sentence for each
 * would be a guess where a teacher is the honest answer.
 */
@Composable
fun MarksPage(ayahs: suspend () -> List<Ayah>) {
    val hafs = rememberHafs()
    val loaded by produceState<List<Ayah>>(initialValue = emptyList()) { value = ayahs() }
    val samples = remember(loaded) {
        val byNumber = loaded.associateBy { it.number }
        PageMark.entries.mapNotNull { mark ->
            val ayah = byNumber[mark.sampleAyah] ?: return@mapNotNull null
            mark.sample(ayah.text)?.let { mark to it }
        }.toMap()
    }
    // The page is a list so a group's name can stay at the top of the glass
    // while the reader is inside that group, and it wears the sheet's drag
    // gate so a scroll back to the top is never a pull that closes the sheet.
    val listState = rememberLazyListState()
    val gate = remember(listState) { SheetDragGate(listState) }
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .sheetDragGate(gate),
        contentPadding = PaddingValues(bottom = Space.Section),
    ) {
        item(key = "lead") {
            Text(
                text = stringResource(R.string.settings_marks_lead),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = Space.Gutter,
                    end = Space.Gutter,
                    top = Space.Line,
                    bottom = Space.Section,
                ),
            )
        }
        PageMarkGroup.entries.forEach { group ->
            stickyHeader(key = "group-${group.name}") {
                GroupHead(group)
            }
            PageMark.entries.filter { it.group == group }.forEach { mark ->
                item(key = "mark-${mark.name}") {
                    MarkRow(mark = mark, sample = samples[mark], hafs = hafs)
                }
            }
        }
        item(key = "closing") {
            Text(
                text = stringResource(R.string.settings_marks_closing),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = Space.Gutter,
                    end = Space.Gutter,
                    top = Space.Line,
                ),
            )
        }
    }
}

/**
 * One group's name, kept at the top of the glass while the reader is inside
 * the group. It is a heading to a screen reader, so TalkBack moves from group
 * to group instead of hearing every sentence in order.
 */
@Composable
private fun GroupHead(group: PageMarkGroup) {
    Text(
        text = stringResource(group.title()),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .testTag("marks-group-${group.name}")
            .padding(start = Space.Gutter, end = Space.Gutter, top = Space.Line, bottom = Space.Line)
            .semantics { heading() },
    )
}

/**
 * One mark: its name, the word that carries it, and one sentence on what it
 * asks of the reader. The name is the row's head and the note is its detail,
 * so the page reads as a list of names with an answer under each.
 */
@Composable
private fun MarkRow(mark: PageMark, sample: String?, hafs: FontFamily) {
    val palette = LocalPagePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("marks-row-${mark.name}")
            .padding(start = Space.Gutter, end = Space.Gutter, bottom = Space.Section),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(mark.title()),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (sample != null) {
                // The word is the reading's own text, drawn at the reading's
                // own size in the page's ink: the sample shows the sign, and a
                // colored tajweed sample would put a second subject beside it.
                // A screen reader has nothing to do with a sample, and an
                // unexplained Arabic word in the middle of the list is noise.
                Text(
                    text = sample,
                    style = arabicStyle(
                        hafs,
                        TypeLadder.TAJWEED_SAMPLE_SP,
                        TypeLadder.TAJWEED_SAMPLE_SP * TextSize.lineRatio(TypeRole.Arabic),
                        palette.ink,
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
        Text(
            text = stringResource(mark.note()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Space.Tight),
        )
    }
}

/** The group's name in the reader's language. */
private fun PageMarkGroup.title(): Int = when (this) {
    PageMarkGroup.PLACES -> R.string.settings_marks_group_places
    PageMarkGroup.STOPS -> R.string.settings_marks_group_stops
    PageMarkGroup.PAUSE -> R.string.settings_marks_group_pause
}

/** The mark's name in the reader's language. */
private fun PageMark.title(): Int = when (this) {
    PageMark.AYAH_END -> R.string.settings_marks_ayah_end
    PageMark.QUARTER -> R.string.settings_marks_quarter
    PageMark.SAJDAH -> R.string.settings_marks_sajdah
    PageMark.STOP -> R.string.settings_marks_stop
    PageMark.NO_STOP -> R.string.settings_marks_no_stop
    PageMark.EITHER -> R.string.settings_marks_either
    PageMark.CARRY_ON -> R.string.settings_marks_carry_on
    PageMark.STOP_PREFERRED -> R.string.settings_marks_stop_preferred
    PageMark.ONE_OF_PAIR -> R.string.settings_marks_one_of_pair
    PageMark.SAKTAH -> R.string.settings_marks_saktah
}

/** One sentence on what the mark asks of the reader. */
private fun PageMark.note(): Int = when (this) {
    PageMark.AYAH_END -> R.string.settings_marks_ayah_end_note
    PageMark.QUARTER -> R.string.settings_marks_quarter_note
    PageMark.SAJDAH -> R.string.settings_marks_sajdah_note
    PageMark.STOP -> R.string.settings_marks_stop_note
    PageMark.NO_STOP -> R.string.settings_marks_no_stop_note
    PageMark.EITHER -> R.string.settings_marks_either_note
    PageMark.CARRY_ON -> R.string.settings_marks_carry_on_note
    PageMark.STOP_PREFERRED -> R.string.settings_marks_stop_preferred_note
    PageMark.ONE_OF_PAIR -> R.string.settings_marks_one_of_pair_note
    PageMark.SAKTAH -> R.string.settings_marks_saktah_note
}
