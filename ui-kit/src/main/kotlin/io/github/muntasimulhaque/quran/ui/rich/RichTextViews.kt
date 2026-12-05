package io.github.muntasimulhaque.quran.ui.rich

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.TextBlock
import io.github.muntasimulhaque.quran.core.TextBlockKind
import io.github.muntasimulhaque.quran.core.TextRun
import io.github.muntasimulhaque.quran.core.ScriptMix
import io.github.muntasimulhaque.quran.core.isHonorificOnly
import io.github.muntasimulhaque.quran.core.scriptMix
import io.github.muntasimulhaque.quran.ui.theme.KitabBody
import io.github.muntasimulhaque.quran.ui.theme.LocalPagePalette
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.TypeLadder
import io.github.muntasimulhaque.quran.ui.theme.LocalReadingVoice
import io.github.muntasimulhaque.quran.ui.theme.prose
import io.github.muntasimulhaque.quran.ui.theme.title

/**
 * Draws parsed runs with the manuscript's two voices: Literata for Latin and
 * Kitab's body face for Arabic. The body face covers every letter and every
 * prose punctuation mark the content carries, so no run is handed to the
 * platform to guess at. Footnote markers are accent superscripts, and no
 * styling is ever taken inside a word.
 *
 * A paragraph can carry Arabic at a much larger size than its Latin text, and
 * a superscript marker that sits above the line. The line height is therefore
 * taken from the tallest thing on the line, never from the Latin size alone:
 * otherwise the Arabic and the markers collide with the lines around them as
 * soon as the reader turns the text up. A block with no Arabic keeps the
 * Latin line exactly; see [lineHeightFor] for the two that carry it.
 *
 * The size and the line are the caller's and have no defaults: the reader's
 * own step is a decision a surface makes, and a default here was a third body
 * size (17 on a 27 line) that nothing chose (owner decision, 13.3).
 */
