package io.github.muntasimulhaque.quran.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.data.AppSettings
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.ContentPack
import io.github.muntasimulhaque.quran.data.PackType
import io.github.muntasimulhaque.quran.data.WordAudioLine
import io.github.muntasimulhaque.quran.data.WordAudioState
import io.github.muntasimulhaque.quran.data.hasChosenTranslation
import io.github.muntasimulhaque.quran.data.hasInstalledTranslation
import io.github.muntasimulhaque.quran.data.wantedWordsPack
import io.github.muntasimulhaque.quran.data.wordAudioLine
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.SheetRowGutter
import io.github.muntasimulhaque.quran.ui.kit.formatBytes
import io.github.muntasimulhaque.quran.ui.kit.sheetVerticalScroll
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * Translations: more than one may be on, and each one reads in its own column
 * under the ayah, so the mark is a check rather than a single choice. The
 * first one turned on is the one search and the ayah card read by default.
 *
 * Four columns are the page's room (owner decision, 20.5): a fifth switch is
 * drawn, named, and quiet, and one line above the list says why. A column
 * turned off gives the next one its place, and nothing about the shelf
 * changes: a translation installed and off is still the reader's.
 *
 * The master switch stands at the top of the page, in the same words and the
 * same state as the hub row that opened it. The page that owns the list owns
 * the switch that shows it, and a reader who came here from the row, or from
 * a reader's own path, can turn the reading on without going back for it
 * (owner decision, 11.9). The switch that used to live on the hub row
 * and nowhere else is still there; this is one value read in two places, not
 * a second setting.
 */
@Composable
fun TranslationsPage(
    settings: AppSettings,
    packs: List<ContentPack>,
    packSetup: PackSetupState?,
    actions: SettingsActions,
) {
    Column(Modifier.fillMaxWidth().sheetVerticalScroll(rememberScrollState())) {
        val installed = hasInstalledTranslation(settings, packs)
        val chosen = hasChosenTranslation(settings, packs)
        ToggleRow(
            title = stringResource(R.string.settings_show_translation_title),
            subtitle = translationName(settings, packs),
            checked = settings.showTranslation && chosen,
            onChange = actions.onShowTranslation,
            enabled = installed,
            switchTag = "switch-translation-page",
        )
        // A page holds four columns; the fifth is not a failure but a full
        // page, so its row stays visible and quiet and this line says why
        // (owner decision, 20.5).
        val columnsOn = packs.count {
            it.type == PackType.Translation && it.installed && it.id in settings.translationPacks
        }
        val full = columnsOn >= io.github.muntasimulhaque.quran.core.Attachments.COLUMNS
        if (full) {
            Text(
                text = stringResource(
                    R.string.settings_translations_full,
                    io.github.muntasimulhaque.quran.core.Attachments.COLUMNS,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Space.Gutter,
                        end = Space.Gutter,
                        top = Space.Row,
                        bottom = Space.Tight,
                    )
                    .testTag("translations-full"),
            )
        }
        LanguageGroups(
            packs = packs,
            type = PackType.Translation,
            leadingLanguage = settings.readingLanguage,
        ) { pack ->
            PackChoiceRow(
                pack = pack,
                subtitle = packSizeLine(pack),
                selected = pack.id in settings.translationPacks,
                radio = false,
                setup = packSetup?.takeIf { it.packId == pack.id },
                onActivate = { actions.onToggleTranslation(pack.id) },
                onInstall = { actions.onInstallPack(pack.id) },
                onRemove = { actions.onRemovePack(pack.id) },
                onCancel = actions.onPackSetupCancel,
                selectable = pack.id in settings.translationPacks || !full,
            )
        }
        Spacer(Modifier.height(Space.Section))
    }
}

/**
 * Tafsirs: as many as the reader wants, each behind its own door.
 *
 * There is no master switch over the list. The reading opens a tafsir only
 * when the reader asks for one, from the ayah pill's own Tafsir mark, so
 * there is no passage being drawn that a switch could hide; a tafsir is on
 * the reading exactly while a pack is chosen, the same way a reciter is the
 * reader's voice exactly while it is chosen (owner decision, 12.5).
 */
@Composable
fun TafsirsPage(
    settings: AppSettings,
    packs: List<ContentPack>,
    packSetup: PackSetupState?,
    actions: SettingsActions,
) {
    Column(Modifier.fillMaxWidth().sheetVerticalScroll(rememberScrollState())) {
        LanguageGroups(
            packs = packs,
            type = PackType.Tafsir,
        ) { pack ->
            PackChoiceRow(
                pack = pack,
                subtitle = packSizeLine(pack),
                selected = pack.id in settings.tafsirPacks,
                radio = false,
                setup = packSetup?.takeIf { it.packId == pack.id },
                onActivate = { actions.onToggleTafsir(pack.id) },
                onInstall = { actions.onInstallPack(pack.id) },
                onRemove = { actions.onRemovePack(pack.id) },
                onCancel = actions.onPackSetupCancel,
            )
        }
        Spacer(Modifier.height(Space.Section))
    }
}

