package io.github.muntasimulhaque.quran

import android.content.Context
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.UiLanguage
import io.github.muntasimulhaque.quran.ui.theme.Space
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The ayah's reference and its row of actions, measured on the glass.
 *
 * The number was the ayah's door from 16.7, on the app's quiet pill inside a
 * 48 dp target, with the app's chevron beside it. The actions stand in a row
 * under the verse now, so the number is bare type again and answers no tap
 * (owner decision, 2.1): a shape around a number that opens nothing would be a
 * button that lies. The row takes the card's content line, one wash inset
 * inside the card's own edge, where the pill's shape used to stand, and its
 * first control begins on the line the reference's digits lead.
 */
@RunWith(AndroidJUnit4::class)
class AyahReferenceTest {

    @get:Rule
    val rule = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun prepare() {
        LanguagePreference(context).set("en")
        runBlocking {
            SettingsStore(context).apply {
                setUiLanguage(UiLanguage.English.tag)
                setAyah(1)
                setShowTranslation(true)
                setWordByWord(false)
            }
        }
        Thread.sleep(300)
    }

    @Test
    fun theReferenceIsBareTypeAndTheRowStandsOnTheContentLine() {
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("ayah-1:1", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The number is a label and not a control: no shape, no turn, and
        // nothing that answers a tap (owner decision, 2.1).
        rule.onAllNodesWithTag("door-flash", useUnmergedTree = true).fetchSemanticsNodes()
            .forEach { error("the reference wears no pill") }
        rule.onAllNodesWithTag("door-chevron", useUnmergedTree = true).fetchSemanticsNodes()
            .forEach { error("the reference wears no turn") }
        val reference = rule.onNodeWithTag("ayah-reference-1:1", useUnmergedTree = true)
            .assert(
                SemanticsMatcher("no click") { node ->
                    node.config.getOrNull(SemanticsActions.OnClick) == null
                },
            )
            .getUnclippedBoundsInRoot()
        assertTrue(
            "the reference is one line of type",
            (reference.bottom - reference.top).value < 48f,
        )
        // The row stands on the card's content line, one wash inset inside the
        // card's edge, under the verse.
        val block = rule.onNodeWithTag("ayah-1:1", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val play = rule.onNodeWithTag("action-play-1:1", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals(
            "the row begins where the card's content begins",
            Space.WashInset.value,
            (play.left - block.left).value,
            1f,
        )
        assertTrue("the row stands under the reference", play.top.value >= reference.bottom.value)
    }
}
