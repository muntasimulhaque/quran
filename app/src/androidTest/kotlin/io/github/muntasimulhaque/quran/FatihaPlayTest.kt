package io.github.muntasimulhaque.quran

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.data.AppSettings
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.PackCatalog
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.PlaybackPositionStore
import io.github.muntasimulhaque.quran.data.RecitationStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.feature.reading.R as ReadingR
import io.github.muntasimulhaque.quran.playback.PlaybackService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith

/**
 * The reader's own door to Al-Fatiha: the ayah menu's Play on 1:1 starts the
 * bundled audio with no download offer. The file stays in the app's assets,
 * so there is nothing to fetch and nothing to ask.
 */
@RunWith(AndroidJUnit4::class)
class FatihaPlayTest {

    private val compose = createAndroidComposeRule<MainActivity>()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var original: AppSettings = AppSettings()

    /**
     * A reading on 1:1 in Husary's voice, with neither timing pack on the
     * device and no downloaded audio, which is the first open the app gives a
     * fresh install. Husary's timing pack and his Fatiha set must come back
     * from the build's own assets.
     */
    private val library = object : ExternalResource() {
        override fun before() {
            original = runBlocking { SettingsStore(context).settings.first() }
            LanguagePreference(context).set("en")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                InstrumentationRegistry.getInstrumentation().uiAutomation
                    .grantRuntimePermission(
                        context.packageName,
                        Manifest.permission.POST_NOTIFICATIONS,
                    )
            }
            runBlocking {
                SettingsStore(context).apply {
                    setUiLanguage("en")
                    setAyah(1)
                    setTranslationPacks(emptySet())
                    setTafsirPacks(emptySet())
                    setShowTranslation(true)
                    setWordByWord(false)
                    setRecitation("husary")
                }
                PackStore(context).apply {
                    remove("reciter-husary")
                    remove("reciter-minshawi")
                }
                RecitationStore(context).apply {
                    removeAll("husary")
                    removeAll("minshawyMurattal")
                }
                PlaybackPositionStore(context).clear()
            }
        }
    }

    @get:Rule
    val rule: TestRule = RuleChain.outerRule(library).around(compose)

    @Test
    fun playOnTheFirstAyahStartsWithNoFetch() {
        val readingPage = compose.activity.getString(ReadingR.string.reading_page_description)
        compose.waitUntil(timeoutMillis = 90_000) {
            compose.onAllNodesWithContentDescription(readingPage).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("door-1:1").performClick()
        val play = compose.activity.getString(R.string.action_play)
        compose.waitUntil(timeoutMillis = 60_000) {
            compose.onAllNodesWithText(play).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(play).performClick()
        compose.waitUntil(timeoutMillis = 60_000) {
            compose.onAllNodesWithTag("playback-bar").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            "Al-Fatiha is bundled, so Play must fetch nothing",
            compose.onAllNodesWithTag("listen-fetch-bar").fetchSemanticsNodes().isEmpty(),
        )
        // Give a delayed fetch a chance to appear before the assertion stands.
        Thread.sleep(1_000)
        assertTrue(
            "the fetch must stay away after the audio starts",
            compose.onAllNodesWithTag("listen-fetch-bar").fetchSemanticsNodes().isEmpty(),
        )
    }

    /**
     * The reader's own round: an ayah playing in Husary, then another
     * voice chosen on the playing pill. Every voice's timings ship in the
     * app, but Al-Fatiha's audio rides in the default voice alone, so the
     * switch fetches the voice's Al-Fatiha at once, the same fetch every
     * other surah makes, with no second tap (owner decision, 1.8,
     * overriding the offer 22.2 described). The X then stops the transfer
     * itself.
     */
    @Test
    fun switchingVoicesMidPlayFetchesTheVoiceItsAlFatiha() {
        val readingPage = compose.activity.getString(ReadingR.string.reading_page_description)
        compose.waitUntil(timeoutMillis = 90_000) {
            compose.onAllNodesWithContentDescription(readingPage).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("door-1:1").performClick()
        val play = compose.activity.getString(R.string.action_play)
        compose.waitUntil(timeoutMillis = 60_000) {
            compose.onAllNodesWithText(play).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(play).performClick()
        compose.waitUntil(timeoutMillis = 60_000) {
            compose.onAllNodesWithTag("playback-bar").fetchSemanticsNodes().isNotEmpty()
        }
        // The other voice, named by the catalog and not by a literal: a
        // voice's name is content, and this leg must not carry its own copy.
        val pack = PackCatalog.load(context)
            .get(ContentDatabase.reciterPack("minshawi"))
        val voice = pack?.name.orEmpty()
        // The chooser draws the whole name, which is what this leg taps; the
        // short name the pill keeps is not on this row (owner decision, 24.6).
        val voiceLabel = pack?.nameFull?.takeIf { it.isNotBlank() } ?: voice
        assertTrue("the catalog must name the second voice", voice.isNotEmpty())
        compose.onNodeWithTag("playback-words").performClick()
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithText(voiceLabel).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithText(voiceLabel).onFirst().performClick()
        // The voice's timings are here but its Al-Fatiha is not, so the choice
        // fetches it with no second tap: the bar is the transfer, with its
        // line (owner decision, 1.8).
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithTag("listen-fetch-bar").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("download-line").assertExists()
        // The X stops the transfer itself, and the bar goes with it.
        val cancel = compose.activity.getString(
            io.github.muntasimulhaque.quran.feature.playback.R.string.playback_cancel_download,
        )
        compose.onNodeWithContentDescription(cancel).performClick()
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithTag("listen-fetch-bar").fetchSemanticsNodes().isEmpty()
        }
    }

    @After
    fun handTheAppBack() {
        context.stopService(Intent(context, PlaybackService::class.java))
        runBlocking {
            SettingsStore(context).apply {
                setAyah(original.ayah)
                setRecitation(original.recitation)
                setTranslationPacks(original.translationPacks)
                setTafsirPacks(original.tafsirPacks)
                setShowTranslation(original.showTranslation)
                setWordByWord(original.wordByWord)
                original.uiLanguage?.let { setUiLanguage(it) }
            }
            PlaybackPositionStore(context).clear()
        }
    }
}
