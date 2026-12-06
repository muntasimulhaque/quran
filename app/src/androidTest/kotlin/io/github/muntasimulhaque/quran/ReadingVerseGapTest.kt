package io.github.muntasimulhaque.quran

import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SavedStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.TextSize
import io.github.muntasimulhaque.quran.data.TypeRole
import io.github.muntasimulhaque.quran.feature.reading.R as ReadingR
import io.github.muntasimulhaque.quran.ui.theme.Space
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The room between two verses, on the glass.
 *
 * An ayah block keeps two rhythms, and they are two because the block is two
 * things. Carrying a translation or a word list it is a card, and two cards
 * keep the room the app's rows keep, [Space.Row] on each side, because the
 * eye has to leave one stack of text and find the head of the next. Arabic
 * only it is a line of the mushaf, and the verses of a page ride the line's
 * own rhythm: the blocks stand edge to edge, and the wash's own [Space.Tight]
 * on each side is the air, so the face's own medallion closes the verse and
 * the next begins without a paper gap.
 *
 * The Arabic-only page used to keep the card's 44 dp, standing a verse 1.8 of
 * a line from the next, which read as a table of rows and cost the reader
 * four verses in ten. The two rules are measured here, against the tokens
 * that draw them and, for the Arabic-only page, against the reader's own
 * line, so a later change to either rhythm fails a leg instead of reaching a
 * page.
 *
 * Each test seeds the reader's choices and then launches the app, rather than
 * launching it ahead under a rule: the reading reads its settings once while
 * its library opens and owns them after that, so an activity that was
 * launched before the test could say otherwise would measure the previous
 * test's page.
 */
