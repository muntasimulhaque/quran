package io.github.muntasimulhaque.quran.ui.playback

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.feature.playback.R
import io.github.muntasimulhaque.quran.playback.ListenOption
import io.github.muntasimulhaque.quran.ui.kit.PopupMeasure
import io.github.muntasimulhaque.quran.ui.kit.ChoiceRow
import io.github.muntasimulhaque.quran.ui.kit.formatBytes
import io.github.muntasimulhaque.quran.ui.kit.contentPackFullName
import io.github.muntasimulhaque.quran.ui.kit.contentPackStyle

/**
 * The reciters, as the list the playing pill carries.
 *
 * One list, in one shape, in one place: the playing pill carries it at the
 * head of its listening panel, and nothing else draws it. The settings page
 * that drew the same choice left in 2.6, because two doors to one choice had
 * drifted: the pill closes this list while a package is on its way, where the
 * page stayed open, and a voice chosen there during a fetch was overwritten
 * by the voice the fetch delivered (owner decision, 2.6). A reciter who is
 * already chosen wears the app's one leading radio mark, so
 * the pill and the page draw the same control and a screen reader hears the
 * chosen row as the chosen one; every other row says what that reciter would
 * still need for the surah at hand, so the choice is made with the price in
 * view rather than by trying it (owner decision, 16.1).
 *
 * The download offer carries this list too, in its own popup: its line is a
 * 48 dp door, and a reader who is about to spend a megabyte can choose the
 * voice it is spent on (owner decision, 16.2).
 *
 * The row's title is the whole name of the voice and its second line leads
 * with the style the recording is recited in: "Mahmoud Khalil Al-Husary" over
 * "Murattal · 675 KB". A reader choosing who they will hear deserves the name
 * the credit gives and the style the recording is, where the pill, one row of
 * words, keeps the short name (owner decision, 24.6).
 *
 * The rows fill the popup, which is drawn at the pill's own [PopupMeasure],
 * also the measure of the anchor the playing pill hangs it from, so the list
 * stands on the capsule's center rather than beside the word that opened it
 * (owner report, 7.4).
 */
@Composable
internal fun ReciterChoices(
    options: List<ListenOption>,
    /** The reciter in use, by id; null where none of them is. */
    selected: String?,
    onChoose: (String) -> Unit,
) {
    options.forEach { option ->
        val price = if (option.bytes > 0L) {
            formatBytes(option.bytes)
        } else {
            stringResource(R.string.playback_reciter_ready)
        }
        val style = contentPackStyle(option.style, option.styleBn)
        ChoiceRow(
            title = contentPackFullName(option.name, option.nameFull, option.nameFullBn),
            subtitle = if (style.isBlank()) {
                price
            } else {
                stringResource(R.string.playback_reciter_line, style, price)
            },
            selected = option.reciter == selected,
            radio = true,
            onClick = { onChoose(option.reciter) },
        )
    }
}
