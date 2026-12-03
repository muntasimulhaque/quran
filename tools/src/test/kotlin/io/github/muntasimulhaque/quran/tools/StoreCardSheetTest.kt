package io.github.muntasimulhaque.quran.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.io.File

/**
 * The cards' words, palette, and geometry, held to the app and to the listing.
 *
 * The compositor can draw a card that is beautiful and says something the
 * store does not, or wears a color the theme does not, or asks a caption to
 * wrap further than its band allows. These are the cases a caption change has
 * to pass before it reaches `play-store/screenshots/`.
 */
class StoreCardSheetTest {

    @Test
    fun `every card copy is a real sentence`() {
        assertEquals(8, StoreCardSheet.cards.size)
        assertEquals(
            "no two cards share a headline",
            StoreCardSheet.cards.size,
            StoreCardSheet.cards.map { it.headline }.toSet().size,
        )
        for (card in StoreCardSheet.cards) {
            val headline = card.headline
            assertTrue("${card.frame} is blank", headline.isNotBlank())
            assertTrue("$headline is over eight words", headline.split(" ").size <= 8)
            assertTrue("$headline does not end a sentence", headline.trim().endsWith("."))
            assertFalse("$headline carries an em dash", headline.contains('\u2014'))
            assertFalse(
                "$headline carries a version",
                Regex("""\d+\.\d+""").containsMatchIn(headline),
            )
        }
        val promise = StoreCardSheet.cards.first().sub
        assertTrue("the first card carries the promise", promise != null)
        assertTrue("the promise is over six words", promise.orEmpty().split(" ").size <= 6)
        assertFalse("the promise carries an em dash", promise.orEmpty().contains('\u2014'))
        assertTrue(
            "only the first card carries a sub-line",
            StoreCardSheet.cards.drop(1).all { it.sub == null },
        )
    }

    @Test
    fun `the ten inch card fits its page`() {
        assertTrue("the ten inch page is wider than the card", StoreCardSheet.CardForm.Tablet10.fitOnly)
        assertFalse(StoreCardSheet.CardForm.Phone.fitOnly)
        assertFalse(StoreCardSheet.CardForm.Tablet7.fitOnly)
    }

    @Test
    fun `only the cards with a foot action fit their whole page`() {
        assertEquals(
            "a bleed would cut the pill or the share buttons",
            StoreCardSheet.fitted.sorted(),
            StoreCardSheet.cards.filter { !it.bleeds }.map { it.frame }.sorted(),
        )
        assertEquals(2, StoreCardSheet.fitted.size)
    }

    @Test
    fun `every card describes itself for a reader who cannot see it`() {
        for (card in StoreCardSheet.cards) {
            val alt = card.alt
            assertTrue("${card.frame} has no alt text", alt.isNotBlank())
            assertTrue(
                "${card.frame}'s alt text is over 140 characters: ${alt.length}",
                alt.length <= 140,
            )
            assertFalse(
                "${card.frame}'s alt text introduces the picture",
                alt.startsWith("image of") || alt.startsWith("photo of"),
            )
            assertFalse("${card.frame}'s alt text carries an em dash", alt.contains('\u2014'))
        }
        assertEquals(
            "no two cards share an alt text",
            StoreCardSheet.cards.size,
            StoreCardSheet.cards.map { it.alt }.toSet().size,
        )
    }

    @Test
    fun `the card copy matches the listing`() {
        val listing = File(repositoryRoot(), "play-store/listing.md").readText()
        for (card in StoreCardSheet.cards) {
            assertTrue(
                "the listing does not say \"${card.headline}\"",
                listing.contains(card.headline),
            )
            card.sub?.let { sub ->
                assertTrue("the listing does not say \"$sub\"", listing.contains(sub))
            }
            assertTrue(
                "the listing does not describe ${card.frame} as \"${card.alt}\"",
                listing.contains(card.alt),
            )
        }
    }

    @Test
    fun `the card palette lives in the theme`() {
        val theme = File(
            repositoryRoot(),
            "ui-kit/src/main/kotlin/io/github/muntasimulhaque/quran/ui/theme/Color.kt",
        ).readText()
        for (face in StoreCardSheet.faces) {
            for (color in face.colors) {
                val literal = String.format("Color(0x%08X)", color.toLong() and 0xFFFFFFFFL)
                assertTrue(
                    "${face.name} wears $literal and the theme does not",
                    theme.contains(literal),
                )
            }
        }
    }

