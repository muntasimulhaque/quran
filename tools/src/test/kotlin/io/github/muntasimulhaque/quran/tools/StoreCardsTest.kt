package io.github.muntasimulhaque.quran.tools

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.nio.file.Files
import javax.imageio.ImageIO

/**
 * The compositor at its edges: the store's exact sizes, a frame that is
 * absent, a frame of the wrong size, and a committed set that has fallen
 * behind the source.
 *
 * The frames here are solid rectangles, not the app: this class proves the
 * command's contract, and `StoreCardSheetTest` proves the drawing. The real
 * captures are the release's own, and `storecards --check` reads them.
 */
class StoreCardsTest {

    private val root = Files.createTempDirectory("store-cards").toFile()

    @Before
    fun prepareTheStore() {
        val fonts = File(root, "content-assets/src/main/res/font")
        fonts.mkdirs()
        for (name in TYPEFACES) {
            File(repositoryRoot(), "content-assets/src/main/res/font/$name")
                .copyTo(File(fonts, name), overwrite = true)
        }
        for (layout in StoreCardSheet.layouts) {
            val folder = File(root, "play-store/frames/${layout.form.folder}")
            for (card in StoreCardSheet.cards) {
                write(folder, card.frame, layout.form.captureWidth, layout.form.captureHeight)
            }
        }
    }

    @After
    fun removeTheStore() {
        root.deleteRecursively()
    }

    @Test
    fun `the cards render at the stores exact sizes`() {
        assertEquals(0, run(checkOnly = false).first)
        for (layout in StoreCardSheet.layouts) {
            for (card in StoreCardSheet.cards) {
                val file = File(root, "play-store/screenshots/${layout.form.folder}/${card.frame}.png")
                assertTrue("${file.path} is missing", file.isFile)
                val image = ImageIO.read(file)
                assertEquals(layout.form.width, image.width)
                assertEquals(layout.form.height, image.height)
                assertFalse("${file.path} carries alpha", image.colorModel.hasAlpha())
                assertEquals(
                    "${file.path} does not stand on its face's ground",
                    StoreCardSheet.faceOf(card).ground and 0xFFFFFF,
                    image.getRGB(0, 0) and 0xFFFFFF,
                )
            }
        }
    }

    @Test
    fun `a missing frame fails by name`() {
        assertTrue(File(root, "play-store/frames/phone/04-search.png").delete())
        val (exit, output) = run(checkOnly = false)
        assertEquals(1, exit)
        assertTrue(output, output.contains("play-store/frames/phone"))
        assertTrue(output, output.contains("04-search.png"))
    }

    @Test
    fun `a wrong sized frame is refused`() {
        write(File(root, "play-store/frames/tablet7"), "04-search", 999, 999)
        val (exit, output) = run(checkOnly = false)
        assertEquals(1, exit)
        assertTrue(output, output.contains("999x999"))
        assertTrue(output, output.contains("expected 1200x1920"))
    }

    @Test
    fun `check names a stale card`() {
        assertEquals(0, run(checkOnly = false).first)
        assertEquals(0, run(checkOnly = true).first)
        val card = File(root, "play-store/screenshots/tablet10/08-share-card.png")
        assertTrue(card.delete())
        val (exit, output) = run(checkOnly = true)
        assertEquals(1, exit)
        assertTrue(
            output,
            output.contains("play-store/screenshots/tablet10/08-share-card.png"),
        )
    }

    @Test
    fun `check names an edited card`() {
        assertEquals(0, run(checkOnly = false).first)
        val card = File(root, "play-store/screenshots/phone/01-reading.png")
        val image = ImageIO.read(card)
        val graphics = image.createGraphics()
        try {
            graphics.color = java.awt.Color(0x29, 0x26, 0x22)
            graphics.fillRect(96, 150, 460, 110)
        } finally {
            graphics.dispose()
        }
        ImageIO.write(image, "png", card)
        val (exit, output) = run(checkOnly = true)
        assertEquals(1, exit)
        assertTrue(output, output.contains("play-store/screenshots/phone/01-reading.png"))
    }