@Composable
fun TranslationBody(
    runs: List<TextRun>,
    sizeSp: Float,
    lineSp: Float,
    arabicSp: Float,
    modifier: Modifier = Modifier,
    onFootnote: ((Int) -> Unit)? = null,
    /** Opens an internal link the source wrapped, when the surface can. */
    onLink: ((String) -> Unit)? = null,
    /** The notes this text actually carries; null means every marker is a door. */
    footnoteNumbers: Set<Int>? = null,
    /**
     * The ink of the words. The reading's own ink is the default; a surface
     * drawn on a ground of its own, such as the share card's paper, passes
     * the ink of that ground instead (owner report, 5.9).
     */
    color: Color = LocalPagePalette.current.ink,
) {
    val voice = LocalReadingVoice.current
    val body = sizeSp
    val mix = scriptMix(runs)
    // A block whose only Arabic is the Prophet's ligature draws it at the
    // body's own size, so the air it needs is the body's: the full inline
    // Arabic air lifted every line of the paragraph by a third, which read as
    // double spacing (owner report, 16.6).
    val line = lineHeightFor(
        mix = mix,
        latinLine = lineSp,
        arabicSp = if (isHonorificOnly(runs)) body else arabicSp,
    )
    val base = voice.prose(body, line)
    Text(
        text = annotated(
            runs,
            arabicSize = arabicSp.sp,
            markerSize = markerSp(body, MarkerShare),
            // A symbol inside an all-Arabic block is part of that block and
            // takes its size; inside a Latin sentence it takes the
            // sentence's.
            symbolSize = if (mix == ScriptMix.ARABIC) arabicSp.sp else body.sp,
            quoteColor = color,
            onFootnote = onFootnote,
            onLink = onLink,
            footnoteNumbers = footnoteNumbers,
        ),
        style = base,
        color = color,
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * The line room one block gets, from the scripts it actually carries.
 *
 * Arabic draws its diacritics above and its descenders below letters, so an
 * Arabic paragraph needs more air than a Latin one. The mistake this fixes
 * (owner report, 13.3) was giving a whole Latin paragraph the Arabic
 * paragraph's air because one quotation appeared in it: every line of an
 * English tafsir paragraph breathed at the all-Arabic block's line for one
 * inline word.
 *
 * The two ratios are grounded in the sources' own glyphs, not in taste.
 * Kitab's ink in the tafsir's Arabic-only paragraphs needs 1.51 em at the
 * median, 1.67 em at the 90th percentile, 1.82 at the 99th, and 1.97 at the
 * very worst in a sample of 348 lines, so [ArabicAir] is 2.0, just past that
 * tail. The Arabic inside a mixed paragraph is shorter than the all-Arabic
 * block's, so [MixedAir] stays at 1.35: at the default tafsir size that is
 * about 32.4 dp of line for the 16 sp body with the 24 sp inline Arabic,
 * instead of the 48 dp the all-Arabic block takes, which is the rhythm that
 * made the tafsir's gaps even. A block whose inline Arabic is taller than
 * any the sources carry today would need this constant raised with it; the
 * measurement is written here so the next session can redo it rather than
 * guess.
 *
 * The tafsir read in Amiri until 14.4. Amiri's punctuation was
 * correct, but its ink reaches 2.5 em on the stacked marks and crowded the
 * 1.9 line; Hafs, the other candidate, is a Quran face whose prose
 * punctuation slots draw the Arabic footnote marker, so every comma became
 * a dotted circle. The tafsir reads in Kitab now, the body Naskh Quran.com
 * and Quran for Android use, which carries both the letters and the
 * punctuation and keeps the Quran's own line (owner decision, 14.4).
 */
private fun lineHeightFor(mix: ScriptMix, latinLine: Float, arabicSp: Float): Float = when (mix) {
    ScriptMix.LATIN -> latinLine
    ScriptMix.MIXED -> maxOf(latinLine, arabicSp * MixedAir)
    ScriptMix.ARABIC -> maxOf(latinLine, arabicSp * ArabicAir)
}

/** The air a Latin paragraph with an Arabic quotation gives the quotation. */
private const val MixedAir = 1.35f

/** The air an all-Arabic paragraph gives its diacritics: the Quran's own 2.0. */
private const val ArabicAir = 2f

/**
 * The share of the body a footnote marker is drawn at: 11 at the 16 sp
 * reading body, a figure that sits on the line without becoming a word.
 */
private const val MarkerShare = 11f / 16f

/**
 * The floor under a footnote marker's size. The marker is set at a share of
 * the body it annotates, so at the smallest translation step the share is
 * about 9 sp: a figure too small to read and too thin to tap (owner decision,
 * 14.0). Ten is the smallest that still reads
 * as a number, holds its own above the line, and gives the finger room.
 */
private const val MarkerFloor = 10f

/** A marker's size: its share of the body, never below [MarkerFloor]. */
private fun markerSp(bodySp: Float, share: Float) = maxOf(bodySp * share, MarkerFloor).sp
/**
 * The ranges the wash and the weight both carry, folded once against each
 * other and against the text: a range that reaches back into the one before
 * it is trimmed to where that one ended, a range that runs past the end
 * folds back to the last letter, and an empty one is dropped. The run
 * builder and the wash painter read the same list, so the ground can never
 * disagree with the ink it carries.
 */
internal fun foldedRanges(text: String, ranges: List<IntRange>): List<IntRange> {
    val out = ArrayList<IntRange>(ranges.size)
    var index = 0
    for (range in ranges) {
        val from = range.first.coerceIn(index, text.length)
        val to = (range.last + 1).coerceIn(from, text.length)
        if (to > from) out += IntRange(from, to - 1)
        index = to
    }
    return out
}

/**
 * A plain sentence with the matched words washed in the accent color. Used by
 * search results, where the text is a snippet rather than rich runs.
 *
 * The size and the line are the reader's own, passed in: a result is the same
 * text as the reading, and a reader who set the translation to a larger step
 * must not meet it small again in the sheet they searched from. The fixed base
 * it used to stand at was a size the reader could not move
 * (owner decision, 13.3).
 *
 * The matched words carry the Medium weight and the found ground. The ground
 * is drawn behind the shaped line, rounded the way the reading rounds the
 * same match when a result lands on the page: a background span paints
 * sharp corners, and this app keeps one shape language
 * (owner decision, 21.1).
 */
@Composable
fun HighlightedText(
    text: String,
    ranges: List<IntRange>,
    sizeSp: Float,
    lineSp: Float,
    modifier: Modifier = Modifier,
    style: TextStyle? = null,
    color: Color = LocalPagePalette.current.ink,
    maxLines: Int = 4,
) {
    // A snippet is reading, so it is set in the reading's own voice: the
    // interface face inside a result list put the book away the moment a
    // reader searched it (owner decision, 13.2).
    val voice = LocalReadingVoice.current
    val resolvedStyle = style ?: voice.prose(sizeSp = sizeSp, lineSp = lineSp)
    // The found word's ground is the accent's own family at the lightness the
    // warm tone carried, one step louder than the chosen ground
    // (owner decision, 21.0).
    val wash = LocalPagePalette.current.match
    val weight = FontWeight.Medium
    val folded = remember(text, ranges) { foldedRanges(text, ranges) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = buildAnnotatedString {
            var index = 0
            for (range in folded) {
                if (range.first > index) append(text.substring(index, range.first))
                withStyle(SpanStyle(fontWeight = weight)) {
                    append(text.substring(range.first, range.last + 1))
                }
                index = range.last + 1
            }
            if (index < text.length) append(text.substring(index))
        },
        style = resolvedStyle,
        color = color,
        maxLines = maxLines,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        onTextLayout = { layout = it },
        modifier = modifier
            .fillMaxWidth()
            .drawWithContent {
                layout?.let { result -> drawWash(result, folded, wash) }
                drawContent()
            },
    )
}

/**
 * Draws a document's paragraphs and its two levels of head.
 *
 * The size is the reader's own, so the whole document moves with it, and the
 * staircase is built from the body: a section head is the body's own size at
 * SemiBold, and a sub-section is the body's own size at Medium, two weight
 * levels the way Apple's Headline is 17 semibold against a 17 Body. The head
 * used to be a quarter again the body, which put it within a quarter point of
 * the passage title above it, and the sub-head used to be a fourth size,
 * which made three heavy lines where the document needs one. The two levels
 * are weight, not size, so a long reading never carries a ladder of big heads
 * (owner decision, 13.3).
 *
 * A head is set like a head and not like a paragraph: the heading breaker, no
 * hyphenation, [TypeLadder.TITLE_LINE] in Latin (1.6 in Bengali, through the
 * voice), and the heading semantics a screen reader navigates by. It carries a
 * step more air above it than the paragraph gap, so a sheet reads as sections
 * rather than as one run. The size and the line have no defaults: the
 * reader's own step is a decision the surface makes
 * (owner decision, 13.3).
 */
@Composable
fun RichBlocks(
    blocks: List<TextBlock>,
    sizeSp: Float,
    lineSp: Float,
    arabicSp: Float,
    modifier: Modifier = Modifier,
    /** The ink of the document; the reading's own unless a surface's ground differs. */
    color: Color = LocalPagePalette.current.ink,
    /** Opens an internal link the source wrapped, when the surface can. */
    onLink: ((String) -> Unit)? = null,
) {
    val voice = LocalReadingVoice.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Space.Block),
    ) {
        blocks.forEachIndexed { index, block ->
            val head = block.kind != TextBlockKind.PARAGRAPH
            val mix = scriptMix(block.runs)
            val drawn = when (block.kind) {
                TextBlockKind.HEADING -> TypeLadder.headingSp(sizeSp)
                TextBlockKind.SUBHEADING -> TypeLadder.subheadingSp(sizeSp)
                TextBlockKind.PARAGRAPH -> sizeSp
            }
            // The head and the sub-head share the body's size; their level is
            // the weight, SemiBold then Medium, so a section never reads as a
            // second title in a long passage.
            val headWeight = when (block.kind) {
                TextBlockKind.HEADING -> FontWeight.SemiBold
                TextBlockKind.SUBHEADING -> FontWeight.Medium
                TextBlockKind.PARAGRAPH -> FontWeight.Normal
            }
            val line = lineHeightFor(
                mix = mix,
                // The script's title leading, not its prose box: a 16 sp
                // head at 1.3 is Material's and Apple's own, and the face's
                // 1.485 box would add about 6 dp above and below every head.
                // An Arabic block still takes its own measured air below.
                latinLine = if (head) drawn * voice.titleRatio else lineSp,
                // The ligature alone is drawn at the block's size, so it
                // asks for the block's air and not the inline quotation's.
                arabicSp = if (isHonorificOnly(block.runs)) drawn else arabicSp,
            )
            Text(
                text = annotated(
                    block.runs,
                    arabicSize = arabicSp.sp,
                    markerSize = markerSp(sizeSp, MarkerShare),
                    symbolSize = if (mix == ScriptMix.ARABIC) arabicSp.sp else drawn.sp,
                    quoteColor = if (head) null else color,
                    onLink = onLink,
                ),
                style = if (head) {
                    voice.title(drawn, line, weight = headWeight, color = color)
                } else {
                    voice.prose(drawn, line, color = color)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (head) Modifier.semantics { heading() } else Modifier)
                    // A head opens a part of the prose, so it takes a step
                    // more air above it than the room between two paragraphs:
                    // the sheet reads as sections instead of as one run
                    // (owner decision, 13.2).
                    .padding(top = if (head && index > 0) Space.Section - Space.Block else 0.dp),
            )
        }
    }
}

