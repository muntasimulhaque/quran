package io.github.muntasimulhaque.quran.ui.theme

import androidx.compose.ui.unit.dp

/**
 * The room every surface keeps, named instead of typed: two surfaces that
 * carry the same kind of break leave the same room for it, so the app reads as
 * one hand from the reading to the settings.
 *
 * The reading draws no rules between its parts, so these gaps are the
 * separators: a word list under its ayah, a translation under the words, a
 * reference under the translation. A gap that carries meaning is chosen once
 * here rather than nudged at each call site.
 *
 * The ladder is vertical. The three numbers under it are the page: how far a
 * word stands from the edge of the glass, how wide the page it stands on is
 * allowed to be, and how far a wash reaches past its words.
 *
 * **The air above a head is more than the air under it, and the air under it is
 * more than the air inside the block** (owner decision, 19.1). The
 * reading's block is a head, the verse, and the meaning under it; when the
 * three gaps fall within a few dp of each other the page stops grouping them,
 * and an ayah's number reads as a caption between two paragraphs rather than
 * as the head of the verse below. The head's own 48 dp target holds its room
 * above the words it names, so the number sits [Tight] from its verse while the
 * verse stands [Block] from its meaning and two verses stand [Row] and
 * [Row] apart. A surface that adds a head of its own (the tajweed legend's
 * families) keeps the same order: the smallest gap inside a family, a larger
 * one between them.
 */
object Space {

    /** A label and the thing it names. */
    val Tight = 4.dp

    /** Two lines of one thought. */
    val Line = 8.dp

    /** One row's own head and foot: the room a list row keeps around its lines. */
    val Row = 12.dp

    /**
     * The room a drawn shape keeps from its own edge, and the one gap
     * between two shapes that each keep it.
     *
     * Ten places drew this number as a bare 10 while the ladder held 8 and
     * 12 and nothing between: a popup's first and last rows stand this far
     * off its 20 dp corner (`PopupGutter` and `PopupGap` in `AppPopup`), a
     * scale's first and last stops stand this far inside its rail, a
     * capsule stands this far above the phone's bar and this far above the
     * line a download draws under it, the listening menu keeps it at its
     * sides, and the wash of a verse keeps it above and below the Arabic on
     * a page that draws the translation too. It is not a break between two
     * thoughts: it is the air inside a shape's own outline, between [Line]
     * and [Row] so a shape never reads as a row (owner decision, 1.9).
     */
    val Rim = 10.dp

    /**
     * Two actions side by side: the room between the shapes the reader sees.
     *
     * The gap is measured pill to pill, not target to target, because the two
     * answers are read as two shapes and the invisible 48 dp each one keeps is
     * not part of what the eye separates. Every pair in the app stands on this
     * one number: the share sheet's two doors, the time page's Cancel and Set,
     * the remove question, the note's Clear and Save, the reminder card's Not
     * now and Turn on, and the download band's Close and Retry. It was 12 dp,
     * and the time page's pair drew 20 (the platform lays its own action row 8
     * dp apart and the app added the 12 on top), which is the one the owner's
     * eye approved (owner decision, 18.8). The shapes are 36 dp tall
     * at the default type, so 20 dp between them reads as two answers; 12 read
     * as one crowded pair, and a pair that changes width with a platform
     * constant is not a decision at all. The order of the pair is the button's
     * own rule: the quiet word leads and the filled answer trails.
     */
    val Action = 20.dp

    /** Two thoughts in one block: the ayah and its word list. */
    val Block = 16.dp

    /**
     * Two blocks: one ayah and the next, a page and its heading, and every
     * fact on the word meaning sheet, each a labeled block of its own.
     */
    val Section = 24.dp

    /** The room a sheet leaves under its last row. */
    val SheetFoot = 28.dp

    /**
     * The least air between a word and the edge of the glass.
     *
     * The reading's verse, its translation, the word list under it, a search
     * result, a settings row, a footnote, a tafsir passage, and the reminder
     * offer all begin on this line and end on its mirror.
     *
     * It is the floor, not the width. A glass narrow enough to hold a page
     * takes this much on each side and no more, which is every phone and the
     * seven inch tablet standing up, so a line runs as far as its paper
     * allows. A glass wider than a page keeps this much air inside the page
     * and puts the rest of its width outside it, and that half of the rule
     * belongs to [Measure] (owner decision, 17.6).
     *
     * It was 28, and 28 was a page's own air rather than the app's: the
     * platform's own compact margin is 16, so every phone ran 12 dp inside
     * its own paper at every edge, from the search field's head to the last
     * footnote. On the store's phone the line then held about 44 characters
     * of the translation at the shipped size, under the 45 to 75 a line of
     * reading is drawn for, and the sheet's words stood so far in from the
     * sheet's edge that a tafsir read as a page inside a page. 20 is the cut
     * that leaves the paper's own strip: the wash of a chosen ayah still
     * stands 12 dp from the glass, a 48 dp control still keeps 8, and every
     * line moved into the range it is read in. The width of a page did not
     * move with it: [Measure] still holds a wide glass to 600 dp, so the ten
     * inch screen reads the line it read before and only a sheet's own edge
     * moved out (owner decision, 17.6: 28 to 20).
     *
     * A shape that answers a touch may reach outside the line (a row's press
     * card, the wash of a chosen ayah), and a card holds its own words inside
     * its own padding. The words that stand on the page are these.
     */
    val Gutter = 20.dp

    /**
     * The widest a line of reading may run: the page's measure.
     *
     * A window holding no more than this is the page. Its words stand
     * [Gutter] inside the glass and the line runs to the other side, which is
     * every phone and the seven inch tablet in its portrait. A window wider
     * than a page is a page on a desk: the words keep this width, centered,
     * and the glass keeps what is left as margin, so the ten inch screen reads
     * the page the seven inch screen already reads.
     *
     * 600 is the width Android itself calls a tablet (`sw600dp`), the width at
     * which a phone's window stops being a phone's window, and it is also,
     * today, the seven inch tablet's own page: edge to edge at 600. So the
     * number is the platform's, not a guess, and it changes no screen but the
     * ones that had grown past it.
     *
     * It is a length of paper and never a count of characters. The app used to
     * stop every column at 65 characters, and a line that shortened when a
     * reader turned the text down is the shape of that mistake (owner decision,
     * 12.6: the character measure stays gone). At 600 dp the five text sizes
     * change how many words a line holds and never how wide the page is, which
     * is what a printed page does (owner decision, 12.7).
     */
    val Measure = 600.dp

    /**
     * How far the wash of a chosen or playing ayah reaches past its words.
     *
     * A tint whose edge fell on the letters would read as a highlight painted
     * on the Quran rather than as the paper under it, so the reading's list
     * keeps its page's margin less this on each side and the wash reaches this
     * far past the words it stands behind.
     */
    val WashInset = 8.dp
}
