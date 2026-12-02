package io.github.muntasimulhaque.quran.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.awt.font.TextLayout
import java.awt.geom.Rectangle2D
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.nio.file.Files
import javax.imageio.ImageIO

/**
 * The feature graphic, held to Play's rules and to the app's own colors.
 *
 * This class proves the picture: the drawing is made once and read back pixel
 * by pixel, so a measure that drifts, a color the theme does not wear, a verse
 * the database does not carry, or a mark that leaves the band Google keeps for
 * its promotional placements fails here rather than on a store page.
 * [FeatureGraphicCommandTest] proves the command's contract beside it.
 */
class FeatureGraphicTest {

    private val root = repositoryRoot()

    @Test
    fun `the graphic is the size and the depth play takes`() {
        assertEquals("the canvas is not Play's", 1024, FeatureGraphic.WIDTH)
        assertEquals("the canvas is not Play's", 500, FeatureGraphic.HEIGHT)
        val graphic = paint()
        assertEquals(FeatureGraphic.WIDTH, graphic.width)
        assertEquals(FeatureGraphic.HEIGHT, graphic.height)
        assertFalse(
            "the graphic carries alpha, and Play refuses a transparency channel",
            graphic.colorModel.hasAlpha(),
        )
    }

    @Test
    fun `the lockup carries the stores whole name on one line`() {
        assertEquals(
            "the title is not the store's whole name",
            "Quran: The Noble Book",
            FeatureGraphicPaint.NAME,
        )
        assertFalse(
            "the title wraps instead of setting on one line",
            FeatureGraphicPaint.NAME.contains('\n'),
        )
    }

    @Test
    fun `every mark stands inside Googles promotional band`() {
        val band = FeatureGraphicPaint.band
        assertEquals("the band does not keep the app's stricter 20 percent at the side", 205, band.left)
        assertEquals("the band's top edge is not the guide's 15 percent", 75, band.top)
        assertEquals("the band does not keep the app's stricter 20 percent at the side", 819, band.right)
        assertEquals("the band does not keep the app's stricter 20 percent at the foot", 400, band.bottom)

        val ink = inkBox(paint())
        assertTrue("the ink starts at ${ink.x}, left of ${band.left}", ink.x >= band.left)
        assertTrue(
            "the ink ends at ${ink.x + ink.width}, right of ${band.right}",
            ink.x + ink.width <= band.right,
        )
        assertTrue("the ink starts at ${ink.y}, above ${band.top}", ink.y >= band.top)
        assertTrue(
            "the ink ends at ${ink.y + ink.height}, below ${band.bottom}",
            ink.y + ink.height <= band.bottom,
        )
    }

    @Test
    fun `the drawing keeps air at every edge of the band`() {
        // The first set of measures put the drawing at 77 to 395 across a band
        // of 75 to 400: inside the cutoff by two pixels, which a crop that
        // lands on the boundary would take. The band is the floor, not the
        // target, so the drawing keeps a margin a crop can spend.
        val band = FeatureGraphicPaint.band
        val ink = inkBox(paint())
        assertTrue(
            "the drawing stands ${ink.y - band.top} pixels under the band's head",
            ink.y - band.top >= 6,
        )
        assertTrue(
            "the drawing stands ${band.bottom - (ink.y + ink.height)} pixels over the band's foot",
            band.bottom - (ink.y + ink.height) >= 6,
        )
        assertTrue(
            "the drawing stands ${ink.x - band.left} pixels inside the band's left edge",
            ink.x - band.left >= 10,
        )
        assertTrue(
            "the drawing stands ${band.right - (ink.x + ink.width)} pixels inside the band's right edge",
            band.right - (ink.x + ink.width) >= 10,
        )
    }

    @Test
    fun `the field and the words are the themes own tones`() {
        val theme = File(
            root,
            "ui-kit/src/main/kotlin/io/github/muntasimulhaque/quran/ui/theme/Color.kt",
        ).readText()
        for (color in listOf(FeatureGraphicPaint.FIELD, FeatureGraphicPaint.WORD, FeatureGraphicPaint.GOLD)) {
            val literal = String.format("Color(0x%08X)", color.toLong() and 0xFFFFFFFFL)
            assertTrue("the graphic wears $literal and the theme does not", theme.contains(literal))
        }
        val graphic = paint()
        for (corner in listOf(0 to 0, FeatureGraphic.WIDTH - 1 to 0, 0 to FeatureGraphic.HEIGHT - 1)) {
            assertEquals(
                "the field is not the theme's lapis at ${corner.first},${corner.second}",
                FeatureGraphicPaint.FIELD and 0xFFFFFF,
                graphic.getRGB(corner.first, corner.second) and 0xFFFFFF,
            )
        }
    }