@RunWith(AndroidJUnit4::class)
class ReadingVerseGapTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * The page that draws the Quran alone stands edge to edge, and every verse
     * carries its own row of actions under its Arabic line (owner decision,
     * 2.1). The block's room is unchanged: the wash keeps [Space.Tight] above
     * the line and the row's own [Space.Line] under it, and two blocks still
     * meet with no paper between them.
     */
    @Test
    fun theArabicOnlyPageCarriesItsRowUnderEveryVerse() = onReading(showTranslation = false) {
        val verses = verseBlocks()
        val gap = verses[1].top.value - verses[0].bottom.value
        assertEquals(
            "two Arabic-only blocks must stand edge to edge; the row is the verse's own and " +
                "adds no paper between blocks",
            0f,
            gap,
            1f,
        )
        // The row stands inside the verse's own block, under its Arabic line
        // and above the next verse, so a reader never mistakes one verse's
        // actions for its neighbor's.
        val firstRow = compose.onNodeWithTag("action-play-1:1", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue(
            "the row stands under the Arabic line it belongs to",
            firstRow.top.value >= verses[0].top.value,
        )
        assertTrue(
            "the row stands above the next verse's block",
            firstRow.top.value < verses[1].top.value,
        )
        // Every verse the list keeps in hand carries one row, and never two:
        // the row belongs to the verse whose words stand above it.
        val rows = compose.onAllNodes(
            SemanticsMatcher("an actions row") { node ->
                (node.config.getOrNull(SemanticsProperties.TestTag) ?: "")
                    .startsWith("action-play-")
            },
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertEquals(
            "every Arabic-only verse carries its own actions, one row each",
            ayahStops().fetchSemanticsNodes().size,
            rows.size,
        )
    }

    /**
     * A page that was asked for a translation, or that carries the word list,
     * keeps the card's room: this is the room the reading has always kept
     * between two blocks, and the Arabic-only page is the only one that
     * changed.
     */
    @Test
    fun aPageThatCarriesMoreKeepsTheCardsRoom() = onReading(showTranslation = true) {
        val verses = verseBlocks()
        val gap = verses[1].top.value - verses[0].bottom.value
        assertEquals(
            "two blocks that carry more than the Arabic must stand ${2 * Space.Row.value} dp " +
                "apart, the card's own Space.Row on each side",
            2 * Space.Row.value,
            gap,
            1f,
        )
    }

    /**
     * A note mark is the reader's, not the page's: it rides the verse's own
     * first line in a rail, so an Arabic-only block keeps the edge-to-edge
     * rhythm with or without one (owner decision, 16.9). The mark used
     * to sit in a 48 dp head, the door's finger target on a page that has no
     * door, which stood a noted verse six times the page's air from its
     * neighbors. The rail is reserved on every verse, so it must keep its
     * measure and its place now that the save draws nothing in it (owner
     * decision, 17.7).
     */
    @Test
    fun aNoteMarkDoesNotChangeTheArabicOnlyGap() {
        runBlocking {
            SavedStore(context).apply {
                setNote(AYAT_AL_FATIHA, "A note kept on the first verse.")
                close()
            }
        }
        try {
            onReading(showTranslation = false) {
                val verses = verseBlocks()
                assertEquals(
                    "a noted verse keeps the Arabic-only page edge to edge",
                    0f,
                    verses[1].top.value - verses[0].bottom.value,
                    1f,
                )
                // The note is said by the verse and by its action's mark,
                // and drawn nowhere else: no mark rides the first line
                // (owner decision, 2.1).
                compose.onAllNodesWithTag("door-noted", useUnmergedTree = true)
                    .assertCountEquals(0)
            }
        } finally {
            runBlocking {
                SavedStore(context).apply {
                    unsave(AYAT_AL_FATIHA)
                    close()
                }
            }
        }
    }

    /**
     * Seeds the reader's choices, opens the reading, and hands it to [check]
     * with its first two verses measured.
     */
    private fun onReading(showTranslation: Boolean, check: () -> Unit) {
        seed(showTranslation)
        val reading = ActivityScenario.launch(MainActivity::class.java)
        try {
            val page = context.getString(ReadingR.string.reading_page_description)
            compose.waitUntil(timeoutMillis = 180_000) {
                compose.onAllNodesWithContentDescription(page).fetchSemanticsNodes().isNotEmpty() &&
                    ayahStops().fetchSemanticsNodes().size >= 2
            }
            check()
        } finally {
            reading.close()
        }
    }

    /** A reader with the shipped sizes, on Al-Fatiha's first verse. */
    private fun seed(showTranslation: Boolean) {
        LanguagePreference(context).set("en")
        runBlocking {
            SettingsStore(context).apply {
                setUiLanguage("en")
                setAyah(1)
                setTheme(AppTheme.Light)
                setShowTranslation(showTranslation)
                setWordByWord(false)
                setTajweed(true)
                for (role in TypeRole.entries) setTypeSize(role, TextSize.DEFAULT)
            }
        }
    }

    /** The first two ayah blocks, top to bottom, each with its own room. */
    private fun verseBlocks(): List<DpRect> {
        val stops = ayahStops()
        val count = stops.fetchSemanticsNodes().size
        val blocks = (0 until count)
            .map { stops[it].getUnclippedBoundsInRoot() }
            .sortedBy { it.top.value }
        require(blocks.size >= 2) { "two verses must be on the glass, found ${blocks.size}" }
        return blocks.take(2)
    }

    /** Every ayah block on the page: the nodes that offer the paper's own tap. */
    private fun ayahStops() = compose.onAllNodes(
        hasCustomAction(context.getString(ReadingR.string.reading_paper_actions)),
        useUnmergedTree = true,
    )

    /** A node that carries one named custom accessibility action. */
    private fun hasCustomAction(label: String) =
        SemanticsMatcher("a node with the $label action") { node ->
            node.config.getOrNull(SemanticsActions.CustomActions)
                ?.any { action: CustomAccessibilityAction -> action.label == label } == true
        }

    private companion object {
        /** 1:1 in the Quran's sequential numbering. */
        const val AYAT_AL_FATIHA = 1
    }
}