/**
 * The word meanings page: the switch that opens a word's meaning on its own
 * sheet, the one list the reading speaks, and the pronunciation that
 * accompanies it.
 *
 * The list is the reader's language's list and no other, so the page shows
 * one pack and not a catalog: there is nothing to choose between, and a
 * second list would only invite a reader to read the Quran in a language they
 * did not ask for.
 *
 * **The switch is the ask** (owner decision, 16.9). A fresh install
 * carries no word list, and the switch used to stand disabled until the pack
 * was added, a dead control under the name of the feature while two other
 * rows did the same thing. It is the "tap that turns the aid on" the rule
 * names: turning it on fetches the one list, through the same sized add every
 * pack uses, and the aid turns on when the list lands. The switch's own line
 * says the transfer while it runs, so the tap is answered under the finger; a
 * failure leaves the switch off and says why; and a language the catalog
 * offers no list for keeps the switch disabled, because a switch that can
 * fetch nothing is a switch that lies. The translations page keeps its own
 * master switch disabled until a pack is installed, because there the switch
 * cannot choose which translation to fetch; here there is exactly one list.
 *
 * **The switch carries the feature's name, and the gesture is a lead** (owner
 * decision, 18.8). The row used to be titled with the instruction
 * "Press and hold a word for its meaning and pronunciation", a sentence in the
 * size and weight every other row's name wears, wrapped beside its switch. The
 * name is the one the hub already uses, and the instruction, which is the only
 * door to the word sheet, stands under it as the page's lead, the way the
 * Tajweed page opens with its own.
 *
 * **The switch is the page** (owner decision, 1.4). The page used to
 * repeat the switch as a file row, with its own Add, Retry, Remove, and
 * Cancel, and to list the downloaded pronunciation surahs behind a disclosure
 * with a Remove for each. Both were file management on a page whose one
 * answer is whether the aid is on: the row restated the switch, and the
 * pronunciation list offered a destructive act where a reader came to read.
 * The page now draws the switch, the price of what the first tap will fetch,
 * the transfer while it runs, and the gesture that opens a word. The
 * foreground notification carries progress and Cancel, so the page needs no
 * row for either. Turning the switch off leaves the files in place, and
 * turning it on again with the list already here is immediate. Nothing on the
 * page removes a file.
 */
@Composable
fun WordsPage(
    settings: AppSettings,
    packs: List<ContentPack>,
    packSetup: PackSetupState?,
    actions: SettingsActions,
    wordAudio: WordAudioState = WordAudioState(),
) {
    Column(Modifier.fillMaxWidth().sheetVerticalScroll(rememberScrollState())) {
        val pack = wantedWordsPack(settings, packs)
        val installed = pack?.installed == true
        val setup = packSetup?.takeIf { it.packId == pack?.id }
        // The root travels with the list, so the switch says what the first
        // tap will fetch and not only what the list's own file weighs. The
        // line names the root while it is still to come, and is gone once the
        // list is on the device (owner decision, 17.7).
        val rootToCome = packs
            .firstOrNull { it.id == ContentDatabase.WORD_ROOT_PACK }
            ?.takeIf { !it.installed }
        val sizeLine = if (pack != null && !installed) {
            if (rootToCome != null) {
                stringResource(
                    R.string.settings_words_size_with_root,
                    packSizeLine(pack),
                    packSizeLine(rootToCome),
                )
            } else {
                packSizeLine(pack)
            }
        } else {
            null
        }
        ToggleRow(
            title = stringResource(R.string.settings_row_words),
            // The price before the first tap and the transfer after it; an
            // installed list needs no sentence under its name.
            subtitle = packSetupLine(setup) ?: sizeLine,
            checked = settings.wordByWord && installed,
            onChange = actions.onWordByWord,
            switchTag = "switch-words-page",
            // The one list is offered by the catalog, so the switch has a
            // list to fetch; a language with none keeps it disabled.
            enabled = pack != null,
        )
        pronunciationLine(wordAudio)?.let { line ->
            Spacer(Modifier.height(Space.Line))
            Text(
                text = line,
                // The switch's own value voice, on the row's own edge: the
                // line is a fact about the aid, not a second control.
                modifier = Modifier
                    .padding(
                        start = Space.Gutter - SheetRowGutter,
                        end = Space.Row - SheetRowGutter,
                    )
                    .testTag("words-audio-line"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // The gesture that opens a word's own sheet is a page lead, not the
        // switch's name: the name is the feature, and this is how the feature
        // is used (owner decision, 18.8).
        Text(
            text = stringResource(R.string.settings_words_lead),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Space.Gutter,
                    end = Space.Gutter,
                    top = Space.Line,
                ),
        )
        Spacer(Modifier.height(Space.Section))
    }
}

/**
 * The pronunciation line, only while it can be acted on: a transfer that is
 * running, and one that failed. What is on the device needs no line here, and
 * a word with no voice says so under its own speaker.
 */
@Composable
private fun pronunciationLine(state: WordAudioState): String? {
    val surah = formatBytes(state.bytes)
    return when (wordAudioLine(state)) {
        WordAudioLine.Failed -> stringResource(R.string.settings_words_pronunciation_failed)
        WordAudioLine.Downloading -> stringResource(
            R.string.settings_words_pronunciation_downloading,
            formatBytes(state.read),
            surah,
        )
        WordAudioLine.None -> null
    }
}