    @Test
    fun `the mark is the covers two tones on a transparent canvas`() {
        // The graphic composites the mark instead of keying it out of the
        // store icon, so the file it reads carries both tones the cover is
        // drawn in, and its own alpha. A mark that collapses to one tone, or
        // one that arrives opaque and blocks the field, fails here rather
        // than on the store's face.
        val file = File(root, FeatureGraphicPaint.MARK)
        assertTrue("the mark is missing: ${file.path}", file.isFile)
        val mark = ImageIO.read(file)
        assertTrue("the mark carries no alpha", mark.colorModel.hasAlpha())
        assertTrue(
            "the mark is not the book's line over the stand's gold",
            count(mark, FeatureGraphicPaint.WORD) > 100 && count(mark, FeatureGraphicPaint.GOLD) > 100,
        )
        assertEquals(
            "the mark is squared off, and the drawing is wider than it is tall",
            1.184,
            mark.width.toDouble() / mark.height,
            0.02,
        )
    }

    @Test
    fun `the verse is the databases own row and its translation is the shipped English`() {
        val verse = FeatureGraphic.Verse.read(root)
        assertEquals("the graphic quotes another surah", 96, verse.surah)
        assertEquals("the graphic quotes another ayah", 1, verse.ayah)
        val (arabic, english, name) = databaseRow()
        assertEquals("the Arabic is not the database's own text", arabic, verse.arabic)
        assertEquals("the translation is not the database's own row", english, verse.english)
        assertEquals("the surah's name is not the database's own", name, verse.surahName)
        assertEquals("the number is not the ayah's own in Arabic-Indic digits", "\u0661", verse.number)
        assertEquals("the reference is not read from the database", "SURAH AL-'ALAQ \u00B7 96:1", verse.citation)
    }

    @Test
    fun `the complete translation stands on one line inside the band`() {
        // The cover quotes the complete Saheeh sentence. It must remain one
        // line, and the size must fit the same safe band the Arabic obeys, so
        // a later increase cannot silently wrap or crop the English.
        val verse = FeatureGraphic.Verse.read(root)
        val face = Font.createFont(
            Font.TRUETYPE_FONT,
            File(root, FeatureGraphicPaint.LITERATA),
        ).deriveFont(FeatureGraphicPaint.Metrics.TRANSLATION_SIZE * FeatureGraphicPaint.SCALE)
        assertFalse(
            "the database translation carries a line break",
            verse.english.contains('\n'),
        )
        val width = TextLayout(verse.english, face, FeatureGraphicPaint.context).bounds.width
        val available = (FeatureGraphicPaint.band.right - FeatureGraphicPaint.band.left).toDouble() *
            FeatureGraphicPaint.SCALE
        assertTrue(
            "the translation is $width drawing pixels wide, beyond the $available pixel band",
            width <= available,
        )
    }

    @Test
    fun `a footnote marker never reaches the line the graphic sets`() {
        // A picture has nothing to tap, so the markers the reading turns into
        // taps come out of the one line the graphic draws.
        assertEquals(
            "the marks of the translation's footnotes survive into the graphic",
            "All\u0101h - there is no deity except Him, the Ever-Living, the Self-Sustaining.",
            FeatureGraphic.Verse.plain(
                "All\u0101h - there is no deity except Him, the Ever-Living,[98] the Self-Sustaining.[99]",
            ),
        )
        assertEquals(
            "the removal collapses the line's own air",
            "a b",
            FeatureGraphic.Verse.plain("a [1] b [2]"),
        )
    }

