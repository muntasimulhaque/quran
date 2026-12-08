package io.github.muntasimulhaque.quran.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.muntasimulhaque.quran.R
import io.github.muntasimulhaque.quran.data.DownloadError
import io.github.muntasimulhaque.quran.playback.ListenFetch
import io.github.muntasimulhaque.quran.playback.ListenOption
import io.github.muntasimulhaque.quran.playback.PlaybackUiState
import io.github.muntasimulhaque.quran.ui.ReaderViewModel
import io.github.muntasimulhaque.quran.ui.kit.ConfirmSheet
import io.github.muntasimulhaque.quran.ui.kit.TextButton
import io.github.muntasimulhaque.quran.ui.kit.contentPackName
import io.github.muntasimulhaque.quran.ui.kit.floatingLift
import io.github.muntasimulhaque.quran.ui.kit.formatBytes
import io.github.muntasimulhaque.quran.ui.playback.PlaybackBar
import io.github.muntasimulhaque.quran.ui.playback.BarGutter
import io.github.muntasimulhaque.quran.ui.playback.PillAir
import io.github.muntasimulhaque.quran.ui.playback.PillEndAir
import io.github.muntasimulhaque.quran.ui.playback.PillMeasure
import io.github.muntasimulhaque.quran.ui.playback.WordsGap
import io.github.muntasimulhaque.quran.ui.theme.Radii
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.compactBody
import io.github.muntasimulhaque.quran.uikit.R as UiKitR

/**
 * Everything that sits at the foot of the page: the pack on its way in and
 * the playback pill, stacked in one place. Nothing is here otherwise, so an
 * idle page runs to its own foot: the surah and the juz are the bar's, and
 * the bar is asked for (owner decision, 16.0).
 *
 * The ayah's own actions are not here any more: they are the app's one popup,
 * hung from the number at the ayah's head, so the foot belongs to the player
 * alone and a save no longer competes with a recitation
 * (owner decision, 13.3).
 *
 * It lives beside the reading screen rather than inside it because the
 * screen's own file is about the page: what the reader is reading, which
 * sheets are over it, and where a tap lands. This file is the one place the
 * foot of the page is built, so a change to the pill's stack is a change
 * here and never a hunt through a thousand lines of page.
 */


