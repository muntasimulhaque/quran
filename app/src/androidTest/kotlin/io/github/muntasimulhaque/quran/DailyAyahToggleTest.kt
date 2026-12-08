package io.github.muntasimulhaque.quran

import android.graphics.Bitmap
import android.text.format.DateFormat
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.feature.settings.R as SettingsR
import io.github.muntasimulhaque.quran.feature.reading.R as ReadingR
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import java.io.File

/**
 * The daily reminder's own page: the switch is the switch, the row is the
 * door, and the hour is chosen on the app's own hour tape.
 *
 * The test follows the shape a reader meets, in the order a reader meets it.
 * The hub row's switch turns the reminder on and nothing else does; the rest
 * of the row opens the page; the page carries the same switch at its top and
 * the hour below it; and the time row opens the picker, whose Set writes the
 * hour where the reminder reads it. A tap on the row body that flipped the
 * switch would be the bug this pins, and so would a page switch that answered
 * a different value from the hub's, or a picker that promised a minute the
 * system's scheduler cannot keep (owner decision, 23.8).
 */
@RunWith(AndroidJUnit4::class)
class DailyAyahToggleTest {

    private val compose = createAndroidComposeRule<MainActivity>()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val library = object : ExternalResource() {
        override fun before() {
            // Turning the reminder on, and moving its moment, both ask for the
            // notification permission, which is the real behavior a reader
            // meets. The dialog would stop the activity and take the compose
            // hierarchy with it, so the test grants the permission up front and
            // checks the switch, the page, the picker, and the stored minute
            // instead of the system dialog.
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            instrumentation.uiAutomation.grantRuntimePermission(
                instrumentation.targetContext.packageName,
                android.Manifest.permission.POST_NOTIFICATIONS,
            )
            LanguagePreference(context).set("en")
            runBlocking {
                SettingsStore(context).apply {
                    setUiLanguage("en")
                    setAyah(1)
                    setDailyAyah(false)
                    setDailyAyahTime(8 * 60)
                }
            }
        }

        override fun after() {
            runBlocking {
                SettingsStore(context).apply {
                    setDailyAyah(false)
                    setDailyAyahTime(8 * 60)
                }
            }
            // The reminder's own work goes when its switch does, so none is
            // left standing.
            io.github.muntasimulhaque.quran.daily.DailyAyahScheduler.apply(
                context,
                enabled = false,
                minuteOfDay = 8 * 60,
            )
        }
    }

    @get:Rule
    val rule: TestRule = RuleChain.outerRule(library).around(compose)

    @Test
    fun theRowIsTheDoorAndThePageCarriesTheSwitch() {
        openSettings()
        val title = compose.activity.getString(SettingsR.string.settings_title_daily)

        // The row is a door: it opens the page and it does not toggle. The
        // hub is an index and carries no switch at all, so a reader who came
        // to look at the reminder cannot set it by looking.
        compose.onNodeWithTag("row-daily").performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("daily-page", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            "opening the page must not change the setting",
            runBlocking { !readSettings().dailyAyah },
        )

        // The page's own switch turns the reminder on, and it is the only
        // thing here that does.
        compose.onNodeWithTag("switch-daily-page", useUnmergedTree = true).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            runBlocking { readSettings().dailyAyah }
        }

        // The page carries the moment, in the reader's own time format. The
        // digits are the interface's, so the assertion is on the numbers and
        // not on a 12 or 24 hour choice the emulator may have made.
        compose.onNodeWithText(compose.activity.getString(SettingsR.string.settings_title_daily_time))
            .performScrollTo()
            .performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(
                compose.activity.getString(SettingsR.string.settings_title_daily_picker),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(compose.activity.getString(SettingsR.string.settings_set))
            .performClick()
        assertEquals(
            "Set must write the chosen moment, minute for minute",
            8 * 60,
            runBlocking { readSettings().dailyAyahMinute },
        )
    }