    @Test
    fun `the closing medallion holds a number of any length`() {
        // Java2D does not apply the face's contextual substitution, so the
        // graphic draws the rosette and seats the number in it. Two things
        // then have to hold: the rosette does not move with the number, and a
        // two or three digit number still stands in its opening.
        val hafs = Font.createFont(
            Font.TRUETYPE_FONT,
            File(root, FeatureGraphicPaint.HAFS),
        )
        val size = 100f
        val (one, oneNumber) = FeatureGraphicPaint.medallionInk(hafs, size, "\u0661")
        val (two, twoNumber) = FeatureGraphicPaint.medallionInk(hafs, size, "\u0661\u0665")
        val (three, threeNumber) = FeatureGraphicPaint.medallionInk(hafs, size, "\u0662\u0665\u0666")
        assertEquals("the rosette changes size with the number it closes", one.width, two.width, 0.001)
        assertEquals("the rosette changes size with the number it closes", two.width, three.width, 0.001)
        assertTrue("the sign draws no ink", one.width > 0 && one.height > 0)
        assertTrue("one digit is not inside the opening", oneNumber.width < one.width)
        assertTrue("two digits are not inside the opening", twoNumber.width < two.width)
        assertTrue("three digits are not inside the opening", threeNumber.width < three.width)
        assertTrue(
            "the number grew but its ink did not: ${oneNumber.width} then ${twoNumber.width}",
            twoNumber.width > oneNumber.width,
        )
    }

    @Test
    fun `the medallion rides the verse's baseline, not the line's box`() {
        // The reading appends the number to the verse's own line, so the face
        // places the rosette where it drew it: its ink centre 0.23 of an em
        // above the baseline. Centring that ink on the line's font box instead
        // lifted it three quarters of an em, which a reader saw as a medallion
        // riding above the ayah (owner report, 24.3).
        val hafs = Font.createFont(
            Font.TRUETYPE_FONT,
            File(root, FeatureGraphicPaint.HAFS),
        )
        val size = 100f
        val (rosette, _) = FeatureGraphicPaint.medallionInk(hafs, size, "١")
        val aboveBaseline = -rosette.centerY / size
        assertTrue(
            "the rosette's centre stands $aboveBaseline em above the baseline, " +
                "and the reading's own stands 0.23",
            aboveBaseline in 0.15..0.35,
        )
    }

    @Test
    fun `the graphic reads the database and never a captured frame`() {
        val source = File(
            root,
            "tools/src/main/kotlin/io/github/muntasimulhaque/quran/tools/FeatureGraphic.kt",
        ).readText()
        assertFalse(
            "the graphic reads a store frame, so a recapture can move the verse",
            source.contains("play-store/frames"),
        )
        assertTrue(
            "the graphic does not draw the face the reading draws",
            source.contains("UthmanicHafs_V22.ttf"),
        )
    }

    private fun paint(): BufferedImage =
        FeatureGraphicPaint.paint(root, FeatureGraphic.Verse.read(root))

    /** The content database's own row for the graphic's verse. */
    private fun databaseRow(): Triple<String, String, String> {
        openSqlite(File(root, "content/quran.db")).use { connection ->
            connection.prepareStatement(
                "SELECT a.number, a.text, s.name_simple FROM ayah a " +
                    "JOIN surah s ON s.number = a.surah WHERE a.surah = 96 AND a.ayah = 1",
            ).use { statement ->
                statement.executeQuery().use { rows ->
                    rows.next()
                    val arabic = rows.getString(2)
                    val name = rows.getString(3)
                    connection.prepareStatement(
                        "SELECT text FROM translation WHERE pack = ? AND ayah_number = ?",
                    ).use { translation ->
                        translation.setString(1, FeatureGraphicPaint.TRANSLATION)
                        translation.setInt(2, rows.getInt(1))
                        translation.executeQuery().use { text ->
                            text.next()
                            val english = text.getString(1)
                                .replace(Regex("""\[\d+]"""), "")
                                .replace(Regex("""\s+"""), " ")
                                .trim()
                            return Triple(arabic, english, name)
                        }
                    }
                }
            }
        }
    }

    /** Pixels of one exact tone: the drawing's own fill, not its edges. */
    private fun count(image: BufferedImage, rgb: Int): Int {
        var total = 0
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                if ((image.getRGB(x, y) and 0xFFFFFF) == (rgb and 0xFFFFFF)) total++
            }
        }
        return total
    }

    /**
     * The ink's box, read from the field's own pixels: every pixel that is not
     * the field is a mark, which is what a crop can reach.
     */
    private fun inkBox(image: BufferedImage): Rectangle2D {
        val field = FeatureGraphicPaint.FIELD and 0xFFFFFF
        var left = image.width
        var top = image.height
        var right = -1
        var bottom = -1
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                if ((image.getRGB(x, y) and 0xFFFFFF) == field) continue
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
        assertTrue("the graphic is a blank field", right >= 0)
        return Rectangle2D.Double(
            left.toDouble(),
            top.toDouble(),
            (right - left + 1).toDouble(),
            (bottom - top + 1).toDouble(),
        )
    }
}

