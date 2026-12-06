package io.github.muntasimulhaque.quran

import android.content.Context
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SavedStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.UiLanguage
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A saved ayah says so where the tap that made it lives.
 *
 * The reading used to draw the app's filled bookmark beside a saved ayah's
 * number. The mark answered no touch, and it was the third place for one
 * fact: Browse's Saved sheet lists the ayah, and this ayah's own menu says
 * the keep on the row that made it. So the page draws nothing for a save and
 * the menu's row wears the state in its own word, while the verse goes on
 * saying the keep to a screen reader, because the reader who cannot see a
 * lit row is the one who needed the mark most (owner decision, 17.7).
 *
 * This test saves 2:255 before the reading starts, reads the page back, and
 * then takes the keep away from the row that says it, so the word, the state
 * and the tap are all measured on the glass.
 */
@RunWith(AndroidJUnit4::class)
class ReadingSavedStateTest {

    @get:Rule
    val rule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun prepare() {
        LanguagePreference(context).set("en")
        runBlocking {
            SettingsStore(context).apply {
                setUiLanguage(UiLanguage.English.tag)
                setAyah(AYAT_AL_KURSI)
                setShowTranslation(true)
                setWordByWord(false)
            }
            SavedStore(context).apply {
                toggle(AYAT_AL_KURSI)
                close()
            }
        }
        Thread.sleep(300)
    }

    @After
    fun cleanUp() {
        runBlocking {
            SavedStore(context).apply {
                unsave(AYAT_AL_KURSI)
                close()
            }
        }
    }

    @Test
    fun theVerseSpeaksTheSaveAndTheSameActionTakesItBack() {
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("action-save-2:255", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The verse speaks the keep, so a reader who cannot see the action's
        // lit mark learns it while reading (owner decision, 2.1).
        rule.onNode(
            hasTestTag("ayah-2:255") and
                SemanticsMatcher("saved in the verse's state") { node ->
                    node.config.getOrNull(SemanticsProperties.StateDescription)
                        ?.contains("Saved") == true
                },
        ).assertExists()
        // The action that made the keep is the one that takes it away, and the
        // sentence says which.
        tapSave()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Removed").fetchSemanticsNodes().isNotEmpty()
        }
        tapSave()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Saved").fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** The verse's Save action, the way a finger taps it. */
    private fun tapSave() {
        rule.onNodeWithTag("action-save-2:255", useUnmergedTree = true)
            .performScrollTo()
            .performClick()
    }

    private companion object {
        /** 2:255 in the Quran's sequential numbering. */
        const val AYAT_AL_KURSI = 7 + 255
    }
}
