package io.github.muntasimulhaque.quran.tools

import java.awt.Rectangle

/**
 * The store cards: the one place the store's own words, palette, and geometry
 * are written.
 *
 * Each card is a real capture from the app's screenshot test, laid on the
 * app's own paper inside an outline drawn in the app's ink, under one line of
 * type set in the app's own Literata. The card around the capture is the
 * store's advertising; the screen inside it is the app, untouched.
 *
 * The compositor lives here and not on the device. Composing on the device
 * was the first shape and it was set aside: a caption change is the thing a
 * listing iterates on most, and on the device every one of those changes costs
 * a clean install and a capture leg, while a JVM compositor re-renders the
 * whole set in seconds and sits inside `:tools:test`, which is already a
 * release gate. The device was also the only place that could shape a
 * complex script, and the set is English by the owner's word, so nothing was
 * lost by moving it (owner decision, 22.4).
 *
 * The palette is the theme's own, cited by constant so a card can never
 * drift into a color the app does not wear: the paper field, the ink, the
 * muted line, and the gold are [io.github.muntasimulhaque.quran.ui.theme]'s
 * `PaperBackground` `#FBF9F4`, `PaperInk` `#292622`, `PaperMuted` `#5D5A55`,
 * and `Gold` `#856E18`, and the night card keeps that page's own ground and
 * word, `NightBackground` `#1C1A18`, `NightText` `#E5E2DB`, and its gold
 * `NightGold` `#DCB870`. The cards and the feature graphic are one face of
 * the same palette: paper, ink, and gold. The banner wears only the day
 * page's three, flat and unframed, because a printed page has no gradient;
 * the cards wear the gold measured for each of their own grounds.
 *
 * The type band is above the frame on every form. The band is one line tall
 * on every form because every headline is written to fit it, which leaves the
 * capture the widest share of the card (owner decision, 1.7).
 *
 * The capture is not fitted into a slot with air around it. Its rectangle is
 * the destination, so a uniformly scaled real screen fills the card's width,
 * keeps its own aspect ratio, and runs past the foot. The card clips it, and
 * the outline follows the same clipped edge. The clip is presentation and the
 * frame under it is the app, whole and unedited: no screen is retouched,
 * synthesized, or drawn (owner decision, 1.7).
 *
 * The ten inch form is the one geometric exception: its 1800 x 2560 page is
 * wider than the 9:16 card, so a full-width frame would draw its top edge as a
 * straight rule across the card. That page is fitted inside the card instead, with the
 * paper showing at its sides and foot, and a rounded outline again. The
 * recitation and share cards fit on the phone and the seven inch for their own
 * reason: their action sits at the foot of the glass.
 *
 * The top of every capture is cropped before it is drawn. The system bar is
 * the device's, not the app's, and an emulator can put a capture-time chip or
 * a stale status icon in it; the store card starts at the app's own head so a
 * frame can never sell the phone's chrome as the product (owner decision,
 * 1.7). The raw frame stays whole in `play-store/frames/`; the crop is one
 * paint-time inset and changes no file.
 *
 * The copy is a sentence a reader would say, never a feature's label, and it
 * is held to the listing by `StoreCardSheetTest`, which reads the same words
 * out of `play-store/listing.md`. The alt text is held to the listing the
 * same way, because Play asks for it beside every uploaded frame and a
 * description written only here is a second story.
 */
object StoreCardSheet {

    /**
     * One card: the capture it frames, its headline, the quiet sub-line that
     * only the first card carries, the description Play shows to a reader
     * who cannot see the picture, and whether the capture runs past the
     * card's foot.
     *
     * The recitation and the share cards do not bleed on the phone and the
     * seven inch form. Their one action is anchored at the foot of the glass,
     * so a bleeding frame cuts the pill or the Share buttons. The 10-inch form
     * fits every card for a different reason: its source page is wider than
     * the 9:16 card (owner decision, 1.7).
     */
    data class StoreCard(
        val frame: String,
        val headline: String,
        val sub: String?,
        val alt: String,
        val bleeds: Boolean = true,
    )

    /**
     * The three form factors Play asks for, each with its output canvas and
     * the raw capture it is composed from.
     *
     * The two sizes are separate because they are no longer the same. Every
     * card is 9:16, the shape Play recommends for large-screen placements,
     * while a capture keeps the shape the device actually has. The ten inch
     * frame is a portrait capture of the tablet standing up, so its reading
     * keeps the app's own line length instead of shrinking a landscape page
     * into the middle of a wide card (owner decision, 1.7).
     */
    enum class CardForm(
        val folder: String,
        val width: Int,
        val height: Int,
        val captureWidth: Int,
        val captureHeight: Int,
        val fitOnly: Boolean = false,
    ) {
        Phone("phone", 1080, 1920, 1080, 1920),
        Tablet7("tablet7", 1080, 1920, 1200, 1920),
        Tablet10("tablet10", 1440, 2560, 1800, 2560, fitOnly = true),
    }

