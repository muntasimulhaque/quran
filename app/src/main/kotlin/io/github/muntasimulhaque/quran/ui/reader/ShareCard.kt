package io.github.muntasimulhaque.quran.ui.reader

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.muntasimulhaque.quran.R
import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.TextRun
import io.github.muntasimulhaque.quran.core.localizedDigits
import io.github.muntasimulhaque.quran.data.Ayah
import io.github.muntasimulhaque.quran.ui.ReaderViewModel
import io.github.muntasimulhaque.quran.ui.kit.ReferenceLabel
import io.github.muntasimulhaque.quran.ui.rich.TranslationBody
import io.github.muntasimulhaque.quran.ui.rich.TajweedText
import io.github.muntasimulhaque.quran.ui.theme.LocalReadingVoice
import io.github.muntasimulhaque.quran.ui.theme.TypeLadder
import io.github.muntasimulhaque.quran.ui.theme.amiriDisplay
import io.github.muntasimulhaque.quran.ui.theme.arabicStyle
import io.github.muntasimulhaque.quran.ui.theme.PaperTajweed
import io.github.muntasimulhaque.quran.ui.theme.Gold
import io.github.muntasimulhaque.quran.ui.theme.Lapis
import io.github.muntasimulhaque.quran.ui.theme.PaperBackground
import io.github.muntasimulhaque.quran.ui.theme.PaperHairline
import io.github.muntasimulhaque.quran.ui.theme.PaperInk
import io.github.muntasimulhaque.quran.ui.theme.PaperMuted
import io.github.muntasimulhaque.quran.ui.theme.PaperSurface
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.rememberHafs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The widths a card may take, narrowest first.
 *
 * The card is one column of reading at 320 dp, the width that shows a phone
 * ayah well. Its height is the ayah's and not a design number, so a long
 * ayah would otherwise be a strip: at 320, Al-Baqarah 2:255 is 1:3 and
 * 2:282 is 1:9, and a receiver that clamps a tall picture at 1280 px shows
 * the longest one about 174 px wide. But the reason a card widens is bigger
 * than the strip: a feed gives a picture the feed's own width only while
 * the picture stands within [ShareCardFeedLimit], and a taller one is shown
 * whole in a shorter box, standing narrow with the feed's ground where the
 * width should be (owner report, 21.7). The card therefore widens, in 80 dp
 * steps up to the 560 that is still narrower than the reading's own 600 dp
 * page, until it stands inside the limit; the longest ayahs, which overflow
 * every rung, take the 560, the closest any card gets. [shareCardWidth]
 * picks the rung from the measured card, and the preview and the capture
 * both read that one answer (owner decision, 21.7).
 */
internal val ShareCardWidths = listOf(320.dp, 400.dp, 480.dp, 560.dp)

/**
 * The tallest card a feed still shows at its own width: five quarters as
 * tall as it is wide, the 4:5 portrait (1080 by 1350) that Meta names as
 * the feed's own shape for a single picture.
 *
 * A chat clamps pixels and a feed clamps shape. The card's former aim, a
 * 1:2 portrait, is a chat picture: a receiver that clamps a tall picture's
 * pixels shows it whole, only smaller. But Facebook's feed, and Instagram's,
 * hold a picture to 4:5 before they give it the feed's width, and a taller
 * one is contained into a shorter box or center-cropped on the surfaces
 * that crop, which is what the owner's shared 2:255 card met: it left the
 * app at 1:2.15 and Facebook stood it narrow (owner report, 21.7). At the
 * ladder's 560 the same card stands near a square and takes the feed's
 * whole width, so the card aims inside this limit rather than at a shape
 * of its own choosing (owner decision, 21.7).
 */
internal const val ShareCardFeedLimit = 1.25f

/** One measured card: the width it was drawn at, and the height it took. */
internal data class ShareCardMeasure(val width: Dp, val height: Dp) {
    /** The height per one unit of width: the card's own shape. */
    val ratio: Float get() = if (width.value > 0f) height.value / width.value else 0f
}

