package io.github.muntasimulhaque.quran

import android.accessibilityservice.AccessibilityService
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.core.localizedDigits
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.feature.reading.R as ReadingR
import io.github.muntasimulhaque.quran.feature.settings.R as SettingsR
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import java.util.Locale

/**
 * About speaks the reader's own language to the end of the page.
 *
 * The page used to name the core text "Quran text" and print every pack's
 * credit and license from the English catalog beside its Bangla labels, and the
 * version wore Latin digits (owner report, 8.7). The credits stand one page
 * further in since 2.7, so this opens About for the version and the credits
 * for the rest, and both speak the reader's language.
 */
@RunWith(AndroidJUnit4::class)
class AboutLanguageTest {

    private val compose = createAndroidComposeRule<MainActivity>()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val library = object : ExternalResource() {
        override fun before() {
            LanguagePreference(context).set("bn")
            runBlocking {
                SettingsStore(context).apply {
                    setUiLanguage("bn")
                    setAyah(1)
                }
            }
        }

        override fun after() {
            LanguagePreference(context).set("en")
            runBlocking { SettingsStore(context).setUiLanguage("en") }
        }
    }

    @get:Rule
    val rule: TestRule = RuleChain.outerRule(library).around(compose)

    @Test
    fun thePageNamesTheCoreTextAndItsCreditInBangla() {
        openAbout()

        // The version's digits are the reader's own, on the page's one line
        // about the app itself.
        val version = localizedDigits(BuildConfig.VERSION_NAME, Locale.forLanguageTag("bn"))
        compose.onNodeWithText(version, substring = true).assertExists()

        openCredits()

        assertTrue(
            "the core text must be named in Bangla",
            compose.onAllNodesWithText("\u0995\u09c1\u09b0\u0986\u09a8\u09c7\u09b0 \u09b2\u09c7\u0996\u09be", substring = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(
            "the core pack's credit must be in Bangla",
            compose.onAllNodesWithText("QPC \u09b9\u09be\u09ab\u09b8, \u09b6\u09ac\u09cd\u09a6\u09c7 \u09b6\u09ac\u09cd\u09a6\u09c7", substring = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(
            "the catalog's English name must not stand beside the Bangla label",
            compose.onAllNodesWithText("Quran text", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty(),
        )
        assertTrue(
            "the catalog's English credit must not stand beside the Bangla one",
            compose.onAllNodesWithText("QPC Hafs", substring = true)
                .fetchSemanticsNodes().isEmpty(),
        )

        // Back from the credits is About again, not the hub: the credits are a
        // page of this sheet, and the page they opened from is where they
        // return (owner decision, 2.7).
        back()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(
                compose.activity.getString(SettingsR.string.about_group_content),
            ).fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodesWithTag("row-credits").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(
            compose.activity.getString(SettingsR.string.about_version_license, version),
        ).assertExists()
    }

    /** The reading, the chrome, Settings, and the About row at the hub's foot. */
    private fun openAbout() {
        val readingPage = compose.activity.getString(ReadingR.string.reading_page_description)
        compose.waitUntil(timeoutMillis = 90_000) {
            compose.onAllNodesWithContentDescription(readingPage).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithContentDescription(readingPage).onFirst().tapThePaper()
        // The sliders open the settings hub directly.
        val settings = compose.activity.getString(R.string.action_settings)
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithContentDescription(settings).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription(settings).performClick()
        val about = compose.activity.getString(SettingsR.string.settings_title_about)
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(about).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(about).performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("row-credits").fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * The credits, one page in. About is the version, the terms, and the way to
     * write to the maker; the page behind its row is where the sources' terms
     * are kept (owner decision, 2.7).
     */
    private fun openCredits() {
        compose.onNodeWithTag("row-credits").performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(
                compose.activity.getString(SettingsR.string.about_group_content),
            ).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * The phone's own Back, the way a reader leaves a page. The settings sheet
     * is its own window with its own back handling, so the press is the
     * system's global action, the way `AccessibilityTest` presses it: the
     * activity's dispatcher never sees an event while a sheet is up, and a
     * press through it closes the reading instead of stepping back inside the
     * sheet.
     */
    private fun back() {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        compose.waitForIdle()
    }
}
