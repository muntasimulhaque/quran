package io.github.muntasimulhaque.quran

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.feature.settings.R as SettingsR
import io.github.muntasimulhaque.quran.ui.settings.AboutPage
import io.github.muntasimulhaque.quran.ui.settings.CreditsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * About is three lines and two doors, and the credits are the page they open.
 *
 * The credits used to stand on About under its version line, so a reader who
 * came for a version number scrolled past fourteen credits to reach the letter
 * to the maker (owner decision, 2.7). They are now one row in, and this holds
 * the split from both sides: About has the credits row and the letter and
 * nothing else to tap, and the credits page names every face and holds no door
 * at all.
 *
 * The license screen is gone since 15.5, and it stays gone: it was a second
 * copy of the same seven credits followed by a text no reader asked for. What
 * the six open faces need is a copy of their license in the package, and it
 * ships there beside them.
 */
@RunWith(AndroidJUnit4::class)
class FontCreditTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theAboutPageIsTheCreditsRowAndTheLetter() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            MaterialTheme {
                AboutPage(version = "12.5 (127)") {}
            }
        }

        // The row that opens the credits, and its summary: the reader decides
        // by that line whether to follow (owner decision, 2.7).
        compose.onNodeWithText(context.getString(SettingsR.string.settings_title_credits))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(SettingsR.string.about_credits_subtitle))
            .assertIsDisplayed()

        // The letter to the maker is the page's other door, and it is the
        // reader's own mail app on the maker's inbox (owner decision, 16.1).
        compose.onNodeWithText(context.getString(SettingsR.string.about_feedback))
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals(
            "the feedback letter goes to the maker's own inbox",
            "muntasim.haque@gmail.com",
            context.getString(SettingsR.string.about_feedback_email),
        )
        assertEquals(
            "About holds two doors: the credits and the letter to the maker",
            2,
            compose.onAllNodes(hasClickAction(), useUnmergedTree = true).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun theCreditsPageNamesEveryFaceAndHoldsNoDoor() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            MaterialTheme {
                CreditsPage(packs = emptyList())
            }
        }

        // The faces are credited by name and by hand: the holder of the
        // Quran's own script, and the designer of the reading voice.
        compose.onNodeWithText(context.getString(SettingsR.string.credit_page_fonts))
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(SettingsR.string.credit_literata))
            .performScrollTo()
            .assertIsDisplayed()
        // The hand that made a face and the use it is put to stand on one
        // line, so a credit is a name and one line about it
        // (owner decision, 12.6).
        val literata = context.getString(SettingsR.string.credit_literata_by) +
            " · " + context.getString(SettingsR.string.credit_literata_use)
        compose.onNodeWithText(literata)
            .performScrollTo()
            .assertIsDisplayed()

        // No credit is a door, and the page has none of its own: a third level
        // is where a reader stops knowing how far back they are
        // (owner decision, 2.7).
        assertEquals(
            "the credits page is facts and credits, with no door",
            0,
            compose.onAllNodes(hasClickAction(), useUnmergedTree = true).fetchSemanticsNodes().size,
        )
    }

    /**
     * The copy of the license the six open faces ship under is still in the
     * package. No screen opens it, and this is the test that keeps it from
     * being deleted as an unused asset: it is the license accompanying the
     * fonts, not a page of the app.
     */
    @Test
    fun theOpenFontLicenseStillTravelsWithTheFonts() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val text = context.assets.open("OFL-1.1.txt").bufferedReader().use { it.readText() }
        assertTrue(
            "the package must carry the license the six open faces are under",
            text.contains("SIL OPEN FONT LICENSE"),
        )
        assertTrue(text.contains("PERMISSION & CONDITIONS"))
    }
}