/** Everything that can sit at the foot of the page, stacked in one place. */
@Composable
internal fun BottomStack(
    viewModel: ReaderViewModel,
    playback: PlaybackUiState,
    /**
     * Whether the playback pill is on the page at all. A pill that is not
     * playing sound can be put away by a tap on the page or by Back, and that
     * is a stop: the paused ayah's mark comes from the playback state, so the
     * state is cleared with the capsule rather than only hidden. The rule
     * itself is [raisedAnswer], beside the screen.
     */
    showPlayback: Boolean,
    onReciter: (String) -> Unit,
    reciterId: String,
    reciterName: String,
    reciterOptions: List<ListenOption>,
    modifier: Modifier = Modifier,
    /** Reports the stack's measured height so the reading can keep its foot clear. */
    onHeight: (Int) -> Unit = {},
) {
    // A page with nothing raised pays for no foot at all: the stack is not
    // composed until the reader asks for a recitation or a pack, so its
    // measured height is zero and the reading keeps only its own foot
    // (owner decision, 16.0).
    if (!showPlayback && viewModel.packSetup == null && !playback.pendingMetered) return
    val pendingSurahName = playback.pendingDownloadSurah?.let { surah ->
        viewModel.surahs.firstOrNull { it.number == surah }?.nameSimple
            ?: stringResource(R.string.surah_fallback_name, surah)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .onSizeChanged { onHeight(it.height) }
            .padding(bottom = Space.Rim),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.Line),
    ) {
        DisposableEffect(Unit) {
            onDispose { onHeight(0) }
        }
        viewModel.packSetup?.let { setup ->
            // The pack's capsule is the pill's sibling and wears the same
            // numbers: PillMeasure wide, PillAir above and below its 48 dp row,
            // PillEndAir at the leading end where the capsule is a sphere,
            // PillAir at the trailing one, and WordsGap between its words and
            // its answer. It used to run the whole glass with its airs typed at
            // the call site, so the two capsules at one foot stood at two
            // measures and two rhythms, and on the ten inch screen the pack row
            // was four times its sibling's width. The words keep the room the
            // answer leaves them; a pack's own name is one line with an
            // ellipsis already, and the longest may lose a word at the top type
            // step, which is the price of one family at the foot
            // (owner decision, 22.8).
            Row(
                modifier = Modifier
                    .padding(horizontal = BarGutter)
                    .widthIn(max = PillMeasure)
                    .fillMaxWidth()
                    .floatingLift(Radii.Pill)
                    .clip(Radii.Pill)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(
                        start = PillEndAir,
                        end = PillAir,
                        top = PillAir,
                        bottom = PillAir,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.padding(end = WordsGap).weight(1f)) {
                    Text(
                        text = contentPackName(setup.pack),
                        style = compactBody(),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when {
                            setup.failed -> stringResource(
                                if (setup.failure == DownloadError.Storage) {
                                    UiKitR.string.failure_storage
                                } else {
                                    UiKitR.string.failure_download
                                },
                            )
                            setup.progress == null -> stringResource(R.string.reader_pack_preparing)
                            else -> stringResource(
                                R.string.reader_pack_downloading,
                                (setup.progress * 100).toInt(),
                                formatBytes(setup.pack.bytes),
                            )
                        },
                        style = compactBody(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    label = stringResource(
                        if (setup.failed) R.string.action_close else R.string.action_cancel,
                    ),
                    onClick = { viewModel.cancelPackSetup() },
                    // The way out leads and the act trails, the app's one order
                    // for a pair, so a download that failed reads Close then
                    // Retry. The two standalone actions stand the action gap
                    // apart (owner decision, 18.8).
                    quiet = true,
                )
                if (setup.failed) {
                    TextButton(
                        label = stringResource(R.string.action_retry),
                        onClick = { viewModel.installPack(setup.pack.id) },
                        modifier = Modifier.padding(start = Space.Action),
                    )
                }
            }
        }
        val fetch = viewModel.listenFetch
        if (showPlayback) {
            // A recitation that has ended while its panel is open leaves the
            // pill on the page as the panel's anchor, wearing the last place
            // it heard: the player's own state is empty then (owner
            // decision, 1.8).
            val rested = playback.ayahNumber == null
            val heard = if (rested) viewModel.heardPlace else null
            PlaybackBar(
                state = playback,
                fetch = fetch,
                fetchLabel = fetch?.let {
                    stringResource(R.string.playback_package_size, it.surahName, formatBytes(it.bytes))
                }.orEmpty(),
                onRetry = { viewModel.retryListen() },
                onCancelFetch = { viewModel.cancelListen() },
                menu = viewModel.pillMenu,
                onMenu = { viewModel.pillMenu = it },
                reciterName = reciterName,
                reciterId = reciterId,
                reciterOptions = reciterOptions,
                reference = heard?.reference ?: playback.reference,
                placeName = heard?.name ?: playback.placeName,
                ayahInSurah = heard?.ayah ?: playback.ayahInSurah,
                // The button says Continue; the words name the surah and its
                // size, so the offer does not say the verb twice (owner
                // decision, 6.6). The continuation and the plain offer read the
                // same way here, which is the point.
                pendingLabel = pendingSurahName?.let { name ->
                    stringResource(R.string.playback_package_size, name, formatBytes(playback.pendingDownloadBytes))
                },
                pendingAudio = pendingSurahName?.let { name ->
                    stringResource(R.string.playback_package_size, name, formatBytes(playback.pendingDownloadBytes))
                },
                onToggle = { viewModel.togglePlayback() },
                onNext = { viewModel.nextAyah() },
                onPrevious = { viewModel.previousAyah() },
                onReciter = onReciter,
                onDownload = {
                    // A failed player and a pending package share the pill's
                    // one Retry; the view model knows which the tap means.
                    if (playback.error) viewModel.retryPlayback() else viewModel.confirmDownload()
                },
                // The recitation's own stop has no shape on the glass: it is
                // the action TalkBack offers on Play or pause, and the page
                // and Back put a non-playing pill away (owner decision, 9.4).
                // The transfer keeps the app's one X, because a
                // stray tap must never throw a package away.
                onStop = { viewModel.stopPlayback() },
                onCancelDownload = { viewModel.cancelDownload() },
                speed = viewModel.settings.playbackSpeed,
                end = viewModel.settings.endOfAudio,
                onSpeed = { viewModel.setPlaybackSpeed(it) },
                onEndOfAudio = { viewModel.setEndOfAudio(it) },
                follow = viewModel.settings.followReciter,
                onFollow = { viewModel.setFollowReciter(it) },
            )
        }
    }
    if (playback.pendingMetered && playback.pendingDownloadSurah != null) {
        ConfirmSheet(
            name = stringResource(R.string.download_metered_sheet_name),
            title = stringResource(R.string.download_metered_title),
            body = stringResource(
                R.string.download_metered_body,
                pendingSurahName.orEmpty(),
                formatBytes(playback.pendingDownloadBytes),
            ),
            confirm = stringResource(R.string.download_metered_confirm),
            keep = stringResource(R.string.download_metered_wait),
            onConfirm = { viewModel.confirmMeteredDownload() },
            onDismiss = { viewModel.waitForWifi() },
            tag = "download-metered",
        )
    }
}

/**
 * How anything playing or pending shows at the foot of the page.
 *
 * A word's own voice is a sample, not a session: it raises no capsule, so a
 * sample is never anything (owner decision, 17.9).
 */
internal fun PlaybackUiState.isAnything(): Boolean =
    sample == null && (
        ayahNumber != null || unavailable || pendingDownloadSurah != null ||
            downloadFailed || error
        )
