package io.github.muntasimulhaque.quran

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.UiLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The one gesture the words' aid asks for is taught on the reading, once.
 *
 * The word sheet opens by pressing and holding a word. Nothing on the reading
 * said so: the words' own settings page teaches the gesture, and a reader who
 * never opens that page owns the aid and does not know how to use it. The
 * reading says it once, in the surah head's slot, when the words are on the
 * device and the reader has never held one, and the hold itself is the answer
 * (owner decision, 24.2).
 *
 * A store from before this build keeps the gesture as taught, so a reader who
 * already knows it is never told, and the sentence is not a second Add door:
 * it answers no tap and leaves on its own.
 */
@RunWith(AndroidJUnit4::class)
class WordHoldHintTest {

    @get:Rule
    val rule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun prepare() {
        LanguagePreference(context).set("en")
        runBlocking {
            PackStore(context).install("words-en")
            SettingsStore(context).apply {
                setUiLanguage(UiLanguage.English.tag)
                setAyah(1)
                setShowTranslation(true)
                setWordByWord(true)
                // A fresh install's seed: the gesture stands untaught.
                setWordHoldTaught(false)
            }
        }
        Thread.sleep(500)
    }

    @After
    fun cleanUp() {
        runBlocking {
            SettingsStore(context).apply {
                setWordHoldTaught(true)
                setWordByWord(false)
            }
        }
    }

    @Test
    fun theHeadTeachesTheHoldAndTheFirstHoldTakesTheSentenceAway() {
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("surah-word-hold", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The sentence is on the head, and the invitation to the words is not:
        // the aid is on the device, so the head teaches instead of asking.
        assertTrue(
            "the head must teach the gesture while it is untaught",
            rule.onAllNodesWithTag("surah-add-words", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty(),
        )

        // The hold the sentence asks for, on the first ayah's own line. The
        // page's own helper holds the first word where it is drawn, so this
        // test never spells a coordinate of its own (owner decision, 19.1).
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("\u0628\u0650\u0633\u06e1\u0645\u0650", substring = true, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText("\u0628\u0650\u0633\u06e1\u0645\u0650", substring = true, useUnmergedTree = true)
            .onFirst()
            .holdTheFirstWord()

        // The sheet is the answer, and the sentence leaves for good: the store
        // says so, and the head that taught it draws it no more.
        rule.waitUntil(timeoutMillis = 30_000) {
            runBlocking {
                SettingsStore(context).settings.first().wordHoldTaught
            }
        }
        assertFalse(
            "the gesture is taught once, and the hold is the answer",
            runBlocking { SettingsStore(context).settings.first().wordHoldTaught.not() },
        )
    }

    private companion object {
        /** The first word of Al-Fatiha, the only line the reading opens on. */
        const val FIRST_WORD = "\u0628\u0650\u0633\u0652\u0645\u0650"
    }
}