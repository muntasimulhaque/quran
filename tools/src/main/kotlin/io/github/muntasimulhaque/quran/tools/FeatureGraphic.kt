package io.github.muntasimulhaque.quran.tools

import io.github.muntasimulhaque.quran.core.Arabic
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.FontRenderContext
import java.awt.font.TextLayout
import java.awt.geom.Ellipse2D
import java.awt.geom.Rectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO
import kotlin.math.roundToInt

/**
 * The feature graphic: the store's one wide face, drawn here instead of
 * photographed from the app.
 *
 * The graphic before this one was a crop of the ten inch capture, and a crop
 * of a capture is two liabilities at once. Its box was measured against the
 * 22.6 frame, so the 23.0 recapture left the code cutting a different verse
 * and slicing its English at the canvas edge; and the verse it held, Ayat
 * al-Kursi, is fifty words, which at the width Play gives the graphic is a
 * gray field and not a sentence. So the graphic is drawn from the content
 * database now, the same rows the reading reads, and it cannot drift from a
 * captured frame again (owner decision, 24.3).
 *
 * The composition is a cover and not a page: the app's mark beside its full
 * store name, Quran: The Noble Book, one gold rule, then one verse, its
 * complete translation on one measured line, and its reference. The field is
 * the theme's Lapis, the color the app acts in, because a paper ground sits a
 * shade off Play's own surface
 * and a cover wants an edge; the word, the quiet line, and the gold are the
 * app's own tones. The verse is 96:1, the first words revealed and the
 * sentence this app exists to keep, and it closes with the print's own
 * medallion: the rosette drawn as its own mark, with the number seated inside
 * it, because this renderer does not apply the face's contextual substitution.
 * [Medallion] holds the measurement and the reason (owner decision, 24.3).
 *
 * The 1.3 refinement keeps that cover and gives it the store's whole name:
 * Quran: The Noble Book sets on one line in Literata at 44, beside the mark,
 * because the owner asked for the title in one line and 44 is the largest size
 * that keeps the lockup inside the play band. The verse is 68, the complete
 * Saheeh translation is set on one measured 27 pixel line, and the reference
 * is 16. The stack opens to 14 pixels under the name, 20 above the verse, 14
 * above the translation, and 12 above the reference, and it is measured from
 * visible type bounds, so the larger words keep their air instead of spending
 * it on font boxes. The translation remains the database row in full, and a
 * test proves it fits the band on one line (owner decision, 1.3). A first-word
 * reduction was tried and rejected: the complete verse is the sentence this
 * cover exists to keep, and a smaller cover is not a finer one.
 *
 * Every mark stands inside the band Google's content quality guide keeps for
 * promotional placements. The guide's current diagram marks 15 percent at
 * every edge; this drawing keeps 20 percent at the sides and the foot as a
 * stricter internal margin, and the test reads the finished picture against
 * [FeatureGraphicPaint.band] rather than trusting the measures.
 *
 * The guide also puts a play control at the centre of the graphic on a listing
 * that carries a preview video, and this listing carries none. The cover fills
 * the band, so the control's disc would fall on the verse's own line: the
 * arrangement that would serve a video needs the verse under the lockup and the
 * translation and the reference beneath the control, and it is a second
 * drawing and a second file, not a nudge of this one. The disc's measure is
 * [FeatureGraphicPaint.playControl], kept so that change is measured when it
 * is asked for and not guessed at (owner decision, 24.3).
 *
 * The drawing is made at four times the store's size and folded down by a
 * block average, so the hairlines, the diacritics, the joins, and the tracked
 * reference are the drawing's and not the rasterizer's. The joins matter:
 * this face's letters meet in a waist thinner than a store pixel, so a glyph
 * drawn and composited one at a time leaves a speck of the field at every
 * intersection, which is what the first published version showed. [fill]
 * holds the fix and the measurement (owner report, 24.3).
 */
class FeatureGraphic(private val root: File) {