    /**
     * One face of the card. Every value is an ARGB int whose RGB is the
     * theme's own color; the card's ground is opaque and the file carries no
     * alpha.
     */
    data class CardFace(
        val name: String,
        val ground: Int,
        val word: Int,
        val muted: Int,
        val rule: Int,
        val outline: Int,
    ) {
        /** Every color this face names, for the test that reads the theme. */
        val colors: List<Int> get() = listOf(ground, word, muted, rule, outline)
    }

    /** The day page: the paper field, the ink, and the ornament gold. */
    val paper = CardFace(
        name = "paper",
        ground = 0xFFFBF9F4.toInt(),
        word = 0xFF292622.toInt(),
        muted = 0xFF5D5A55.toInt(),
        rule = 0xFF856E18.toInt(),
        outline = 0xFF292622.toInt(),
    )

    /**
     * The night page. Its muted line is never drawn: no night card carries a
     * sub-line, and the field holds the night's own word so the face stays one
     * family rather than borrowing a color the page does not wear.
     */
    val night = CardFace(
        name = "night",
        ground = 0xFF1C1A18.toInt(),
        word = 0xFFE5E2DB.toInt(),
        muted = 0xFFE5E2DB.toInt(),
        rule = 0xFFDCB870.toInt(),
        outline = 0xFFE5E2DB.toInt(),
    )

    val faces: List<CardFace> = listOf(paper, night)

    /**
     * The cards that fit their whole page on the phone and the seven inch
     * form. Both carry their one action at the foot of the glass, so a bleed
     * would cut the control the card exists to show: the recitation pill and
     * the share sheet's two buttons. The 10-inch form fits every card, for the
     * separate reason that its source page is wider than the card. Every other
     * card on the phone and the seven inch bleeds (owner decision, 1.7).
     */
    val fitted: List<String> = listOf("02-recitation", "08-share-card")

    /**
     * The eight, in the order a reader meets them: the reading, the voice that
     * follows it, and the word meanings under it, then search, tafsir, and the
     * colors that explain the page, then the night page and the card the app
     * hands out. Each headline is under eight words, fits one line on every
     * form, and ends a sentence; the first card also says, in the sub, that
     * the reading is offline and free of ads and accounts.
     *
     * Listening and word meaning stand second and third because they are the
     * two things this app does that a shelf of Quran apps does not, and a
     * shopper rarely reads past the first three frames. Saved lost its card
     * and not its feature: three identical Remove rows and a half-empty sheet
     * were the weakest picture in the set, and the listing still says what the
     * reader keeps (owner decision, 1.7).
     *
     * The copy speaks to the reader rather than about the app (owner decision,
     * 2.8). The first card sells the place the app keeps, the recitation sells
     * the follow, the search sells the word that finds the verse, the tafsir
     * keeps its ease, the colors say what they mean, and the share card names
     * the object the app makes. The three languages and the wider search stay
     * in the listing: a card promises what the screen shows, and the screen
     * shows a word, not a language count. The word is the spine: the third
     * card opens its meaning, the fourth its reach through the Book, so the
     * same noun is deliberate rather than a repeated beat.
     */
    val cards: List<StoreCard> = listOf(
        StoreCard(
            frame = "01-reading",
            headline = "Open where you left off.",
            sub = "Offline. No ads. No account.",
            alt = "Quran reading with Arabic text, English translation, tajweed colors, and the surah and juz above.",
        ),
        StoreCard(
            frame = "02-recitation",
            headline = "Follow the recitation.",
            sub = null,
            alt = "Al-Fatihah with the recitation pill and the word being recited highlighted on the page.",
            bleeds = false,
        ),
        StoreCard(
            frame = "03-word-meaning",
            headline = "Understand every word.",
            sub = null,
            alt = "A held Arabic word with its English meaning, root, dictionary form, and pronunciation.",
        ),
        StoreCard(
            frame = "04-search",
            headline = "A word finds the verse.",
            sub = null,
            alt = "Search results for mercy with matching words highlighted in English translations.",
        ),
        StoreCard(
            frame = "05-tafsir",
            headline = "Tafsir, one tap away.",
            sub = null,
            alt = "Ibn Kathir tafsir in English open on Al-Baqarah 2:255.",
        ),
        StoreCard(
            frame = "06-tajweed",
            headline = "Tajweed rules, in color.",
            sub = null,
            alt = "The Tajweed colors page explaining each color family with an Arabic example and its rules.",
        ),
        StoreCard(
            frame = "07-dark-reading",
            headline = "Gentle after dark.",
            sub = null,
            alt = "The same Quran reading in the night theme, with calm text and tajweed colors on a dark page.",
        ),
        StoreCard(
            frame = "08-share-card",
            headline = "Send an ayah as a card.",
            sub = null,
            alt = "The ayah share sheet with a designed image card, English translation, and Share image action.",
            bleeds = false,
        ),
    )

