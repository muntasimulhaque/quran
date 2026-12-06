package io.github.muntasimulhaque.quran

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.SavedStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.feature.reading.R as ReadingR
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith

/**
 * The ayah's own row of actions, and the five acts it does.
 *
 * The actions stand under every verse as five icon controls, on the page that
 * carries a translation and on the one that draws the Quran alone (owner
 * decision, 2.1). The row is cleared from the semantics tree and the verse
 * offers the same five acts as its own actions, so a page of four ayahs is
 * four stops and not twenty.
 *
 * Tafsir always opens the card, and without a pack the card opens the offer
 * that names the language, the pack, and the size, rather than hiding the
 * reader's question. A note keeps its ayah in Saved and never presses Save,
 * one tap of Save then marks it because the reader has now pressed Save, and
 * the second tap asks before it takes the note with it (owner report, 16.7).
 *
 * The library is prepared before the activity starts, the order a reader
 * creates it in, and the door is the only thing the test touches.
 */
@RunWith(AndroidJUnit4::class)
class AyahActionsTest {

    private val compose = createAndroidComposeRule<MainActivity>()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val library = object : ExternalResource() {
        override fun before() {
            // The offer leg needs the English tafsir off the device, so the
            // card has a pack to offer. The library is prepared before the
            // activity starts.
            PackStore(context).remove("tafsir-ibn-kathir-en")
            LanguagePreference(context).set("en")
            runBlocking {
                SettingsStore(context).apply {
                    setUiLanguage("en")
                    setAyah(1)
                    // The reading this test drives is the short one: no
                    // translation column, so the first ayah's head is on
                    // screen. The tests share one install, and inheriting a
                    // taller reading from the test before this one pushed the
                    // head off the fold and the wait timed out
                    // (owner report, 13.3).
                    setTranslationPacks(emptySet())
                    setTafsirPacks(emptySet())
                    setShowTranslation(true)
                    setWordByWord(false)
                }
                // The note the marks are read against, on the ayah whose
                // actions the tests tap.
                SavedStore(context).apply {
                    setNote(1, NOTE)
                    close()
                }
            }
        }

        override fun after() {
            runBlocking {
                SavedStore(context).apply {
                    unsave(1)
                    close()
                }
            }
        }
    }

    @get:Rule
    val rule: TestRule = RuleChain.outerRule(library).around(compose)

    @Test
    fun theTafsirActionOffersATafsirWhileNoneIsOnTheDevice() {
        waitForReading()

        // The question is always answered: without a pack, the card opens the
        // offer that names the language, the pack, and the size.
        tapAction("tafsir")
        compose.waitUntil(20_000) {
            compose.onAllNodesWithText("Ibn Kathir", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun anAyahsNoteIsNotItsSave() {
        val savedWord = compose.activity.getString(ReadingR.string.reading_ayah_saved)
        val notedWord = compose.activity.getString(ReadingR.string.reading_ayah_noted)
        waitForReading()

        // The note is the reader's own writing and the Save is their own tap,
        // so a note alone is spoken and the keep is not (owner decision, 17.7).
        assertEquals(notedWord, stateOfVerse())

        // One tap of Save on an ayah a note kept marks it rather than asking
        // to take away a keep the reader never made.
        tapAction("save")
        compose.waitUntil(15_000) { stateOfVerse() == "$savedWord, $notedWord" }

        // The second tap is a save of the reader's own, so it asks first: the
        // note goes with it, and the reader's own words are not taken by one
        // tap.
        tapAction("save")
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("remove-saved-confirm", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun theRowIsNotAStopAndTheVerseOffersItsActs() {
        waitForReading()
        // The row is drawn for the finger and cleared for the screen reader:
        // nothing under the verse carries an action's name, and the verse
        // offers the five acts and the paper's tap as its own actions
        // (owner decision, 2.1).
        val acts = listOf(
            ReadingR.string.reading_action_play,
            ReadingR.string.reading_action_tafsir,
            ReadingR.string.reading_action_save,
            ReadingR.string.reading_action_note,
            ReadingR.string.reading_action_share,
            ReadingR.string.reading_paper_actions,
        ).map { compose.activity.getString(it) }
        acts.forEach { act ->
            compose.onAllNodes(
                hasContentDescription(act) and hasAnyAncestor(hasTestTag("ayah-1:1")),
            ).assertCountEquals(0)
        }
        val offered = compose.onNodeWithTag("ayah-1:1")
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsActions.CustomActions)
            ?.map { it.label }
            .orEmpty()
        assertEquals(acts, offered)
    }

    @Test
    fun theRowIsFiveWholeTargetsInOrder() {
        waitForReading()
        // Each action keeps the 48 dp every control owes a finger, and the five
        // stand in the reader's intent's order (owner decision, 2.1).
        var left = -1f
        listOf("play", "tafsir", "save", "note", "share").forEach { name ->
            val box = compose.onNodeWithTag("action-$name-1:1", useUnmergedTree = true)
                .assertIsDisplayed()
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
                .getUnclippedBoundsInRoot()
            assertTrue("$name stands after the one before it", box.left.value > left)
            left = box.left.value
        }
    }

    /** What the first verse says about the reader's own marks. */
    private fun stateOfVerse(): String? = compose
        .onNodeWithTag("ayah-1:1")
        .fetchSemanticsNode()
        .config
        .getOrNull(SemanticsProperties.StateDescription)

    /** Taps one of the first verse's actions, the way a finger does. */
    private fun tapAction(name: String, reference: String = "1:1") {
        compose.onNodeWithTag("action-$name-$reference", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
    }

    private fun waitForReading() {
        val readingPage = compose.activity.getString(ReadingR.string.reading_page_description)
        compose.waitUntil(timeoutMillis = 90_000) {
            compose.onAllNodesWithContentDescription(readingPage).fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitUntil(timeoutMillis = 60_000) {
            compose.onAllNodesWithTag("ayah-1:1", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        /** The note written on 1:1 before the activity starts. */
        const val NOTE = "The opening verse, read slowly"
    }
}
