package io.github.muntasimulhaque.quran

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
 * A Save answers on the glass, in the same sentence a removal does.
 *
 * The page draws nothing for a save (owner decision, 17.7), and the sentence
 * used to be a screen reader's alone: a sighted reader tapped Save, the menu
 * closed, and nothing anywhere on the glass said whether the tap had done
 * anything. A removal has always said "Removed" with an Undo, so the two
 * halves of the one act answered two different ways (owner decision, 24.1).
 *
 * The Undo is the Save's own undo and not the row's removal. An ayah that
 * also carries a note is the case that tells the two apart: taking the Save
 * back must leave the words the reader wrote, because the note kept the ayah
 * in Saved on its own and only the mark the reader made is being taken back.
 */
@RunWith(AndroidJUnit4::class)
class SaveSentenceTest {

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
            // A clean row: no save and no note, so the tap below is the reader's
            // own and the Undo has somewhere to go back to.
            SavedStore(context).apply {
                unsave(AYAT_AL_KURSI)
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
            SettingsStore(context).setUiLanguage(UiLanguage.English.tag)
        }
    }

    @Test
    fun aSaveSaysSoAndItsUndoTakesTheMarkBack() {
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("door-2:255", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // The tap the reader makes, and the sentence it is owed.
        rule.onNodeWithTag("door-2:255").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Save").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Saved").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Saved").assertIsDisplayed()

        // The undo is the same one a removal offers, and it puts the mark back
        // where it was: the row is unmarked, so a door opened again offers Save.
        rule.onNodeWithText("Undo").assertIsDisplayed().performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Undo").fetchSemanticsNodes().isEmpty()
        }
        rule.onNodeWithTag("door-2:255").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Save").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Save").assertIsDisplayed()
    }

    /**
     * The Undo of a Save keeps the words written on the ayah.
     *
     * This is the case the two verbs differ in: Remove takes the note with the
     * row, and the Undo of a Save must not. A reader who wrote about an ayah
     * and then undid their own bookmark would lose the writing, which is the
     * one thing on that ayah the app did not make.
     */
    @Test
    fun theUndoOfASaveKeepsTheNoteWrittenOnTheAyah() {
        runBlocking {
            // A note keeps the ayah in Saved without ever pressing Save, so the
            // row is already here and unmarked.
            SavedStore(context).apply {
                setNote(AYAT_AL_KURSI, "A note the reader wrote")
                close()
            }
        }
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("door-2:255", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("door-2:255").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Save").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Undo").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Undo").fetchSemanticsNodes().isEmpty()
        }

        // The row is still in Saved, still unmarked, and still holds the words:
        // the mark went, the note stayed.
        val row = runBlocking {
            val store = SavedStore(context)
            store.load()
            val found = store.saved.value.firstOrNull { it.ayahNumber == AYAT_AL_KURSI }
            store.close()
            found
        }
        org.junit.Assert.assertEquals(
            "the Undo of a Save must not take the note with it",
            "A note the reader wrote",
            row?.note,
        )
        org.junit.Assert.assertFalse(
            "the Save the reader took back is no longer a mark",
            row?.marked == true,
        )
    }

    private companion object {
        /** 2:255 in the Quran's sequential numbering. */
        const val AYAT_AL_KURSI = 7 + 255
    }
}