    /**
     * Where a card's parts stand.
     *
     * A card is a stack of fixed bands: the headline, the sub-line, the gold
     * rule, and the frame's slot. The bands keep their heights, so the frame
     * sits at the same place on every card of a form however a caption wraps,
     * and a one-line caption is centered in the band a two-line caption fills.
     */
    data class StoreCardLayout(
        val form: CardForm,
        val displaySize: Int,
        val displayLeading: Int,
        val displayLines: Int,
        val labelSize: Int,
        val ruleWidth: Int,
        val ruleHeight: Int,
        val frame: Rectangle,
        val pad: Int,
        val stroke: Int,
        val radius: Int,
        val textX: Int,
        val textWidth: Int,
        val displayTop: Int,
        val displayHeight: Int,
        val labelTop: Int,
        val labelHeight: Int,
        val ruleY: Int,
    )

    /**
     * The system bar's height in a raw capture. Every card starts at the app's
     * own head, so this many pixels are dropped from the top of every frame
     * before it is drawn. It is one inset for all three forms because the
     * store card is the same object at three sizes, and 80 pixels covers the
     * bar at both the phone's and the tablets' densities (owner decision, 1.7).
     */
    const val statusBarCrop: Int = 80

    /**
     * The air under a card that does not bleed. The recitation and share
     * cards fit their whole page above this line, so the outline closes on the
     * paper instead of being cut by the card's foot (owner decision, 1.7).
     */
    const val fitMargin: Int = 24

    /**
     * The 1080 x 1920 phone card. The capture fills 1008 of the 1080 pixels
     * and runs past the foot, so the page is the card and the paper is its
     * margin rather than its surround. The corner radius stays 40: the app's
     * own head starts below the status bar, so a 40-pixel round clips paper
     * and never a control (owner decision, 22.4, tightened 1.7).
     */
    val phoneLayout = StoreCardLayout(
        form = CardForm.Phone,
        displaySize = 84,
        displayLeading = 100,
        displayLines = 1,
        labelSize = 46,
        ruleWidth = 168,
        ruleHeight = 6,
        frame = Rectangle(36, 432, 1008, 1717),
        pad = 8,
        stroke = 4,
        radius = 40,
        textX = 36,
        textWidth = 1008,
        displayTop = 88,
        displayHeight = 104,
        labelTop = 208,
        labelHeight = 64,
        ruleY = 336,
    )

    /**
     * The 1080 x 1920 seven inch card. The raw frame is 1200 x 1920 and the
     * destination keeps that shape exactly (1008 x 1546), so the page is
     * resampled once and never stretched.
     */
    val tablet7Layout = StoreCardLayout(
        form = CardForm.Tablet7,
        displaySize = 84,
        displayLeading = 100,
        displayLines = 1,
        labelSize = 46,
        ruleWidth = 168,
        ruleHeight = 6,
        frame = Rectangle(36, 432, 1008, 1546),
        pad = 8,
        stroke = 4,
        radius = 40,
        textX = 36,
        textWidth = 1008,
        displayTop = 88,
        displayHeight = 104,
        labelTop = 208,
        labelHeight = 64,
        ruleY = 336,
    )

    /**
     * The 1440 x 2560 ten inch card, standing up.
     *
     * The 1800 x 2560 capture is wider than the 9:16 card. A frame that ran
     * edge to edge would draw its top edge as a straight line under the gold
     * rule, which reads as a divider rather than as a device; the page is
     * therefore fitted inside the card, 18 pixels in at each side and 114 at
     * the foot, and its outline is a rounded edge again. At 1404 pixels wide
     * it still holds 97.5 percent of the card (owner decision, 1.7).
     */
    val tablet10Layout = StoreCardLayout(
        form = CardForm.Tablet10,
        displaySize = 112,
        displayLeading = 132,
        displayLines = 1,
        labelSize = 64,
        ruleWidth = 224,
        ruleHeight = 8,
        frame = Rectangle(18, 512, 1404, 1934),
        pad = 12,
        stroke = 6,
        radius = 40,
        textX = 48,
        textWidth = 1344,
        displayTop = 112,
        displayHeight = 140,
        labelTop = 280,
        labelHeight = 84,
        ruleY = 448,
    )

    val layouts: List<StoreCardLayout> = listOf(phoneLayout, tablet7Layout, tablet10Layout)

    fun layout(form: CardForm): StoreCardLayout = layouts.first { it.form == form }

    /** The face a card is drawn on: the night card is the night page. */
    fun faceOf(card: StoreCard): CardFace =
        if (card.frame == "07-dark-reading") night else paper
}
