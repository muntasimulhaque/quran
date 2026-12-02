package io.github.muntasimulhaque.quran

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.data.AppSettings
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.ContentPack
import io.github.muntasimulhaque.quran.data.PackType
import io.github.muntasimulhaque.quran.data.UiLanguage
import io.github.muntasimulhaque.quran.ui.settings.PackSetupState
import io.github.muntasimulhaque.quran.ui.settings.SettingsActions
import io.github.muntasimulhaque.quran.ui.settings.WordsPage
import io.github.muntasimulhaque.quran.ui.theme.QuranTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The words page's one switch on a fresh install.
 *
 * A fresh install carries no word list, so the switch used to stand disabled
 * until the pack was added: a dead control under the name of the feature,
 * while the row below it did the work. The switch is the ask now, the "tap
 * that turns the aid on" the rule names: it fetches the one list, stays off
 * while the list is on its way, says the transfer under the finger, and turns
 * on when the list lands (owner decision, 16.9).
 *
 * The page is the switch, the price of what the first tap will fetch, and the
 * gesture that opens a word. It keeps no file row and no downloaded
 * pronunciation list, so nothing on it adds, removes, or cancels a file
 * (owner decision, 1.4).
 *
 * The page is composed on its own, so the legs need no device reading and no
 * network: the pack's state is handed in.
 */
@RunWith(AndroidJUnit4::class)
class WordsSwitchTest {

    @get:Rule
    val compose = createComposeRule()

    /** The list this install does not have yet. */
    private val missing = ContentPack(
        id = "words-en",
        type = PackType.Words,
        name = "Word meanings",
        language = "en",
        credit = "",
        license = "",
        version = "1",
        shipped = false,
        ayahs = 6236,
        bytes = 6_303_744L,
        installed = false,
    )

    @Test
    fun theSwitchAsksForTheOneList() {
        var asked: Boolean? = null
        compose.setContent {
            QuranTheme(theme = AppTheme.Light, language = UiLanguage.English) {
                WordsPage(
                    settings = AppSettings(uiLanguage = "en", wordByWord = false),
                    packs = listOf(missing),
                    packSetup = null,
                    actions = SettingsActions(onWordByWord = { asked = it }),
                )
            }
        }
        // The price stands under the switch before the tap, so the reader
        // knows what turning the aid on will fetch.
        compose.onNodeWithText("6.3 MB").assertExists()
        compose.onNodeWithTag("switch-words-page").assertIsEnabled().performClick()
        assertEquals("the switch must be the ask", true, asked)
    }

    @Test
    fun theSwitchIncludesTheRootsInThePrice() {
        val root = ContentPack(
            id = ContentDatabase.WORD_ROOT_PACK,
            type = PackType.WordRoot,
            name = "Word roots",
            language = "en",
            credit = "",
            license = "",
            version = "1",
            shipped = false,
            ayahs = 0,
            bytes = 2_000_000L,
            installed = false,
        )
        compose.setContent {
            QuranTheme(theme = AppTheme.Light, language = UiLanguage.English) {
                WordsPage(
                    settings = AppSettings(uiLanguage = "en", wordByWord = false),
                    packs = listOf(missing, root),
                    packSetup = null,
                    actions = SettingsActions(),
                )
            }
        }
        compose.onNodeWithText("6.3 MB, plus word roots 2.0 MB").assertExists()
    }

    @Test
    fun theSwitchSaysTheTransferUnderTheFinger() {
        compose.setContent {
            QuranTheme(theme = AppTheme.Light, language = UiLanguage.English) {
                WordsPage(
                    settings = AppSettings(uiLanguage = "en", wordByWord = false),
                    packs = listOf(missing),
                    packSetup = PackSetupState(
                        packId = "words-en",
                        name = "Word meanings",
                        bytes = 6_303_744L,
                        progress = 0.25f,
                    ),
                    actions = SettingsActions(),
                )
            }
        }
        // The switch's own line says the transfer. The page keeps no file
        // row, so the one line is the whole answer and Cancel lives in the
        // foreground notification.
        compose.onAllNodesWithText("Downloading 25%").assertCountEquals(1)
        compose.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test
    fun aLanguageWithNoListKeepsTheSwitchClosed() {
        compose.setContent {
            QuranTheme(theme = AppTheme.Light, language = UiLanguage.English) {
                WordsPage(
                    settings = AppSettings(uiLanguage = "en", wordByWord = false),
                    packs = emptyList(),
                    packSetup = null,
                    actions = SettingsActions(),
                )
            }
        }
        compose.onNodeWithTag("switch-words-page").assertIsNotEnabled()
        compose.onNodeWithTag("pack-action-add", useUnmergedTree = true).assertDoesNotExist()
    }

    /**
     * The installed page is the switch and the gesture, with no file row and
     * no pronunciation list behind a door.
     */
    @Test
    fun theInstalledPageHasNoFileManagementControls() {
        compose.setContent {
            QuranTheme(theme = AppTheme.Light, language = UiLanguage.English) {
                WordsPage(
                    settings = AppSettings(uiLanguage = "en", wordByWord = true),
                    packs = listOf(missing.copy(installed = true)),
                    packSetup = null,
                    actions = SettingsActions(),
                )
            }
        }
        compose.onNodeWithTag("switch-words-page").assertIsEnabled()
        compose.onNodeWithText("Press and hold a word for its meaning and pronunciation")
            .assertExists()
        compose.onNodeWithText("Downloaded pronunciation", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Remove", substring = true).assertDoesNotExist()
        compose.onNodeWithTag("pack-action-remove", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("pack-action-add", useUnmergedTree = true).assertDoesNotExist()
        // An installed list has no price line under its name.
        compose.onNodeWithText("6.3 MB").assertDoesNotExist()
    }
}
