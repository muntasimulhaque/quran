package io.github.muntasimulhaque.quran.ui.playback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.muntasimulhaque.quran.data.DownloadError
import io.github.muntasimulhaque.quran.feature.playback.R
import io.github.muntasimulhaque.quran.playback.ListenFetch
import io.github.muntasimulhaque.quran.ui.kit.DownloadLine
import io.github.muntasimulhaque.quran.ui.kit.TextButton
import io.github.muntasimulhaque.quran.ui.kit.contentPackName
import io.github.muntasimulhaque.quran.ui.kit.floatingLift
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.Stroke
import io.github.muntasimulhaque.quran.uikit.R as UiKitR

/**
 * A recitation's package on its way: the reciter over the surah, its size,
 * and the percent, with the app's one X at the end and the progress line
 * under the row. When the transfer fails, the same row says so and offers
 * Retry.
 *
 * **Play is the word** (owner decision, 1.8, overriding 16.1, 16.2, and
 * 17.2). This bar used to be the offer: a row that named the package and
 * asked Download before anything was fetched, so a reader going from surah
 * to surah tapped Play and then Download every time. The word sheet's
 * speaker has always taken a tap as the word (owner decision, 18.7), and
 * the recitation now does the same: the tap on Play fetches the timings and
 * the audio at once, on whatever network the phone is on, and this bar is
 * the transfer that follows. The offer had no X because it was a question;
 * this is a transfer, so it keeps the one X the app draws, and a page tap
 * leaves it alone (owner decision, 17.2).
 *
 * **The line says what is on its way** (owner report, 9.3). The reader no
 * longer sees the size before spending it, so the transfer's own line names
 * the surah and its size beside the percent, the same words the pill's own
 * transfer draws, and the X is the way out if the price is wrong.
 *
 * The bar stands at the pill's own [PillMeasure], so the transfer and the
 * playing pill that follows it are one width (owner decision, 9.7). The
 * progress line stands in the room kept under the row, never across a
 * control's press shape.
 */
@Composable
internal fun ListenFetchBar(
    fetch: ListenFetch,
    /**
     * The surah's name and its size, in the reader's words, for the line
     * under the reciter. The caller builds it, because the app's join of a
     * name and a size lives in the app's own strings.
     */
    label: String,
    /** The reader's Retry after the transfer failed. */
    onRetry: () -> Unit,
    /** The one X the app keeps: abort a package on its way. */
    onCancelDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val largeText = isLargePlaybackText()
    val progress = fetch.progress
    val failure = if (fetch.failed) {
        stringResource(
            if (fetch.failure == DownloadError.Storage) {
                UiKitR.string.failure_storage
            } else {
                UiKitR.string.failure_download
            },
        )
    } else {
        null
    }
    val title = when {
        failure != null -> failure
        progress != null -> stringResource(
            R.string.playback_downloading_named,
            label,
            (progress * 100).toInt(),
        )
        // A fetch is born on its way and fails into the line above, so this
        // is the one frame between the two: the package, named, with no
        // percent to add yet.
        else -> label
    }
    // The state's sentence is two lines wherever it is a failure: the app's
    // one failure line is longer than the capsule's room for one line, and a
    // reader told to "check yo..." has not been told anything (owner decision,
    // 1.8). A transfer's line beside its percent stays one line.
    val titleMaxLines = if (largeText || failure != null) 2 else 1
    Box(
        modifier = modifier
            // The caller's gutters come first, then the pill's one measure:
            // the transfer is the same width as the playing pill and takes it
            // before its shape is drawn (owner decision, 16.1).
            .widthIn(max = PillMeasure)
            .fillMaxWidth()
            .floatingLift(Radii.Pill)
            .clip(Radii.Pill)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .testTag("listen-fetch-bar"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = if (progress != null) ProgressRoom else 0.dp),
        ) {
            if (largeText) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = PillEndAir,
                            end = PillAir,
                            top = PillAir,
                            bottom = PillAir,
                        ),
                ) {
                    FetchWords(
                        fetch = fetch,
                        title = title,
                        announce = failure != null,
                        titleMaxLines = titleMaxLines,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = PillAir),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FetchAnswer(progress != null, onRetry, onCancelDownload)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = PillEndAir,
                            end = PillAir,
                            top = PillAir,
                            bottom = PillAir,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FetchWords(
                        fetch = fetch,
                        title = title,
                        announce = failure != null,
                        titleMaxLines = titleMaxLines,
                        modifier = Modifier.weight(1f, fill = true),
                    )
                    // A glyph answer draws its circle inside its target, so
                    // its lead gives that inset back; a word answer takes the
                    // gap whole (owner decision, 16.2).
                    Spacer(Modifier.width(if (progress != null) GlyphLead else WordsGap))
                    FetchAnswer(progress != null, onRetry, onCancelDownload)
                }
            }
        }
        // The same drawn line the playing pill wears, so a download is one
        // shape whatever pill carries it (owner decision, 1.8).
        if (progress != null) {
            Box(Modifier.matchParentSize()) {
                DownloadLine(
                    progress = progress,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = Space.Block)
                        .padding(bottom = Space.Line)
                        .height(Stroke.Rule)
                        .testTag("download-line"),
                )
            }
        }
    }
}

/** The transfer's lockup: the reciter over the line that says what is on its way. */
@Composable
private fun FetchWords(
    fetch: ListenFetch,
    title: String,
    announce: Boolean,
    titleMaxLines: Int,
    modifier: Modifier,
) {
    TransferWordsBlock(
        name = contentPackName(fetch.reciterName, fetch.reciterNameBn),
        title = title,
        announce = announce,
        titleMaxLines = titleMaxLines,
        modifier = modifier.testTag("fetch-words"),
    )
}

/** The row's one answer: the X while the package is on its way, Retry after it failed. */
@Composable
private fun FetchAnswer(
    transferring: Boolean,
    onRetry: () -> Unit,
    onCancelDownload: () -> Unit,
) {
    if (transferring) {
        TransportButton(
            Transport.Close,
            stringResource(R.string.playback_cancel_download),
            onCancelDownload,
        )
    } else {
        TextButton(
            label = stringResource(R.string.playback_retry),
            onClick = onRetry,
            // The bar exists for this one answer, so it is the prominent
            // shape (owner decision, 17.2).
            prominent = true,
            pillTag = "fetch-answer",
        )
    }
}