/**
 * The narrowest rung whose card stands inside [ShareCardFeedLimit].
 *
 * [measures] are the cards measured narrowest first, and every wider rung
 * is shorter still, so the search stops at the first width inside the
 * limit and no wider one is needed. A card that overflows every measured
 * rung takes the last one, the widest, which is the closest any rung gets
 * to the limit; an empty list keeps the ladder's first width. The
 * arithmetic is here so a JVM test can pin the rule without a screen, which
 * is the only way a card's shape can be read back.
 */
internal fun shareCardWidth(measures: List<ShareCardMeasure>): Dp {
    for (measure in measures) {
        if (measure.ratio <= ShareCardFeedLimit) return measure.width
    }
    return measures.lastOrNull()?.width ?: ShareCardWidths.first()
}

/**
 * One ayah, ready to become a picture: the Arabic, the first translation the
 * reader has on, the reference, and the plain text that rides beside the
 * image for the receiving app to use.
 *
 * The translation is the first enabled pack, the same one search and the
 * plain share text read, so a card and its caption can never disagree. Its
 * footnote markers are dropped from the card: a superscript that cannot be
 * tapped is a number with no door behind it.
 */
internal data class ShareCard(
    val arabic: String,
    val tajweed: String = "",
    val translation: List<TextRun>,
    val reference: String,
    val text: String,
    /** The surah's own name, drawn in the ornament's hand when it is here. */
    val surahArabic: String? = null,
)

/**
 * Reads everything the card draws, off the main thread. The reference and
 * the plain text are built the same way the share text builds them, so the
 * image and the words say the same ayah.
 */
internal suspend fun loadShareCard(
    context: Context,
    viewModel: ReaderViewModel,
    ayah: Ayah,
): ShareCard = withContext(Dispatchers.IO) {
    val line = viewModel.readingRow(ayah.number)?.translations?.firstOrNull()
    val runs = line?.text?.text
        ?.takeIf { it.isNotBlank() }
        ?.let { text -> RichText.footnotes(text).filter { it.marker == null } }
    val surah = viewModel.surahOf(ayah.number)
    val name = surah?.nameSimple
        ?: context.getString(R.string.surah_fallback_name, ayah.surah)
    val locale = java.util.Locale.forLanguageTag(viewModel.readingLanguage)
    ShareCard(
        arabic = ayah.text,
        tajweed = ayah.tajweed,
        translation = runs.orEmpty(),
        reference = localizedDigits("$name ${ayah.surah}:${ayah.ayah}", locale),
        text = viewModel.ayahShareText(ayah),
        surahArabic = surah?.nameArabic,
    )
}

/**
 * The card as an image: the surah's own name, the reference that names the
 * ayah, the ayah in the reading's own Arabic face, its translation under it,
 * and the app's mark at the foot.
 *
 * The card wears the manuscript paper whatever theme the reader is reading
 * in: this picture leaves the app and lands in a chat or a feed, and the
 * app's own face is what the people there should see. Its type is fixed and
 * never follows the phone's font size, for the same reason: a picture is one
 * artifact shared with everyone, while the reading itself stays as large as
 * the reader asked for. The colors are the theme's own, reached through a
 * MaterialTheme of the paper, so the shared card and the app are one hand.
 */