/**
 * The command at its edges: a file that is missing, a file that has fallen
 * behind, and a file that is drawn from a clean tree.
 *
 * The committed file is deliberately not compared here. `graphic --check`
 * reads the drawing back pixel for pixel, and Java2D's rasterizer is the
 * platform's, so the owner's Windows render and a runner's FreeType render are
 * two drawings of one page. The comparison is a gate of the machine that ships
 * the file, where the file was made, and [FeatureGraphicTest] proves the
 * drawing itself on whatever machine runs it.
 */
class FeatureGraphicCommandTest {

    @Test
    fun `a missing graphic is named`() {
        val scratch = Files.createTempDirectory("feature-graphic").toFile()
        try {
            val (exit, output) = runOn(scratch, checkOnly = true)
            assertEquals("a missing graphic passed the check", 1, exit)
            assertTrue(output, output.contains(FeatureGraphic.PATH))
        } finally {
            scratch.deleteRecursively()
        }
    }

    @Test
    fun `the graphic is written at the listings own path, and then it is current`() {
        val scratch = Files.createTempDirectory("feature-graphic").toFile()
        try {
            copyInto(scratch)
            val (writeExit, writeOutput) = runOn(scratch, checkOnly = false)
            assertEquals(writeOutput, 0, writeExit)
            val written = File(scratch, FeatureGraphic.PATH)
            assertTrue("${written.path} is missing", written.isFile)
            val image = ImageIO.read(written)
            assertEquals(FeatureGraphic.WIDTH, image.width)
            assertEquals(FeatureGraphic.HEIGHT, image.height)
            assertFalse("the written file carries alpha", image.colorModel.hasAlpha())

            val (checkExit, checkOutput) = runOn(scratch, checkOnly = true)
            assertEquals(checkOutput, 0, checkExit)
        } finally {
            scratch.deleteRecursively()
        }
    }

    @Test
    fun `an edited graphic is named`() {
        val scratch = Files.createTempDirectory("feature-graphic").toFile()
        try {
            copyInto(scratch)
            assertEquals(0, runOn(scratch, checkOnly = false).first)
            val target = File(scratch, FeatureGraphic.PATH)
            val image = ImageIO.read(target)
            val graphics = image.createGraphics()
            try {
                graphics.color = java.awt.Color(0xFB, 0xF9, 0xF4)
                graphics.fillRect(300, 120, 420, 120)
            } finally {
                graphics.dispose()
            }
            ImageIO.write(image, "png", target)
            val (exit, output) = runOn(scratch, checkOnly = true)
            assertEquals("an edited graphic passed the check", 1, exit)
            assertTrue(output, output.contains(FeatureGraphic.PATH))
        } finally {
            scratch.deleteRecursively()
        }
    }

    /** The faces, the mark, and the database the drawing reads. */
    private fun copyInto(scratch: File) {
        for (relative in listOf(
            FeatureGraphicPaint.LITERATA,
            FeatureGraphicPaint.INTER,
            FeatureGraphicPaint.HAFS,
            FeatureGraphicPaint.MARK,
            "content/quran.db",
        )) {
            val source = File(repositoryRoot(), relative)
            if (!source.isFile) {
                throw IllegalStateException(
                    "the graphic test fixture is missing: $relative; " +
                        "run ./gradlew :tools:run --args=fetch",
                )
            }
            val target = File(scratch, relative)
            target.parentFile?.mkdirs()
            source.copyTo(target, overwrite = true)
        }
    }

    private fun runOn(root: File, checkOnly: Boolean): Pair<Int, String> {
        val buffer = ByteArrayOutputStream()
        val original = System.out
        System.setOut(PrintStream(buffer, true))
        return try {
            FeatureGraphic(root).run(checkOnly) to buffer.toString()
        } finally {
            System.setOut(original)
        }
    }
}
