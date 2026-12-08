package io.github.muntasimulhaque.quran.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.feature.settings.R
import io.github.muntasimulhaque.quran.ui.kit.TextButton
import io.github.muntasimulhaque.quran.ui.kit.localizedDigits
import io.github.muntasimulhaque.quran.ui.kit.sheetVerticalScroll
import io.github.muntasimulhaque.quran.ui.theme.Space

/**
 * The app itself: its version and license, the credits behind one row, and the
 * letter to the maker.
 *
 * About is a reader's four answers: which build they hold, what terms it is
 * under, who made the book it carries, and where to write when something is
 * wrong. Only the third is read once, so it stands behind a row that says so
 * and the page keeps the three a reader comes back for
 * (owner decision, 2.7).
 *
 * The version and the terms keep the one sentence they were given in 12.6: two
 * rows that said "Version" and "License" above their own values were the same
 * fact in twice the room (owner report, 12.6).
 *
 * The credits themselves, and the reasoning for which packs are named and how
 * a face is credited, live in [CreditsPage], which is the only place they are
 * written.
 *
 * Corrections and rights requests travel to the maker's own inbox, and the
 * page's last row is the door to it: a letter the reader's mail app composes,
 * never analytics and never an account (owner decision, 16.1). The project
 * repository remains the fallback for a phone with no mail app, so a tap is
 * never dead.
 */
@Composable
fun AboutPage(
    version: String,
    onCredits: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().sheetVerticalScroll(rememberScrollState())) {
        // The app's own two facts, on the page's first line. A reader who
        // opens About wants the version and the terms, and the two of them in
        // one sentence are shorter than the two rows that said "Version" and
        // "License" above their own values (owner report, 12.6).
        Text(
            text = stringResource(R.string.about_version_license, localizedDigits(version)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = Space.Gutter,
                end = Space.Gutter,
                top = Space.Block + Space.Tight,
            ),
        )

        // One door to the credits, and its summary says what is behind it
        // rather than only where it goes: a reader decides by that line
        // whether to follow, and a row that says only "Credits" asks them to
        // guess. It is the hub's own row shape, so About and the list that
        // opened it keep one grammar (owner decision, 2.7).
        PageRow(
            title = stringResource(R.string.settings_title_credits),
            summary = stringResource(R.string.about_credits_subtitle),
            modifier = Modifier.testTag("row-credits"),
        ) { onCredits() }

        // The page's other door, and it opens the reader's own mail app on a
        // letter to the maker: a correction, a rights request, or a plain
        // sentence about the app belongs in an inbox, not behind a GitHub
        // account. The project repository is still the fallback when the phone
        // has no mail app at all, so the tap is never dead
        // (owner decision, 16.1).
        val context = LocalContext.current
        val feedback = stringResource(R.string.about_feedback)
        val feedbackEmail = stringResource(R.string.about_feedback_email)
        val feedbackSubject = stringResource(
            R.string.about_feedback_subject,
            localizedDigits(version),
        )
        TextButton(
            label = feedback,
            onClick = {
                val mail = Intent(
                    Intent.ACTION_SENDTO,
                    Uri.fromParts("mailto", feedbackEmail, null),
                ).apply {
                    putExtra(Intent.EXTRA_SUBJECT, feedbackSubject)
                }
                val opened = runCatching { context.startActivity(mail) }
                    .onFailure { failure ->
                        android.util.Log.i("AboutPage", "no mail app for feedback", failure)
                    }
                    .isSuccess
                if (!opened) {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/muntasimulhaque/quran/issues"),
                            ),
                        )
                    }.onFailure { failure ->
                        android.util.Log.w(
                            "AboutPage",
                            "no mail app and no browser for feedback",
                            failure,
                        )
                    }
                }
            },
            modifier = Modifier.padding(
                start = Space.Gutter,
                top = Space.Block,
            ),
        )

        Spacer(Modifier.height(Space.Section))
    }
}