@Composable
private fun annotated(
    runs: List<TextRun>,
    arabicSize: TextUnit,
    markerSize: TextUnit,
    /** The size a symbol in a sentence is drawn at: the sentence's own. */
    symbolSize: TextUnit,
    quoteColor: Color?,
    onFootnote: ((Int) -> Unit)? = null,
    onLink: ((String) -> Unit)? = null,
    footnoteNumbers: Set<Int>? = null,
): AnnotatedString {
    // The marker is a door to the note, so it wears the theme's one action
    // color, the same ink the reciter's name, the chevrons, and the note's
    // own sheet title wear: at a share of the body's size and in the body's
    // own tone it read as a smaller word and not as something to touch
    // (owner decision, 4.3). The accent clears the 4.5:1
    // the small figure needs on every ground: 8.1:1 on paper and
    // 8.5:1 on night.
    val markerColor = MaterialTheme.colorScheme.primary
    // What a quoted run falls back to where the caller has no quote color of
    // its own: the reading's ink, never the accent, which now
    // belongs to the marker alone.
    val quoteFallback = LocalPagePalette.current.ink
    return buildAnnotatedString {
        runs.forEach { run ->
            val marker = run.marker
            val link = run.link
            if (marker != null) {
                val style = SpanStyle(
                    // The marker is a door to the note; it wears the action
                    // color rather than the 0.75 alpha that measured 3.7:1 on
                    // paper, and rather than the reading's own secondary tone,
                    // which the sentence around it wears (owner decision,
                    // 4.3).
                    color = markerColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = markerSize,
                    // The shift is measured, not the platform's. Compose's
                    // own superscript lifts a figure a full cap height, which
                    // put the marker above the line it belongs to and, because
                    // a baseline shift counts toward the line's height, grew
                    // the line to make room for it: the marker of one line
                    // then sat in the gap under the line above. A
                    // third of the size is a raised figure that stays on its
                    // own line.
                    //
                    // The value is in **ems**, so it is a third and not a
                    // third of the size: this read `markerSize.value * 0.3f`
                    // and lifted every marker three whole ems, which put the
                    // markers of a paragraph in a band two lines above the
                    // text they belong to. It reached the store because the
                    // ayah card's frame photographs 2:255, whose six markers
                    // are three digits each, and the committed set was captured
                    // before the change.
                    baselineShift = BaselineShift(0.30f),
                    // Literata's own figures are lining (measured: every
                    // digit sits on the baseline at cap height), so the marker
                    // needs no figure feature at all. It wore "lnum", which
                    // asked for what the face already does.
                )
                val linkable = onFootnote != null &&
                    (footnoteNumbers == null || marker in footnoteNumbers)
                if (!linkable) {
                    // A marker with no note in the source is not a door. It
                    // stays a superscript, in the sentence's own ink, so a
                    // tap does not open an empty sheet and the reader is not
                    // told the note is somewhere it is not.
                    withStyle(style.copy(color = quoteFallback)) { append(marker.toString()) }
                } else {
                    // The marker is a door: tapping it opens the translator's
                    // note without moving the reader out of the sentence.
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "footnote-$marker",
                            styles = TextLinkStyles(style = style),
                            linkInteractionListener = { onFootnote(marker) },
                        ),
                    ) { withStyle(style) { append(marker.toString()) } }
                }
            } else if (link != null && onLink != null) {
                // A link the content wrapped: the reference's words wear the
                // action color and answer a tap, and the source's target is
                // handed to the surface that knows how to open it. A surface
                // with no handler keeps the words as plain type, so no
                // surface can draw a door that answers nothing (owner
                // decision, 19.7).
                val open = onLink
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "link-$link",
                        styles = TextLinkStyles(
                            style = SpanStyle(color = MaterialTheme.colorScheme.primary),
                        ),
                        linkInteractionListener = { open(link) },
                    ),
                ) {
                    withStyle(
                        SpanStyle(
                            fontWeight = if (run.bold) FontWeight.Medium else null,
                            fontStyle = if (run.italic) FontStyle.Italic else null,
                        ),
                    ) { append(run.text) }
                }
            } else if (run.arabic) {
                // One face for the tafsir's Arabic: Kitab's body text covers
                // every letter and every prose punctuation mark the content
                // carries, including the Urdu heh and the pre-shaped phrase
                // the source keeps, so no run falls through to the Hafs face
                // (owner decision, 14.4). No shipped content puts
                // bold or italic on an Arabic run, and synthesis is off, so
                // an emphasis that ever reached here would draw the face as
                // it is rather than a smeared or slanted copy of it.
                //
                // The Prophet's ligature is the one exception to the inline
                // size: it is a symbol inside a sentence, not a quotation, so
                // it takes the sentence's size and sits in the line. At the
                // quotation's size it stood a third above the words around it
                // (owner decision, 13.2).
                //
                // It reads a little low against capital letters, and that is
                // the glyph, not the layout: measured on the 19.0 store frame
                // at 1080 x 1920, the line carrying it is 42 px tall against
                // 41 and 39 for its neighbors in the same paragraph, its
                // baseline is the same row as theirs, and the only ink under
                // that baseline is 7 to 16 px of descender, which is what a "p"
                // or a "y" puts there on every other line. U+FDFA is a stacked
                // phrase with no ascender, so its mass sits between the
                // x-height and the baseline while the caps beside it start at
                // cap height. Nothing about it clips, crowds the next line, or
                // grows the line box, and it is left alone with this note so
                // the next session does not open it again: the only lever a
                // baseline shift would offer is a couple of pixels of optical
                // alignment, bought by re-growing the honourific-only blocks
                // that were deliberately given the body's own line (owner
                // decision, 19.1).
                withStyle(
                    SpanStyle(
                        fontFamily = KitabBody,
                        fontSize = if (RichText.isHonorific(run.text)) symbolSize else arabicSize,
                        color = if (run.quote) quoteColor ?: quoteFallback else Color.Unspecified,
                        fontSynthesis = FontSynthesis.None,
                    ),
                ) { append(run.text) }
            } else {
                withStyle(
                    SpanStyle(
                        // Emphasis is a step, not a shout: the bold run wears
                        // the face's Medium, so a word inside a paragraph
                        // cannot carry the same weight as the title above it
                        // (owner decision, 13.3).
                        fontWeight = if (run.bold) FontWeight.Medium else null,
                        fontStyle = if (run.italic) FontStyle.Italic else null,
                        color = if (run.quote) quoteColor ?: quoteFallback else Color.Unspecified,
                    ),
                ) { append(run.text) }
            }
        }
    }
}
