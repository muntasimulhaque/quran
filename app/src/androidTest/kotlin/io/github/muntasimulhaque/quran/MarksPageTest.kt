package io.github.muntasimulhaque.quran

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import io.github.muntasimulhaque.quran.core.PageMark
import io.github.muntasimulhaque.quran.core.PageMarkGroup
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.ui.settings.MarksPage
import io.github.muntasimulhaque.quran.ui.theme.QuranTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * The marks page names every sign the print carries, under its own group, and
 * closes with the sentence that leaves the print's rare notes to a teacher.
 *
 * The page is a lazy list, so only what stands near the glass is composed: a
 * group is read at its own place, after the test has scrolled the group's head
 * into view, rather than in one pass over a page that no longer exists whole
 * in the tree. The frame is kept beside the test, like the legend's, so a
 * change to the page can be looked at without a store card.
 */
class MarksPageTest {

    @get:Rule
    val compose = createComposeRule()

    private val groups = listOf(
        PageMarkGroup.PLACES to listOf("End of ayah", "Quarter hizb", "Sajdah"),
        PageMarkGroup.STOPS to listOf(
            "Stop",
            "Do not stop",
            "Either",
            "Better to carry on",
            "Better to stop",
            "One of the pair",
        ),
        PageMarkGroup.PAUSE to listOf("Saktah"),
    )

    @Test
    fun everyMarkIsNamedUnderItsGroup() {
        compose.setContent {
            QuranTheme(theme = AppTheme.Light) {
                MarksPage(ayahs = { emptyList() })
            }
        }
        compose.waitForIdle()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("End of ayah", substring = true))
        for ((group, names) in groups) {
            compose.onNode(hasScrollAction())
                .performScrollToNode(hasTestTag("marks-group-${group.name}"))
            compose.waitForIdle()
            for (name in names) {
                assertTrue(
                    "$name is not named under ${group.name}",
                    compose.onAllNodesWithText(name, substring = true)
                        .fetchSemanticsNodes().isNotEmpty(),
                )
            }
        }
        compose.onNode(hasScrollAction())
            .performScrollToNode(hasText("A few other small marks", substring = true))
        compose.waitForIdle()
        assertTrue(
            "the closing sentence is not on the page",
            compose.onAllNodesWithText("A few other small marks", substring = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
    }

    @Test
    fun thePageKeepsItsOwnFrame() {
        compose.setContent {
            QuranTheme(theme = AppTheme.Light) {
                MarksPage(ayahs = { emptyList() })
            }
        }
        compose.waitForIdle()
        keep("11-marks-page-top", compose.onRoot().captureToImage().asAndroidBitmap())
    }

    /** The page's own frame, beside the test and never in the store set. */
    private fun keep(name: String, bitmap: Bitmap) {
        val directory = File(
            InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null),
            "shots",
        ).apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    /** Every mark the page names, so a new one without a group fails here. */
    @Test
    fun everyMarkHasAGroupOnThePage() {
        val named = groups.flatMap { it.second }
        assertTrue(
            "the test names ${named.size} marks, the page has ${PageMark.entries.size}",
            named.size == PageMark.entries.size,
        )
    }
}