    fun run(checkOnly: Boolean): Int {
        val target = File(root, PATH)
        if (checkOnly && !target.isFile) {
            // Named before the drawing is made: a missing file is a fact about
            // the tree, and it reads the same on a checkout that has no
            // database yet.
            println("graphic: $PATH is missing; run ./gradlew :tools:run --args=graphic")
            return 1
        }
        val graphic = FeatureGraphicPaint.paint(root, Verse.read(root))
        if (!checkOnly) {
            target.parentFile?.mkdirs()
            ImageIO.write(graphic, "png", target)
            println("graphic: wrote $PATH")
            return 0
        }
        val current = ImageIO.read(target)
        if (current == null) {
            println("graphic: $PATH is not an image this reader can read")
            return 1
        }
        if (!CardDiff.sameEnough(graphic, current)) {
            println(
                "graphic: $PATH is not current: it differs by " +
                    "%.2f at a quarter and %.2f at an eighth, against a %.2f ceiling; " +
                    "run ./gradlew :tools:run --args=graphic".format(
                        CardDiff.difference(graphic, current, 4),
                        CardDiff.difference(graphic, current, 8),
                        CardDiff.TOLERANCE,
                    ),
            )
            return 1
        }
        println("graphic: $PATH is current")
        return 0
    }

    /**
     * The verse the graphic carries: the content database's own row, with its
     * Saheeh translation, its surah's name, and its number in the digits the
     * medallion wraps.
     *
     * Every part is read and never typed, so a correction to the sacred text
     * reaches the store's face on the same build it reaches the reading
     * (owner decision, 24.3).
     */
    data class Verse(
        val surah: Int,
        val ayah: Int,
        val arabic: String,
        val english: String,
        val surahName: String,
        val number: String,
    ) {
        /** The line under the verse, as the graphic sets it: "SURAH AL-'ALAQ · 96:1". */
        val citation: String get() = "SURAH ${surahName.uppercase()} · $surah:$ayah"

        companion object {
            /** The graphic's verse: the first words revealed. */
            const val SURAH = 96
            const val AYAH = 1

            fun read(root: File): Verse {
                val database = File(root, "content/quran.db")
                if (!database.isFile) {
                    throw IllegalStateException(
                        "the content database is missing: ${database.path}; " +
                            "run ./gradlew :tools:run --args=fetch",
                    )
                }
                return try {
                    openSqlite(database).use { connection ->
                        connection.prepareStatement(
                            "SELECT a.number, a.text, s.name_simple " +
                                "FROM ayah a JOIN surah s ON s.number = a.surah " +
                                "WHERE a.surah = ? AND a.ayah = ?",
                        ).use { statement ->
                            statement.setInt(1, SURAH)
                            statement.setInt(2, AYAH)
                            statement.executeQuery().use { rows ->
                                if (!rows.next()) {
                                    throw IllegalStateException(
                                        "the content database has no $SURAH:$AYAH",
                                    )
                                }
                                val ayahNumber = rows.getInt(1)
                                val arabic = rows.getString(2)
                                val name = rows.getString(3)
                                connection.prepareStatement(
                                    "SELECT text FROM translation " +
                                        "WHERE pack = ? AND ayah_number = ?",
                                ).use { translation ->
                                    translation.setString(1, FeatureGraphicPaint.TRANSLATION)
                                    translation.setInt(2, ayahNumber)
                                    translation.executeQuery().use { text ->
                                        if (!text.next()) {
                                            throw IllegalStateException(
                                                "the content database carries no " +
                                                    "${FeatureGraphicPaint.TRANSLATION} row for $SURAH:$AYAH",
                                            )
                                        }
                                        Verse(
                                            surah = SURAH,
                                            ayah = AYAH,
                                            arabic = arabic,
                                            english = plain(text.getString(1)),
                                            surahName = name,
                                            number = Arabic.ayahNumber(AYAH),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } catch (error: java.sql.SQLException) {
                    throw IllegalStateException(
                        "the content database could not be read: ${database.path}",
                        error,
                    )
                }
            }

            /**
             * A translation as the graphic sets it: the footnote markers the
             * reading turns into taps are dropped, because a picture has
             * nothing to tap and a superscript over a word reads as a typo.
             * The reading's own footnote text is untouched; this is only the
             * one line the graphic draws (owner decision, 24.3).
             */
            internal fun plain(text: String): String =
                text.replace(Regex("""\[\d+]"""), "").replace(Regex("""\s+"""), " ").trim()
        }
    }

    companion object {
        /** Play's one size for this surface, and the file the listing names. */
        const val WIDTH = 1024
        const val HEIGHT = 500
        const val PATH = "play-store/feature-graphic-1024x500.png"
    }
}

/**
 * The drawing, with every measure in one place.
 *
 * A value here is a store pixel: the canvas is [FeatureGraphic.WIDTH] by
 * [FeatureGraphic.HEIGHT], and the drawing is made at [SCALE] times that and
 * resampled once at the end.
 */
object FeatureGraphicPaint {

    /**
     * The canvas is drawn at this many pixels per store pixel.
     *
     * It is four and not two because of the print's own small marks. The QPC
     * Hafs text carries its whole vocalization, and the sukun is a tiny ring
     * with the field showing through its counter; at two times the size that
     * counter is one pixel and the ring reads as a dot, which is what a
     * reader saw and reported. At four it is a ring, and the [resample] that
     * follows is an average and not a filter, so no ring of overshoot is laid
     * around a letter (owner report, 24.3).
     */
    const val SCALE = 4

    /**
     * Google's promotional cutoff, with a stricter internal margin.
     *
     * The guide's diagram marks 15 percent at every edge. This drawing keeps
     * 20 percent at the sides and the foot, because a crop lands on a boundary
     * and the cover wants air a crop can spend. Every mark of this drawing
     * stands inside it (owner decision, 24.3).
     */
    class Band(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        fun holds(x: Double, y: Double): Boolean =
            x >= left && x <= right && y >= top && y <= bottom

        fun holds(box: Rectangle2D): Boolean =
            box.x >= left && box.y >= top &&
                box.x + box.width <= right && box.y + box.height <= bottom

        val centreY: Double get() = (top + bottom) / 2.0
    }

    val band = Band(
        left = (FeatureGraphic.WIDTH * 0.20).roundToInt(),
        top = (FeatureGraphic.HEIGHT * 0.15).roundToInt(),
        right = (FeatureGraphic.WIDTH * 0.80).roundToInt(),
        bottom = (FeatureGraphic.HEIGHT * 0.80).roundToInt(),
    )

    /**
     * The play control's disc, at the canvas centre. It is not drawn: it is
     * empty air in the composition, so a listing that adds a preview video
     * gets a control over the rule and a gap instead of over a word.
     */
    val playControl: Ellipse2D = Ellipse2D.Double(
        FeatureGraphic.WIDTH / 2.0 - PLAY_RADIUS,
        FeatureGraphic.HEIGHT / 2.0 - PLAY_RADIUS,
        PLAY_RADIUS * 2,
        PLAY_RADIUS * 2,
    )

    /** Half the control's width. */
    const val PLAY_RADIUS = 50.0

    /** The translation the graphic quotes: the one the reading ships in English. */
    const val TRANSLATION = "translation-saheeh-en"

    /** The app's own tones, cited so the graphic cannot wear a color the app does not. */
    const val FIELD = 0xFF1F3D76.toInt()   // Lapis
    const val WORD = 0xFFFBF9F4.toInt()    // PaperBackground, read as the ink on the field
    const val QUIET = 0xFFD3D7DD.toInt()   // the paper at 82 percent over the field
    const val GOLD = 0xFFDCB870.toInt()    // NightGold, the ornament tone on a blue ground

    /** The app's faces, at the paths the app ships them. */
    const val LITERATA = "content-assets/src/main/res/font/literata_variable.ttf"
    const val INTER = "content-assets/src/main/res/font/inter_variable.ttf"
    const val HAFS = "content/work/fonts-hafs/UthmanicHafs_V22.ttf"

    /** The store title, set on one line beside the mark. */
    const val NAME = "Quran: The Noble Book"

    /**
     * The mark, drawn by forge.py in the cover's two tones on a transparent
     * canvas: the store icon's own drawing, with the field left out.
     *
     * It used to be keyed out of the store icon by luminance, which worked
     * while the icon was ink on paper and stops working the moment the field
     * is a dark tone: lapis keys as a solid block. The mark is the drawing
     * itself now, so the cover and the launcher carry one drawing at two
     * sizes rather than two weights of it (owner decision, 1.1).
     */
    const val MARK = "play-store/mark.png"

    /**
     * The one arrangement's measures, in store pixels.
     *
     * The title is 44 on one line beside the mark. At 46 the lockup reaches
     * within five pixels of the band's side, and 44 keeps real air while still
     * holding every word of the store name. The verse is 68 and the translation
     * 27 on one line. At 70 the complete
     * Arabic line no longer keeps its tested side margin; at 28 the complete
     * translation stands within three pixels of the band's edge. At 27 the
     * English line keeps real air and matches the Arabic measure, and the
     * reference at 16 stays clearly subordinate. The stack measures visible
     * type bounds rather than font ascent and descent, because the Hafs line
     * box carries more air than its ink; that is what lets the larger type keep
     * clearance at the head and foot. The test reads the finished picture
     * rather than these numbers (owner decision, 1.3).
     */
    object Metrics {
        const val MARK_HEIGHT = 60.0
        const val LOCK_GAP = 18.0
        const val NAME_SIZE = 44f

        const val RULE_WIDTH = 96.0
        const val RULE_HEIGHT = 2.0
        const val RULE_GAP = 14.0

        const val VERSE_GAP = 20.0
        const val VERSE_SIZE = 68f
        /**
         * The closing medallion: the rosette at 24 of the verse's 26, which is
         * the reading's own share, and the number set at the rosette's size,
         * which is the proportion the print seats it in. A smaller number is a
         * speck: measured in the face, one digit's ink stands 27 units tall at
         * 100 and the rosette's stands 89, so the digits at the sign's own
         * size fill a third of its height, and at half that they fill a sixth
         * (owner decision, 24.3).
         */
        const val MEDALLION_SCALE = 0.92f
        const val MEDALLION_DIGIT = 1.00f

        /** The air between the rosette and the verse's last letter. */
        const val MEDALLION_GAP = 9.0
        const val TRANSLATION_SIZE = 27f
        const val TRANSLATION_GAP = 14.0

        const val CITATION_SIZE = 16f
        const val CITATION_TRACKING = 0.22f
        const val CITATION_GAP = 12.0
    }

    /** The context every measure and every test reads, with the drawn settings. */
    val context: FontRenderContext = StoreCardPaint.context

    /** One drawing, at the store's own size, with no alpha channel. */
    fun paint(root: File, verse: FeatureGraphic.Verse): BufferedImage {
        val literata = load(root, LITERATA)
        val inter = load(root, INTER)
        val hafs = load(root, HAFS)
        val mark = mark(root)
        val wide = BufferedImage(
            FeatureGraphic.WIDTH * SCALE,
            FeatureGraphic.HEIGHT * SCALE,
            BufferedImage.TYPE_INT_RGB,
        )
        val graphics = wide.createGraphics()
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
            )
            graphics.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON,
            )
            graphics.setRenderingHint(
                RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE,
            )
            graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC,
            )
            graphics.color = Color(FIELD)
            graphics.fillRect(0, 0, wide.width, wide.height)
            draw(graphics, width = wide.width.toDouble(), verse, mark, literata, inter, hafs)
        } finally {
            graphics.dispose()
        }
        return resample(wide)
    }

    /**
     * The canvas at the store's size, from the drawing at [SCALE].
     *
     * The average of each block, not a filter over it: a sampler that reaches
     * across a letter's edge overshoots, and white on this field then carries
     * a dark rim. The block average is the picture at four times the pixels
     * folded into one, which is the only resample that adds nothing (owner
     * report, 24.3).
     */
    fun resample(wide: BufferedImage): BufferedImage {
        if (wide.width == FeatureGraphic.WIDTH && wide.height == FeatureGraphic.HEIGHT) {
            return wide
        }
        if (wide.width % FeatureGraphic.WIDTH != 0 || wide.height % FeatureGraphic.HEIGHT != 0) {
            throw IllegalStateException(
                "the drawing is ${wide.width}x${wide.height}, which is not a whole multiple of " +
                    "${FeatureGraphic.WIDTH}x${FeatureGraphic.HEIGHT}",
            )
        }
        val stepX = wide.width / FeatureGraphic.WIDTH
        val stepY = wide.height / FeatureGraphic.HEIGHT
        val output = BufferedImage(
            FeatureGraphic.WIDTH,
            FeatureGraphic.HEIGHT,
            BufferedImage.TYPE_INT_RGB,
        )
        val samples = stepX * stepY
        for (y in 0 until FeatureGraphic.HEIGHT) {
            for (x in 0 until FeatureGraphic.WIDTH) {
                var red = 0
                var green = 0
                var blue = 0
                for (by in 0 until stepY) {
                    for (bx in 0 until stepX) {
                        val rgb = wide.getRGB(x * stepX + bx, y * stepY + by)
                        red += (rgb shr 16) and 0xFF
                        green += (rgb shr 8) and 0xFF
                        blue += rgb and 0xFF
                    }
                }
                output.setRGB(
                    x,
                    y,
                    (red / samples shl 16) or (green / samples shl 8) or (blue / samples),
                )
            }
        }
        return output
    }

    private fun draw(
        graphics: Graphics2D,
        width: Double,
        verse: FeatureGraphic.Verse,
        mark: BufferedImage,
        literata: Font,
        inter: Font,
        hafs: Font,
    ) {
        val s = SCALE.toDouble()
        val nameLayout = TextLayout(
            NAME,
            literata.deriveFont(Metrics.NAME_SIZE * SCALE),
            context,
        )
        val verseLayout = TextLayout(verse.arabic, hafs.deriveFont(Metrics.VERSE_SIZE * SCALE), context)
        val medallion = medallion(hafs, Metrics.VERSE_SIZE * SCALE * Metrics.MEDALLION_SCALE, verse.number)
        val translation = TextLayout(
            verse.english,
            literata.deriveFont(Metrics.TRANSLATION_SIZE * SCALE),
            context,
        )
        val citation = inter.deriveFont(Metrics.CITATION_SIZE * SCALE)
        val citationLayout = TextLayout(verse.citation, citation, context)
        val citationWidth = trackedWidth(verse.citation, citation, Metrics.CITATION_TRACKING)

        val markHeight = Metrics.MARK_HEIGHT * s
        val markWidth = mark.width * markHeight / mark.height
        val lockHeight = maxOf(markHeight, nameLayout.bounds.height)
        val verseHeight = verseLayout.bounds.height

        val stack = lockHeight +
            Metrics.RULE_GAP * s + Metrics.RULE_HEIGHT * s +
            Metrics.VERSE_GAP * s + verseHeight +
            Metrics.TRANSLATION_GAP * s + translation.bounds.height +
            Metrics.CITATION_GAP * s + citationLayout.bounds.height

        var y = band.centreY * s - stack / 2

        // the lockup: the mark, then the full title, one optical line
        val lockWidth = markWidth + Metrics.LOCK_GAP * s + nameLayout.advance
        val lockLeft = (width - lockWidth) / 2.0
        graphics.drawImage(
            mark,
            lockLeft.roundToInt(),
            (y + (lockHeight - markHeight) / 2).roundToInt(),
            markWidth.roundToInt(),
            markHeight.roundToInt(),
            null,
        )
        fill(
            graphics,
            nameLayout,
            lockLeft + markWidth + Metrics.LOCK_GAP * s - nameLayout.bounds.x,
            y + (lockHeight - nameLayout.bounds.height) / 2 - nameLayout.bounds.y,
            WORD,
        )

        y += lockHeight + Metrics.RULE_GAP * s
        val ruleLeft = (width - Metrics.RULE_WIDTH * s) / 2
        graphics.color = Color(GOLD)
        graphics.fillRect(
            ruleLeft.roundToInt(),
            y.roundToInt(),
            (Metrics.RULE_WIDTH * s).roundToInt(),
            maxOf(1, (Metrics.RULE_HEIGHT * s).roundToInt()),
        )

        y += Metrics.RULE_HEIGHT * s + Metrics.VERSE_GAP * s
        // Arabic runs right to left, so the medallion that closes the verse is
        // the leftmost mark of the line: it takes the left slot and the verse
        // takes what is left, and the two are centred as one line.
        val medallionGap = Metrics.MEDALLION_GAP * s
        val verseLeft = (width - verseLayout.advance - medallionGap - medallion.width) / 2
        val verseBaseline = y - verseLayout.bounds.y
        fill(
            graphics,
            verseLayout,
            verseLeft + medallion.width + medallionGap,
            verseBaseline,
            WORD,
        )
        medallion.draw(graphics, verseLeft, verseBaseline)

        y += verseHeight + Metrics.TRANSLATION_GAP * s
        fill(
            graphics,
            translation,
            (width - translation.bounds.width) / 2 - translation.bounds.x,
            y - translation.bounds.y,
            QUIET,
        )

        y += translation.bounds.height + Metrics.CITATION_GAP * s
        drawTracked(
            graphics,
            verse.citation,
            citation,
            (width - citationWidth) / 2,
            y - citationLayout.bounds.y,
            Metrics.CITATION_TRACKING,
        )
    }

    /**
     * The medallion that closes the verse: the print's own rosette with the
     * ayah's number seated inside it.
     *
     * It is two marks and not one glyph, and that is a fact about this
     * renderer. The reading appends the number alone and the KFGQPC face
     * wraps it, because the shaper on the device applies the face's contextual
     * substitution. Java2D does not: a bare run of Arabic-Indic digits draws
     * as bare digits with no rosette around it, measured as one digit's 15
     * units of advance against the sign's 78 at the same size. So the graphic
     * draws the sign and seats the number in it, which is the picture the
     * device draws and the same rule [Arabic.ayahNumber] follows when it
     * returns digits and no sign. The number is centred on the rosette's own
     * ink, so a two or three digit number still stands in the opening (owner
     * decision, 24.3).
     */
    class Medallion(
        private val sign: TextLayout,
        private val mark: TextLayout,
        val rosetteInk: Rectangle2D,
        val numberInk: Rectangle2D,
        val width: Double,
        val height: Double,
    ) {
        /**
         * The medallion set on the verse's own baseline, which is how the
         * reading sets it: the number is appended to the same line, so the
         * face places the rosette where it drew it, its ink centre 0.23 of an
         * em above the baseline. Centring the rosette's ink on the line's own
         * box instead lifted it three quarters of an em and a reader saw it
         * riding above the verse (owner report, 24.3).
         */
        fun draw(graphics: Graphics2D, left: Double, baseline: Double) {
            fill(
                graphics,
                sign,
                left - rosetteInk.x,
                baseline,
                GOLD,
            )
            fill(
                graphics,
                mark,
                left + rosetteInk.width / 2 - numberInk.centerX,
                baseline + rosetteInk.centerY - numberInk.centerY,
                GOLD,
            )
        }
    }

    /**
     * The medallion's two ink boxes, for the test that reads them: the rosette's
     * does not move with the number, and the number's stays inside it.
     */
    fun medallionInk(hafs: Font, size: Float, number: String): Pair<Rectangle2D, Rectangle2D> {
        val built = medallion(hafs, size, number)
        return built.rosetteInk to built.numberInk
    }

    private fun medallion(hafs: Font, size: Float, number: String): Medallion {
        val sign = TextLayout("\u06DD", hafs.deriveFont(size), context)
        val rosetteInk = sign.getOutline(null).bounds2D
        val mark = TextLayout(number, hafs.deriveFont(size * Metrics.MEDALLION_DIGIT), context)
        val numberInk = mark.getOutline(null).bounds2D
        return Medallion(sign, mark, rosetteInk, numberInk, rosetteInk.width, rosetteInk.height)
    }

    /**
     * One run of type, filled as one shape and closed with a hairline of its
     * own ink.
     *
     * Two things had to be fixed to draw a joined script cleanly.
     *
     * `TextLayout.draw` rasterizes every glyph on its own and composites them,
     * so where two letters meet, the second glyph's antialiased edge lands
     * over the first's and the pair leave a lighter pixel: the field showing
     * through at the join. Filling the layout's whole outline once removes
     * that, because the run is one shape.
     *
     * What remains is the join itself. This face's joining forms are drawn to
     * touch and not to overlap, so where two glyph outlines meet at a point
     * the coverage of that point is partial and a pinprick of the field
     * survives at the drawing's own resolution. A reader saw exactly that and
     * reported a dot at the intersection of two letters. Stroking the outline
     * with [HAIRLINE] of its own ink closes the pinprick and adds an eighth of
     * a store pixel of weight, under the antialiasing.
     *
     * The stroke is deliberately not heavier. A heavier one closes the join
     * outright, and it also eats a fifth of a millimetre into every counter:
     * at this size the qaf's loop becomes a slit, and a letter whose counter
     * closes is a letter that changed. The app's own reading shows the same
     * speck at the same joins, because it is the print's, so the graphic keeps
     * the letterforms and lets the join be what the print makes it (owner
     * report, 24.3).
     */
    private fun fill(graphics: Graphics2D, layout: TextLayout, x: Double, y: Double, rgb: Int) {
        val outline = layout.getOutline(
            java.awt.geom.AffineTransform.getTranslateInstance(x, y),
        )
        graphics.color = Color(rgb)
        graphics.fill(outline)
        graphics.stroke = java.awt.BasicStroke(
            HAIRLINE,
            java.awt.BasicStroke.CAP_ROUND,
            java.awt.BasicStroke.JOIN_ROUND,
        )
        graphics.draw(outline)
    }

    /** The closing hairline, in the drawing's own pixels: a quarter of a store pixel. */
    private const val HAIRLINE = SCALE * 0.5f

    /** [text] set one character at a time, each followed by [tracking] ems of air. */
    private fun drawTracked(
        graphics: Graphics2D,
        text: String,
        face: Font,
        x: Double,
        baseline: Double,
        tracking: Float,
    ) {
        val step = tracking * face.size2D
        var left = x
        for (character in text) {
            val layout = TextLayout(character.toString(), face, context)
            fill(graphics, layout, left, baseline, GOLD)
            left += layout.advance + step
        }
    }

    private fun trackedWidth(text: String, face: Font, tracking: Float): Double {
        val step = tracking * face.size2D
        var width = 0.0
        for (character in text) {
            width += TextLayout(character.toString(), face, context).advance + step
        }
        return width - step
    }

    private fun load(root: File, relative: String): Font {
        val file = File(root, relative)
        if (!file.isFile) {
            throw IllegalStateException(
                "the typeface is missing: ${file.path}; " +
                    if (relative == HAFS) "run ./gradlew :tools:run --args=fetch" else "restore it",
            )
        }
        return try {
            Font.createFont(Font.TRUETYPE_FONT, file)
        } catch (error: java.awt.FontFormatException) {
            throw IllegalStateException("the typeface is not readable: ${file.path}", error)
        } catch (error: IOException) {
            throw IllegalStateException("the typeface could not be read: ${file.path}", error)
        }
    }

    /**
     * The mark, read as the drawing it is.
     *
     * The file carries its own alpha and its own two tones, so the graphic
     * composites it over the field instead of recoloring a crop. A palette
     * that moves in forge.py moves here on the same emit, and a missing file
     * is a failure and not a blank space on the store's face (owner decision,
     * 1.1).
     */
    private fun mark(root: File): BufferedImage {
        val file = File(root, MARK)
        if (!file.isFile) {
            throw IllegalStateException("the mark is missing: ${file.path}")
        }
        val image = ImageIO.read(file)
            ?: throw IllegalStateException("the mark is not an image: ${file.path}")
        if (!image.colorModel.hasAlpha()) {
            throw IllegalStateException("the mark carries no alpha: ${file.path}")
        }
        return image
    }
}
