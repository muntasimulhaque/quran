package io.github.muntasimulhaque.quran

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.UiLanguage
import io.github.muntasimulhaque.quran.feature.playback.R as PlaybackR
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import java.util.Locale

/**
 * The reciter chooser names the whole voice and the style it is recited in,
 * in the reader's own language.
 *
 * Both recordings are murattal, a fact the pack databases and the About
 * credits already carry. The chooser is where a reader decides who they will
 * hear, and "Husary" alone is the informal form the pill and the notification
 * keep; here the row says "Mahmoud Khalil Al-Husary" over "Murattal" and the
 * price (owner decision, 24.6). The chooser is the pill's listening panel,
 * the one place the voices are listed since the settings page that drew a
 * second copy left (owner decision, 2.6), so the catalog's names are read
 * where the reader meets them. The panel is opened on Al-Fatiha, whose
 * recitation ships in the app, so no download stands between the test and the
 * list.
 *
 * The phone is handed back as it was found, in a finally: every instrumented
 * class in a run shares one process and one set of settings.
 */
@RunWith(AndroidJUnit4::class)
class ReciterLabelsTest {

    val rule = createEmptyComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val review = ReviewState(context)

    private val library = object : ExternalResource() {
        override fun before() {
            review.save()
            PackStore(context).install("translation-saheeh-en")
            PackStore(context).install("translation-al-bayan-bn")
            runBlocking {
                SettingsStore(context).apply {
                    setTheme(AppTheme.Light)
                    setShowTranslation(true)
                    setWordByWord(false)
                    setTajweed(true)
                    setAyah(1)
                    setDailyAyah(false)
                }
            }
        }

        override fun after() {
            review.restore()
        }
    }

    @get:Rule
    val chain: TestRule = RuleChain.outerRule(library).around(rule)

    @Test
    fun theVoiceListNamesTheWholeVoiceAndItsStyle() {
        runBlocking { SettingsStore(context).setUiLanguage(UiLanguage.English.tag) }
        ActivityScenario.launch(MainActivity::class.java).use {
            openTheListeningPanel(englishWords)
            waitForText("Mahmoud Khalil Al-Husary")
            waitForText("Muhammad Siddiq Al-Minshawi")
            waitForText("Murattal")
            rule.onNodeWithText("Follow the reciter").assertExists()
            rule.onNodeWithTag("playback-follow").assertIsOn()
            rule.onNodeWithText("Surahs on this device", substring = true).assertDoesNotExist()
        }
    }

    @Test
    fun theVoiceListNamesTheWholeVoiceAndItsStyleInBangla() {
        runBlocking { SettingsStore(context).setUiLanguage(UiLanguage.Bangla.tag) }
        ActivityScenario.launch(MainActivity::class.java).use {
            openTheListeningPanel(banglaWords)
            waitForText("মাহমুদ খলিল আল-হুসারি")
            waitForText("মুহাম্মদ সিদ্দিক আল-মিনশাবি")
            waitForText("মুরাত্তাল")
        }
    }

    /** The app's own resources, read in the language the app is drawing. */
    private val englishWords by lazy { wordsFor("en") }
    private val banglaWords by lazy { wordsFor(UiLanguage.Bangla.tag) }

    private fun wordsFor(tag: String): android.content.res.Resources {
        val configuration = android.content.res.Configuration(context.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return context.createConfigurationContext(configuration).resources
    }

    /**
     * Opens the pill's listening panel on 1:1: the ayah's door, its Play, and
     * then the pill's own words. Al-Fatiha's recitation is in the app's
     * assets in Husary's voice, so Play raises a playing pill with no fetch,
     * and its words open the whole panel. The voices reach the pill a moment
     * after it rises, once the scope is known, so the words are tapped again
     * until the panel's first head shows, the way the review capture does.
     */
    private fun openTheListeningPanel(words: android.content.res.Resources) {
        waitForAReading(words)
        revealChrome(words)
        rule.onNodeWithTag("door-1:1").performClick()
        rule.onAllNodesWithText(words.getString(R.string.action_play)).onFirst().performClick()
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("playback-bar", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        Thread.sleep(1_500)
        val head = words.getString(PlaybackR.string.playback_reciter_label)
        repeat(3) {
            if (rule.onAllNodesWithText(head).fetchSemanticsNodes().isNotEmpty()) {
                return
            }
            rule.onNodeWithTag("playback-words").performClick()
            runCatching {
                rule.waitUntil(timeoutMillis = 5_000) {
                    rule.onAllNodesWithText(head).fetchSemanticsNodes().isNotEmpty()
                }
            }
        }
        rule.waitUntil(timeoutMillis = 15_000) {
            rule.onAllNodesWithText(head).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForAReading(words: android.content.res.Resources) {
        val page = words.getString(
            io.github.muntasimulhaque.quran.feature.reading.R.string.reading_page_description,
        )
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithContentDescription(page).fetchSemanticsNodes().isNotEmpty()
        }
        rule.waitForIdle()
    }

    /** A tap on the page's own margin, where no ayah or control reaches. */
    private fun revealChrome(words: android.content.res.Resources) {
        val page = words.getString(
            io.github.muntasimulhaque.quran.feature.reading.R.string.reading_page_description,
        )
        val settings = words.getString(R.string.action_settings)
        repeat(3) {
            if (rule.onAllNodesWithContentDescription(settings).fetchSemanticsNodes().isNotEmpty()) {
                return
            }
            rule.onAllNodesWithContentDescription(page).onFirst().performClick()
            rule.waitForIdle()
        }
        rule.waitUntil(timeoutMillis = 20_000) {
            rule.onAllNodesWithContentDescription(settings).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForText(text: String) {
        rule.waitUntil(timeoutMillis = 20_000) {
            rule.onAllNodesWithText(text, substring = true, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