    @Test
    fun `the status bar never reaches a card`() {
        val type = StoreCardPaint.typefaces(root)
        for (layout in StoreCardSheet.layouts) {
            val form = layout.form
            val card = StoreCardSheet.cards.first()
            val capture = synthetic(form, bottomBand = null)
            val image = StoreCardPaint.paint(
                capture = capture,
                card = card,
                face = StoreCardSheet.faceOf(card),
                layout = layout,
                type = type,
            )
            assertFalse("the system bar reached ${form.folder}", contains(image, 0xFF00FF))
            val box = StoreCardPaint.frameOf(
                layout = layout,
                pageWidth = form.captureWidth,
                pageHeight = form.captureHeight - StoreCardSheet.statusBarCrop,
                bleeds = card.bleeds && !form.fitOnly,
            )
            assertEquals(
                "the page does not begin under the crop on ${form.folder}",
                0x336699,
                image.getRGB(box.x + box.width / 2, box.y + 8) and 0xFFFFFF,
            )
        }
    }

    @Test
    fun `a fitted card keeps its foot and its outline inside the canvas`() {
        val type = StoreCardPaint.typefaces(root)
        for (layout in StoreCardSheet.layouts) {
            val form = layout.form
            for (card in StoreCardSheet.cards) {
                val fits = !card.bleeds || form.fitOnly
                if (!fits) continue
                val capture = synthetic(form, bottomBand = 0x009900)
                val image = StoreCardPaint.paint(
                    capture = capture,
                    card = card,
                    face = StoreCardSheet.faceOf(card),
                    layout = layout,
                    type = type,
                )
                assertFalse(
                    "the system bar reached ${card.frame} on ${form.folder}",
                    contains(image, 0xFF00FF),
                )
                assertTrue(
                    "${card.frame} lost its foot on ${form.folder}",
                    contains(image, 0x009900),
                )
                val page = StoreCardPaint.frameOf(
                    layout = layout,
                    pageWidth = form.captureWidth,
                    pageHeight = form.captureHeight - StoreCardSheet.statusBarCrop,
                    bleeds = false,
                )
                val outline = StoreCardPaint.outlineBounds(page, layout)
                assertTrue(
                    "the outline left the canvas on ${card.frame} ${form.folder}: $outline",
                    outline.x >= 0.0 && outline.y >= 0.0 &&
                        outline.maxX <= form.width && outline.maxY <= form.height,
                )
            }
        }
    }

    /** A raw frame with a system-bar band, a body, and an optional foot band. */
    private fun synthetic(form: StoreCardSheet.CardForm, bottomBand: Int?): BufferedImage {
        val image = BufferedImage(form.captureWidth, form.captureHeight, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        try {
            graphics.color = Color(0xFF, 0x00, 0xFF)
            graphics.fillRect(0, 0, form.captureWidth, StoreCardSheet.statusBarCrop)
            graphics.color = Color(0x33, 0x66, 0x99)
            graphics.fillRect(
                0,
                StoreCardSheet.statusBarCrop,
                form.captureWidth,
                form.captureHeight - StoreCardSheet.statusBarCrop,
            )
            if (bottomBand != null) {
                graphics.color = Color(
                    (bottomBand shr 16) and 0xFF,
                    (bottomBand shr 8) and 0xFF,
                    bottomBand and 0xFF,
                )
                graphics.fillRect(
                    0,
                    form.captureHeight - StoreCardSheet.fitMargin,
                    form.captureWidth,
                    StoreCardSheet.fitMargin,
                )
            }
        } finally {
            graphics.dispose()
        }
        return image
    }

    /** Whether any pixel of [image] carries [rgb] in its lower 24 bits. */
    private fun contains(image: BufferedImage, rgb: Int): Boolean {
        val row = IntArray(image.width)
        for (y in 0 until image.height) {
            image.getRGB(0, y, image.width, 1, row, 0, image.width)
            for (x in 0 until image.width) {
                if (row[x] and 0xFFFFFF == rgb) return true
            }
        }
        return false
    }

    private fun run(checkOnly: Boolean): Pair<Int, String> {
        val buffer = ByteArrayOutputStream()
        val original = System.out
        System.setOut(PrintStream(buffer, true))
        return try {
            StoreCards(root).run(checkOnly) to buffer.toString()
        } finally {
            System.setOut(original)
        }
    }

    private fun write(folder: File, name: String, width: Int, height: Int) {
        folder.mkdirs()
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        try {
            graphics.color = Color(0x33, 0x66, 0x99)
            graphics.fillRect(0, 0, width, height)
        } finally {
            graphics.dispose()
        }
        ImageIO.write(image, "png", File(folder, "$name.png"))
    }

    private companion object {
        val TYPEFACES = listOf("literata_variable.ttf", "inter_variable.ttf")
    }
}