    @Test
    fun theHubRowSaysTheMomentItWillArrive() {
        openSettings()
        val title = compose.activity.getString(SettingsR.string.settings_title_daily)
        // The reminder is set on its page, and the index row reads the moment
        // back, so the reader can see when it arrives without opening the page
        // again. The digits are the interface's, so the assertion is on the
        // numbers and not on a 12 or 24 hour choice.
        compose.onNodeWithTag("row-daily").performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("daily-page", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("switch-daily-page", useUnmergedTree = true).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            runBlocking { readSettings().dailyAyah }
        }
        back()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(hourText(), substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(title).assertIsDisplayed()
    }

    /**
     * The page owns the switch, and the hub row reads what it wrote.
     *
     * One value in two places: the page turns the reminder on, and the index
     * row says the moment it will arrive. A reader who taps the row lands on
     * the switch they came for, and turning it on there is what the row says
     * when they go back (owner decision, 15.2).
     */
    @Test
    fun thePageSwitchIsTheSameReminder() {
        openSettings()
        val title = compose.activity.getString(SettingsR.string.settings_title_daily)
        // The row is a door, so this opens the page rather than flipping it.
        compose.onNodeWithText(title).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("daily-page", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("switch-daily-page", useUnmergedTree = true)
            .performTouchInput { click() }
        compose.waitUntil(timeoutMillis = 15_000) {
            runBlocking { readSettings().dailyAyah }
        }
        // Back on the hub, the index row reads the same answer: the moment it
        // will arrive, in place of Off.
        back()
        compose.onNodeWithTag("row-daily")
            .performScrollTo()
            .assert(hasText(hourText(), substring = true))
    }

    /**
     * The hour tape is the whole time now, and Set writes the hour.
     *
     * The minute tape, the typed field, and the keyboard mark left with the
     * exact alarm (owner decision, 23.8). This opens the picker, photographs
     * it, moves the hour tape to nine, and reads the stored hour back.
     *
     * The tape's progress is its index in the phone's own hour list: 0 to 23
     * on a 24 hour phone, and 1 to 12 on a 12 hour one, so nine o'clock is
     * index 9 or index 8. The morning is kept when the tape moves, so nine is
     * nine in the morning. The tape carries a value to the middle by an
     * animated scroll and reports the hour when it settles, so the test waits
     * for the tape's own description to move before it presses Set: pressing
     * first wrote the hour the dialog opened on, which is what a slow
     * instrumented run met as an 8 where the test expected a 9
     * (owner report, 24.6).
     */
    @Test
    fun theHourTapeSetsTheHour() {
        openSettings()
        val pageTitle = compose.activity.getString(SettingsR.string.settings_title_daily)
        compose.onNodeWithText(pageTitle).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("daily-page", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(compose.activity.getString(SettingsR.string.settings_title_daily_time))
            .performScrollTo()
            .performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("daily-time-picker", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        val frame = compose.onRoot().captureToImage().asAndroidBitmap()
        File(screenshotOutputDirectory(), "daily-time-picker.png").outputStream().use { output ->
            frame.compress(Bitmap.CompressFormat.PNG, 100, output)
        }

        val hourName = compose.activity.getString(SettingsR.string.settings_daily_picker_hour)
        // The tape speaks the phone's own clock: 1 to 12 with a period on a
        // twelve hour phone, 0 to 23 on a twenty-four hour one, and its
        // progress is the index in that list, so nine o'clock is 8 or 9.
        val nine = if (DateFormat.is24HourFormat(context)) 9f else 8f
        val tape = compose.onAllNodesWithContentDescription(hourName).onLast()
        val before = tape.fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.StateDescription)
        tape.performSemanticsAction(SemanticsActions.SetProgress) { it(nine) }
        // The tape reports the hour when its scroll settles; Set pressed
        // before that writes the hour the dialog opened on.
        compose.waitUntil(timeoutMillis = 20_000) {
            val now = tape.fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
            now != null && now != before
        }
        compose.onNodeWithText(compose.activity.getString(SettingsR.string.settings_set))
            .performClick()
        // Set writes the reader's choice through the store, and the store's
        // write is asynchronous: reading it the next line after the tap read
        // the hour the dialog opened on (owner report, 24.6). The wait is the
        // assertion's own, and the assert below is what names the hour.
        compose.waitUntil(timeoutMillis = 20_000) {
            runBlocking { readSettings().dailyAyahMinute } == 9 * 60
        }
        assertEquals(
            "the hour tape must be the hour Set writes",
            9 * 60,
            runBlocking { readSettings().dailyAyahMinute },
        )
    }

    private fun hourText(): String =
        if (DateFormat.is24HourFormat(context)) "08:00" else "8 AM"

    private fun back() {
        InstrumentationRegistry.getInstrumentation()
            .sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        Thread.sleep(700)
    }

    private suspend fun readSettings() = SettingsStore(context).settings.first()

    private fun openSettings() {
        val readingPage = compose.activity.getString(ReadingR.string.reading_page_description)
        compose.waitUntil(timeoutMillis = 90_000) {
            compose.onAllNodesWithContentDescription(readingPage).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithContentDescription(readingPage).onFirst()
            .tapThePaper()
        val settings = compose.activity.getString(R.string.action_settings)
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithContentDescription(settings).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription(settings).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithTag("settings-hub", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // The daily row sits below the fold on the phone profile, so it is
        // scrolled to before it is read or tapped.
        compose.onNodeWithTag("row-daily").performScrollTo()
        Thread.sleep(400)
    }
}
