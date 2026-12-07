package io.github.muntasimulhaque.quran

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.UiLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The ayah's door is taught on the reading, once.
 *
 * The number at the verse's head opens the ayah's actions, and three releases
 * of shape taught it without reaching a reader who had not met the pill. The
 * reading now says it, under the number of the ayah the reader is on, and
 * opening one door is the answer (owner decision, 2.2).
 */
@RunWith(AndroidJUnit4::class)
class DoorHintTest {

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
                setDoorTaught(false)
            }
        }
        Thread.sleep(500)
    }

    @After
    fun cleanUp() {
        runBlocking { SettingsStore(context).setDoorTaught(true) }
    }

    @Test
    fun theDoorTeachesItsActionsAndTheFirstDoorTakesTheSentenceAway() {
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        rule.waitUntil(timeoutMillis = 60_000) {
            rule.onAllNodesWithTag("door-teach", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The door the sentence stands under is the first ayah's own.
        rule.onNodeWithTag("door-1:1").performClick()
        // The menu is the answer, and the sentence leaves for good.
        rule.waitUntil(timeoutMillis = 30_000) {
            runBlocking { SettingsStore(context).settings.first().doorTaught }
        }
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithTag("door-teach", useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty()
        }
        assertTrue(
            "the door is taught once, and opening one is the answer",
            runBlocking { SettingsStore(context).settings.first().doorTaught },
        )
    }
}