@Composable
internal fun AyahShareCardContent(card: ShareCard, modifier: Modifier = Modifier) {
    val hafs = rememberHafs()
    // The app's mark, sized for a foot: the launcher's own drawing, in the
    // theme's ink on the card's own paper (owner decision, 10.0: at
    // a foot's size one ink reads where the thin ornament gold did not).
    val mark = painterResource(R.drawable.ic_share_mark)
    val paper = lightColorScheme(
        primary = Lapis,
        background = PaperBackground,
        onBackground = PaperInk,
        surface = PaperSurface,
        onSurface = PaperInk,
        onSurfaceVariant = PaperMuted,
        outline = PaperHairline,
    )
    MaterialTheme(colorScheme = paper) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(start = 26.dp, end = 26.dp, top = 30.dp, bottom = Space.Gutter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The card is one plaque with two axes and one center line. The
            // labels stand on the center: the surah's own name in the
            // ornament's hand, the reference that names the ayah, and the app's
            // foot. Each body of text stands on the edge its script reads from:
            // the ayah on the right, because Arabic is read from the right, and
            // its translation at the start, because English and Bangla are read
            // from the left. Before this the whole card was centered, which put
            // a four-line translation on a ragged axis with no straight edge,
            // and before that four alignments met with the labels alternating
            // too (owner report, 12.5); this is the card as the reading draws
            // it, a verse on its own edge and its meaning at the page's (owner
            // decision, 12.5).
            card.surahArabic?.takeIf { it.isNotBlank() }?.let { arabicName ->
                Text(
                    text = arabicName,
                    style = amiriDisplay(TypeLadder.SHARE_NAME_SP, Gold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ReferenceLabel(
                text = card.reference,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (card.surahArabic.isNullOrBlank()) 0.dp else Space.Line),
            )
            TajweedText(
                // The card is paper whatever the reader's page. The theme's own
                // palette would put the night tones on this white ground (owner
                // report, 10.4: the QPC rebuild audit).
                text = AnnotatedString(card.arabic),
                code = card.tajweed,
                colors = PaperTajweed,
                enabled = true,
                // The verse is the card's fixed specimen, and its numbers
                // are the reading's own at the step it ships on: 26 on a 52
                // line (2.0, the Quran Foundation's own QPC Hafs leading),
                // the translation at the voice's 16 and 1.5 line, and the
                // inline Arabic at 24, the reading's one stand for Arabic
                // beside prose. The card's ratio is the page's 1.625, not a
                // third one (owner decision, this version: 24/16 had drifted
                // from the reading when 13.7 raised the verse to 26).
                style = arabicStyle(
                    hafs,
                    TypeLadder.SHARE_ARABIC_SP,
                    TypeLadder.SHARE_ARABIC_SP * 2f,
                    MaterialTheme.colorScheme.onSurface,
                ),
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Space.Block),
            )
            if (card.translation.isNotEmpty()) {
                TranslationBody(
                    runs = card.translation,
                    // The meaning sits close under the verse it renders, one
                    // row's gap, while the header above the verse keeps a
                    // block's: the gaps say what belongs with what (owner
                    // decision, 12.5).
                    modifier = Modifier.padding(top = Space.Row),
                    sizeSp = LocalReadingVoice.current.style.fontSize.value,
                    lineSp = LocalReadingVoice.current.style.lineHeight.value,
                    // The inline Arabic is a step under the card's verse:
                    // 24 against the 26, the reading's own relation.
                    arabicSp = TypeLadder.SHARE_INLINE_SP,
                    // The card is parchment whatever page the reader is on,
                    // so its words wear the paper ink and never the night
                    // page's softer tone.
                    color = PaperInk,
                )
            }
            Row(
                modifier = Modifier.padding(top = Space.Section),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppMark(mark = mark, modifier = Modifier.size(20.dp))
                Text(
                    // The card carries the store's own name, not the
                    // launcher's: this picture leaves the app and lands where
                    // nobody knows what the icon on the home screen says (owner
                    // decision, 9.9).
                    text = stringResource(R.string.share_card_name),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = Space.Line),
                )
            }
        }
    }
}

/**
 * The app's mark at a foot's size: the launcher's own drawing, the whole mark
 * in the theme's ink, carried by the drawable on the card's own paper, so the
 * foot is the same drawing the home screen shows, never a tint of it. The
 * same shape fills the reminder's small icon, where the shade paints it in
 * the notification color, because a small icon is read as an alpha mask.
 */
@Composable
private fun AppMark(mark: Painter, modifier: Modifier = Modifier) {
    Image(
        painter = mark,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