    @Test
    fun `the card geometry fits every canvas`() {
        val type = StoreCardPaint.typefaces(repositoryRoot())
        for (layout in StoreCardSheet.layouts) {
            val form = layout.form
            val display = type.display.deriveFont(Font.PLAIN, layout.displaySize.toFloat())
            val label = type.label.deriveFont(Font.PLAIN, layout.labelSize.toFloat())
            for (card in StoreCardSheet.cards) {
                val lines = StoreCardPaint.wrap(card.headline, display, layout.textWidth.toDouble())
                assertEquals(
                    "${card.headline} does not stand on one line on $form",
                    1,
                    lines.size,
                )
                for (line in lines) {
                    assertTrue(
                        "\"$line\" is wider than ${layout.textWidth}",
                        line.width(display) <= layout.textWidth + 1,
                    )
                }
                card.sub?.let { sub ->
                    val subLines = StoreCardPaint.wrap(sub, label, layout.textWidth.toDouble())
                    assertEquals("the sub-line is one line on $form", 1, subLines.size)
                }
            }
            assertTrue(
                "the headline band touches the sub-line on $form",
                layout.displayTop + layout.displayHeight <= layout.labelTop,
            )
            assertTrue(
                "the sub-line touches the rule on $form",
                layout.labelTop + layout.labelHeight <= layout.ruleY,
            )
            assertTrue(
                "the rule touches the frame on $form",
                layout.ruleY + layout.ruleHeight <= layout.frame.y - layout.pad - layout.stroke,
            )
            for (card in StoreCardSheet.cards) {
                val page = StoreCardPaint.frameOf(
                    layout = layout,
                    pageWidth = form.captureWidth,
                    pageHeight = form.captureHeight - StoreCardSheet.statusBarCrop,
                    bleeds = card.bleeds && !form.fitOnly,
                )
                val bleeds = card.bleeds && !form.fitOnly
                assertTrue(
                    "${card.frame} does not fill the card's width on $form",
                    page.width >= form.width * if (bleeds) 0.9 else 0.78,
                )
                if (bleeds) {
                    assertTrue(
                        "${card.frame} does not run past the card's foot on $form",
                        page.y + page.height > form.height,
                    )
                } else {
                    assertTrue(
                        "${card.frame} does not end above the card's foot on $form",
                        page.y + page.height <= form.height - StoreCardSheet.fitMargin &&
                            page.y + page.height >= form.height * 0.9,
                    )
                }
                val pageAspect = page.width.toDouble() / page.height
                val captureAspect = form.captureWidth.toDouble() /
                    (form.captureHeight - StoreCardSheet.statusBarCrop)
                assertTrue(
                    "the page is stretched on $form: $pageAspect against $captureAspect",
                    kotlin.math.abs(pageAspect - captureAspect) < 0.001,
                )
                val outline = StoreCardPaint.outlineBounds(page, layout)
                val sideRoom = if (bleeds) 36 else 110
                assertTrue(
                    "the outline leaves too much paper at the side on $form: $outline",
                    outline.x <= sideRoom && outline.maxX >= form.width - sideRoom,
                )
                if (bleeds) {
                    assertTrue(
                        "the outline stops above the card's foot on $form",
                        outline.maxY >= form.height,
                    )
                } else {
                    assertTrue(
                        "the fitted outline leaves the canvas on $form: $outline",
                        outline.maxY <= form.height,
                    )
                }
            }
            assertTrue(
                "the status bar crop is taller than the capture on $form",
                StoreCardSheet.statusBarCrop < form.captureHeight,
            )
        }
    }

    private fun String.width(font: Font): Float =
        java.awt.font.TextLayout(this, font, StoreCardPaint.context).advance
}

/**
 * The repository the tests read from: the nearest ancestor of the working
 * directory that carries `settings.gradle.kts`. A test task runs from its
 * module's directory, so the answer is never the working directory itself.
 */
internal fun repositoryRoot(): File {
    var directory: File? = File(System.getProperty("user.dir")).canonicalFile
    while (directory != null) {
        if (File(directory, "settings.gradle.kts").isFile) return directory
        directory = directory.parentFile
    }
    throw IllegalStateException(
        "no settings.gradle.kts above ${System.getProperty("user.dir")}",
    )
}
