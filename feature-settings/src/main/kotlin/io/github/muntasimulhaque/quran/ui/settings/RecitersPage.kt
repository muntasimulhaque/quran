package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.data.AppSettings
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.ContentPack
import io.github.muntasimulhaque.quran.data.PackType
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.ChoiceRow
import io.github.muntasimulhaque.quran.ui.kit.contentPackFullName
import io.github.muntasimulhaque.quran.ui.kit.contentPackStyle
import io.github.muntasimulhaque.quran.ui.kit.sheetVerticalScroll
import io.github.muntasimulhaque.quran.ui.theme.Space

/** The pages the settings hub opens, one at a time. */
/**
 * The reciters page: one choice per reciter. Choosing a reciter here only
 * says whose voice the reading uses; the word timings and the audio arrive
 * together the first time the reader taps Play, so nothing is downloaded
 * before it is wanted and this page has nothing to explain.
 *
 * **Settings chooses an experience, not files** (owner decision, 1.4).
 * The page used to count each reciter's surahs on the device and offer a
 * Remove per surah. That list was a file manager inside a chooser: a reader
 * who came to say who they will hear had to step around counts, sizes,
 * disclosures, and destructive buttons that answered a different question.
 * The list and its Remove left, and the files the reader already has stay
 * exactly where they are. What is on the device is still the library's own
 * question, asked where listening needs it, and nothing about playback
 * depends on this page reading it.
 */
@Composable
fun RecitersPage(
    settings: AppSettings,
    packs: List<ContentPack>,
    actions: SettingsActions,
) {
    Column(Modifier.fillMaxWidth().sheetVerticalScroll(rememberScrollState())) {
        // Following the recitation is a choice about the reciter, not about the
        // page: it sits here, above the list of voices, and turns the reading
        // into one that moves with the one being heard. The row carries no line
        // under it: its value is what the switch says, and a sentence
        // describing the feature in the value slot was the one shape no other
        // switch row in the sheet wore (owner report, 12.5).
        ToggleRow(
            title = stringResource(R.string.settings_follow_title),
            subtitle = null,
            checked = settings.followReciter,
            onChange = actions.onFollowReciter,
        )
        packs.filter { it.type == PackType.Recitation }
            // The list is read by the name each row draws, so it is ordered
            // by the reader's own alphabet and not the catalog's English one
            // (owner decision, 8.8).
            .map { pack ->
                pack to contentPackFullName(pack.name, pack.nameFull, pack.nameFullBn)
            }
            .sortedBy { (_, name) -> name.lowercase() }
            .forEach { (pack, name) ->
                val id = pack.id.removePrefix(ContentDatabase.RECITER_PREFIX)
                val selected = pack.id == ContentDatabase.reciterPack(settings.recitation)
                // The voice's whole name over the style it is recited in: the
                // reader choosing who they will hear deserves both, and the
                // page has the room the pill does not (owner decision, 24.6).
                ChoiceRow(
                    title = name,
                    subtitle = contentPackStyle(pack.style, pack.styleBn).ifBlank { null },
                    selected = selected,
                    radio = true,
                    onClick = { actions.onSelectRecitation(id) },
                )
                Spacer(Modifier.height(Space.Line))
            }
        Spacer(Modifier.height(Space.Section))
    }
}
