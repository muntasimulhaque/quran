# Release notes

Every release of Quran: The Noble Book, newest first, the current release
included. The README carries no release log; this file is the only place a
release is written down. The reason a decision was made lives in the KDoc
beside the code it decided, tagged `owner decision`, and in `git log`. Every
version before 1.0 was the app's private pre-release line; 1.0 is the first
public release on Google Play.

## 2.8

**2.8 (versionCode 269).** The store's eight cards speak to the reader rather
than about the app (owner decision, 2.8). The first card sells the place the
app keeps, "Open where you left off." with "Offline. No ads. No account."
under it, because returning to the page is the habit a reader of another Quran
app loses and the one thing this app can promise on the first frame. The
recitation card sells the follow, "Follow the recitation.", which is the
rarer picture: the word under the voice is marked as the reciter says it. The
word meanings card keeps "Understand every word.", the set's best promise,
and the search card answers it with "A word finds the verse.": the search's
reach is not a language count, which reads as a limit beside a shelf of apps
advertising sixty languages, but the word that finds the verse. "Tafsir, one
tap away." stays, because the tafsir is one tap from the ayah's menu and the
ease is the benefit; "Tajweed rules, in color." says what the colors are for;
"Gentle after dark." is unchanged; and "Send an ayah as a card." names the
object the app makes. The three languages and the wider search stay in the
listing, where a spec belongs.

Every headline was measured in the app's own Literata at the band's own
width before it was set: the band is 12 em on all three forms, so a line has
about 22 to 25 characters, and the tightest line now is "Understand every
word." at 981.8 of the phone's 1008 pixels. Two lines that were proposed and
refused are recorded here so they are not proposed again: "Find what you're
looking for." is 1172.5 pixels, 164.5 over the band, and "Search anything in
any language." is 1338.5 over 1008 and is also untrue, because the app
searches Arabic, English, and Bangla and not every language.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The accessibility leg was
skipped, and the trigger is a path: no file under `feature-reading/`,
`feature-search/`, `feature-settings/`, `ui-kit/`, or the reading's own screen
changed, so the phone's ear had nothing new to hear. No instrumented run was
owed and none was made: no app surface changed, and the eight frames under the
cards are the committed captures of the 2.4 session, recomposed rather than
retaken. The store capture of all three forms was therefore not run, because
the rule is a change of the glass, and the glass did not move.

**The bundle.** The signed bundle comes from `build` run 48105560041, green on
`main` for the commit `3d426a54`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
signed-bundle job signed the result. The signed bundle `quran-2.8-vc269.aab`
has SHA-256
`9a18725f30cc22f37ab0034978d0d0441bbfe5e2a1600719c56d5d3ec7c8c3a9` and measures
15,194,331 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified.` and names the certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 269 and versionName 2.8.

The 2.8 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What did not change.** No permission moved, no dependency was added, and no
line of app code changed. The Quran text, every dataset, every pack, the
reading, the sheets, the hub, and the frames are unchanged.

## 2.7

**2.7 (versionCode 268).** About is the app's version, its terms, the door to
the credits, and the letter to the maker. The credits leave the page a reader
opens for a version number: the core text and every pack on the device, the
seven faces, and the two recitations stand on their own page, one tap in,
behind a row that says Credits and the summary Content, fonts, and
recitations. The page is the settings sheet's own and not a second sheet over
it, because the stack was tried once, read as two windows, and printed the
same credits twice (owner decision, 2.7). No source's terms name a screen: the
SIL Open Font License asks for the copyright notice and the license text to
travel with the fonts, which they do in the package, and calls a mention in
the About box good practice; Creative Commons asks for a credit reasonable to
the medium; KFGQPC, QuranEnc, IslamHouse, and the Arabic Corpus ask to be
named, and some to be linked. Every one of those is still readable, offline.
The credits page holds no door, so the sheet asks one level fewer than the
platform's own Settings does before its license list. The Bangla row says
কৃতিত্ব, and its summary names the three groups in the words the page's own
heads use. The test that presses the phone's Back on the credits page reads
About again.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The accessibility leg ran on
`quran_phone` after a clean install: `AccessibilityTest` 1, `LargeTextTest` 6,
`ReadingSemanticsTest` 2, `KeyboardFocusTest` 1, 10 tests, none failed and
none ignored. `FontCreditTest` and `AboutLanguageTest` ran on `quran_phone` as
a clean install: 4 tests, none failed and none ignored, and `AboutLanguageTest`
ran again once the credits page's Back was put under test, 1 test, green. Its
first run failed in the harness and not in the app: the test pressed the
activity's back dispatcher, which never sees an event while a sheet is up, so
it closed the reading; the press is now the system's global Back, the one a
reader makes. The Bangla capture was skipped, and the reason is recorded here
rather than in a silence: the two new Bangla strings land on About and its
credits row, and neither `bn-01-reading` nor `bn-02-settings` photographs
either, so the leg could not show them (owner decision, 2.7). No store capture
is owed: no card shows About, and `storecards --check` says the cards are
current.

**The bundle.** The signed bundle comes from `build` run 48087987414, green on
`main` for the commit `2c6379ef`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
signed-bundle job signed the result. The signed bundle `quran-2.7-vc268.aab`
has SHA-256
`4e8f8e5c21533b98045a00c1ceccac7e66bdb981b1c699f8b352f8cc731e16ce` and measures
15,194,343 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified.` and names the signer
`CN=Count & Play Admin, OU=Engineering, O=Count & Play, C=US`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under, and says the certificate
will expire on 2081-04-15. The debug APK built from this commit declares
versionCode 268 and versionName 2.7.

The 2.7 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What did not change.** No permission moved and no dependency was added. The
Quran text, every dataset, every pack, the reading, the sheets, and the hub
are unchanged.
## 2.6

**2.6 (versionCode 267).** The Reciter page leaves Settings, and the reciter is
chosen in one place, on the pill (owner decision, 2.6). The page had been a
second door to one choice since 1.4 took its downloaded-surah lists away: the
same voices, the same whole names and style lines the pill's chooser already
draws, with the price the pill adds and the page did not. Two doors to one
choice had drifted. The pill closes its voice list while a package is on its
way, because there is nothing to choose between, and the page stayed open, so
a voice chosen there during a fetch was overwritten by the voice the fetch
delivered when it landed. The hub row that opened the page goes with it, and
the hub is ten rows. The page's one tenant the pill did not have, the Follow
the reciter switch, moves to the listening panel as its fourth section, under
the head The page, in the pill's own cloth, and like every answer in the panel
it puts the panel away. The switch's two sentences move with it, from
feature-settings to feature-playback, in English and in Bangla, and the
page's own two leave.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The accessibility leg ran on
`quran_phone` after a clean install: `AccessibilityTest` 1, `LargeTextTest` 6,
`ReadingSemanticsTest` 2, `KeyboardFocusTest` 1, 10 tests, none failed and
none ignored. Its first two runs failed in the harness and not in the app: a
ten second wait after the emulator's cold boot, and Espresso's keyboard close
waiting for the activity's orientation. The third run, on a warm device, was
green. `PlaybackPillTest` and `ReciterLabelsTest` ran on `quran_phone` as a
clean install: 45 and 2 tests, none failed and none ignored. The Bangla
capture ran on `quran_phone` and wrote `bn-01-reading` and `bn-02-settings`.
No store capture is owed: no card shows the hub or the panel.

**The bundle.** The signed bundle comes from `build` run 48072348839, green on
`main` for the commit `11b6e09a`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-2.6-vc267.aab` has SHA-256
`dae4d6d58394bdbef60fc35123676047975c5f871a22f3e49b5aaf9ff013f125` and measures
15,190,594 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin, OU=Engineering, O=Count & Play, C=US`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 267 and versionName 2.6.

The 2.6 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What did not change.** No permission moved and no dependency was added. The
Quran text, every dataset, and every pack are unchanged, and the hub's other
ten rows and the pages behind them are unchanged.

## 2.5

**2.5 (versionCode 266).** The daily ayah is held by the system's own
scheduler now, through WorkManager, instead of the alarm the app set itself
(owner decision, 2.5). The alarm was the platform's batched one, which the
platform documents as deliverable up to an hour after its moment on Android
12 and later, and it arrived a quarter of an hour late and later, morning
after morning, beside apps on the same phone that were on time by this road.
WorkManager hands the reminder to JobScheduler as deferred work whose
minimum latency is the time until the reader's hour, and the work is put
back on that hour at every launch and after a reboot, an update, or a new
clock. The reminder is still inexact: it needs no exact permission, it
wears no alarm icon, and the page still says the ayah arrives around the
hour. A launch never takes a morning the system still owes: a worker that
is running, or a run that is overdue and waiting for the phone, is left
where it is, while the reader's own switch and hour always win. The
settings page, its strings, and the notification's shape are unchanged.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. `DailyAyahTest`,
`DailyAyahToggleTest`, and `DailyReminderTest` ran on `quran_phone` as a
clean install: 8, 4, and 5 tests, none failed and none ignored. The
accessibility leg was skipped, because the diff touches no path under its
trigger: the comment in `ReaderViewModel.kt` sits outside the reading's
`ui/reader/` folder, and no file under the features or `ui-kit/` changed. No
store capture ran, because no visible surface changed, and the Bangla leg
was skipped, because no Bangla string changed.

**The bundle.** The signed bundle comes from `build` run 48000748267, green
on `main` for the commit `65953afe`: the gates job passed the whole JVM
suite, `checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`,
and the workflow rendered the feature graphic as evidence. The signed bundle
`quran-2.5-vc266.aab` has SHA-256
`a5a721458582cb4c82db6c3cbb1f8805d2eff7228efab6c11e28b232f5fcfdaa` and measures
15,194,199 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin, OU=Engineering, O=Count & Play, C=US`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 266 and versionName 2.5, and its merged
manifest requests the same permissions as 2.4 with no exact alarm. The
2.5 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What did not change.** No permission moved. WorkManager merges
`ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, and `FOREGROUND_SERVICE`,
and the merged manifest already carried all three, so the pinned set stands
and the privacy policy is unchanged. The new dependency is WorkManager
2.11.2 and the AndroidX Room, SQLite, and tracing artifacts it brings; their
checksums are pinned in `gradle/verification-metadata.xml`. The Quran text,
every dataset, and every pack are unchanged.

## 2.4

**2.4 (versionCode 265).** A Marks page in Settings names each sign the
printed page carries beside its words: the verse's ornament, the quarter hizb,
the fifteen verses of prostration, the six stop signs, and the saktah. Each
sign is shown on a word cut from the audited text, and each has one sentence in
English and Bangla. The sajda sentence says that the schools count the verses
differently, from eleven to fifteen, and leaves the reader to the reading they
were taught instead of turning one school's ruling into the app's. A verse of
prostration is now spoken to TalkBack, because a reader who cannot see the
sign had no other way to learn that the verse is one. The Bangla name of Surah
11 is হূদ, the spelling its source index uses, and two Bangla sentences read
more plainly: the daily ayah's invitation, and the search sheet's Clear.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The diff touches
`feature-reading/` and `feature-settings/`, so the accessibility leg ran on
`quran_phone` with its four classes counted. The content pipeline ran whole:
`verify`, `build`, `packs`, and `audit`; the database rebuilds to
`dd61712f250cedbfc152741050f1ebb320f71ede11e76efbdc5324d3e385941e`, and the
only change to the text it carries is Surah 11's Bangla name. The build also
carries the search shapes the code has promised since 24.4: a tafsir passage
and a translation no longer keep markup or a footnote marker in their search
column, and the Al-Bayan pack's credit now names IslamHouse.com with the
material page, as the manifest has since 24.1.
The new core pack is `pack-core-29b9b469`, and the two tafsir packs carry the
manifest's current terms, so all three were published before this release.

**The bundle.** The first `build` run on `main` failed at `fetch`, because the
content database comes from the release named for its hash and
`content-db-dd61712f` did not exist yet; it was created, and the rerun of the
same commit was green, which is the same step 22.6 records. The signed bundle
comes from `build` run 47867078931, green on `main` for the commit `b8cf3c9e`:
the gates job passed the whole JVM suite, `checkdb`, `search`, `storecards
--check`, lint, and `assembleDebug`, and the workflow rendered the feature
graphic as evidence. The signed bundle `quran-2.4-vc265.aab` has SHA-256
`914b164e482ecf36a1ca088993f24290a7446167aff14607624b461f9be13f07` and measures
14,888,235 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin, OU=Engineering, O=Count & Play, C=US`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 265 and versionName 2.4. The content database
is `dd61712f250cedbfc152741050f1ebb320f71ede11e76efbdc5324d3e385941e`, and the
core pack is `pack-core-29b9b469`. The 2.4 bundle was submitted for Play review
on 7 December 2026, and the hand-off copy in `play-store/aab/` was deleted once
Play had it, so a stale bundle can never be uploaded twice.

**What changed in 2.4.** 2.4 explains the marks on the page. A new page in
Settings names each sign the printed mushaf carries, on a word from the
reading: the quarter hizb, the fifteen verses of prostration and why schools
count them differently, where to stop and where not to, and the brief pause. A
verse of prostration is now spoken to TalkBack. The Bangla name of Surah 11 is
হূদ, the spelling of its source index, and two Bangla sentences read more
plainly. No ads, no trackers, no accounts. The content files that changed are
`content/surah-names-bn.json`, `content/manifest.json`, `content/quran.db`,
`content/packs/core.db`, `content/catalog.json`, and
`content/build-report.json`.

**What changed in 2.3.** The icon's Book is a solid page. The fill runs under
the line that already drew the book's edge, so the silhouette, the foot's air,
and every path are unchanged; only the paper inside the book is new. The
outline's 1.05 px line had become a gray ring at 24 dp, where the launcher
draws it, and the solid page survives the same reduction: at 48 dp the paper is
16.6 percent of the tile where the outline's line was 0.5 percent, and at 24 dp
the outline reached no paper white at all. The paper is the app's one white,
10.0:1 on the field where pure white is 10.6:1, so the light is the mass and
not a second white. The share card and the shortcut door keep the one-ink
outline, because a solid ink book is a stamp and not a lit page, and the
notification keeps the silhouette Android needs. The adaptive icon's own
comment and the color role's comment now describe the solid Book, and
`IconMarkTest` holds both pages' fill so a later edit cannot quietly reopen
them. The Quran text, both translations, both tafsirs, the recitations, the
word lists, and the content database are unchanged.

## 2.3

**2.3 (versionCode 264).** The app icon's Book is lit. Its pages are solid
warm paper, filled in the line that already drew their edge, so the icon reads
as an open Book on its stand at the smallest launcher sizes, where the outline
had thinned to a gray ring. The stand stays gold line art, and the drawing's
outline did not move: every path the launcher, the store icon, and the mark
carry is the one they carried. The share card and the shortcut door keep the
ink outline, and the notification keeps its one-color silhouette, because
those grounds ask for ink and not for a lit page. The reading is untouched.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The diff touches the launcher's
resources, the store copy, and the mark's generator; it touches no path the
accessibility script watches, so that leg is skipped and the hand-off says so.
The store cards carry none of the app icon, and the reading the frames show
did not move, but this release's store set was drawn again on this machine's
own AVDs at the sizes in This machine: 4 tests each and green, the eight
frames of each read and committed with the 24 cards `storecards` composed.
The 7 inch leg took two attempts: its first run found
`com.android.systemui`'s own not-responding window over the first frame after
a cold boot, and the same leg was green once that window was cleared. The
reading frames are the committed ones to within the status bar's clock; the
recitation frames carry the player's own state, which rested at 1:2 in the
last set and at 1:1 in this one. `graphic --check` says the feature graphic
is current, and `storecards --check` says the committed cards are current.

**The bundle.** The signed bundle comes from `build` run 47787606562, green on
`main` for the commit `ba57adc5`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-2.3-vc264.aab` has SHA-256
`400fc1ab58c823a25051f502f19f729ddab74422cd04a2ace92a5af5ad942b63` and measures
14,874,446 bytes, and the workflow's own `.sha256` names the same hash.
`jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin, OU=Engineering, O=Count & Play, C=US`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 264 and versionName 2.3. The content database
is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
library is the one 1.1 shipped; the five shipped packs are the ones 2.0
shipped. The 2.3 bundle was submitted for Play review on 7 December 2026, and
the hand-off copy in `play-store/aab/` was deleted once Play had it, so a
stale bundle can never be uploaded twice. The 2.2 bundle was submitted for
Play review on 7 December 2026, and its hand-off copy was deleted once Play
had it. The 2.1 bundle was submitted for Play review on 7 December 2026, and
its hand-off copy was deleted once Play had it. The 2.0 bundle was submitted on
6 December 2026, with the change in review on Production; the 1.9 bundle on 5
December 2026, the 1.8 bundle on 5 December 2026, and the 1.7 bundle on 4
December 2026, and every one of those copies is already gone. As of 7
December 2026, 2.0 is the only version that has reached Production: every
submission before it, and 2.1 and 2.2 after it, was superseded in review by
the next before it was published.

## 2.2

**2.2 (versionCode 263).** The ayah's actions are back behind its number.
Play, Tafsir, Save, Note, and Share open from the number at the verse's head,
in the app's one popup, five rows with a mark and a word each. The reading
says once what that number opens: one sentence under the number of the ayah
the reader is on, in the reader's own language, which leaves for good the
first time a door is opened. Nothing stands under a verse but its words.

**The legs.** The release gate is green on this machine, every one of them by
exit code: the whole JVM suite, `checkdb`, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`. The diff touches
`feature-reading/` and the reader's screen, so the accessibility leg is owed
and green: `quran_phone` took a clean install and the four classes counted 10
tests, `AccessibilityTest` 1, `LargeTextTest` 6, `ReadingSemanticsTest` 2, and
`KeyboardFocusTest` 1, none failed or ignored. The leg took four attempts: the
first named the platform's runner, which the script now names the app's own,
and two timed out on the AVD with the app never in front. The
reading's head moved, so all three store sets were captured again on this
machine's own AVDs at the sizes in This machine, 4 tests each and green, the
eight frames of each were read and committed with the 24 cards `storecards`
composed, and `storecards --check` says the committed cards are current. The
fourteen classes that carry the reading's door, its menu, the medallion, the
save sentence, the note and share sheets, the word hold, and the reading's
margins ran on `quran_phone` from a clean install: 28 tests, none failed or
ignored. The Bangla leg ran once, green, and its two frames were read: neither
is committed and neither is in the store set.

**The bundle.** The signed bundle comes from `build` run 47768694174, green on
`main` for the commit `21b58b7f`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-2.2-vc263.aab` has SHA-256
`17e90df830b84ee42e5e999a1d9c651cd498c7d007e73f7c3803431f746159bb` and measures
14,880,146 bytes. `jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 263 and versionName 2.2. The content database
is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
library is the one 1.1 shipped; the five shipped packs are the ones 2.0
shipped. The 2.2 bundle was submitted for Play review on 7 December 2026, and
the hand-off copy in `play-store/aab/` was deleted once Play had it, so a
stale bundle can never be uploaded twice. The 2.1 bundle was submitted for
Play review on 7 December 2026, and its hand-off copy was deleted once Play
had it. The 2.0 bundle was submitted on 6 December 2026, with the change in
review on Production; the 1.9 bundle on 5 December 2026, the 1.8 bundle on 5
December 2026, and the 1.7 bundle on 4 December 2026, and every one of those
copies is already gone.

**What changed in 2.2.** The row of five controls under every ayah is gone and
the number at the verse's head is the door again: the app's quiet pill with its
turn, opening the five rows it opened before 2.1, on the page that carries a
translation, with the printed medallion as the door on the page that draws the
Quran alone. The saved mark stays where 17.7 put it: the page does not draw a
save, and the menu's own row says the keep in its word.

The teaching is the part that is new. Three releases taught the door by its
shape, and a shape teaches only a reader who has already met it, so the reading
now says it in words: one sentence under the number of the ayah the reader is
on, in the reader's own language, in the reading's prose size and the quiet
ink, which answers no tap and leaves for good the first time a door is opened.
Every reader who has not opened a door in this version is taught, including a
reader who updated through 2.1, because 2.1 taught the opposite. A screen
reader hears the sentence with the verse it stands under.

The instrumented run's own runner writes the door as taught before any test
opens the app, and `DoorHintTest` writes it untaught, opens the first ayah's
door, and proves the sentence leaves. The store sets photograph the settled
reading, never the sentence.

## 2.1

**2.1 (versionCode 262).** Every ayah's actions stand under the verse, one tap
each. Play, Tafsir, Save, Note, and Share are five controls at the foot of
every ayah, on the page that carries a translation and on the page that draws
the Quran alone, and nothing has to be found before it can be used. The number
at the verse's head is a plain citation again, the printed medallion closes the
verse and answers no tap, and the reader's note no longer rides the first line
in the margin. A screen reader is offered the same five acts from the verse
itself, so a page of four ayahs is four stops and not twenty.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint,
`assembleDebug`, and `assembleRelease`, every one by exit code. The diff
touches `feature-reading/`, `ui-kit/`, and the reader's screen, so the
accessibility leg is owed and green: `quran_phone` took a clean install and the
four classes counted 10 tests, none failed or ignored. The reading's foot moved,
so all three store sets were captured again on this machine's own AVDs at the
sizes in This machine, 4 tests each and green, and the eight frames of each were
read and committed with the 24 cards `storecards` composed. The twelve classes
that carry the reading's actions, its reference, the save sentence, the note and
share sheets, the tafsir card, the verse gap, and the reading's margins ran on
`quran_phone` from a clean install: 20 tests, none failed or ignored.

**The bundle.** The signed bundle comes from `build` run 47686148976, green on
`main` for the commit `90169a8c`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-2.1-vc262.aab` has SHA-256
`288cfa8ff7b080120069c25c937d09c303fcac87be454381e316bc384056f8e1` and measures
14,861,895 bytes. `jarsigner` says `jar verified` and names the signer
`CN=Count & Play Admin`, certificate
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`,
the same key every release since 21.4 shipped under. The debug APK built from
this commit declares versionCode 262 and versionName 2.1. The content database
is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
library is the one 1.1 shipped; the five shipped packs are the ones 2.0
shipped.

The 2.1 bundle was submitted for Play review on 7 December 2026, and the
hand-off copy in `play-store/aab/` was deleted once Play had it, so a stale
bundle can never be uploaded twice. The 2.0 bundle was submitted on 6 December
2026, with the change in review on Production; the 1.9 bundle on 5 December
2026, the 1.8 bundle on 5 December 2026, and the 1.7 bundle on 4 December 2026,
and every one of those copies is already gone.

**What changed in 2.1.** The ayah's actions came out from behind a door. They
opened from the number at the verse's head, which wore the app's turn from 16.8
and the quiet pill from 19.5 so a reader would know that it answered a tap.
Three releases taught that door, and the teaching was the problem: a door has
to be found before it can be opened. Play, Tafsir, Save, Note, and Share stand
in a row under every ayah now, on the page that carries a translation and on
the page that draws the Quran alone. The row is five of the app's round
controls in the quiet ink, the accent on the Save and Note marks while the
reader has kept or noted the verse, and a screen reader never stops on them:
the verse offers the same five acts as its own actions, so a page of four
ayahs is four stops and not twenty. The number is bare type in the lapis it has
worn since 16.4, the printed medallion closes every verse and answers no tap,
and the note that rode the first line in the margin is gone with the door it
belonged to. The popup menu, its five rows, and its own back handler retired
with it. The Quran text, both translations, both tafsirs, the recitations, the
word lists, and the content database are unchanged.

## 2.0

**2.0 (versionCode 261).** The same Book, about a quarter smaller, with nothing a
reader must relearn. The download is 10.3 MB where 1.9 was 13.7, and the phone
keeps about ten megabytes less after the update. Three things gave the room
back: the package carries the libraries' own labels in the two languages the
app speaks and no others; the three Latin typefaces are cut to the letters the
interface and the English content use, with the same outlines and the same
axes; and each shipped pack stores one copy of a word where it held two or
three, because the fold a search needs is computed on the phone for the few
ayahs a page shows. The Quran text, both translations, both tafsirs, the
recitations, the word lists, and the Arabic typeface are untouched, the two
languages both ship whole, and a cancelled download now reaches the service
once so the phone settles at once.
The bundle for 2.0 was submitted for Play review on 6 December 2026.

## 1.9

**1.9 (versionCode 260).** A consistency pass, and nothing a reader must learn.
Every note in the code that records a decision names the version it was settled
in, and `DecisionTagTest` fails the build over one that does not; the notes
whose prose had drifted from the code now say what the code does. The unnamed
numbers got names: `Space.Rim` for the 10 dp air inside a shape,
`Stroke.Hairline` and `Stroke.Rule` for the one and two dp lines, and
`ControlMetrics.PillPadX` for the 14 dp a pill keeps beside its word, with
every call site moved and no value touched. The tajweed legend spells its rule
names one way and the two obligatory madds say they are obligatory, the playback
failure ends with its full stop, Last read is sentence case, and each settings
name is one string key. Four settings files were split into files that say what
they hold, and a test holds the startup window's five colors to the theme's. The
Quran text, the translations, the tafsirs, the recitations, the word lists, and
the content database are unchanged.
The bundle for 1.9 was submitted for Play review on 5 December 2026.

## 1.8

**1.8 (versionCode 259).** Play fetches the recitation, and the listening panel
stays until the reader has answered it.

**Play is the word.** The recitation's download offer is gone. A reader who
tapped Play on a surah whose audio was not on the device was asked a second
time, with a Download button and the package's size, so a reader going from
surah to surah tapped two buttons for every one. The tap on Play now fetches
the reciter's word timings and the surah's audio at once, on whatever network
the phone is on, which is the word the word sheet's speaker has always taken
(owner decision, 1.8, overriding 16.1, 16.2, and 17.2). The pill names what is
on its way, the surah, its size, and the percent, and the X is the way out;
cancelling now stops the transfer itself, where it used to stop only the
waiting. A failed transfer takes two lines, so the app's one failure sentence
is never cut to "check yo...". The carry-on into the next surah still asks on
mobile data, because nobody tapped.

**The panel stays.** The listening panel used to belong to the pill that opened
it and closed when the ayah changed, when the surah changed, or when the
recitation ended, which on a short ayah gave a slow reader a few seconds to
choose. It now stays open through all three and closes on an answer, on a tap
outside it or Back, or when the pill itself is put away (owner decision, 1.8,
overriding 9.7). After the recitation ends, the pill stays on the page as the
panel's anchor, wearing the last place it heard and no transport, until the
panel closes, so the reader is never left with a Play that answers nothing.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. The accessibility leg ran on
`quran_phone` with its clean install, and its four classes counted 10 tests,
none failed or ignored. `PlaybackPillTest`, `PlaybackStateCaptureTest`, and
`FatihaPlayTest` ran on `quran_phone` as an audit. The store capture was not
owed: the changed surfaces, the fetch bar and the rested pill, are in none of
the eight scenes, and the recitation card's playing pill is unchanged.

**The bundle.** The signed bundle comes from `build` run 47410591555, green on
`main` for the commit `6fb28684`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.8-vc259.aab` has SHA-256
`4a9a652a5b8d463dce76997843c2a7c2f7e7bd007dcd66cef599b873cfee7e96`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 259 and versionName
1.8. The content database is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped. The 1.8 bundle was submitted for Play review on
5 December 2026, and the hand-off copy in `play-store/aab/` was deleted once
Play had it.

## 1.7

**1.7 (versionCode 258).** The store's eight frames lead with the reading, the
recitation that follows every word, and the word sheet that explains it. The
app itself is unchanged.

**The cards.** The set is drawn again around the app's two differences: the
recitation that follows every word, and the word sheet that explains it. They
stand second and third, ahead of search, tafsir, tajweed, the night page, and
the share card. Every card is 9:16. The app fills most of the card, the system
bar is dropped at paint time, and the 10 inch set is a portrait capture taken
with the tablet standing up. Recitation and share fit their whole page because
their action is at the foot; every other card on the phone and the 7 inch runs
past the foot and is clipped by the card. Saved keeps its feature and loses its
card.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. The store capture ran on
`quran_phone`, `quran_tablet7`, and `quran_tablet10`; the ten inch leg stood
the tablet up with `wm user-rotation lock 1`. The accessibility leg was not
owed: the diff touches `app/src/androidTest`, `tools`, `play-store`, and the
records, and none of the paths the trigger names.

**The bundle.** The signed bundle comes from `build` run 47195240972, green on
`main` for the commit `37c8e276`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.7-vc258.aab` has SHA-256
`b3ba8cdd6e0ed9fb8406242c940443ffde7dc19d9025aaab185729c943e51872`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 258 and versionName
1.7. The content database is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped. The 1.7 bundle was submitted for Play review on
4 December 2026, and the hand-off copy in `play-store/aab/` was deleted once
Play had it.

**What changed in 1.7.** The store set is a reader's path through the app
rather than the app's own map. The reading comes first, the voice and the word
meanings next, then search, tafsir, the colors that explain the page, the night
page, and the card the app hands out. The cards are larger and quieter: one
line of Literata, one gold rule, the paper and ink the app already wears, and
no system bar. The 10 inch set is no longer a landscape page shrunk into a wide
card; it is the tablet standing up. The Quran text, both translations, both
tafsirs, the recitations, the word lists, and the content database are
unchanged.

## 1.6

**1.6 (versionCode 257).** The King Fahd Complex's permission is recorded, and
the app now states its terms. The QPC Hafs text and the Hafs font are used
unmodified and credited to the Complex, and neither is sold or used
commercially. The About page's content terms and the font credit carry the new
line. The licenses folder no longer ships: only the SIL Open Font License text
travels with the six open faces, and the correspondence, the register, and the
notices stay in the repository. The build now refuses a Hafs font that is not
the official 2.2 file.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. `verify` also passed all 33 datasets,
including the new font hash check. No store capture was owed: the only visible
surface is the About page, which is not one of the eight store frames, and
`storecards --check` says the cards are current. The accessibility leg ran
because the diff touches `feature-settings/`: `AccessibilityTest` 1,
`LargeTextTest` 6, `ReadingSemanticsTest` 2, and `KeyboardFocusTest` 1, 10
tests across the four classes, none failed or ignored. `FontCreditTest` and
`AboutLanguageTest` ran on `quran_phone` after the clean install: 3 tests,
green.

**The bundle.** The signed bundle comes from `build` run 47128341471, green on
`main` for the commit `34e7338b`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.6-vc257.aab` has SHA-256
`43d375596f9e49b7250ed8cb7ddf47f51f175cc2eeef832ca59c3baed004c079`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 257 and versionName
1.6. The content database is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped.

The 1.6 bundle was submitted for Play review on 3 December 2026, and the
hand-off copy in `play-store/aab/` was deleted once Play had it, so a stale
bundle can never be uploaded twice.

**What changed in 1.6.** The app carries the King Fahd Complex's permission of
3 December 2026. The QPC Hafs text and the Hafs font are used unmodified and
credited to the Complex, and neither is sold or used commercially. The About
page's content terms and the font credit name the Complex, the font's version,
and the no-sale condition. The README and the store listing state the same
terms, and the app is free, with no ads, purchases, accounts, or donations.
Only the SIL Open Font License text ships with the six open faces; the
correspondence and the rights register stay in the repository, and the build
now refuses a Hafs font that is not the official 2.2 file.

## 1.5

**1.5 (versionCode 256).** The daily ayah keeps a morning the phone still owes.
An inexact alarm can arrive hours after the reader's hour, and opening the app
after that hour used to arm tomorrow by sweeping nearby day slots, which
cancelled today's waiting alarm. The sweep now spares today while tomorrow is
armed, so a late delivery still reaches the shade. The hour, the batched alarm,
the notification, and every permission are unchanged.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, 1.4, 1.5, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. No store capture was owed: the diff
changes the reminder's scheduling and no visible surface, so the three
committed sets stand and `storecards --check` says the cards are current. The
accessibility classes were not owed: the diff touches no path the trigger
names. The affected device class ran on `quran_phone` after a clean install:
`DailyReminderTest` 5, none failed or ignored, including the new reschedule
case. That case was red on the previous sweep and green on this one, so the
regression it pins is reproduced, not assumed.

**The bundle.** The signed bundle comes from `build` run 47050835176, green on
`main` for the commit `8388f18b`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.5-vc256.aab` has SHA-256
`66d6a5d285e76d5654cbaaf9a634f98a5d7c730350ac430c1e1f265d11a4e81a`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 256 and versionName
1.5. Nothing about the content moved: `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped.

The 1.5 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What changed in 1.5.** The daily ayah no longer cancels a morning it is still
owed. Android's inexact alarm can be delivered hours after the reader's hour,
and a launch after that hour armed tomorrow while sweeping two days on either
side, which took today's waiting alarm with it. The sweep now leaves today's
slot alone whenever tomorrow is the one being armed, so the phone's late
delivery still reaches the shade. The hour, the batched alarm, the page's
"around", the notification, and every permission are unchanged.

## 1.4

**1.4 (versionCode 255).** The settings pages choose, and stop managing files.
The Reciters page is the Follow switch and the voices; the downloaded-surah
lists, their counts, and every Remove are gone. The Word meanings page is one
switch, its long-press lead, the price of what the first tap will fetch, and a
transfer line while one runs; the word-list row and the downloaded-pronunciation
door are gone. Nothing already downloaded is deleted, and turning the aid off
leaves its files in place.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, 1.4, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. The store set was captured again on
`quran_phone`, `quran_tablet7` at 1200 x 1920 and 320 dpi, and
`quran_tablet10`; all eight frames were read, and `storecards --check` is
green. The accessibility leg ran on `quran_phone` after a clean install:
`AccessibilityTest` 1, `LargeTextTest` 6, `ReadingSemanticsTest` 2,
`KeyboardFocusTest` 1, 10 tests, none failed or ignored. The affected device
classes ran: `ControlsCaptureTest` 3, `WordsSwitchTest` 5, and
`ReciterLabelsTest` 2. The Bangla interface changed, so its capture ran too.

**The bundle.** The signed bundle comes from `build` run 46949712391, green on
`main` for the commit `4f03651b`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.4-vc255.aab` has SHA-256
`352775db4f127f0e1c74e6db4e9d77b4663fbadbaebda79cfd5733917c0e92dc`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 255 and versionName
1.4. Nothing about the content moved: `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped.

The 1.4 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What changed in 1.4.** Settings is quieter. A reader chooses a reciter
without a list of downloaded surahs, their sizes, or a Remove for each one, and
turns word meanings and pronunciation on or off with one switch. The price of
the first fetch and the transfer while it runs still stand under that switch,
and turning the aid off leaves every file in place. The reading, search, share
card, daily ayah, text, translations, tafsirs, recitations, and content
database are unchanged.

## 1.3

**1.3 (versionCode 254).** The store cover names the whole Book. The app's
full store title, Quran: The Noble Book, now sets on one line beside the mark,
and the verse, its complete Saheeh translation, and the reference sit farther
apart: 68 for the Arabic, 27 for the English, 16 for the reference, with 14,
20, 14, and 12 pixels between the name, rule, verse, translation, and
reference. Every mark still comes from the content database and stands inside
Google's band for promotional placements, so Play's crop cannot take a word.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. No store capture was owed: the only
visible surface is the store's feature graphic, which no captured card carries,
so the three committed sets stand. The accessibility classes were not owed:
the diff touches no path the trigger names. No instrumented suite ran.

**The bundle.** The signed bundle comes from `build` run 46929246549, green on
`main` for the commit `947c83f0`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.3-vc254.aab` has SHA-256
`51d317f4d7644fedde4395d37ebf1f8b0215b00f3cdf7d2ad972c607f082919f`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The debug APK built from this commit declares versionCode 254 and versionName
1.3. Nothing about the content moved: `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped.

The 1.3 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What changed in 1.3.** The store's feature graphic now carries the app's
full name on one line and gives more air to every block. The Arabic verse, its
complete Saheeh translation on one line, the reference, the mark, the palette,
and the content database are the ones 1.2 shipped. The app itself is unchanged.

## 1.2

**1.2 (versionCode 253).** The mark's foot opens. The open Book on its rehal
keeps the cover's three tones, and the stand's closing arc now leaves the
plank farther along it, so the gap between the leg and the arc still reads at
48 dp. The foot tip, the crossing, the Book, and the overall silhouette stay
put. The store icon, adaptive layers, shortcut, share card, and notification
marks all come from the one generator, and a test pins the two wedge starts.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. The store set was captured again on
`quran_phone`, `quran_tablet7` at 1200 x 1920 and 320 dpi, and
`quran_tablet10`; each leg ran four tests, all eight frames were read, and
`storecards --check` is green. The accessibility leg ran on `quran_phone`
after a clean install: `AccessibilityTest` 1, `LargeTextTest` 6,
`ReadingSemanticsTest` 2, `KeyboardFocusTest` 1, 10 tests, none failed or
ignored. The Bangla interface did not change, so the Bangla capture did not
run. `verify`, `audit`, and `fonts` also ran green against the raw exports
this machine carries.

**The bundle.** The signed bundle comes from `build` run 46902565319, green on
`main` for the commit `f2caadb8`: the gates job passed the whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`, and the
workflow rendered the feature graphic as evidence. The signed bundle
`quran-1.2-vc253.aab` has SHA-256
`be8b8c13eb26515f44ffb51ece40d2accc75ebd18e4834180d21d28f40cb07b6`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run's own debug APK declares versionCode 253 and versionName 1.2.
Nothing about the content moved: `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.1 shipped.

The 1.2 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

**What changed in 1.2.** The app icon's rehal foot opens along the plank so
the mark reads at the smallest launcher sizes, without moving the foot tip,
the crossing, the Book, or the silhouette. The store icon, adaptive layers,
shortcut, share card, and notification marks follow the same drawing, and the
store set is captured again at all three form factors. Text, translations,
tafsirs, recitations, and the content database are unchanged.

## 1.1

**1.1 (versionCode 252).** The icon wears the cover. The drawing is the one it
has always been, outline for outline: an open Book on its rehal, traced from
the owner's own reference. Its three tones are now the ones the store cover
and the app's own actions already wear: the reading's warm paper for the
Book's line, the night page's gold for the stand, and the ultramarine the app
acts in for the field. The mark stands at 70 percent of the store and legacy
tiles instead of 64, and each plank's cap meets the Book's white and stops at
its edge instead of laying a sliver of gold over it.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, and on, up one tenth within the major line.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. No instrumented work was owed and
none ran: a launcher icon is not a screen, the share card's mark did not move,
and no store frame carries a version line, so the three committed sets stand.
The accessibility classes were not owed either: the diff touches no path the
trigger names. `verify` reads raw exports this checkout does not carry and was
not run.

**The bundle.** The signed bundle comes from `build` run 46837592117, green on
`main` for the commit `32d67c90`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed, and the workflow
rendered the feature graphic as evidence. The signed bundle
`quran-1.1-vc252.aab` has SHA-256
`f0ee226a5cff45705ae6e6392c006d51ffaeacbfe135f77a4b6e2362a5befc30`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run's own debug APK declares versionCode 252 and versionName 1.1.
Nothing about the content moved: `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`, so the
packs are the ones 1.0 shipped.

The 1.1 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

## 1.0

**1.0 (versionCode 251).** The first public release. The app is the one 24.8
shipped, and the version starts where the public line begins: 1.0, then 1.1,
1.2, and on, up one tenth within the major line. Every version before 1.0 was
the app's private pre-release line, and the decisions that line settled keep
their own dates.

**The numbering.** The name is the reader's number and it resets here; the
code is Play's number and never goes back, because 250 was already uploaded
for review, so the first public release stands on 251 (owner decision, 1.0).
The two tell different stories and are allowed to: the reader sees 1.0 on the
About page and the share card, and Play counts the code.

**The legs.** The release gate is green on this machine: the whole JVM suite,
`checkdb`, `search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, every one by exit code. No instrumented work was owed and
none ran: no visible surface changed and no runtime behavior moved, so the
three committed store sets stand, and no store frame carries a version line.
The accessibility classes were not owed either: the diff touches no path the
trigger names.

**The one red leg, and why it stands.** `verify` fails on this machine, and
it failed before this session. Four of its inputs are raw exports under
`content/raw`, which this checkout does not carry: the two `quran-align`
timing exports and the retired alafasy recitation zip. The pinned
`content/raw/quranpedia/morphology.json.gz` reads 3,666,748 bytes against its
3,667,019, and `content/word-snaps.txt` is the Windows checkout's CRLF copy
at 29,739 bytes against the 28,348 the manifest pins. None of the five is a
file this session touched, `audit` ran green, and the gate `build.yml` holds
a release to does not run `verify`.
**The bundle.** The signed bundle comes from `build` run 46809873219, green on
`main` for the commit `8c427fc3`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-1.0-vc251.aab` has SHA-256
`b9e22e04eeaa152051723d11d0972fab7c1b01ea65114a446ae11f6b21cc8070`.
`jarsigner` says `jar verified` and names the signer `CN=Count & Play Admin`:
the upload certificate is the same key every release since 21.4 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run's own debug APK declares versionCode 251 and versionName 1.0, and the
bundle carries the same declaration from one `defaultConfig`. Nothing about
the content moved: it carries the same packs 24.8 did, so `core.db` is still
12,144,640 bytes at `fa0e1174`, Saheeh at `2a42352b`, and Al-Bayan at
`a59b2582`, and `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`. The store
set stands from 24.8: no visible surface changed since it was captured.

The 1.0 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

## 24.8

**24.8 (versionCode 250).** The Bangla interface is read end to end, six
sentences and one word are set right, and the store set is captured again for
the first time since 24.4 (owner decision, 24.8).

**The audit.** Every string the app can say in Bangla was read against the
English that decides it: 418 strings and 10 plurals across the eight modules
that carry a `values-bn`, plus the pack names, credits, and licenses the
catalog serves and the About page draws. What the audit asked of each one was
not whether it is idiomatic but whether it is true. Six were not, or not
clearly. The hamzat al-wasl note said the hamzah drops when the word is joined
to the word after it, where the rule is the word before; it carried a semicolon
the English does not have, and it now reads as one sentence shaped like its
neighbours. The masdar chip called a verbal noun ক্রিয়াবিশেষ্য, which is no
Bangla grammar term at all and reads as a mutilation of ক্রিয়াবিশেষণ, an
adverb: it is a ভাববাচক বিশেষ্য. Removing a surah's pronunciation wrote
`%1$s-এর`, a hyphenated genitive that is unmarked after a digit and wrong after
a Bangla name, which is what the Bangla interface draws there; it names the
surah instead. Two tajweed notes wrote the letter baa as an Arabic word inside
Bangla script, the only Arabic script in any `values-bn`, and say বা হরফ now.
And the one place the app called a settings screen a পর্দা, a curtain, says
স্ক্রিন.

**One word, one spelling.** The app says তাফসীর everywhere, the spelling
Bangladesh's religious publishing uses, beside তাজবীদ, মাক্কী, and মাদানী. One
grammar chip had drifted to the modern তাফসির, and it is the only string that
moved on this account: the decision is recorded beside `CopyParityTest`, the
test that holds two copies of one English sentence to one Bangla, so a later
session reads why the register is what it is instead of reopening it.

**What the audit left alone, and why.** The words a Bangla reader of the Book
already knows were not modernized: তাজবীদ, মাক্কী, মাদানী, and the proper
names stay as the publishing houses print them, and the grammar list keeps its
own register (মাদি, মুদারি, তাফসিল, তাকিদ) because it is one table of Arabic
terms and reads as one. য় stays as the two characters the files have always
used, which draw identically, so normalizing it would be a change no reader
could see. The ayah menu's কাজ, the tajweed notes' শব্দ for a sound, the
theme's লাইট and ডার্ক, and the search help's কোটেশন চিহ্ন were each weighed
and kept: every one of them is the word a reader of this app already says.

**The legs.** The gates are the whole JVM suite, 707 tests across 114 classes,
`checkdb`, `search`, `storecards --check`, `graphic --check`, `verify`,
`audit`, lint, and `assembleDebug`, green on this machine. The accessibility
leg ran on `quran_phone` because the diff touches the reading's and the
settings' strings: 10 tests across the four classes, counted by the script, no
failures and no skips. `BanglaCaptureTest` photographed the Bangla interface
on the same phone.

**The store set is current again.** The committed frames were captured at 24.4,
and two releases since then, 24.5 and 24.6, moved a visible surface, so the
set the store shows was older than the app. The 24.7 record's own line, that no visible
surface had changed and the set stood, was true of 24.7 alone and could not
see that the set had already been standing through 24.5 and 24.6. All three
form factors are captured now, each from a clean install: the phone at
1080 x 1920 and 420 dpi, the 7 inch at 1200 x 1920 and 320 dpi, the 10 inch at
2560 x 1800 and 320 dpi. The eight cards of each are composed from them by
`storecards`, and `storecards --check` is green against the set that is
committed. The new frames differ from the old ones by 0.10 to 0.48 percent of
their pixels, which is the size of the interface's own small changes since
24.4 and not a new surface.

**The bundle.** The signed bundle comes from `build` run 46687511659, green on
`main` for the commit `753e6de0`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.8-vc250.aab` has SHA-256
`f5a2c3667db807c01b23d4a90a90d5c8e6e777179faf9e5ba39df33491b40353`.
`jarsigner` verifies it and names the signer `CN=Count & Play Admin`: the
upload certificate is the same key 21.4 through 24.7 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run's own debug APK declares versionCode 250 and versionName 24.8, and the
bundle's manifest carries the same name. Nothing about the content moved: it
carries the same packs 24.7 did, so `core.db` is still 12,144,640 bytes at
`fa0e1174`, Saheeh at `2a42352b`, and Al-Bayan at `a59b2582`, and
`content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`. The store
set is current with this build and is not standing from an earlier release:
every frame and every card in it was captured and composed in this session.

The 24.8 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

## 24.7

**24.7 (versionCode 249).** The Book's own map is a gate now, playback's two
shared-state races are closed, and the build Play ships is measured for the
first time (owner decision, 24.7).

**The map is pinned.** `checkdb` proves the 114 surahs' verse counts, the
thirty juz openings, the fifteen sajdah ayahs and their types, and the bounds
of hizb, rub, manzil, and ruku, at every release. The gates it already ran
prove the database is built as the pipeline builds it; this one proves the map
it carries is the Book's own, so a metadata refresh that moved a boundary
cannot ship silently. Every number was checked against the committed database
and the standard references before it was written down, and every one of them
was right, which is why they can be pinned.

**The audit behind it.** This session read the content as content rather than
as rows: the per-surah counts against the Hafs list, the running order, the
juz, the sajdah ayahs, the word counts and positions, the tajweed code
lengths, the bismillah rule, the Saheeh 3:32 erratum, the Bangla notes, and
both tafsir packs. QUL's changelog was read whole against every dataset the
manifest pins. Nothing was wrong, and the two words QUL fixed elsewhere were
photographed to be sure of them (see the font below).

**Two races in the player.** The pill's surah names were written from
whichever worker built a playlist, and two builds can overlap, so the map is
the concurrent one now. A window that closed while the player was still
connecting left the finished controller with no one to release it: cancelling
the future cancels the connection, and the listener refuses a player whose
caller is gone. Neither can be reached by a JVM test, so the phone's own
playback classes carry them.

**The font stays, and the reason is written down.** QUL's changelog carries
no update to the Unicode Hafs face the app ships. The two font fixes it lists
are to the QPC V1 page-glyph font, which is one file per printed page and
draws each whole word as one shape; it cannot carry the tajweed colors, the
text sizes, the word-by-word aid, or the wash. The app does not read in mushaf
mode, so that face is not a replacement for this reading and the reading's
face stays (owner decision, 24.7). The two words those fixes name were
photographed on `quran_phone` in this face: at 4:122 the ت of تَجْرِي carries
its shadda and its fatha and the print's own sukun on the ج, and nothing
stands under the ت; at 12:78 كَبِيرًا and فَخُذْ stand as two words with a
word's space between them.

**The minified build is measured.** The 24.6 record left one question: the
benchmark built an unminified artifact while Play ships a minified one, so
the timings described a slower build than the reader receives. Both are
measured now, medians of twenty cold launches on `quran_phone`, each read from
`am start -W` and the app's own `Fully drawn` line. Minified: 3500 ms to the
first frame and 5764 ms to the first ayah. The same release build with R8
off: 3282 ms and 5895 ms. Minification is not the variable. The 24.6 figure
of 1087 ms was one phase inside the app, the library's open to the first
ayah drawn, so it is not one clock with these whole launches and is not
compared as one. These are one emulator's numbers, read against each other
rather than against a phone. The remaining cost is still the whole-surah row
build; whether it becomes a paged build is the owner's decision and was not
taken here.

**The legs.** The gates are the whole JVM suite, 707 tests across 114 classes,
`checkdb` with its new map line, `search`, `storecards --check`,
`graphic --check`, lint, and `assembleDebug`, green on this machine. The
accessibility leg ran on `quran_phone` because the reader's screen was
touched: 10 tests across the four classes, counted by the script, no failures
and no skips. `PlaybackPillTest` and `PlaybackNotificationTest` ran on the
phone because the player changed: 49 tests, no failures.

The signed bundle comes from `build` run 46599224504, green on `main` for the
commit `f509ac5a`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.7-vc249.aab` has SHA-256
`9e92a4d361668e82e7cf55b5d5afb50321ac91b21ce6cf769a77818f9cdc82a6`.
`jarsigner` verifies it and names the signer `CN=Count & Play Admin`: the
upload certificate is the same key 21.4 through 24.6 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run's own debug APK declares versionCode 249 and versionName 24.7, and the
bundle's manifest carries the same name. Nothing about the content moved: it
carries the same packs 24.6 did, so `core.db` is still 12,144,640 bytes at
`fa0e1174`, Saheeh at `2a42352b`, and Al-Bayan at `a59b2582`, and
`content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`.
No visible surface changed, so the store set stands and `storecards --check`
is green against it.

The 24.7 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

## 24.6

**24.6 (versionCode 248).** The app reaches the first ayah in about half the
time it did, search opens on Android 7, and every place a voice is chosen
names the whole voice and the style it is recited in (owner decision, 24.6).

The launch path was measured before it was touched. The reader's settings
file was read twice and written twice on every launch: two retired keys were
carried by an effect whose branches were unconditional edits, and the page
default was pinned by a second read. One read now carries both and writes
only when there is something to carry. The bar's juz was a GROUP BY over the
whole ayah table, nine megabytes read before the first frame could be drawn;
the bar names one juz, so it asks one row, once when the library opens and
once whenever the place moves. Measured on `quran_phone`, medians across
twenty launches: the settings read 710 ms to 9 ms, and the library's open to
the first ayah drawn 2362 ms to 1087 ms. `reportFullyDrawn` used to fire when
the reading screen composed, which is the paper before any ayah; it now fires
on the first frame that carries one, so every number here is the corrected
clock.

What those numbers do not say. The benchmark builds an unminified artifact,
while the bundle Play ships is minified, so these timings describe a slower
build than the reader receives. Time to initial display, process start to
first frame, did not move: it is framework and Compose, not this app's own
queries. The session's targets of 2000 ms to readable text and 1200 ms to
first display were not met on the emulator. The remaining cost is the
whole-surah row build, a settled decision that was left alone; whether to
change it waits on the same measurement taken against the minified build.

**Android 7 was broken and nobody could see it.** The search excerpt built its
pattern with a Unicode script property, and Android 7.0's regex engine refuses
that pattern. The pattern was built while `Search` initialized, so search
threw on Android 7 the moment its sheet opened. It reads code points through
`RichText.isArabic` now, and `NoScriptPropertyTest` fails the build if a
script property returns to any pattern.

**The chooser names the whole voice.** Both recordings are murattal, a fact
the pack databases and the About credits already carried and the chooser
never said. The catalog now carries each reciter's whole name and its style,
built by `tools/`, and the listening panel, the download offer's own chooser,
and the Reciters page read it: Mahmoud Khalil Al-Husary over Murattal, in
English and in the Bangla the About page already used. The pill and the
notification keep the short name, because that row is one line of words. The
catalog gained exactly eight lines, and every pack hash, size, tag, and URL
is unchanged, so nothing was republished and no reader downloads anything.

**The first word begins with the voice.** On 36 ayahs, 30 Husary and 6
Minshawi, the table's first region trails the file's own measured first
voice by up to two seconds, so the reader heard the reciter and saw nothing
marked. The wash now begins the first word at the measured voice, which is
the audio's number and not an alignment guess. No audio, pack, or table
changed.

**The cold tree passes its own gate.** A clean checkout ran the graphic tests
against files the asset fetch was still writing and failed eight of them, and
the failure named the database because a missing fixture skipped the rest of
the copy. The test task depends on the fetch now, and a missing fixture fails
with its own name. The scroll benchmarks resolve the activity explicitly,
which they could not do through a launcher category alone, and both legs
measure again.

The packs are unchanged and so is the content database:
`content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`.

The signed bundle comes from `build` run 46549357024, green on `main` for the
commit `b478b0a4`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.6-vc248.aab` has SHA-256
`1fced4342e3499c1b05d7ff723546c6df71c6cc40338be946869b3a6394dfb56`.
`jarsigner` reads `jar verified`, the bundle's own manifest carries `24.6`,
and the upload certificate is the same key 21.4 through 24.5 shipped under,
SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
It carries the same packs 24.5 did: the catalog gained four fields on each
reciter and not one byte of a pack file moved, so `core.db` is still
12,144,640 bytes at `fa0e1174`, Saheeh at `2a42352b`, and Al-Bayan at
`a59b2582`.

The 24.6 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it, so a stale bundle can never be
uploaded twice.

The gates are the whole JVM suite, 707 tests across 114 classes, `checkdb`,
`search`, `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, green on this machine. The accessibility leg ran on
`quran_phone` because the reading, the settings module, the ui-kit, and the
reader's chrome changed: 10 tests across the four classes, counted by the
script, no failures and no skips.

Four local platform legs ran as an audit, clean-installed on each: Android 7.0
9 of 9, Android 10 9 of 9, Android 12 10 of 10, and Android 13 12 of 12. The
Android 7 leg is what found the search crash. Two of its failures were the
harness and not the app: a direct instrumented run had no screenshot folder,
and the hour tape's test pressed Set before the tape's own scroll reported
the new hour, so it wrote the hour the dialog opened on. The test waits for
the tape and for the store now, and passes on both the 12 hour and the 24 hour
clock.

The store set stands. None of the eight cards shows the reciter chooser, and
the pill is unchanged. The phone and the ten inch frames were captured again
and compared with the committed set frame by frame: no layout region moved,
the densest cell of every compared frame is the status bar, and what differs
is the status bar icons, the gesture bar, and sub-pixel text antialiasing.
The two frames that photograph a sheet differ in the sheet settle offset and
in the timed word under the reciter, and neither is this release. The
committed frames are the approved set and are left as they are, and
`storecards --check` is green against them.

**What changed in 24.6.** The launch reads its choices once and asks the Book
for one juz, search opens on Android 7, the chooser names the whole voice and
its style, and the first word's wash begins with the voice.

## 24.5

**24.5 (versionCode 247).** A search result and its evidence are one answer
(owner decision, 24.4). 24.4 made search a plan and a page: the sources answer
with keys, the plan orders them once, and only the rows on the glass are
hydrated. Three places still asked a second question about the same row, and
each could disagree with the answer that had already found it.

The word-meaning evidence was re-tested with a substring after the index had
matched the ayah, so a row could be a result with no gloss on it, or with a
gloss the index never matched. The meaning is now asked with the same
expression that found the ayah, in the same grammar, and a page reads the
positions that expression matched. The test that a meaning row keeps both its
gloss and the words which earned it runs on the phone.

A note matched a row but was kept only as a ranking flag, so a note-only ayah
was counted as a word meaning and a note beside a translation disappeared from
the counts. An ayah now carries four evidence facts, one per source, and the
plan merges them without losing any. The number above the list is the plan's
own row count, `SearchResults.totalResults`, not the sum of the sources: an
ayah three sources reached is one match, and `SearchCounts` is documented for
what it is, evidence per source.

The prose index had two derivations. The pack build derived a tafsir's and a
translation's search column from the words a reader sees, while the database
build still wrote a tafsir's column from its HTML subset. One function,
`Search.readableForIndex`, now derives both, in the pack build, the database
build, and the gate, so an index cannot hold a tag name or a footnote marker
that the row does not draw.

The packs are unchanged: every one was rebuilt and hashed byte for byte
against the published catalog, so nothing was republished and no reader
downloads anything. `content/quran.db` is untouched at
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`.

The gates are the whole JVM suite, 692 tests across 113 classes, `checkdb`,
`search` (seven packs on search schema 2, 5 of 5 punctuation phrases passed
in the Bangla pack), `storecards --check`, `graphic --check`, lint, and
`assembleDebug`, green on this machine. The accessibility leg ran on
`quran_phone` because `feature-search` changed: 10 tests across the four
classes, no failures, no skips. `ContentSearchTest` ran 41 tests on the phone
against the published packs, three of them new, and the search UI classes ran
19. The phone's search frame was captured again and is byte-identical to the
committed one, because the drawn number did not move; the store set stands.

The signed bundle comes from `build` run 46379138547, green on `main` for the
commit `523a21ec`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.5-vc247.aab` has SHA-256
`1dde35c66d7a440d45bb61981114fb7b01de2106429becd0972e2f8f496c2d3d`.
`jarsigner` reads `jar verified`, the manifest carries `24.5` and declares
`247`, the bundle records the commit `523a21ec`, and the upload certificate
is the same key 21.4 through 24.4 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
It carries the same packs 24.4 did: `core.db` is 12,144,640 bytes,
`2a42352b` for Saheeh and `a59b2582` for Al-Bayan, because nothing about the
content moved in this correction.

The 24.5 bundle was submitted for Play review, and the hand-off copies in
`play-store/aab/` were deleted once Play had them.

**What changed in 24.5.** A search row and its evidence are one answer: the
meaning is read with the grammar that found it, every source keeps its own
evidence, the drawn count is the plan's rows, and a tafsir or translation is
indexed from the prose a reader sees. The packs and the database are
unchanged.

## 24.4

**24.4 (versionCode 246).** Search shows its first page before it has read
the rest (owner decision, 24.4). A search used to build two hundred complete
rows before drawing one: the ayahs, their words, their translations, and a
tafsir excerpt for every passage, and only then the list. It now answers
with keys, orders them once, and reads the text of the forty rows the reader
is holding; the next page is asked for while the list is still moving. The
cap is gone, so every match is reachable, and the count is the whole answer's:
"602 matches", not "Showing the first 200 matches". A superseded query now
stops inside SQLite instead of finishing beside the new one, the pause before
a query runs is 40 ms instead of 120, and a typed reference or a query the
sheet has already answered is drawn without a search at all.

Measured on `quran_phone` against the rebuilt packs, median of five: a typed
reference 4 ms, `mercy` with every source 66 ms, the broad word `the` 107 ms
to the first page. The same `mercy` search on 24.3's own code, measured from
its commit in a worktree, took 1,985 ms. A page is forty rows, and paging is
stable: a row never appears twice, and an ayah three sources matched is one
row counted once.

The seven searchable packs were rebuilt and republished (owner decision,
24.4). Their indexes now use SQLite's unicode61 tokenizer, so a Bangla danda
is a word boundary and a phrase whose words straddle one is found; a tafsir
is indexed from the prose a reader can see rather than from its HTML; and the
vocabulary a suggestion is chosen from is written at build time instead of
counted on the phone. Each pack carries a search schema stamp, and the app
answers an older pack in its own language, so nothing was rebuilt on a device
and no reader had to download anything to keep their library. `content/quran.db`
is untouched at `15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`.
The core pack is version 10, Saheeh is 1.1.2+3, Al-Bayan is 1.0.2, both
tafsirs are QUL 2, and both word lists are QUL 4; their Release tags are new,
and an installed tafsir or word list refreshes on unmetered Wi-Fi.

Word meanings ask for distinct ayahs now, which fixed a page that underfilled:
the first eight hundred gloss rows for `the` reached only 178 ayahs. Arabic
one-letter words are searches, so `ق` finds Surah Qaf, and such a term is
asked exactly rather than as a prefix. Query bounds are counted in code
points, so a pasted character can never be cut in half.

The gates are the whole JVM suite, 687 tests across 112 classes, `checkdb`,
`search`, `storecards --check`, `graphic --check`, lint, and `assembleDebug`,
green on this machine. `search` reports seven packs on search schema 2 and
5 of 5 punctuation phrases passed in the Bangla pack. The accessibility leg
ran on `quran_phone` because `feature-search` changed: 10 tests across the
four classes, no failures and no skips. `ContentSearchTest` ran 38 tests on
the phone against the rebuilt packs and passed, now through the new index
path; the search UI classes ran 19 and passed. The store's search frame was
captured again after the rebuild and its card recomposed; the other frames
stand.

The signed bundle comes from `build` run 46367035647, green on `main` for the
commit `80c35f55`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.4-vc246.aab` has SHA-256
`dff78c3ea47e733207350ecc30c9dfc70745d75cd637cd04cfee93aed33538b0`.
`jarsigner` reads `jar verified`, the manifest carries `24.4` and declares
`246`, and the bundle records the commit `80c35f55`. It carries the new core
and translation packs themselves: `core.db` is 12,144,640 bytes, `2a42352b`
for Saheeh, and `a59b2582` for Al-Bayan. The upload certificate is the same
key 21.4 through 24.3 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.

## 24.3

**24.3 (versionCode 245).** The store has a new face, and it is drawn rather
than photographed (owner decision, 24.3). The feature graphic was a crop of
the ten inch capture, and a crop of a capture is two liabilities: its box was
measured against the 22.6 frame, so the 23.0 recapture left the code cutting a
different verse and slicing the English at the canvas edge, and the verse it
held, Ayat al-Kursi, is fifty words, which at the width Play gives the graphic
is a gray field and not a sentence. It also put ink about 110 pixels outside
each side of the band Google keeps for its promotional placements. The whole
JVM suite, `checkdb`, `search`, `storecards --check`, `graphic --check`, lint,
and `assembleDebug` were green on this machine.

The graphic is a cover now. `./gradlew :tools:run --args="graphic"` reads
96:1 from the content database, the app's one Arabic face shapes it with the
JVM's own text layout, and the drawing is made at four times the store's size
and folded down by a block average instead of a filter: the app's lapis field,
its mark recolored from the store icon,
its name in Literata, one flat gold rule, the verse with the print's own
medallion closing it, the Saheeh translation, and the reference. Every part is
read and never typed, so a correction to the text reaches the store's face on
the same build it reaches the page. Nothing is cropped from a capture, so the
image cannot drift from the app again.

The letters and their marks are the database's own, and the joins are the
face's: this print meets two letters in a waist thinner than a store pixel,
so at this size a speck of the field shows at an intersection, exactly as it
does in the app's own reading at its own reading size. The drawing fills the
run as one shape and closes it with a hairline of its own ink, which is as
far as a picture can go: the marks themselves are the sacred text.

Two tests hold it. `FeatureGraphicTest` draws the graphic, reads every pixel
back, and fails unless the ink stands inside the band Google states as 15
percent at the top and 20 percent at the sides and the foot, unless the field
and the words are the theme's own tones cited from `Color.kt`, unless the
verse and its translation are the database's own rows, and unless the footnote
markers the reading turns into taps are gone from the one line the graphic
sets. `FeatureGraphicCommandTest` proves the command writes the file at the
listing's path and that `graphic --check` names a missing or edited one.
`graphic --check` is the release gate for the file, run on the machine that
ships it: it compares the drawing the code makes today against the committed
PNG, and it is deliberately not a job of the workflow, because Java2D's
rasterizer belongs to the platform and a runner's render of this page is a
different drawing by a fraction of a tone. The workflow renders the graphic
and publishes it as evidence, and the drawing's structure is tested on whatever
machine runs the suite.

The medallion is drawn rather than typed. The device's shaper applies the
KFGQPC face's contextual substitution, so the reading appends the number and
the face wraps it in the rosette; Java2D applies no such substitution, and a
bare run of the digits draws bare. So the graphic draws the sign and seats the
number inside it, on the verse's own baseline, where the reading's own sits:
the test reads both ink boxes to prove that the rosette does not move with the
number, that a three-digit number still stands in its opening, and that the
rosette's centre rides 0.23 of an em above the baseline rather than the three
quarters of an em a line-box centring put it at.

The Quran text, both translations, both tafsirs, the recitations, the word
lists, and the packs are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it.

The JVM suite is 677 tests across 110 classes, thirteen of them new. No surface
inside the app changed, so the three committed store sets stand and no capture
leg ran; the graphic stopped depending on a capture, which is the same change
that removes that dependency from the release. The diff touches `tools/`,
`play-store/`, and the records, and no path the accessibility trigger names,
so the accessibility classes were not owed. The instrumented work was skipped:
nothing in the app runs differently, and the graphic is measured on the JVM.

The signed bundle comes from `build` run 46338894692, green on `main` for the
commit `adf7b5de`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.3-vc245.aab` has SHA-256
`a8eebf40c4fc7d1ec51a297eb8f9eba30c6ee2c0615912e6603efa2f1997a669`.
`jarsigner` reads `jar verified`, the manifest carries `24.3`, the commit
declares `245`, and the upload certificate is the same key 21.4 through 24.2
shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.

The runner's own render of the feature graphic was published by the same run
and read back here: the same drawing, differing from the committed file only
at the glyph edges, by 1.34 of a quarter scale, which is why that comparison
belongs to the machine that ships the file.

The 24.3 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.


## 24.2

**24.2 (versionCode 244).** The word highlight now waits for the measured
voice (owner decision, 24.2). The shipped word table is quran-align's 2016 cut;
its own author measured 73 ms of mean error with a 139 ms spread, and the app's
sample measured a median of 40 to 50 ms with a ninetieth percentile of 120 to
140 ms. The app now measures every shipped file against its own recording and
moves a word change from a silence to the voice that follows it. The whole JVM
suite, `checkdb`, `search`, `storecards --check`, lint, and `assembleDebug`
were green on this machine.

The measurement is `tools audio snaps`. It reads the pinned source files,
checks each one against its SHA-256, and asks the same question `audio edges`
asks: where is the voice and where is the silence. A boundary the aligner
placed inside a silence moves to the next onset the audio proves, a word it
left with no region takes the onset between its neighbours, and the first word
is pinned to the file's measured first voice. A boundary inside continuous
speech is left exactly as the aligner cut it: no energy envelope can say where
one word ends in legato, and inventing a boundary is what the sacred-text rule
forbids. A correction is written only when the onset differs by at least 80 ms,
which is longer than the instrument's own step.

The table is `content/word-snaps.txt`, an app asset beside `audio-edges.txt`.
It holds 1,388 starts: 1,332 boundaries moved, with a median move of 110 ms and
a ninetieth percentile of 210 ms, and 56 words added, which is 56 of the 94
words the aligner left resting. The other 38 have no onset the audio can
separate from the word before them. The reading lays the measured starts over
the pack's regions as the playlist is built, so the correction is monotonic: it
waits longer for the voice, or pins the first word to it, and it never makes a
word earlier except the first, which lands on the measured first voice. The
recitation packs and `content/quran.db` are untouched, so no pack moved.

Thirteen source files came back from the CDN as 414-byte error pages. The
measurement's own SHA-256 check refused them, a re-fetch replaced all thirteen,
and the finished run measured 12,472 of 12,472 files. The table's hash is
`6de016533b588dc8358376e4323713a4ab6c6f8f357ded22ff10517a1e4b2e60`.

The Quran text, both translations, both tafsirs, the recitations, and the word
lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed. The manifest
gains the measured table's source, license, size, and checksum.

The JVM suite is 664 tests across 108 classes. The new table has its own gate:
it must cover all 12,472 files, every row must name a drawn word, and the
measured starts must keep each ayah's word order. No still surface changed, so
the three committed store sets stand and no capture leg ran. The diff does not
touch an accessibility path, so the accessibility classes were not owed. The
instrumented work was skipped: the wash's arithmetic and the table are measured
on the JVM, and no device class measures the wash itself.

**What changed in 24.2.** The word highlight waits for the measured voice where
the aligner had placed the boundary in a silence, and 56 words that had no
region now light. The corrections are measured from the shipped recordings and
travel as an app asset; the Quran text, both translations, both tafsirs, the
recitations, and the packs are unchanged.

The signed bundle comes from `build` run 46273791853, green on `main` for the
commit `3454e5d8`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.2-vc244.aab` has SHA-256
`1916ee845fcb6e9d4d491542e8e5eada40de84cdc56d834e58825a36432a5a83`.
`jarsigner` reads `jar verified`, the manifest carries `24.2` and `244`, and
the upload certificate is the same key 21.4 through 24.1 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 24.2 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

## 24.1

**24.1 (versionCode 243).** The Al-Bayan translation's About credit now names
IslamHouse.com and links its published edition, as the permission granted on
29 November 2026 asks (owner decision, 24.1). The whole JVM suite, `checkdb`,
`search`, `storecards --check`, lint, and `assembleDebug` were green on this
machine.

IslamHouse.com granted permission for the Al-Bayan Simple Translation on
29 November 2026, on four conditions: the text and footnotes stay as published,
the source is named with its material page, the app stays free, and corrections
are reported. The app already met three. The fourth was a missing URL: the
About page named IslamHouse.com but did not carry the material page. The credit
now reads "Al-Bayan Foundation Bangladesh, via the Quranic Universal Library
and IslamHouse.com, https://islamhouse.com/bn/books/263558/", and the license
line records the permission date and terms in English and Bangla.

The permission is recorded in
`licenses/content/permissions/islamhouse-al-bayan.md`, and the register at
`licenses/content/register.md` carries the date, the terms, and the evidence.
The 24.0 release is unchanged and remains the one under Play review; 24.1
follows it with the credit and no other reader-visible change.

The Quran text, both translations, both tafsirs, the recitations, and the word
lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed. The catalog's
credit and license lines changed; no pack file did.

The JVM suite is 647 tests across 104 classes. No `feature-settings` code
changed; the About page draws the new credit from the catalog, so the three
committed store sets stand and the accessibility classes were not owed.

The signed bundle comes from `build` run 46240557513, green on `main` for
the commit `db47d031`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.1-vc243.aab` has SHA-256
`49a0ec2d81065cfa1318b88efa47b2982b6f2edcb9a9af4e0fc095bbbcce8623`.
`jarsigner` reads `jar verified`, the manifest carries `24.1` and `243`, and
the upload certificate is the same key 21.4 through 24.0 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 24.1 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

## 24.0

**24.0 (versionCode 242).** The recitation now runs without the room tone at
the head and tail of every file, and the download service answers Android's
dataSync timeout (owner decision, 24.0). The whole JVM suite, `checkdb`,
`search`, `storecards --check`, lint, and `assembleDebug` were green on this
machine.

Every ayah's item is clipped to its measured voice: the head starts 20 ms
before the first sound and the tail ends 310 ms after the last, a 60 ms guard
and a 250 ms pause. The next item's head is trimmed to its own first voice, so
the reader hears one controlled pause between two ayahs instead of the uneven
room tone the files opened and closed with. The wash, the next-word wait, the
pill's place, and the saved position all read the file's own time through the
clip, and a resume converts the remembered file position back into the clip.
The edge table now carries the file duration, so a clip can never end past the
file; a line without a duration plays as it did before.

The download service now handles `onTimeout`: when Android 15 or later takes a
dataSync service back after its daily limit, the queue is answered as a failed
transfer, the part file is kept, and the next tap resumes from it. The service
stops itself before the platform has to kill it.

The Quran text, both translations, both tafsirs, the recitations, and the word
lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed.

The JVM suite is 647 tests across 104 classes. `AudioEdgesTest` gained the
clip cases and `PlaybackClipTest` is new, for the position and resume
arithmetic. The gapless pause is a listen, not a JVM assertion: the
instrumented work was skipped because no AVD was attached, and the pause is
owed on `quran_phone` before the release is called done. No visible surface
changed, so the three committed store sets stand and the accessibility classes
were not owed.

**What changed in 24.0.** The player clips each ayah to its measured voice
(owner decision, 24.0). The head keeps 20 ms before the first sound, the tail
keeps 310 ms after the last (a 60 ms guard and a 250 ms pause), and the next
item's head is trimmed to its own first voice, so the room tone that used to
sit between two ayahs is one controlled pause. The clip is invisible to the
wash, the next-word wait, the pill, and the saved place: all four read file
time through the clip, and a resume converts the remembered file position back
into the clip. The edge table now carries the file duration, so a clip cannot
end past the file. The download service answers Android's dataSync timeout and
stops itself cleanly, keeping the part file for the next tap. The Quran text,
translations, tafsirs, recitations, and word lists are unchanged.

The signed bundle comes from `build` run 46234897197, green on `main` for
the commit `9ae97297`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-24.0-vc242.aab` has SHA-256
`d3d6ab5d33a57dd424a8439ce1e567b27a54d96ac155a9c40b23e5a157f8ddb7`.
`jarsigner` reads `jar verified`, the manifest carries `24.0` and `242`, and
the upload certificate is the same key 21.4 through 23.9 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 24.0 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

## 23.9

**23.9 (versionCode 241).** A Save answers on the glass, a typed reference
is answered whatever the filter list says, and the reading teaches the one
gesture the words' aid asks for (owner decision, 23.9). The whole JVM suite,
`checkdb`, `search`, `storecards --check`, lint, and `assembleDebug` were
green on this machine.

A reference is the answer, not a place to look: `2:255`, `juz 30`, and
`baqara 255` are read on every query now, and the chip that could only turn
that grammar off is gone from `SearchSources`, from the sheet, and from both
string files. The list names six sources, and each one is a column a word can
be found in. A window saved before this build had seven flags; the odd one is
dropped rather than shifted, so every chip after it keeps the answer the
reader left it at, and `SearchSourcesTest` pins that arithmetic without a
device. With every chip off, a typed reference still lands and the sheet no
longer asks the reader to choose a source for it.

A Save now says `Saved` on the glass with an Undo, the same sentence a
removal has always said, so the one act reads the same way whichever way it
went. The Undo is the Save's own and not the row's removal: `SavedStore.unmark`
takes the mark back and keeps the note, so a reader who wrote about an ayah and
then undid their own bookmark does not lose the writing.

The words' aid is taught on the reading. Its word sheet opens by pressing and
holding a word, and only the settings page that owns the aid ever said so. The
surah head now says it once, in the slot the invitation leaves, on the first
surah opened with the words on the device, and the first hold is the answer:
`word_hold_taught` is written then and the sentence never returns. A store
from before this build defaults to taught, so a reader who already knows the
gesture is never told.

The Quran text, both translations, both tafsirs, the recitations, and the
word lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed.

The device ear ran on `quran_phone`: `SaveSentenceTest` is new and green,
`WordHoldHintTest` is new and green, and `AccessibilityTest`, `LargeTextTest`,
`ReadingSemanticsTest`, and `KeyboardFocusTest` were re-run through
`scripts/accessibility.sh` with 10 tests across the four classes.
`AyahActionsTest`, `ReadingSavedStateTest`, `WordMeaningTest`,
`SentenceTouchTest`, `SnackbarActionTest`, `BrowseNumbersTest`, and
`BrowseCenteringTest` were green beside them.

`SavedNotesTest` was red on one test, `theAyahStandsUnderItsNameOnTheBrowsRowGap`,
and it was red the same way on the parent commit with this session's work
stashed, so the leg was never this session's. The cause was a selector, not the
app: the sheet is drawn over the reading rather than instead of it, and the
reading's own bar says the surah's name, so a reader standing on Al-Baqarah
with Saved raised had two nodes saying "Al-Baqarah" and the measure landed on
the title band behind the sheet. The test's three lines are addressed inside
`browse-saved` now, and the measure was proved to still bite: widening the row's
name-to-ayah step from 4 dp to 16 dp fails the test with exactly that number.
The class is green three of three, twice.

The three committed store sets stand: no store card shows the sentence, the
chip row, or the surah head, and `storecards --check` says the cards are
current. The tour states the gesture as taught, the way it states the reminder
and the reciter, so a later capture cannot photograph a teaching sentence.

The signed bundle comes from `build` run 46221919847, green on `main` for
the commit `9c85a444`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.9-vc241.aab` has SHA-256
`c23798480e4052b8cbf4b36c28213d45523522c9bfa2dea21fb2e75cbc6e67e0`.
`jarsigner` reads `jar verified`, the manifest carries `23.9` and `241`, and
the upload certificate is the same key 21.4 through 23.8 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.9 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.9.** A place typed into the field is answered, always
(owner decision, 23.9). The References chip could only ever turn the grammar
off, which is a broken field and not a filter, so it left the list and
`SearchSources` with it; a window saved before this build had seven flags and
the odd one is dropped rather than shifted. A Save stopped being silent: it
says `Saved` with an Undo, and the Undo takes the mark and not the note, so
the reader's own words outlive their own bookmark. The words' aid was the one
feature the reading never taught, so the surah head says the gesture once,
where the invitation used to stand, and the first hold is the answer. The red
`SavedNotesTest` leg of the last session was a selector reading the title band
behind the sheet, not the app, and it is scoped to the Saved list now.

## 23.8

**23.8 (versionCode 240).** The daily ayah keeps an hour, the word sheet
keeps its counts, and the verse link is gone (owner decision, 23.8). The
whole JVM suite, `checkdb`, `search`, `storecards --check`, lint, and
`assembleDebug` were green on this machine.

The reminder no longer promises a minute. `SCHEDULE_EXACT_ALARM` is removed
and the app declares six permissions; the alarm is the platform's own
batched one, and the page says "around" the hour the reader chooses. The
picker is one hour tape, the AM/PM pair, and the line that says the ayah
arrives around it; the minute tape, the typed field, and the keyboard mark
are gone. A half hour stored from before keeps its moment until the reader
next sets it, and the page names the hour it falls in. The exact alarm's
system screen, its withheld state, and its sentences are gone from the
manifest, the Daily page, the hub, and the settings plumbing. The manifest,
the privacy policy, and `AGENTS.md` say six permissions and why both exact
ones are never declared.

The word sheet's root and dictionary form say how often they stand in the
Book, as plain facts. The places page, its query, its data file, its
strings, its test, and the reading-level Back memory are gone; the sheet is
one page again.

The `quran://ayah` link is gone: the VIEW filter, the parser, the
`initialReference` path, and the README row are removed, and the benchmark
opens 2:255 through the reminder's own ayah extra. The internal reference
links inside the surah introductions stay.

The Quran text, both translations, both tafsirs, the recitations, and the
word lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed. One
permission left, and no service, host, or store frame moved. Play's
foreground service declaration and its two recordings are unchanged. The
app remains in closed testing, so no public launch work was done.

The device ear ran on `quran_phone` as clean installs:
`AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`,
`KeyboardFocusTest`, `DailyAyahToggleTest`, `DailyMissingScreenTest`,
`DailyReminderTest`, and `WordMeaningTest`. The first run was stopped by the
AVD sleeping mid-run; with the phone kept awake, the classes reran green.
`DailyAyahToggleTest`'s new hour-tape case was red once on its own progress
index, the app was right, the test was fixed, and the class reran green.
`BanglaCaptureTest` photographed the Bangla reading and hub. The
`daily-time-picker.png` frame is the new picker, and `word-meaning.png` is
the word sheet's plain counts. None of the eight store cards shows the
picker, the Daily page, or the word sheet, so the three committed store
sets stand, and `storecards --check` says the cards are current.

The signed bundle comes from `build` run 46056908566, green on `main` for
the commit `d776fd00`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.8-vc240.aab` has SHA-256
`18dbddaef74e4547d3f7db12444d0bffe204bc01c6b10ae4c9699298e0d2ab00`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.8` and `versionCode 240`, and the upload certificate is
the same key 21.4 through 23.7 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.8 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.8.** The daily ayah stops promising a minute (owner
decision, 23.8). The exact alarm and its permission were the app's one trip
to the phone's settings, and a reading nudge is not an appointment. The
alarm is the platform's batched one, the page says "around", and the picker
is one hour tape. The word sheet's counts stop being doors: a root and a
dictionary form say how often they stand in the Book, and the places page
and its data leave with them. The verse link, which no screen could produce,
leaves the manifest and the README; the benchmark uses the reminder's own
extra. The Quran text, every dataset, and every pack are unchanged. The
first `build` run on the version commit was red on `UnusedResourcesTest`:
the picker's keyboard mark had no surface, so the mark left the set. The
rerun is green.

## 23.7

**23.7 (versionCode 239).** The word meanings' invitation closes the
surah's head, and the basmalah is again the last line before the verse
(owner decision, 23.7). The whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine.
The invitation stands in the head, under the introduction's door and above
the basmalah, instead of under the basmalah; while the preface is open it
waits, because the head is then the surah's own prose. The translation's
door is retired: it explained a page whose translation the reader had
turned off, and keeping it would put two asks before the text. The words'
door keeps its shape, its words, and its destination, and leaves for good
once the list is on the device. A tafsir that is installed and switched off
is now offered in the ayah card with one Add, and `AddDoor` speaks its
action word. The Quran text, both translations, both tafsirs, the
recitations, and the word lists are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed. No
permission, service, host, or store frame moved, and Play's foreground
service declaration and its two recordings are unchanged. The app remains
in closed testing, so no public launch work was done.

`SurahIntroTest` ran on `quran_phone` as a clean install, with
`AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`, and
`KeyboardFocusTest` beside it. Its new test takes the word list off the
phone, measures the invitation under the door and above the basmalah, the
basmalah above Al-Baqarah's first verse, and the invitation put away while
the preface is open; the pack is put back in a finally. `SurahHeadCaptureTest`
photographed the head with the invitation and without it, in English and
Bangla, at the shipped type and the top of the reading's ladder; the frames
are evidence, not store frames. The head is not one of the eight store
cards, so the three committed store sets stand, and `storecards --check`
says the cards are current.

The signed bundle comes from `build` run 46034862154, green on `main` for
the commit `7b41700e`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.7-vc239.aab` has SHA-256
`7e5cbabf26c2c234bb8ef3bec6a6010b140605121cd21adc3cfe2516c9fb6bcd`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.7` and `versionCode 239`, and the upload certificate is
the same key 21.4 through 23.6 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.7 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.7.** The surah's head promised the asks their own
place and the basmalah the text (owner decision, 23.7). 23.6 kept the Add
rows under the basmalah to avoid two asks before the text; the translation's
door is retired, so one ask remains, and it closes the head under the
introduction's door. The basmalah is the last line before the verse again,
and the invitation waits while the preface is open. The card's shape, its
sentence, its Add, and its one destination are unchanged, and it still
leaves once the list is on the device (owner decision, 19.1). A tafsir on
the device that is switched off is offered in the ayah card, with a sentence
that names no download, and Add is the one tap that enables it. `AddDoor`
speaks its action word, so a screen reader hears "Add" and not "activate".
The Quran text, every dataset, and every pack are unchanged.

## 23.6

**23.6 (versionCode 238).** The surah's head ends with the door of its
introduction, and the basmalah opens the text (owner decision, 23.6). The
whole JVM suite, `checkdb`, `search`, `storecards --check`, lint, and
`assembleDebug` were green on this machine. The door and the expanded
introduction now stand under the surah's name, place, and count, above the
basmalah, instead of between the basmalah and the first ayah. The
introduction is the prose of the name and the place; opened, it reads as a
preface and the Quran's own lines stay contiguous; closed, the door is the
head's last line. Al-Fatiha and At-Tawbah, which open without a separate
basmalah, already kept the door in the head, so every surah now reads one
way. The document takes the door's own 12 dp slot, and the opening's 14 dp
foot now falls under the basmalah, 18 dp off the first verse. The Quran
text, both translations, both tafsirs, the recitations, and the word lists
are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it; no dataset moved, so no pack changed. No
permission, service, host, or store frame moved, and Play's foreground
service declaration and its two recordings are unchanged. The app remains
in closed testing, so no public launch work was done.

`SurahIntroTest` ran on `quran_phone` as a clean install, with
`AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`, and
`KeyboardFocusTest` beside it. Its new order test measures the door above
the basmalah above Al-Baqarah's first verse, and Al-Fatiha and At-Tawbah
without a separate line and the door above their first verse. The first run
of that test was red because it asked for `ayah-1:1` where Al-Baqarah's
first verse is `ayah-2:1`; the app was right, the test was fixed, and the
class reran green. `SurahHeadCaptureTest` photographed the head in English
and Bangla at the shipped type and the top of the reading's ladder; the
frames are evidence, not store frames. The head is not one of the eight
store cards, so the three committed store sets stand, and the
`storecards --check` command says the cards are current.

The signed bundle comes from `build` run 46022157549, green on `main` for
the commit `6169a3fb`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.6-vc238.aab` has SHA-256
`baffc583638d1e53c73a720846ad8edb843bb44b1c410b3ca673df3b515d645c`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.6` and `versionCode 238`, and the upload certificate is
the same key 21.4 through 23.5 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.6 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.6.** The introduction's door stood between the
basmalah and the first ayah (owner decision, 23.6). The basmalah is read
from the content and is the text's first line, so an app door there split
the Quran's own two lines; opened, the introduction stood between them. The
door and the document now close the surah's head, under the place, the way
Al-Fatiha and At-Tawbah already read. The document takes the door's slot, so
the top edge does not move when it opens, and closing it still hands back
the head (owner decision, 23.3). The Add translation and Add words rows
stay where they were, under the basmalah: they are asks that leave once the
content is on the device, and moving them above the Quran would put two
asks before the text. The Quran text, every dataset, and every pack are
unchanged.

## 23.5

**23.5 (versionCode 237).** About this surah opens every verse it names
(owner decision, 23.5). The whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine.
The introductions carried 446 references, and 261 of them were written with
an unquoted `href` the old normalizer dropped, so most of the doors the
source meant were plain words; four more were quran.com footnote links no
reading surface can open. Those 261 now open, the four keep their words and
lose the dead door, and the one wrong target, Al-Isra's Night Journey link
that said v. 1 and opened 17:4, now opens 17:1. The source's two verse
abbreviations read as words everywhere, `v.` to `verse` and `vv.` to
`verses`, including the linked and doubled forms, so Al-Kahf's "v. 9" is
"verse 9" and Al-A'raf's "vv. 46-47" is "verses 46-47". The printed
introduction to Ar-Ra'd names 34-48 where the surah ends at 43; the link
opens 34 and the content gate reports the overrun without failing. The
source's letters are otherwise untouched. `contentVersion` is 1.9.1, the
core pack is version 9, and the words-en pack's hash moves with the core,
because both carry the introductions; no other pack changed. The raw export
and every other dataset are unchanged. `content/quran.db` hashes
`15e4ac4a25388ddd7714b0c0b28522b6fa91f5fe7587581f25b8a5263f954208`
and `checkdb` verified it. No permission, service, host, or store frame
moved, and Play's foreground service declaration and its two recordings are
unchanged. The app remains in closed testing, so no public launch work was
done. The three committed store sets stand; About this surah is not one of
the eight cards. The instrumented accessibility classes were not owed: the
diff touches `tools/` and `content/`, and no path the trigger names.

The signed bundle comes from `build` run 46009667334, green on `main` for
the commit `af6f8880`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.5-vc237.aab` has SHA-256
`dafc3c1c6a4359ab4d5da44ec094fcdcd1bb7652fe11581faa8284bd01a0b2f7`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.5` and `versionCode 237`, and the upload certificate is
the same key 21.4 through 23.4 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.5 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.5.** The introductions were a document with dead
references (owner decision, 23.5). The source wrote most of its targets
without quotes, and the build kept only a quoted target, so 261 of its 446
references rendered as plain text while Al-Kahf's odd "v. 9" was one of the
few that worked. The build now accepts either shape, keeps a link only when
`ReferenceLink` can open it, and unwraps the rest to their words. The four
quran.com footnote references are plain words now. Al-Isra's "v. 1" opened
17:4 because the sentence was updated and the old Bani Israil target was
left behind; it opens 17:1. `v.` and `vv.` are expanded to `verse` and
`verses` across the document, so the reader meets one vocabulary, and the
build fails if the source moves out from under its one correction. The
audit reads every built introduction as the app would and refuses a missing
target, an unopenable target, a verse that does not exist, or a label that
disagrees with the verse it opens.

## 23.4

**23.4 (versionCode 236).** The settings hub keeps no storage page
(owner decision, 23.4). The whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine,
and `AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`, and
`KeyboardFocusTest` ran on `quran_phone` as a clean install. The hub's
Storage row is gone, and with it the page that added the library up, showed
the phone's free space, and could clear every recitation or every
pronunciation in one tap. The free-space check that runs before a download
starts is untouched, as is the sentence that says the phone has no room, and
a transfer still resumes from its part. Every download is removed where it
is named: a pack on its own page, a surah on its reciter's list, a
pronunciation surah on the words page, each with the question a large file
raises. The Quran text, both translations, both tafsirs, the recitations,
and the word lists are unchanged. No permission, service, host, dataset, or
store frame moved, and Play's foreground service declaration and its two
recordings are unchanged. The app remains in closed testing, so no public
launch work was done. The three committed store sets stand; settings is not
one of the eight cards. `content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

The signed bundle comes from `build` run 45990506795, green on `main` for
the commit `3d650a45`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.4-vc236.aab` has SHA-256
`64c890f98fdd147045c0b188d5b987f54d2fde99854009ebd14177bac14ab336`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.4` and `versionCode 236`, and the upload certificate is
the same key 21.4 through 23.3 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.4 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.4.** The settings hub is ten rows (owner decision,
23.4). The Storage page was a report: it added the downloads up, showed the
phone's free space, and offered two doors that cleared every recitation or
every pronunciation. A reader could not free a byte from its numbers, and
every act that removes a download already stands where the download is
named, so the page was a second way to the same removals and the only hub
row that led nowhere a reader had not been. The free-space check before a
transfer, its refusal, and the resumable parts stay exactly as they were.

## 23.3

**23.3 (versionCode 235).** The surah introduction closes back to the head
(owner decision, 23.3). The whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine.
A reader who opens the introduction from the door under the basmalah and
reads several screens into it now closes it and is handed the surah's head,
the door under the basmalah and the first ayah below it, not the ayah the
document had scrolled past. The close asks the list for the opening in the
same measure that drops the document, so no frame shows the wrong ayah. Once
the reader has scrolled past the introduction into the ayahs, the close
leaves the ayah where they reached it, so a reference followed from the
introduction is not undone by a later tap. `SurahIntroTest` ran on
`quran_phone` as a clean install, and `AccessibilityTest`, `LargeTextTest`,
`ReadingSemanticsTest`, and `KeyboardFocusTest` ran beside it; the deep
close and the head it hands back are measured. The basmalah is unchanged, as
is the Quran text, both translations, both tafsirs, the recitations, and the
word lists. No permission, service, host, dataset, or store frame moved, and
Play's foreground service declaration and its two recordings are unchanged.
The app remains in closed testing, so no public launch work was done. The
three committed store sets stand; the surah opening is not one of the eight
cards. `content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

The signed bundle comes from `build` run 45968593083, green on `main` for
the commit `e0639328`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.3-vc235.aab` has SHA-256
`3aab44a28770ac535c08981e3791f6641d4ad82bd4d272bc48fec44c3d94b4b4`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.3` and `versionCode 235`, and the upload certificate is
the same key 21.4 through 23.2 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.3 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.3.** The close of the surah introduction is a return
(owner decision, 23.3). The introduction is the list's first item, so reading
down it spent the list's own scroll offset; closing left the offset behind and
the shrinking item handed back the ayah ten or fourteen rows down. The close
now asks for the head while the opening is what the glass shows, in the same
measure that drops the document, and leaves the ayah alone once the reader has
scrolled past it. The head is an item, not a pixel depth, so a rotation or a
text size change while the document is open cannot make the return stale. The
basmalah is unchanged, and so are the Quran text, both translations, both
tafsirs, the recitations, and the word lists.

## 23.2

**23.2 (versionCode 234).** The surah introduction is its own way out now
(owner decision, 23.2). The whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine.
The Hide button at the introduction's foot is gone. Opened, the door that
opened it is gone too, and a tap anywhere on the introduction puts it away;
a drag belongs to the reading and scrolls it, so a long introduction is not
lost to a stray press. The click carries the label Hide, so TalkBack says what
its double tap does. `SurahIntroTest` ran on `quran_phone` as a clean install,
and `AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`, and
`KeyboardFocusTest` ran beside it: the tap closes, the drag does not, and the
spoken action is there. The basmalah is unchanged, as is the Quran text, both
translations, both tafsirs, the recitations, and the word lists. No permission,
service, host, dataset, or store frame moved, and Play's foreground service
declaration and its two recordings are unchanged. The app remains in closed
testing, so no public launch work was done. The three committed store sets
stand; the surah opening is not one of the eight cards. `content/quran.db`
hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

The signed bundle comes from `build` run 45949731861, green on `main` for
the commit `0e8d81a4`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.2-vc234.aab` has SHA-256
`c7853a5a0bb3caae208b7b8f8d8afa70e31774e2138d1dc82a333749cf5f2deb`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.2` and `versionCode 234`, and the upload certificate is the
same key 21.4 through 23.1 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.2 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.2.** The introduction closes on itself (owner decision,
23.2). The Hide button stood at the foot of a document that can run longer
than a screen: at the beginning or middle it was off-screen, and at the end a
tap outside already closed it. It is gone. The door under the basmalah is
drawn only while the introduction is closed; opened, the introduction is the
whole of what stands there, and a tap anywhere on it puts it away. The tap is
the reading's standard click, so a drag starting on the introduction scrolls
the page and does not close it. The click's label is Hide, so a screen reader
hears the one exit. The basmalah is unchanged, and so are the Quran text, both
translations, both tafsirs, the recitations, and the word lists.

## 23.1

**23.1 (versionCode 233).** Downloads survive the window now (owner
decision, 23.1). The whole JVM suite, `checkdb`, `search`, `storecards --check`,
lint, and `assembleDebug` were green on this machine. The accessibility
classes, the settings and playback legs, the storage page, and the library
controller ran on `quran_phone` as a clean install, and a real word package and
a real Husary surah arrived through the service. A content pack you add, a
surah's recitation, or a surah's pronunciation now runs in a dataSync foreground service with a progress
notification and Cancel, so a reader who leaves the app does not lose a 186 MB
surah. Recitation and word-audio packages keep a stable part and resume with a
Range request; a dropped connection no longer starts the whole transfer again.
The service checks free space before the first byte, asks before spending
mobile data, and the new Storage page adds the library up and can take back all
downloaded recitations or pronunciation. The app declares one new permission,
`FOREGROUND_SERVICE_DATA_SYNC`; there is no analytics, telemetry, account, or
new host. The accessibility tree, the app links, the content, and the store
listing are otherwise as they were. The app remains in closed testing, so no
public launch work was done. The three committed store sets stand; neither the
Storage row nor the mobile-data question is one of the eight cards.
`content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

Play's foreground service declaration for 23.1 is answered, not pending. The
data sync service is declared as network processing, other, and the media
playback service as media playback, each with its own sentence saying it runs
only on the reader's word. Two screen recordings back the declaration, the
download with its notification and Cancel and the recitation playing behind
the lock screen, and they live in `docs/demos/` so the links are stable:

- https://muntasimulhaque.github.io/quran/demos/quran-fgs-data-sync.mp4
- https://muntasimulhaque.github.io/quran/demos/quran-fgs-media-playback.mp4

The signed bundle comes from `build` run 45879466662, green on `main` for
the commit `d1ebcce0`: the whole JVM suite, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` passed. The signed bundle
`quran-23.1-vc233.aab` has SHA-256
`65a982987613dc74d30c287f23b6eac86f228572429cb64a6ffb52b556283757`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 23.1` and `versionCode 233`, and the upload certificate is the
same key 21.4 through 23.0 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 23.1 bundle was submitted for Play review, and the hand-off copy in
`play-store/aab/` was deleted once Play had it.

**What changed in 23.1.** The download is the feature (owner decision, 23.1).
A content pack, a surah's recitation, and a surah's pronunciation used to live
in the window's own scope. The phone could take the process back when the
reader switched to another app, and the recitation and word-audio downloaders
began a dropped package at zero. The service keeps the transfer alive with a
notification, the two package downloaders keep a stable part and ask for the
rest, and the storage page shows what the library weighs. The reader sees a
download survive a backgrounding, a resumed transfer after a drop, a free-space
answer before the first byte, and a mobile-data question before a cellular
transfer. The Quran text, both translations, both tafsirs, the recitations, and
the word lists are unchanged.

## 23.0

**23.0 (versionCode 232).** Playback follows the phone's text size now (owner
decision, 23.0). The whole JVM suite, `checkdb`, `search`, `storecards --check`,
lint, and `assembleDebug` were green on this machine. The pill no longer caps
its type: through the app's own largest step it keeps the one row it had, and
above it the words take the pill's full width while Play or pause, Download,
Retry, and Cancel move to a row of their own, so a reader who enlarges the
phone's text is never handed controls they cannot see. No control was added and
none was taken away. The store set is captured again from this build on
`quran_phone`, `quran_tablet7` at 1200 x 1920 and 320 dpi, and `quran_tablet10`
at its own 2560 x 1800, and all twenty-four cards were recomposed: the first
frame opens on 2:256 where the translation ends clear of the gesture bar,
search shows a real highlighted match, and the last frame is recitation
playing with the recited word washed on the verse. The demo status bar no
longer repeats the mobile group. `content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

The signed bundle comes from `build` run 45795248842, green on `main` for
the commit `bd0e941d`: the whole JVM suite, `checkdb`, `search`, `storecards
--check`, lint, and `assembleDebug` passed, and the signed bundle
`quran-23.0-vc232.aab` has SHA-256
`08268e7a99e4af489b92428433741a2337daba4d10430cd48e832a346448bb5e`.
`jarsigner` reads `jar verified`, and the upload certificate is the same key
21.4 through 22.9 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
No dataset moved, so nothing was published to the project's releases and the
run fetched the database 22.8 published. The 23.0 bundle was submitted for
Play review, and the hand-off copy in `play-store/aab/` was deleted once Play
had it.

**What changed in 23.0.** Playback follows the phone's text size now (owner
decision, 23.0). The pill's words were held at the app's largest step, 1.2,
whatever the phone asked for: at 200 percent the reader who needed larger
type most got a control that ignored the setting. The cap is gone. Through 1.2
the pill is the row it has always been, so the shipped look is untouched; above
it the words take the full width and the place may use two lines, and the one
answer in each voice follows on a row of its own, so the reference, the surah,
the size, and the control all stay whole. The same reflow reaches the offer, the
transfer, a failure, and the answer that says a surah is not there. The tests
measure the same text before and after the scale changes, so this is growth
rather than the presence of a node. The store set was captured again on the
three form factors and the cards recomposed. The Quran text, both translations,
both tafsirs, the recitations, and the word lists are unchanged.

## 22.9

**22.9 (versionCode 231).** The store graphic is the page now (owner decision,
22.9). The whole JVM suite, `checkdb`, `search`, `storecards --check`, lint,
and `assembleDebug` were green on this machine. The feature graphic is the
Book's own mark and name at the head and the whole Ayat al-Kursi beneath it,
set from the committed ten inch capture in the theme's ink on the theme's
paper: no gradient, panel, device, or slogan, and no line of the verse outside
the width Play's 16:9 crop keeps. The icon surfaces are byte-identical to
22.8's, so no capture leg was owed and the three committed store sets stand.
`content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed.

The signed bundle comes from `build` run 45673606017, green on `main` for
the commit `1bc56958`: the whole JVM suite, `checkdb`, `search`, `storecards
--check`, lint, and `assembleDebug` passed, and the signed bundle
`quran-22.9-vc231.aab` has SHA-256
`126f64a1f7705b36e2239ac625e23dc147bc8a4cd5960777698782c90d7cf538`.
`jarsigner` reads `jar verified`, and the upload certificate is the same key
21.4 through 22.8 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
No dataset moved, so nothing was published to the project's releases and the
run fetched the database 22.8 published. The 22.9 bundle was submitted for
Play review, and the hand-off copy in `play-store/aab/` was deleted once Play
had it.

**What changed in 22.9.** The store graphic is the page itself (owner decision,
22.9). It replaces the enlarged mark on the night gold: the graphic is one
printed page of the theme's paper, its head the colophon of the app's own mark
beside its own name in Literata, the book's name tracked beneath, and one flat
gold rule, its body the whole Ayat al-Kursi lifted from the committed ten inch
capture by its own luminance so no glyph is moved or re-set. The verse is held
inside the 856 pixels Play's commonest crop keeps, so no line is ever cut, and
the mark and the verse both survive the square crop. The banner has no
gradient, panel, or device, because a printed page has none. Two smaller
decisions come with it: the store icon and the five legacy tiles now put the
mark at 64 percent, up from 60, which reaches the adaptive foreground's
presence; and the themed silhouette is a clean scaled cutout rather than a
stair-stepped offset, which took its path from 41 KB to 4.3 KB and smoothed
the book's edges at 24 dp. The icon rasters draw their round joins explicitly,
so the page's long sail arcs no longer carry a hairline of notches. The Quran
text, both translations, both tafsirs, the word lists, and the recitations are
unchanged.
## 22.8

**22.8 (versionCode 230).** The drawn set is measured now (owner decision,
22.8). The whole JVM suite, `checkdb`, `search`, `storecards --check`, lint,
and `assembleDebug` were green on this machine. The diff touches `ui-kit/`,
`feature-reading/`, and the reading's own screen, so the four accessibility
classes were owed; they ran on `quran_phone` as a clean install, ten cases and
no failures. `content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and `checkdb` verified it; no dataset moved, so no pack changed. The three
store sets were captured again from this build, on `quran_phone` at
1080 x 1920 and 420 dpi, `quran_tablet7` at 1200 x 1920 and 320 dpi, and
`quran_tablet10` at its own 2560 x 1800, and the twenty-four cards were
recomposed. This machine's `quran_phone` had drifted to a 1080 x 2280 profile
at 440 dpi; it was rebuilt at the documented 1080 x 1920 at 420 and its
quick-boot snapshot saved, and the phone leg on the rebuilt AVD then matched
the committed set to 0.16 percent, the status bar's clock alone, with every
reading body unchanged.

The signed bundle comes from `build` run 45563908431, green on `main` for
the commit `88a6e786`: the unit tests, `checkdb`, `search`, `storecards
--check`, lint, and `assembleDebug` passed, and the signed bundle
`quran-22.8-vc230.aab` has SHA-256
`b8d6cb0884b74b375c36f09e00ee84ef803561cb6b90c68603c70419864dcf26`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 22.8` and `versionCode 230`, and the upload certificate is the
same key 21.4 through 22.7 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
No dataset moved, so nothing was published to the project's releases and the
run fetched the database 22.7 published. The 22.8 bundle was submitted for
Play review, and the hand-off copy in `play-store/aab/` was deleted once Play
had it.

**What changed in 22.8.** The marks were right in form and had drifted in
measurement (owner decision, 22.8). Five of the hand-drawn set had stopped
short of, or grown past, the keyline each one claims: the list filled 15.2 of
its landscape line's 16.5 units, the settings grips stopped a quarter unit
short at each end, the tafsir page was half a unit wider on each side than its
own portrait box, the speaker's ink sat 0.6 units left of the axis with its two
waves near enough to read as one, and the keyboard's keys and the chevron's
center were a hair high. All five are redrawn to the tenth of a unit, and the
test that pinned the margin and the axis now reads every mark's ink box back,
so the set filling its keyline is a measurement rather than a hope. The
reading bar's settle is a critically damped spring seeded with the speed the
finger had in its last hundred milliseconds, where it was a fixed trip: a flick
is finished at the speed it was thrown, and every settled number stays,
including no overshoot and reduced motion's instant snap. The pack capsule at
the foot of the reading joined the playback pill's measure, 328 by 64 on the
family's own airs, where it had run the whole glass with its airs typed at the
call site. The page's margin, the reading's band, the top bar, a popup's safe
band, and the content error page take the display cutout as a floor of its own
side, because from Android 15 a landscape window is drawn under the camera and
the status bar says nothing about it. The window's first icon ink now follows
the reader's chosen ground rather than the phone's, from the same synchronous
mirror the first frame reads. The rail's arrow keys follow the layout direction
for a language the app does not ship yet. The Quran text, both translations,
both tafsirs, the word lists, and the recitations are unchanged.

## 22.7

The word follow is measured now (owner
decision, 22.7). The whole JVM suite, `verify`, `checkdb`, `search`,
`storecards --check`, lint, and `assembleDebug` were green on this machine.
The diff touches `feature-reading/` and the reading's own screen, so the four
accessibility classes were owed; they ran on `quran_phone` as a clean install,
ten cases and no failures. No visible surface changed for a still frame, so
the three committed store sets stand and no capture leg ran.
`content/quran.db` hashes
`0c5d878e8240f014dea651b7912695092eb0eac1da071a6d55056fce9272904e`
and was rebuilt twice to the byte. The voice edges were re-measured in the
same change, one line per file taken from the file's whole energy: the old
head window read a first voice from decoder noise on the ayahs that open in
more silence than it held, and its tail windows measured the last voice
hundreds of milliseconds into closing pauses, on 518 ayahs. The table's hash
moved with it and is pinned in the manifest. The core pack stays at version 8
and publishes as `pack-core-d7407645`, its rows unchanged; the two reciter
packs moved to `reciter-husary b9b25a95f10c` and `reciter-minshawi
09beaef021c8`. `tools audio words` measured 494 ayahs of each voice against
their own audio: the boundary error's median is 40 ms for Husary and 50 ms
for Minshawi, and the ninetieth percentile is 140 ms and 120 ms.
The content database publishes as `content-db-0c5d878e`, created before the
push so the run fetched it the first time. The signed bundle comes from
`build` run 45432178871, green on `main` for the commit `4a2b0056`: the
unit tests, `checkdb`, `search`, `storecards --check`, lint, and
`assembleDebug` passed, and the signed bundle `quran-22.7-vc229.aab` has
SHA-256
`e1dfdcbe93eb88b289627560b0ad378cc0610d4fe605eefbdfabf001014fc380`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 22.7` and `versionCode 229`, and the upload certificate is the
same key 21.4 through 22.6 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 22.7 bundle was submitted for Play review, and the hand-off
copy in `play-store/aab/` was deleted once Play had it.

The page follows the reciter by measured time
(owner decision, 22.7). The word timings of both recitations were cut against a
different edit of the recordings than the files the app plays: on 284 Husary and
283 Minshawi ayahs the first region began up to a second after the voice, so the
page rested through the first word, and the boundaries inside an ayah wandered
by a median of about half a second. Both voices now read cpfair's quran-align
timings, cut against the same takes the app ships and verified against their
audio, and the page's word stands within tens of milliseconds of the voice.
Three smaller rules came with it: a one-word ayah, which is every muqata'ah
that stands alone, now spans its file's whole voice instead of the aligner's
guess; the wash rests at the last sound's own millisecond, so the last word no
longer stands through the closing pause when the reading wakes exactly on it;
and the wash carries its ayah, so a turn can no longer light a word on the
wrong row for a frame. `tools audio words` measures a sampled ayah against its
own audio for both voices, and `checkdb` compares every first region to the
measured voice. The voice edges were re-measured in the same
change: one line per file, taken from the file's whole energy instead of a
window that decoder noise could fool, which pulled 518 closing pauses back out
of the last word's wash and put every head that opens in long silence at its
true voice. The Quran text, both translations, both tafsirs, the word
lists, and the word pronunciation pack are unchanged.

## 22.6

The whole JVM suite, `verify`, `checkdb`,
`search`, `storecards --check`, lint, and `assembleDebug` were green on
this machine before the push. The diff touches `feature-settings/`, so the
four accessibility classes were owed; they ran on `quran_phone` as a clean
install, ten cases and no failures. The five classes the recitation change
touches ran with them, fifty-five cases and no failures:
`BundledFatihaTest`, `FatihaPlayTest`, `ListenOfferDismissTest`,
`PlaybackServiceTest`, and `PlaybackPillTest`. All three store sets were
captured from this build, on `quran_phone` at 1080 x 1920, `quran_tablet7`
at 1200 x 1920 and 320 dpi, and `quran_tablet10` at its own 2560 x 1800, and
every frame of the twenty-four reads as the reading the app draws; the keys
differ from the last set only in the status bar's network glyph and the
sub-threshold antialiasing around it, because no frame carries a reciter
list. The Bangla leg ran green on the phone: the settings hub reads
তিলাওয়াতকারী over হুসারি, and nothing in the sheet is held to a line it
cannot draw. `content/quran.db` is two voices now and hashes
`a7f425d57cfe38156cbedc7c5d07190557933e253bc7d59505a0b838181e4f8f`,
rebuilt twice to the byte. The core pack moved to version 8 and publishes as
`pack-core-d7407645`, served and checked against the catalog's hash; the two
kept reciter packs reproduce the bytes they shipped under, `af264024b1b4` and
`9b09e6cb1b16`.
The content database publishes as
`content-db-a7f425d5`, and the first `build` run on `main` failed at
`fetch` because that release did not exist yet: `fetch` brings the database
from the release named for its hash, so the release is published before the
run. The rerun of that same commit 45379585918 was green.
The signed bundle comes from `build` run 45379585918, green on `main` for
the commit `5c82a2ea`: the unit tests, `checkdb`, `search`, `storecards
--check`, lint, and `assembleDebug` passed, and the signed bundle
`quran-22.6-vc228.aab` has SHA-256
`ff756fdd16034037db0871d0c38ef6acb1e59c07e11d023e6a690f7009f362a7`.
`jarsigner` reads `jar verified`, the bundle's own manifest reads
`versionName 22.6` and `versionCode 228`, and the upload certificate is the
same key 21.4 through 22.5 shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The 22.6 bundle was submitted for Play review, and the hand-off
copy in `play-store/aab/` was deleted once Play had it.

The app offers two recitation voices, Husary and
Minshawi (owner decision, 22.6). Alafasy and Abdul Basit are retired: their
catalog rows, shipped timing packs, database rows, voice edges, source pins,
published manifest entries, About page credits, and tests are gone, and the
core pack moves to version 8, whose recitation map names the two voices the
catalog offers. The word pronunciation pack is unchanged. The Quran text,
both translations, both tafsirs, and the word lists are unchanged.

## 22.5

Search says what the reader meant (owner
decision, 22.5). A reader who typed `bakara` was offered `banana`, because
the surah they meant was not in the vocabulary the suggestion is chosen
from and the fruit was the only word within two edits; the surahs' names
are part of that vocabulary now, offered as the name the interface draws,
so `bakara` comes back as one tap on `Al-Baqarah`. A Latin term of five
letters and up is ranked by how it sounds before how it is spelled: `q`
folds into `k`, the vowels a transliteration never agrees on fall away, and
a final `h` falls away with them, so `bakara` and `baqarah` are one shape
and `koran` and `quran` another. A word that only sounds vaguely near is
refused rather than offered. The surah match reads the keys a name may be
typed by, so `yasin` finds Ya-Sin and `albaqarah` finds Al-Baqarah, whose
stored names carry a hyphen the reader does not type, and the word `surah`
no longer hides the surah it introduces: `surah baqarah` opens Al-Baqarah.
The vocabulary is counted in the index's own tokens, so a count is a count
of what search matches. The Quran text, both translations, both tafsirs,
the recitations, and the content database are unchanged.

## 22.4

The store set is the app's own face (owner decision, 22.4). The eight
screenshots Play shows are cards now: each is a real capture from the
screenshot test, whole and unedited, laid on the app's own paper inside an
outline drawn in its ink, under one line set in the app's Literata with the
app's Inter beneath it. The card's gold rule is the feature graphic's, so the
icon, the graphic, and the cards read as one face.
`./gradlew :tools:run --args="storecards"` composes all three sets from the
captures committed under `play-store/frames/`, and `storecards --check` is a
release gate: it compares the pictures the command would draw with the ones
the repository holds, at a tolerance wide enough for a platform's own font
rasterizer and narrow enough that one changed word fails. The app itself is
unchanged, and the accessibility classes were not owed: the diff touches
`tools/`, `play-store/`, and the records, and no path the trigger names.

## 22.3

Search recovers where it used to stop (owner decision, 22.3). A query that
finds nothing is offered the one word the reader's own library says is
nearest to what they typed, in their own sentence, and tapping it rewrites
that word and runs the search again. A reference past its surah's last ayah
answers with the surah's own count, and a surah past the hundred and
fourteenth with the Book's count, in place of "No matches". Words wrapped in
double quotes must sit together, and a quoted reference is a phrase and
never a place. `juz 30`, `para 30`, `পারা ৩০`, and `جزء 30` land on the ayah a
juz opens, and the row names the juz in the reader's own word. The
vocabulary is the Book's words, the enabled translations, and the word list,
warmed when the sheet opens, so the suggestion lands in a frame; nothing
leaves the phone. The text, both translations, both tafsirs, and the content
database are unchanged.

## 22.2

The page opens on Light (owner decision, 22.2, superseding 13.5). A fresh
install no longer follows the phone's own day and night: the Book opens as
its own warm page, the page the printed Book reads on, and System stays one
row away for a reader who wants the phone to choose. An install that has
opened before and never chose a page keeps the System it reads under, written
once before the new default can move it, so no update changes a reader's page
for a reason they cannot see. A language change now swaps a tafsir the reader
has chosen and never introduces one: until now, moving from English to Bangla
started a 56 MB tafsir download behind a reader who had never asked for a
tafsir, which the first open deliberately leaves off. Al-Fatiha's recitation
rides in Husary's voice alone, the default recitation; a reader who has
chosen another voice meets the same download offer every other surah makes,
0.7 MB for the surah. All four voices' word timings still ship, so every
reciter is ready offline. The Quran text, both translations, both tafsirs,
and the content database are unchanged.

## 22.1

The action color returns to lapis, measured deeper, and the dark theme's
chosen step is lifted where it never read. Lapis carried every action from
the first release until 22.0 turned it to the category's green; 22.1 turns
it back by the owner's word, into the ultramarine the old mushafs were
painted in, gold letters on a lapis ground, a pigment priced above gold.
Green's claim proved to be the 1837 dome and the flags rather than the text:
the one narration that names a beloved color is graded weak, and the dome
was wood, then white, then blue, before it was green. The day tone #1F3D76
reads 10.0 to 1 on the page, APCA 90.7, the grade the emerald was chosen
for, and it sits wider from the verse's own families than the emerald ever
sat from its green: the iqlab 0.097 OKLab away, the madda 0.115. The night
tone #A8C2EF reads 9.6 to 1, held at a chroma under the night gold's. The
chosen and found grounds follow the accent at the lightness they already
carried, the word mark's washes keep their pinned alphas, and every floor
the contrast tests enforce held unchanged: the seven rule colors on every
ground, the quiet voice, the floating papers, and the switch. One floor is
new: the chosen block's step over the sheet it is painted on is pinned at
4 L* in both grounds, because the 15.4 the night had carried since 21.0
stood 2 L* over the sheet the current surah and juz are read against, and
the owner could not find it (owner report, 22.1). The night's chosen block
moves to 18.4, 5 L* over the sheet, clear of the floating paper it never
touched. The paper, the ink, the gold ornament, the tajweed palette, the
icon, and every content byte are unchanged.

## 22.0

The app's one action color turns green. Lapis had carried every action since
the first release, and 22.0 turns the accent to emerald, the family of the
green dome, by the owner's word after a measured study of three greens:
emerald, malachite, and verdigris. The day tone is #004B1E, 9.9 to 1 on the
page; the night tone is #A4D2A9, 10.2 to 1 on the night page. The chosen and
found grounds keep the lightness they carried and turn with the accent, the
word mark's washes keep their pinned alphas, and every floor the contrast
tests enforce held unchanged: the seven rule colors on every ground, the
quiet voice, the floating papers, and the switch. The idgham, the verse's own
green family, sits 0.063 OKLab from the new accent, farther than any family
sat from the lapis. The paper family, the ink, the ornament gold, the
tajweed palette, the icon, and every content byte are unchanged.

## 21.9

Not now on the daily ayah offer means its word. The first tap moves the ask
to the end of the next surah the reader finishes, wherever that is, and the
second tap is the final answer, so the offer never nags a reader who keeps
saying no and never dies on one who meant later. Turn on, and the reminder
set in Settings, remain the final answer, and a fresh install meets the
offer exactly as before. The stored state is one surah number, absent on
every existing install, so no update is asked again and no migration runs.
The tile itself is untouched: same shape, same words, no string, color, or
frame moved. The Quran text, both translations, both tafsirs, the
recitations, and the content database are unchanged.

## 21.8

The reminder's one-time offer, at the end of the first surah a reader
finishes, centers itself: its name, its sentence, and its two answers stand
on one axis under the surah's centered completion line, the same axis the
empty note keeps for a short block that must read as one. Not now still
leads and Turn on still trails, the one order every pair in the app keeps.
The tafsir offer inside the ayah card keeps its sheet's leading edge,
because it is a section of a page that starts there, not a card standing on
the glass. The Quran text, both translations, both tafsirs, the recitations,
and the content database are unchanged.

## 21.7

A long ayah's share card stands at the width a feed gives a picture instead of
standing narrow inside it.

**The card's shape.** The card was aimed at a 1:2 portrait, on the reasoning
that a chat clamps a tall picture's pixels and shows it whole, only smaller.
A feed clamps the picture's shape instead: Facebook and Instagram give a
picture the feed's own width only up to the 4:5 portrait, 1080 by 1350, and a
taller one is contained into a shorter box, standing whole but narrow with
the feed's ground where the width should be, or center-cropped where the
surface crops. That is what a shared Al-Baqarah 2:255 card met: it left the
app at 1:2.15 and Facebook stood it narrow beside a column of other posts.
The ladder now widens until the card stands inside 4:5, in the same 80 dp
steps, and the owner's own card shows the rule: 2:255 is 1:3 at 320 dp, and
at 560 dp it stands at 1.207, a 1,680 by 2,027 px picture at the capture's
3x, which a feed shows at its full width. An ordinary ayah already inside
the limit never moves; a card that overflows every rung, like 2:282, keeps
the widest card as before, and a feed will still contain it, small but whole
with a tap to the full picture. The preview and the capture read the one
rule, and the JVM test that pins it carries both cards' recorded shapes, the
2:255 one taken from the capture's own print on the phone.

## 21.6

The reading scrolls back up the way it scrolls down, and a first launch reaches
the text in about half the time.

**The reading's window.** A lazy list builds the row ahead of the reader and
throws the row behind them away. Scroll down and every row is new; scroll back
up and every row is new again, so a reader who returns to a verse pays for it
twice: the shaped Arabic line, the translation's runs, and the words a screen
reader speaks are all built again on the frame the block comes back. The list
now keeps a whole screen of rows on either side of the glass (owner decision,
21.6), which is the only thing in this release the reading does differently.
Measured on the phone by counting the blocks a return rebuilt, with a
temporary counter in the block itself: two at the list's default, one with the
window, and never more than one. The same counter settled the diagnosis: no
block recomposes during a scroll, so every block a return meets is a fresh
composition, which is what made the count worth taking. The bar's rule, the
place, the taps, and the sheets are untouched.

**The measured profile.** What the app shipped as its profile was a
hand-written list of nineteen rules naming the launch path by hand, and nothing
of the reading. It is the profile the benchmark module generates now, by
walking the app the way its own note always promised: launch, scroll down, and
scroll back up. The return was missing from the journey, so the page the
reading rebuilds was never compiled. Cold start on the phone, five cold starts
each way through `am start -W`, measured a median of 4504 ms before and 2559 ms
after, with the spread tightening from 3.3 to 6.3 seconds to 2.3 to 2.7. The
startup metric itself cannot read this emulator's frame timeline, so the wall
clock is the number here and the artifacts are unchanged: no dependency, no
permission, no content, and no string.

**A second number for the scroll.** The benchmark module read the scroll in one
direction only. It now measures the same gesture in both directions, with the
frame timeline for a real phone and the choreographer's own frame for a machine
whose GPU is the bottleneck, and the walk back is part of the profile's journey.

## 21.5

The rules that had no gate now have one, and the quiet refresh's reason is
written down.

Six decisions lived in modules whose JVM suites the release gates never ran:
the five answers the settings hub and the app ask about a translation, a
tafsir, and the word list; the line under the words switch; the order of the
word sheet's grammar; the clock's digits and period marker; and the medallion's
ink, its place on the glass, and its touch target. They moved into `:data`,
`core`, and `ui-kit`, where the gates already look, and each carries a
sentence-named test: `PackChoicesTest`, `WordAudioLineTest`,
`GrammarFactsTest`, `ClockTextTest`, and `SpanInkTest`, with the About
page's Bangla rule pinned in `PackNamesTest`. The event is invisible: no
string moved modules, and the settings rows, the word sheet, the clock, and the
ayah's door draw exactly what they drew.

The quiet refresh keeps its place and gains its record (owner decision, 21.5).
It runs when the app opens, on an unmetered connection, and only for packs
already on the device, so a reader who never added a pack never pays a byte for
it; a newer version is named by the catalog that ships inside the app, so it
can only arrive with a new release, and none is baked into the package. There
is no manual check and no button, because the catalog cannot change between two
launches of one build. The dead force switch and the sentence that promised the
check are gone.

The accessibility classes are a release rule now: a session whose diff touches
the reading, the search sheet, the settings module, the ui-kit, or the reading's
own chrome runs `AccessibilityTest`, `LargeTextTest`, `ReadingSemanticsTest`,
and `KeyboardFocusTest` on the phone before the hand-off, and the hand-off
says so. This session ran them, 11 tests and no failures.

The build moves to AGP 9.5.0. The project pins every dependency by hash, so the
move meant regenerating `gradle/verification-metadata.xml` over the whole task
graph: 59 components entered, all in the AGP family, and the file was checked
component by component and artifact by artifact against the one it replaced, so
nothing was lost. What the file could not see from this machine was the other
platforms: the regeneration pins the AAPT2 binary the host downloads, and CI's
Linux build refused the file at its first task. The Linux and macOS copies were
added from Google's own Maven, cross-checked against the SHA-1 that repository
publishes, and proved locally by resolving both classifiers through the
verification gate; the verification file now names all three platforms. Two
deprecation warnings remain in the instrumented suite (the v2 compose test
APIs), and nothing gates on them.

The whole JVM suite, `checkdb`, `search`, lint, and the debug build are
green on this machine. No visible surface changed, so the three store sets
stand, and no content and no permission moved.

The 21.5 bundle came from `build` run 44931558235, green on `main` for the
commit `a4520eca`, and `quran-21.5-vc217.aab` has SHA-256
`8eb68658f288a41314a993ea29c1941c0611ba5345f78281d3a60db01b5de175`.
`jarsigner` reads `jar verified`, and the upload certificate is the key 21.4
shipped under, SHA-256
`53:7D:09:D2:03:00:12:9E:97:3B:79:45:31:6B:FE:24:CF:AD:CF:BC:77:EE:C5:22:9C:BF:30:17:0D:9D:E5:21`.
The run after the version commit was red at dependency verification, because
the regenerated file held only this machine's AAPT2 binary: the other two
copies were added from Google's own Maven and proved by resolving both
classifiers through the gate, and the run that built the bundle is the one
after that fix. The bundle was submitted for Play review, and the hand-off copy
in `play-store/aab/` was deleted once Play had it.

## 21.4

The toolbox catches up, and the pin that held the sheet library goes.

The newest compose BOM, 2026.11.01, carries Compose 1.13.0 and material3
1.5.0 stable, and it requires compiling against the 37.1 platform. The
compile platform is 37.1 now, declared as `compileSdk = 37` with
`compileSdkMinor = 1` in all ten modules, while `targetSdk` stays 37 and
`minSdk` 24 for the reasons their own notes give. Material3 had been
pinned by hand to 1.5.0 stable for two releases while the BOM carried
1.4.0, and the pin's comment said when to move: the session that raises
the compile platform to 37.1 and proves it. This is that session. The pin
is gone, the BOM carries the sheet's physics, and the comment beside the
version records the move.

The move changes the version of one library that ships native code, so the
16 KB page rule was re-proved by measurement rather than assumed. The
bundle carries the same two native libraries as 21.3, eight ABI copies in
all, and every LOAD segment of every copy is aligned at 2^14; `zipalign
-c -P 16 4` reports verification successful.

The whole JVM suite, 91 classes and 521 tests, lint, and the debug build
are green on this machine with the new platform and the new BOM, and four
instrumented classes ran on the phone after the move
(`SheetStillnessTest`, `SentenceTouchTest`, `AboutLanguageTest`,
`SettingsRowOrderTest`), all green. No visible surface changed, so the
three store sets stand as captured for 21.2, and no content and no
permission moved; no dependency was added or removed, and the versions the
BOM carries moved with it.

## 21.3

The language gets the phone's own door, and the sheet library settles.

Android 13 and later put a per-app language row in the system's settings for
any app that declares its locales. The app declares English and Bangla now, in
`app/src/main/res/xml/locales_config.xml`, so a reader who goes looking for the
language where Android keeps every app's language finds this one. It is the
same one choice as the app's own Settings row, and `chosenLanguageTag` in
`:data` is the rule that keeps them one: the platform's list first, because it
is the door the reader touched last when they used that screen; the mirror the
app's row writes when the platform holds none; the phone's language for a fresh
install; and a tag the app carries no strings for is skipped rather than
obeyed. The write goes both ways: the app's row hands its answer to
`LocaleManager` on Android 13 and later, and a choice made in the system's row
reaches the translation, the tafsir, and the word meanings through the same
path the app's row has always used. Eight cases in `LanguageDoorTest` hold the
rule.

The material3 pin names 1.5.0 stable now. The predictive back work the plan
expected turned out to be unnecessary: Material3 1.5's `BottomSheet` registers
its own `PredictiveBackHandler` and binds the gesture's progress to the sheet's
translation, so a back swipe peels a sheet away under the finger and a
cancelled swipe puts it back. The app's own back handlers are only the ones
that move between pages inside a sheet, where nothing leaves the glass, and
`AppSheet` now says so. The BOM stays at 2026.09.00: the newest BOM carries
Compose 1.13.0, which requires compiling against android-37.1, and the app
compiles against android-37.0.

The 16 KB page rule was measured rather than assumed. Two native libraries
ship, `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so`, and
all eight ABI copies carry a 2^14 LOAD alignment; `zipalign -c -P 16 4` reports
verification successful.

No content changed and no permission changed. No visible surface on the
reading, the card, the search sheet, or the settings page moved, so the three
store sets stand as captured for 21.2.

## 21.2

The day page's browns give way to old gold and warm gray.

The app's colors were audited end to end again, this time for the thing the
owner's eye kept catching: brown. Measured in OKLab, a brown is a dark
orange, and the day page carried three of them plus a sepia cast on
everything else. The ornament gold, drawn at every surah's arrival, every
verse's medallion, the juz labels, and the share card, was #7A5A12 at L* 40
and hue 82, a bronze. The ghunnah rule was #874306 at hue 54, a dark brown
word inside the verse. The beige tertiary container was never drawn. And the
word, the reading's ink, the quiet voice, the hairline, and the switch's
track all carried the paper's hue at b* 4.7 to 6.5, so a page meant to be
warm paper read as a sepia photograph.

The gold is #856E18 now, L* 47 in the gold sector, the lightest clear gold
that keeps a margin over 4.5:1: it measures 4.71:1 on the page and 4.95:1 on
a sheet, APCA 70.6 and 74.1. The ghunnah is #844800, hue 60, the farthest
amber the palette's own floors allow: the deuteranopia distance to the
qalaqah comes down from 0.030 to 0.027 against the 0.02 floor, and the
closest normal pair is now the silent gray at 0.096 against the 0.095 floor.
Both still hold on the machine, and the KDoc records where that headroom
went.

The neutrals keep the paper's hue and give up about half their chroma, by a
third at the word: the first light ink the audit proposed measured the
control edge at 2.99:1 against the 3:1 a boundary owes, and `ContrastTest`
caught it, so the word keeps the lightness it had (L* 15.3) and is not
lighter. The day's two undrawn Material containers align with the new
family, and the night's two do the same; the night's own khaki tertiary
container was the only brown in that scheme.

What does not move is the point: the page ground, the night family, the
action blue, the chosen and found grounds, and the six other tajweed families
all keep their tones. The night frame is pixel-identical to 21.1's on the
phone and the 10 inch.

The whole JVM suite, lint, the debug build, `checkdb` against the committed
database's SHA-256, and the search gate are green on this machine. A visible
surface changed, so the three store sets were captured again on the phone,
the 7 inch, and the 10 inch, each from a clean install. No content changed,
so every pack and the content database are as they were and no catalog hash
or tag moved, and no permission or app dependency moved.

## 21.1

The found word wears the reading's rounded mark.

The search sheet's matched runs were the app's only sharp rectangles. Two
mechanisms drew them: the Arabic match line painted one rectangle per line of
each range, and every prose snippet, the translation, the reader's note, the
word meaning, and the tafsir passage, still carried a background span, which
Compose always draws square. The same matched word was rounded a tap later,
when the result landed on the reading, because the reading's word mark, the
reciter's word, and the word sheet's sounding word were already drawn as one
rounded box per line.

There is one wash recipe now, and it is the reading's: a pad of 8 percent of
the ink box's height wider each side, half a pad trimmed above and below, and
a corner at 26 percent of that height. It lives in `ui-kit` beside the wash
that draws it, the reading's mark is its name for one range, and the search
sheet's Arabic lines and prose snippets draw the same box. The prose snippets
lose their background span and keep the Medium weight the matched run
carries, so the ink and the ground still name the same words, and the ranges
the two read are folded once, so they cannot disagree. A match past an
ellipsized snippet's cut washes nothing rather than a stray box at the
ellipsis.

The reading did not move: its box and its union were lifted verbatim, and the
visible-end clamp never triggers on a line that is not ellipsized. The
field's own selection keeps its separate 6 dp radius, and the tajweed color
painter keeps its glyph boxes untouched.

The whole JVM suite, lint, the debug build, `checkdb` and the committed
database's SHA-256, and the search gate are green on this machine. The
arithmetic is pinned by a new JVM suite, five tests, so the box and the
folding are measured without a device, and a two-test evidence class,
`SearchMatchCaptureTest`, photographs a matched word on both of the sheet's
paths. A visible surface changed, so the three store sets were captured again
on the phone, the 7 inch, and the 10 inch, each from a clean install. No
content changed, so every pack and the content database are as they were and
no catalog hash or tag moved, and no permission or app dependency moved.

## 21.0

The chosen and found grounds wear the accent, not the paper.

The app's colors were audited end to end: every ground, ink, wash,
ornament, and rule color, in both grounds, listed and measured. Four tones
were the odd ones out. The ground behind the chosen thing (the ayah whose
menu is open, the row Browse is standing on, the opened surah introduction,
and the word the word sheet names) and the ground behind the found thing (a
search match and the words a reader selects in a field) were warm paper
tones, beige and tan on the day page and brown at night. The night's found
ground was the most saturated brown on any interface surface in the app,
and the pair read as one hue family too many beside the page, the accent,
and the ornament.

19.1 had moved those grounds off the accent because a lapis tint at 8
percent over cream measured a neutral gray, and it chose the paper's own
warm family instead. The tone now is not that tint: it is opaque, in the
accent's own family, at the lightness the warm tones carried, with the
chroma that family had named (5 and 8 by day, 8 and 10 at night). On the
day page that is #E6EBF5 behind the chosen thing and #DAE2F1 behind the
found one; at night, #1E2832 and #2E3C49.

Because the lightness did not move, the pairs the contrast test measures
landed where they were: the reading ink reads 10.6 to 1 on the chosen
ground, the quiet word 5.8 to 1, the closest of the seven rule colors 5.4
to 1, and the night's pairs hold on the same footing. The floating paper's
edge over the chosen block improved with the change, from dE76 8.7 to 8.9
by day and from 5.9 to 11.9 at night, because the block no longer shares
the floating paper's warm hue. `ContrastTest` and `WashTest` pass unchanged.

The ornament gold is not a highlight and does not move: the juz and surah
names, the medallion's digits, and the share card's name keep it. The paper
family, the tajweed palette, and the never-drawn Material containers stay as
they are. The decision that moved is written where it lives, in the KDoc
tagged `owner decision, 21.0`, which records what 19.1 refused and why, and
`git log` holds the road between them.

The whole JVM suite, lint, and the debug build are green on this machine,
with `checkdb` reproducing the committed database's SHA-256 and the search
gate green. A visible surface changed, so the three store sets were
captured again on the phone, the 7 inch, and the 10 inch, each from a clean
install. No content changed, so every pack and the content database are as
they were and no catalog hash or tag moved, and no permission or app
dependency moved.

## 20.9

Three edges of the app's own machinery, closed.

An end-to-end audit of the app's network path, its storage, its SQL, its
intents, and its platform surface found no exploitable hole and no crash. The
downloader checks every redirect against one host family before the connection
that would use it is opened; every pack is hashed against the catalog inside
the signed app before it joins the library; every value that reaches SQL is
bound, and the content connection is read-only; every name that reaches the
disk passes one canonical-path gate; and every pending intent and receiver is
the app's own. Three edges were still worth closing. None of them was
reachable by a reader, and each is closed where the thing that decides it
lives.

The recitation manifest's parser accepted a row that named a package of no
bytes. The size is the transfer's own ceiling and the progress line's
denominator, and the word pronunciation manifest's parser already refused one.
The rule is one pure function now, beside the parser and not inside it, so a
machine without a screen pins it: a row must carry a `.zip` asset, a surah the
Book has, a real size, and a SHA-256, and a row that names no size is refused
rather than read as "size unknown".

A response that carried no length left a pack's or a recitation's total at
minus one, because the total was the header's length plus the offset the part
had already reached. Both call sites draw a non-positive total as an
indeterminate line, so a reader never saw it, but the arithmetic should not
produce a number it cannot mean: it answers the catalog's size, then the
header's, then zero.

The daily reminder arms each day under its own request code, and the reader's
local day number is the code. A clock or a time zone change re-arms the alarm
under the new numbering, and the alarm already armed under the old one kept
its slot: on a phone that traveled, a reminder could arrive twice on the day
of the move. The path that turns the reminder off swept three day slots; it
now sweeps five, and the path that arms one sweeps the same five before it
arms. A cancel of a slot that was never armed is a no-op, and the sweep comes
before the arm, so two applies that interleave still end with the later one's
arm standing.

The whole JVM suite, lint, the debug build, `checkdb` and the committed
database's SHA-256, and the search gate are green on this machine. The
reminder's arming changed, so `DailyReminderTest` and `DailyAyahToggleTest`
ran on `quran_phone` after a clean install: ten tests, zero failures. The full
app instrumented suite was skipped. No visible surface moved, so the three
store sets stand. No content changed, so every pack and the content database
are as they were and no catalog hash or tag moved, and no permission or app
dependency moved.

## 20.8

The prose states its floor, and the opened introduction wears one ink.

The app's colors were audited end to end and not one was replaced. Every ground,
ink, wash, ornament, and rule color was measured against the reading research
and held: the warm white page that is neither white nor parchment, the reading
ink held at 12:1 rather than the 14:1 a label wants, the night page lifted off
black and warmed so a pale letter cannot bloom on it, the one desaturated action
color, the ornament gold that is read and never tapped, and the seven tajweed
families in one contrast band with their color-vision floors. The palette was
already the right side of every trade; the research says so, and the new test
keeps it there.

Two findings did come out of the audit. The first is a defect. `PagePalette`
promises that the surah's opened introduction is the reading's ink at a step
back, and the night ground kept that promise while the day ground applied the
same alpha to the interface's word. One number landed two tones, and at night
the introduction measured Lc -56.7 and read weaker than the captions beside it
at -65.2, on the longest prose on its page beside the tafsir. One base and one
alpha on both grounds puts it at 84.3 on the day page and -64.3 at night: above
every caption on its own ground, and still a clear step under the verse.

The second is the rule that would have caught the first. `ContrastTest` now
carries APCA-W3 0.1.9 beside its WCAG ratios, its OKLab pair floors, and its
cone simulation, because the 2.x ratio cannot describe a dark ground: the
library's own documentation says it cannot be used to design one, and the night
pairs are where that matters. Five tests pin the day prose at Lc 90 and the
night's at -75, the quiet voice, the action color, and the ornament at 60, the
introduction on both grounds and on the block it opens over, and the found
ground the reading is scanned on rather than read on. Twenty-three pairs now
fail on the machine rather than on a reader's eyes.

Three pairs are recorded and deliberately not asserted, because each one is a
decision the app already took and lifting it would undo that decision: the night
rule colors, which 17.1 pulled off the top of the scale to stop the bloom a pale
saturated letter makes; the word mark's rule colors, which are that same band
drawn a step louder; and the night quiet voice on the found ground, where no
quiet word is ever drawn. The KDoc says why each stands where it does, so a
later session inherits the reasoning rather than re-deriving it.

Two sentences were also settled where they were only ever re-derived. A press
is not a fill: Material resolves a bare ripple to the ink of the thing pressed,
read from material3 1.5's bytecode, so the app's three ripple tones are one rule
and not three. And the accent's container is cool because it is the accent and
not a ground, which is what 19.1 meant when it retired the cold grounds and kept
the cold accent.

The opened introduction's ink moved one step, so the three store sets were
captured again on the phone, the 7 inch, and the 10 inch, each from a clean
install. No set moved: the introduction is not in a store frame, and the two
frames that differ do so at a text caret's blink and a status bar icon's
repaint. The full app instrumented suite was skipped.

## 20.7

The type audit keeps every face, and the Bangla ladder says what its digits do.

Every face the app draws was audited against its job: the KFGQPC Hafs face
for the Quran's own words, Amiri Quran for the display lines, Kitab for the
tafsir's Arabic prose, Literata and Inter for English, and the two Noto
Bengali faces for Bangla. No face moved. The Quran's face is the one QUL
distributes and the one Quran.com draws with; Amiri Quran is final at 1.003;
Kitab is the classical naskh for long Arabic prose; Literata was commissioned
for continuous reading on screens; Inter is the screen interface voice whose
tabular figures the value rails were built on; and Noto Serif Bengali 3.000 is
the 2025 Universal Thirst redesign, with Noto Sans Bengali 3.011 its interface
pair. Inter 4.1 exists upstream with Cyrillic and symbol fixes and small
kerning changes; the app stays on 4.001, and the next time Inter matters is
the time to take it.

One finding is now written beside the code it decided. The Bangla value styles
ask for tabular figures, and neither Noto Bengali file carries a `tnum`
feature. The ask stays, because the ladder asks it by job and the face decides
what it can draw: the sans face's digits are uniform by design, so a Bangla
count, size, or reference cannot jitter, and the serif's digits appear only in
static text, so no number rail ever meets them. The font gate's allow-list
also says what draws Bangla content now, the bundled Noto Serif Bengali rather
than the platform's own face.

No screen changed, so the three store sets stand, and no instrumented leg ran.

## 20.6

The page reads four translations, the reminder reads one, and the library
attaches only what a screen is showing.

A reader who keeps several translations, tafsirs, word lists, and voices
could meet a missing pack without ever removing one: the app attached every
pack on the phone to one SQLite connection, and that connection holds ten.
The pack past the tenth was left out, and the daily reminder, which opened
the library without naming a reciter, could lose the translation it was
about to show. The library now attaches the packs the screen reads and
nothing else, and the reminder asks for its one translation alone.

A reading holds four translation columns. A fifth installed translation
keeps its file and its row, says why it waits, and takes the place of one
turned off; four is what leaves the page's words, its root, its voice, and
its tafsir cards inside the same ten.

The app's own instrumented suite is honest again. Three tests had drifted
from decisions the app had already made: a size in decimal megabytes, the
ayah door's floor, and the question before a removed voice. The notification
test now starts from a clear shade and names the marks it saw instead of
their resource numbers.

No reader sees the rest: Gradle moves to 9.9.2, which refuses a version
catalog's text as code; the gates job keeps its own 45 minutes; CI retries
a rate-limited registry instead of failing the run; the tools name a missing
source instead of dying on a null; and the prose keeps one dialect, with the
attributes file naming the release that made its decision.

## 20.5

A failure says Retry, a download says Downloading, and every decision in the
code names the release that made it.

"Try again" stood on two surfaces, the content error page and the word sheet's
places page, while every other retry in the app said Retry. One act has one
word now. The word pronunciation transfer said "Getting" where every other
transfer says Downloading, and it says Downloading too: a pack is added and a
sound is downloaded, and that rule now holds without an exception.

The app's own record of why it is the way it is was dated by working session
in a hundred and fifty places: "this session", "an earlier session",
"the theme and consistency session". A session is a fact about the person who
wrote the line; a release is a fact about the app. Each of the hundred and
fifty now names the version that shipped it, and a new test fails the
build if a session date appears again. The notification's mark is named for
what it draws, the touch floor and the press circle come from the theme at
every call site, and the one haptic in the app now says why it is the only one.

The site said Al-Fatiha shipped in two voices. It ships in all four.

## 20.4

Choosing another voice on the playing pill no longer offers a download the
device already holds.

On Al-Fatiha the fault was plain: all four reciters' timing packs ship inside
the app, and the surah's audio travels in its assets for all four, so there
was nothing to fetch for any voice. Yet every switch offered a package, and
the tap that answered it played at once, because the download was a file that
was already there. It came back on every repeat, and for every voice,
including the one that had just been left.

The price a voice is offered at was read from the library's attached packs,
and since 20.0 only the chosen voice's timings are attached, for the one
connection's sake: a voice that is not being heard keeps its rows on disk and
its schema out of the library. That rule is right and the price was wrong, so
the price now asks the device. `packOnDevice` answers what is here, the
listening offer reads it, and the attach guard is untouched: every query still
runs only on a schema that exists.

The pill's own chooser never reopened the library over the voice it had just
chosen, so it priced against the previous voice's rows. It now takes the same
door the settings page takes, which also makes the switch itself honest: with
the timings already here, choosing a voice plays at once with no offer at all.
An offer still stands where a surah's audio genuinely is not on the device,
and it now names the audio's size alone.

Two legs hold it: a voice that is not attached still reads as a pack on the
device, and the reader's own round, an ayah playing in Husary while another
voice is chosen on the pill, ends with no offer on the glass. Both were red
before the fix and green after it. The unit tests, lint, and the debug build
are green on this machine, and the two legs ran on the phone with the attach
guard's own class beside them.

No committed store frame carries the listening panel's voice rows, so the
three store sets stand and no capture leg ran. No content changed, so every
pack rebuilt byte for byte and every catalog hash and tag is unchanged, and no
permission or dependency moved.

## 20.3

The Bangla interface was read word by word, against the English that sits
beside it in each module's `values-bn`, and it now says what it means.

A note is নোট and only a translation's footnote is টীকা, so the ayah door no
longer calls the reader's own writing a commentary, which is the drift a gate
was added to stop and the one place it had survived. Two instructions named a
Play button the app does not have; they now name the শুনুন the reader sees, and
the tap they ask for is the চাপুন used everywhere else, so প্লে and ট্যাপ have
left the app. The recovery message says কিছুই হারিয়ে যায়নি rather than
হারায়নি, which put "nothing" in the losing seat of the sentence. And "the
daily ayah cannot arrive" is আসবে না in all four places that say it, the three
settings sentences having already chosen that word.

Search had two words for one act, অনুসন্ধান on the door and hint and খোঁজা inside
the sheet, and now has one: খুঁজুন, খোঁজা হচ্ছে, যেখানে খুঁজবেন. The parity gate
allowed exactly one phrase to be read two ways across modules, that hint and the
long search shortcut, and with the app saying one word the exception is deleted:
a literal two modules share must now read the same in Bangla with no list of
exceptions beside it.

Smaller corrections, each one word: the Set button says নির্ধারণ করুন, because
ঠিক করুন reads as repair; the Font size row is লেখার আকার, since সাইজ was the
one hybrid in a page whose rows are all লেখা; the tafsir offer carries the
English's depth; and three grammar labels spell their Arabic the way the corpus
declares it (রদ for حرف ردع, ফাজাআ for حرف فجاءة, ইসমে ফিল for اسم فعل). House
spellings were settled where the app contradicted itself: এখনও, যেকোনো, and the
plural suffix -গুলো.

In the catalog, the word roots pack has the Bangla name it lacked, শব্দের মূল,
so a Bangla reader who adds roots no longer meets an English title on the About
page, and the pronunciation pack's credit says লাইব্রেরি থেকে like the other
eight packs that render the same English "via the Quranic Universal Library".
Both moved through the pipeline's registry rather than the catalog file: the
packs rebuilt byte for byte and every hash and tag is unchanged, so the only
edit in `content/catalog.json` is those two Bangla fields.

The English interface was not touched, so no English frame moved and the three
store sets Play has stand. The unit tests and lint are green, the Bangla capture
leg photographed the reading and the settings hub on the phone, and the class
that owns the time picker ran there too, since a button's word is the one thing
in this release that grew.

## 20.2

The app's content is a pack, and it now treats it that way everywhere. Every
pack's display name, in English and in Bangla, and the translation, the tafsir,
and the word list each interface language reads, come from
`content/catalog.json` instead of from tables inside the app. Adding,
replacing, or retiring a translation, a tafsir, a reciter, a word list, or a
word pronunciation set is now a row in the content pipeline's registry, a
build step, and a release: no app code names a pack.

Nothing on the glass moved. The English and Bangla names are the same
sentences in the same places, the reciters are still named by the short names
the pill always drew, and the catalog's name for the word lists now reads "Word
meanings", the sentence the settings rows already showed.

A new gate keeps it that way. `NoPackIdLiteralsTest` fails the build when a
pack id is written outside the content layer, so the next feature cannot
quietly reach for one translation by name. That layer's own vocabulary is the
core pack's constant, the convention builders for a reciter's and a word
list's id, and the wire names a pack type round-trips through.

The pipeline has one door. `tools/PackSources.kt` is the single registry of
packs, holding each pack's datasets, its two names, its credit, its version,
and whether the app ships it; the catalog, the credits page, and the released
files all read it, and the language defaults are a table beside it whose ids
the build checks. `tools help` prints the runbook for each pack type, so a new
voice or a new translation has an order to follow rather than a hunt.

The gates are the unit tests, lint, and `assembleDebug`, green here and in
`build.yml`. Nothing the reader sees changed, so no instrumented class ran and
no capture leg did, and the three store sets Play has stand. Every pack
database rebuilt byte for byte and every catalog hash is unchanged.

## 20.1

The app's colors were audited end to end, and the audit moved no tone. Every
ground, ink, hairline, ornament, accent, wash, and tajweed family was read
against the research and against its own measured floors, and each one stands:
the warm day page, the lifted night ground, the mint and coral and honey of the
rule colors, the one lapis accent, and the gold that never answers a tap. Two
strays were not tones at all but shares no scale names, and both are gone.

The unanswered choice ring, the empty circle on a row that has not been kept,
wore sixty percent of the accent, a number declared nowhere and measured only by
accident. It now wears the ground's quiet voice, the same tone the off switch's
knob wears, so every unanswered control in the app is one color and the chosen
one differs by hue and lightness rather than by a share of the accent. Both
grounds already hold that pair, and the contrast test keeps it.

The end of a surah closes in its own words. The faint gray rule that stood over
the completion line was a hairline at seventy percent, too faint to read as a
mark and too quiet to close anything the line does not say, and a gold closing
mark was weighed and set aside: the turn stays the quieter breath, the
completion line and the next surah's card alone. Surah 114 now ends as every
other one does, with nothing left open.

The tajweed group's own note told a wider story than the print does. No mapping
is universal across publishers, and the app's anchors follow the subcontinent's
thirteen-line convention that its own readers learned; the two places the page
differs are held by the tests that forced them, and the note now says so, so a
later session cannot quietly walk the hues toward another house's legend.

The gates are the unit tests, lint, and `assembleDebug`, green here and in
`build.yml`. The three store capture legs ran on the three AVDs, and the eight
frames of each were committed. The Bangla leg was skipped, because no Bangla
string changed. Content is unchanged from 20.0 at 1.9.0, and no color value
moved. Version 20.1 (versionCode 203).
## 20.0

Two more voices join the recitation, Mishari Rashid al-Afasy and Abdul Basit
Abdul Samad, both murattal, so the reader chooses from four: Minshawi, Husary,
Alafasy, and Abdul Basit. Their word timings ship in the app beside the other
two voices', Al-Fatiha's audio is bundled in every voice so the first Play on
1:1 needs no network whichever voice the reader chose, and every other surah
still downloads one voice's package at a time from the project's own Releases.
Both voices' per-surah packages are published as their own releases, and the
voice edge table, the word timing pins, and the recitation manifest all cover
four voices now.

The voice the reader chose is the one whose timing pack is attached beside the
core. SQLite allows ten attached databases, and four voices are four packs: a
reader who holds both tafsirs, both word lists, and the root could not have
held a fourth voice too, and the capture leg met the ceiling as the word list
reading as not installed while the reading still drew. The parent commit ran
the same leg green, which is what named the cause. The fix is the one attached
voice: the core pack now carries a recitation map, four rows naming every
voice's audio folder, so any voice's files can be named without attaching that
voice's pack, and the voices the reader did not choose keep their files and
their listing while their segments wait for their turn. The core pack moves to
version 7 for the map, and choosing a voice reopens the library over it before
the ayah that is playing is asked for again.

The one recording QUL numbered a word short, Abdul Basit's Al-Mujadila 22, gets
its closing word from the measured tail: the span between the export's own
last region and the last voiced millisecond the audio holds, the same 81,140
the voice edge table carries, and a test pins the two to agreement so the
number can never drift from the audio it was measured from.

The gates are the unit tests, lint, and `assembleDebug`, green here and in
`build.yml`. A change that touches the player ran the affected classes on the
phone: `BundledFatihaTest`, `FatihaPlayTest`, and `PlaybackServiceTest`, green,
with the bundled Fatiha pinned for all four voices and the chosen voice pinned
as the only one attached. The three store capture legs ran on the three AVDs,
and the eight frames of each, captured by the green leg, were committed; the
Bangla leg photographed the Bangla reading and settings after the interface
gained the two voices' names. Content is 1.9.0: the database
`content-db-9f808fdf`, the core pack `pack-core-45b53fe7` at version 7, the
reciter packs `pack-reciter-minshawi-af264024`,
`pack-reciter-husary-9b09e6cb`, `pack-reciter-alafasy-0cc69f8b`, and
`pack-reciter-abdulbasit-e25ca017`; the word packs, the root, and the word
pronunciation pack are unchanged. Version 20.0 (versionCode 202).

## 19.9

The reading stops paying for the screen when nobody is reading. A sheet, an
ayah card, a note, or a confirm used to hold the screen on for as long as it
stood, so a phone left on Settings stayed lit until the battery died; the
raised control now gets five minutes, and the page gets five minutes after the
last touch instead of ten. The note and the search field renew the window as
the reader types, so a long note or query does not go dark under the hands that
are writing it. The listening window is unchanged at a minute, because the
recitation is a foreground service and the page is not needed to hear it.

A reading that is covered now keeps still. The wash, the reciter's follow, and
the ayah's mark are gated on the window being started and the page being the
glass, so a sheet over the page no longer recomposes a hidden ayah at every
word; the player takes the place checkpoint instead. The checkpoint is thirty
seconds rather than ten, and the place is written once when the page goes out
of sight and once when the reader closes the window, so the writes fall to a
third without moving the resume out of its ayah.

The wash itself moved out of composition. An ayah's line was rebuilt, its word
ranges and medallion with it, at every word the reciter reached; the line is
built once now and a word-position map gives the wash its range, read in the
draw. A word boundary redraws one line instead of rebuilding its
AnnotatedString, and the painter keeps the geometry it already had.

Two speculative reads moved to where they are wanted. The tafsir index, 18 MB
of folded prose, was built on every launch for a search the reader might not
make; it is built when the Search sheet opens, where the field is already empty
and the sheet says it is searching. The surah after this one was read when this
one opened, for a turn the reader might not take; it is read when the last
visible ayah is within twelve of the end, so the turn still lands on text.

The gates are the unit tests, lint, and `assembleDebug`, green here; the same
suite runs in `build.yml`. The instrumented suites were skipped: this release
changes when the screen sleeps, when the page recomposes, and when two
speculative reads start, not a surface the tests drive. No visible surface
changed, so the three committed store sets stand. Content is 1.8.1 and
unchanged. Version 19.9 (versionCode 201).

## 19.8

The reading does less work while it moves. The bar's travel was a
number the whole screen read, so every scroll delta rebuilt the page and every
ayah on the glass; it is Compose state now, read by the bar in its own layout
pass, so a drag re-lays one band out while the page stands still. A settle no
longer rebuilds the bar at each frame either: the two things a rebuild is owed
for, the bar going away for good and the tag a test finds it by, are derived.
The screen's own derived answers, whether a translation is on, whether the word
list is on the device, the next surah's name, and the ayahs the reader wrote a
note on, are remembered against what they are made of instead of walking the
reader's saves on every rebuild. The view model is marked stable, so the
callbacks the reading hands down can be remembered rather than rebuilt.

Each verse's tajweed colors are measured once per shaped line and kept. The
geometry of every color family was rebuilt on every redraw, which is a
`getBoundingBox` for every character of the verse, and the wash that moves while
the reciter reads was the loudest case. `TajweedPaint` and `TajweedPainter`
split that geometry from the painting, and a block holds one painter, so a
redraw that changes no word reuses the boxes it already has.

The block, the Arabic line, and the doorway write their own place on the glass
only when it has changed; a lazy item is keyed by the ayah's own number instead
of a string built per item per composition; and the theme builds its reading
voice per language and its ladder per language and type scale, so a rebuild
hands no surface a new `Typography`.

Long-press selection is gone from the translation line and from the tafsir
passage in the ayah card. Every translation line of every ayah on the glass
carried the platform's own selection machinery, created as the ayah arrived and
thrown away as it left, with a finger watcher for the long press that opened it.
The Quran's own line was never selectable, so the feature copied the English or
the Bangla sentence and never the verse. `SelectionClearer`, both
`DisableSelection` wrappers, and the per-line provider go with it, and Share is
the one door that leaves the app with the whole verse. The word-by-word long
press stays: it is a gesture, not a selection. The contrast check that guarded
the selection mark stays too, pointed at the reciter's word wash and the search
arrival, which draw the same tone behind the Quran's letters.

The gates are the unit tests, lint, and `assembleDebug`, green here and in
`build.yml`. The instrumented suites are a signal: 12 classes and 32 tests ran
on `quran_phone`, 31 green, and both red legs are red at the parent commit as
well, so neither is this change. The three store capture legs ran on the three
AVDs, and the eight frames of each were read and committed. Version 19.8
(versionCode 200).

## 19.7

Search now meets the reader's own spelling. The exact index still answers first, and it is never widened: a query the print already holds returns exactly what it returned before. Only when it names no ayah at all does the recall index answer, over a new column that removes the long vowels and the hamza seat from both sides. الصلاة, الشيطان, القرآن and إبراهيم now reach their verses; الرحمن keeps its exact 45. The tools search gate has seven recall probes beside the exact ones, and `ContentSearchTest` runs 24 tests on the phone, including the recall and a reference that is now the only answer. A typed reference no longer drags the tafsir sources beside it, so `kahf 10` is 18:10 and nothing else.

The recitation download no longer deletes the surahs already here. The commit moves one surah's files into the reciter's shared folder, and `RecitationCommit` has three JVM tests: a second surah joins the first, a repeated surah replaces only its own files, and an empty package moves nothing. A partial commit removes only what it moved; the whole-surah check refuses a half surah and the next download repairs it.

The daily reminder card is offered once and only while the reminder is off. Setting the reminder in Settings writes the answer, so the card does not return; "Not now" dismisses the offer and never turns off a reminder set elsewhere. `AppSettings.reminderOffer` and three tests pin the state.

The five English surah names QUL spelled against the common form are reviewed: Al-Anbiya, Ash-Shura, Al-Mujadilah, As-Saff, Ad-Duha. The old spellings still find their surahs, and `checkdb` pins the five. The introductions' internal references now open on a tap through `ReferenceLink`; the tafsir's printed `(9)When` draws as `(9) When`; a Bengali gloss with no letter is not a meaning; and the surah introduction prefers the reader's language's pack before the core's English.

The first frame follows the interface language on an RTL phone, so a fresh install on an Arabic phone is LTR English rather than a mirrored English page. The Last Read database no longer drops its table on any version bump. Download sizes are decimal MB, the number a carrier reports: Al-Baqarah's recitation reads 186 MB. A reference outside the Book says so, the download queues require a usable unmetered connection, and the launch re-arm runs on the window's lifecycle scope with the application context.

Content is 1.8.1: database `1f7c5339`, the core pack `d7797f77` (version 6), and `meta.words` is 77,429; the word packs, root pack, recitations, translations, and tafsirs are unchanged, and the new content database and core pack are published. The About page now states each source's licensing status as the source gives it; the tafsir and recitation rights remain the sources' own and unverified.

The gates are the unit tests, lint, and `assembleDebug`, green on this machine; the same suite runs in `build.yml`. The three store sets were recaptured, five tests on each form factor and green, and the eight frames of each were read. Version 19.7 (versionCode 199).

## 19.6

The app's own prose is one dialect. The comments and the KDoc were
written on more than one machine over many releases, and 61 words had drifted
into British spellings, `centre`, `grey`, `behaviour`, and `labelled` among them,
against the one style rule the repository states; they are US English now,
identifiers included.

The decisions themselves were dated by the phrase "this session", 862 times. A
reader a year from now could not tell which session it was, so could not find
the commit, which is the record this file leans on. Every one of them now
carries the release that shipped it, `owner decision, 6.6`, `owner report, 15.0`,
`owner decision, 19.3`, taken from the commit that wrote the line, and the rule
is written down.

Two gates hold what the tree now says. `CopyParityTest` reads every module's
`strings.xml` and its `values-bn` and fails when a translatable sentence has no
Bangla twin, when a Bangla sentence names nothing, or when one English sentence
reads two ways in Bangla: a saved ayah's note was `নোট` in the reading and
`টীকা` in search, which is the word for a commentary. `DeviceTestNamesTest` fails
the build over a backticked test name under `src/androidTest`, because the
Android runtime cannot hold a space in a method name: such a test compiles,
installs, and then the runner cannot call it.

The reading's own surface is the same pixels. The question before a removal was
drawn twice, once in the reading and once in Settings, and the second copy
described itself as the first one's shape; it is one `ConfirmSheet` now, with the
same two answers and the same tags the tests read. `ReadingList` took 51
parameters, in which a value that belongs to the reading stood beside a callback
that belongs to the screen; what it shows is `ReadingListState` and what it may
do is `ReadingListActions`. The pill's word gap and its gutter, the three rows'
bottom air, the search field's end, the time page's gutters, and the air of the
add door and the two surah frames are the theme's own numbers now or are named
where they are drawn. `SearchHistory` is `SearchHistoryStore`, the sixth store,
and the last two files without a KDoc have one. One sentence that ends in a
period now does: the share sheet's failure line had lost it, in both languages.

Every settled decision in this release is tagged `owner decision, 19.6`, and
nothing about the Quran changed: the text, both translations, both tafsirs, the
recitations, the word lists, the roots, and the content database are 1.8.0, and
the word pronunciation pack is 1.0. Version 19.6 (198).

## 19.5

The ayah's number is a door the reader can see. The reference at the head of a verse wore the action color and the app's one turn, and a turn that ends a line of small type is the same cue the pill's doors carry, so it taught only the reader who had already met the pill, and the first control a reader needs was borrowing its lesson from a feature they may never have opened. The number now wears the app's quiet pill, the reference's own line plus 8 dp above and below, filled with the quiet tone the text buttons wear, and it holds the accent's chosen ground while its menu is open, so the door reads as a control before the tap and as a chosen control after it. Every verse also closes with the medallion the QPC face draws, on a page that carries a translation as well as on the page that draws the Quran alone: the same verse ended two ways depending on a setting, and the difference was the print's own roundel. On the page that draws the Quran alone the medallion is still the verse's number and its door, so that page keeps its rhythm and its tap. `AyahDoorShapeTest`'s bounds are unchanged, and the full JVM suite, lint, and `assembleDebug` are green here in 9m29s. The store's phone, 7 inch, and 10 inch sets were recaptured on the three AVDs, 5 tests each and green, and the eight frames of each were read and committed. The Quran text, both translations, both tafsirs, the recitations, the word lists, the roots, and the content database are unchanged at 1.8.0. The word pronunciation pack is 1.0. Version 19.5 (197).

## 19.4

The bar is the reading's head. It is a 48 dp row with 4 dp above and below it, and the reading begins at its bottom, so no verse is ever behind it. The reader's first scroll is spent moving the bar, not the page; once the bar is away, the page scrolls. A backward scroll brings the bar back before the page moves, and the line the reader is returning to arrives below it. A released bar finishes the nearer end in 200 ms, or at once when the phone asks motion to be reduced. A tap on the page shows the bar, and it stands on every arrival, when a sheet closes, and when the reader comes back to the app. The 19.1 sentence and `barTaught` are gone with the tap they taught; the bar itself is the sign. The bar's arithmetic is pinned by `ReaderBarTest`; the full JVM suite, lint, and `assembleDebug` are green. The store's phone, 7 inch, and 10 inch sets were recaptured, and the store rule now names all three every time. The full app instrumented suite was not run. The Quran text, both translations, both tafsirs, the recitations, the word lists, the roots, and the content database are unchanged at 1.8.0. The word pronunciation pack is 1.0. Version 19.4 (196).

## 19.3

A raised sentence now leaves on the reader's first touch. "Note
saved", "Note cleared", a removed save with its Undo, a failed share, and the
permission notice were the app's one raised thing that ignored a touch: they
waited out Material's timer while the reader tapped an ayah under them, and the
reading's own page tap already put away the offer and the paused recitation
beside them. One rule now lives in `ui-kit` beside the sentence: a touch that
is not the paper puts it away and still reaches whatever it landed on, the paper
is spared so the touch can never take the pill's Undo, and the timer is the
backstop. The reading and Browse share one holder, so a third surface cannot
forget it, and the paper's own dismiss is Material's, spoken by the platform in
the reader's language. The last two sentences the app said in an Android bubble
are gone with it: a phone with no settings screen keeps its line on the Daily
ayah page and loses the door, and the reading says it once where the door was
tapped, because a fact about the phone is state and not a moment. The Quran
text, both translations, both tafsirs, the recitations, the word lists, the
roots, and the content database are unchanged at 1.8.0. The word pronunciation
pack is 1.0. The store's eight frames stand: the sentence draws as it did, and
only its dismissal changed. Version 19.3 (195).

## 19.2

The recitation pill's key is the verse's own number again. Since
14.2 it printed the ayah's running number, the Book's count from 1 to 6,236
that the content database and the reading's place are keyed by: 16:28 read
16:1929, and the listening panel's spoken place said "Ayah 1929". The
builder already held the verse's own number beside the running one, so the fix
is one small table filled when the surah is built and one pure function,
`PlayingPlace`, where the two numbers meet; it is pinned with 16:28 (running
1929) and 2:255 (running 262). The running number stays where it belongs: the
database key, the recitation rows and their word timings, the saved and
last-read stores, and the reading's position. The Quran text, both translations,
both tafsirs, the recitations, the word lists, the roots, and the content
database are unchanged at 1.8.0. The word pronunciation pack is 1.0. The store's
eight frames stand: the playing pill's key is in none of them. Version 19.2
(194).

## 19.1

The verse's number stands on its verse. The head keeps its 48 dp
target, but its content sits on the target's floor, so the room inside the box
falls above the number and the head hugs the line it names instead of floating in
the gap between two verses. One number per verse follows: the printed medallion
closes a verse only on a page that draws the Quran alone, so a page with a
translation carries the reference at its head as the one number, and that number
is the door. The chosen verse and a found word wear the page's own warm tone now
instead of a tint of the accent, which measured a cold gray over cream for the
chosen block and a real blue, hue 252, for a search match: the two surfaces that
say "this one" were the only cold things in a warm app. `PaperSelected` and
`PaperMatch` hold the lightness of the tints they replace, so every pair measured
before still holds, and `Wash` keeps only the three fills that really are a tint.

The Tajweed page explains itself in one line, ends a rule's name with a period
instead of a middot, draws its rules at 13, and puts a family's rules 12 dp under
their head against 24 dp between families. Word meanings are offered where the
reading arrives, the menu's Tafsir row lost a parameter that was always true, and
the first surah a reader opens carries one sentence naming the tap that brings the
bar, retired by the first tap. The share sheet's Share image is the solid answer,
a place left more than four weeks ago is named by its date, a count carries its
noun, a download of 20 MB or more asks before it goes, and the theme swatch's
press is drawn on the circle rather than on the box around it. The store set is
eight surfaces rather than four photographs of one verse, captured in one pass
with the same chrome on every frame.

The Quran text, both translations, both tafsirs, the recitations, the word lists,
the roots, and the content database are unchanged at 1.8.0. The word pronunciation
pack is 1.0. Version 19.1 (193).

## 19.0

A place on the word sheet's list is a door out of the sheet, and
the phone's Back now gives the sheet back. The root's count and the dictionary
form's count open a list of places, and a tap on one puts the sheet away and
moves the reading to that ayah; Back from there returns the sheet on the page
and at the row the reader chose, opened at their place and marking it, because
the reading stands there now. It was not: a place was the app's one arrival
with no way back, so Back from the ayah the reader had been sent to closed the
app, which is what the search results, Browse, and the settings pages already
did not do. The sheet's head names the word's own surah, never the one on the
glass, since a sheet that Back gave back may stand over a surah the reading has
since left. The word pronunciation manifest is marked so a checkout can never
rewrite its endings: with a CRLF copy its byte count and its checksum both
moved behind the content gate, which is the one thing that file's two numbers
must not do. The Quran text, both translations, both tafsirs, the recitations,
the word lists, the roots, and the content database are unchanged at 1.8.0. The
word pronunciation pack is 1.0. The store's eight phone frames stand.
Version 19.0 (192).

## 18.9

The word sheet's counts are doors. The root's count and the
dictionary form's count open a places page inside the same sheet: every place
grouped by surah, the word as the page writes it, the reader's own place washed
and named, and a tap that puts the sheet away, moves the reading to that ayah,
and washes the word. The page is lazy and keeps the sheet's drag gate, and both
its back mark and the phone's Back return to the word. The root's count is the
pack's own rows now, not the source's field, so the count and the list are one
number: the fourteen roots that disagreed were corrected, and a count of one
says one word and one form. The word packs are QUL 3 and the root pack QUL 2,
carrying the lemma and root indexes the page reads. Content stays 1.8.0 and the
database rebuilds to the same SHA-256; the morphology source moves to
Quranpedia's 2026-11-14 export, and the build restores the nine rows at 70:1 and
78:30 from the export's own previous fuller labels. The store's eight phone
frames stand. Version 18.9 (191).

## 18.8

The Font size page gives each name its own line and the rail the page's width under it, so the two ends that say which way the scale runs stay at every text size; the fixed name column and the rule that could drop the marks at a large text size are gone. The words page's switch is named **Word meanings and pronunciation**, the long press is taught in a quiet line under it, and the one list is a file row with Add or Remove and no choice mark. Downloaded pronunciation is a door that counts the surahs and lists each one with its own Remove, the reciter page's own shape; the page no longer offers one Remove for all. Every pair of buttons puts the quiet word first and the filled answer last, so the reminder card, the tafsir offer, the share sheet, and the download band read the same order as the time page and the note sheet. About keeps its one page and its one door, as 6.0 left it. The Quran text, both translations, both tafsirs, the recitations, the word lists, the roots, and the content database are unchanged at 1.8.0. The word pronunciation pack is 1.0. Version 18.8 (190).

## 18.7

The word sheet's speaker stands on every word, and the press is the ask. A word whose file is on the device sounds; a word whose surah is not here yet fetches that surah on whatever connection the reader is on, counts the transfer under the meaning, and plays when the pack lands; a word the recitation runs together says it has no recording of its own; and a transfer that fails says so and asks for another press. The speaker used to be a snapshot taken when the surah's rows were built, so a pack that arrived while the reader stayed in the surah never reached the sheet: that is gone by construction, because the question is asked at the press. The Settings page keeps its name and its switch, loses the sentence that was cut after two lines and the Book-wide size line, and gains one row for the voices on the device with the one act they allow, Remove. Removing the word list no longer deletes downloaded pronunciation. The Quran text, both translations, both tafsirs, the recitations, the word lists, the roots, and the content database are unchanged at 1.8.0. The word pronunciation pack is 1.0. Version 18.7 (189).

## 18.6

The word meaning sheet's speaker becomes a recording of that one word. The app no longer cuts a word out of the verse being recited: the speaker plays a file made for the word, cut from Mishari Al-Afasy's recitation at quran-align's word boundaries, and stops at its end; a recitation that was playing waits at the word and is given back. The Settings page is now **Word meanings and pronunciation**. Its one switch fetches the meanings, the roots, and the pronunciation for the surah being read; the surah of the tap arrives on the network the reader is on, a later surah waits for Wi-Fi, and Al-Fatiha's 29 words ship in the app. The pack is 352 MB for the Book, one surah at a time; a word the recitation runs together has no speaker. The Quran text, both translations, both tafsirs, the recitations, the word lists, the roots, and the content database are unchanged at 1.8.0. The word pronunciation pack is 1.0. Version 18.6 (188).

## 18.2

The word meaning sheet's speaker no longer loses the top of its press. The head stays inside the sheet's scroll, as every sheet's head does, and the scroll gives its 48 dp action target the room it reaches above the name; the note sheet's Clear and Save get the same room. The word and gloss stay centered. The Arabic word, root, and dictionary form are trimmed to their ink, so the gaps are the app's 16, 8, 24, 4, and 16 instead of the reading's 2.0 line box, and the first fact opens a block. The facts keep one label voice, one Arabic voice, and one Latin voice: the grammar phrase is 13, and the root's transliteration sits on the Arabic's baseline. Content is unchanged at 1.8.0; version 18.2 (184).

## 18.1

The word sheet reads as one page. Its name and the ayah's place stand
4 dp apart, the footnote sheet's own gap, because a sheet's head is now measured by
its name: the speaker's 48 dp target reaches outside that line instead of making the
head taller, and the note sheet's Clear and Save hang from its head's line the same
way. The word and its gloss stay centered, and the three facts under them read as
facts: Root, Dictionary form, and Grammar, each a label with its value 4 dp under it
and its count under that, on the page's left edge, in both languages. The facts'
Arabic is 20 of the Quran's 26, one step under the reading's inline stand, so the
root no longer outshouts the gloss it belongs to. The counts say what they count: a
root's words in the Quran, a dictionary form's words and forms. English says
Dictionary form where it said Lemma, as Bangla already did, and the grammar's parts
join on the app's middot. The Quran text, both translations, both tafsirs, the word
lists, the root pack, the audio, and the database are unchanged; content stays
1.8.0. Version 18.1 (183).

## 18.0

The word meaning sheet studies the word. Under its root it names how many
words in the Book speak that root, then the word's dictionary form with the Quran's own
two counts for it, then the grammar: what the word is, its case or mood, its gender and
number, its voice, and a verb's pattern. The lines stand directly under the root, as the
root does, and only when the word pack carries them, so a pack held from before draws the
sheet it always drew. The word's own voice is a real clip now: one media item whose end is
the word's end, on its own player, so no stop is watched at a millisecond, nothing plays on
past the word, and a recitation that was playing waits at the word and is given back when it
ends. Content 1.8.0 adds the grammar and the dictionary forms (77,429 words, 4,763 lemmas)
to the word packs, from the Quranic Arabic Corpus via Quranpedia; the Quran text, both
translations, both tafsirs, the root pack, and the audio are unchanged.

## 17.9

The word meaning sheet's speaker is a sample, not a session. A word's pronunciation no longer raises the playback capsule, so nothing is left paused behind the sheet or in the shade after the word ends; the sheet washes the word while it sounds, and the saved listening place is untouched. A recitation the reader started still has its pill. The Quran text, both translations, both tafsirs, the word lists, the root pack, and the audio are unchanged; content stays 1.7.0.

## 17.8

The word root reaches the readers who already had word meanings on. The root pack was published with 17.7, but the app only asked for it while installing the word list itself, so a list already on the phone never requested it. It now joins the queue once and arrives on Wi-Fi after the first page, and turning word meanings off and on fetches it at once. The word sheet's speaker keeps to its word: the stop is sent with the media item it belongs to, so the service no longer takes it off when the word's own playback starts. The Quran text, both translations, both tafsirs, the word lists, the root pack, and the audio are unchanged; content stays 1.7.0.

## 17.7

Four small things the reading had wrong are right. A voice chosen on the playing pill is heard from the ayah being heard and not from the one Play was pressed on: the request was a snapshot, so a voice picked three ayahs in began again at that first ayah, and after the audio had carried on into the next surah it took the reader out of it. A saved ayah no longer wears the bookmark beside its number. The mark answered no touch and it was the third place for one fact, so the keep is said where the tap that makes it lives, on the menu row that reads Saved while the ayah is kept, and the verse still speaks it to a screen reader, the one reader who cannot see a lit row. The word sheet names the word's root, the letters and their reading on the English page, and it offers a speaker that says that one word in the reader's reciter and stops at its end, drawn in the set's own hand and standing at the head of the sheet beside the title. Content 1.7.0 adds the roots of 50,298 words; the Quran text, both translations, both tafsirs, and the audio are unchanged. A transliteration line was built and is not shipped: the Bangla one was not right, and one language alone is not the two this app offers.

## 17.6

The page stands on its own edge, 20 dp instead of 28. One number moved and every surface followed, because the reading, the search sheet, the ayah card with its tafsir, the footnote and the word sheet, the note, share, Browse, and settings all read the app's one gutter. The platform's own compact margin is 16, so 28 had every phone running 12 dp inside its own paper at every edge, and at the shipped translation size a line on the 411 dp phone held about 44 characters, under the 45 to 75 a line of reading is drawn for. The width of a page did not move with it: a wide glass still holds the same 600 dp measure, so the ten inch screen reads the lines it read before, and a sheet is still the page plus its two gutters, so the ten inch sheet is 640 dp and its words land on the reading's words behind it. The wash of a chosen ayah now stands 12 dp from the glass and a 48 dp control keeps 8. Three lines that had drifted onto edges of their own stand on the one edge: the search field's head, which ran 10 dp outside its own rows; a settings page's back mark, which stood at 18; and a choice row's ring, which stood at the old 22. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.5

The floating paper is the highest paper, not a shade of the page. The pill, the offer, the snackbar, and the menus they open wear the day's sheet white, 2.0 L* above the page and 7.1 L* above the chosen block (dE76 7.2), so the ivory slip that stood 4.4 L* under the page is gone and a floating control joins the panel paper the app already uses for every sheet. No hairline is added: on the day the fill and the lift are the edge, and every sheet has always been held that way. The night's floating paper steps up from `#2E2B28` to `#322E2A`, 9.8 L* over its page and dE76 5.9 from its block, because the night's wash lifts the block above the sheet and the night shadow is invisible; the switch's track keeps `#2E2B28`. The contrast test now pins the direction, above the page and above the block, and the distance, and the old warmth rule is gone. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.4

The floating paper is the page's own paper, warmed. The pill, the offer, the pack row, the snackbar, and the menus they open stand 4.4 L* under the day page at three times its chroma, so they read as an ivory slip on the paper rather than the gray veil 17.3's neutral became: on a chosen ayah's block, which wears the accent's wash at L* 92.9 and chroma 0.71, that neutral stood 3.0 L* and dE76 4.2 away, and the eye read a smudge where a surface should be. The tone now stands dE76 8.4 from that block, a touch above it rather than under it, and the sheet stays the only pure white on the ground. The night is unchanged. The contrast test pins the warmth, the band the step may take, and the distance from the block a menu is drawn on, so an edit that sinks the paper into a shade or drains it into a gray fails on the machine. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.3

The floating paper is a step of lightness, not a tint. The pill, the offer, the pack row, the snackbar, and the menus they open keep the 1.23:1 step from the day page that 17.2 chose and give up the warmth that came with it: at 2.7 times the page's own chroma that tone read as a sepia laid over the paper, and a menu is only ever raised over an ayah's block, which wears the accent's wash at L* 92.9, where the old tone stood 2.9 L* and 1.08:1 under its own ground on the opposite hue. The tone now holds the page's hue and the page's own chroma, so the shape reads as paper one step in shade and its edge over the wash is one of lightness. The night is unchanged. The contrast test pins the warmth as well as the ratio, so an edit that tints the paper again fails on the machine rather than on a reader's eyes. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.2

The floating paper is a step from the page. The playback pill, the offer, the pack row, the snackbar, and every menu they open wear one warm tone, L* 90 against the day page and the same 1.23:1 step the night page already held, so a light pill reads as a control instead of disappearing into the paper; a menu that hangs from a pill wears that paper too, not the reading's own tone. The recitation's word keeps its tint and loses the fine accent edge, which read as a focus ring around the Quran's own line. The download offer is one 64 dp row, the playing pill's own height: the reciter over the surah and its size, with Download, and Not now leaves the glass because the page and Back already answer. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.1

The colors are read for the long sitting. All seven tajweed families sit in one band on the page, 6.2 to 7.6 against the paper and 6.7 to 8.1 on the night page, so no rule is heavier than its neighbor and a long read keeps one rhythm; the night tones came down off the top, and the green is a leaf green, no longer the one saturated color in the app. The reading's own ink steps under the interface's word on paper as it already did at night, 12.1:1 on both grounds, so an hour of paper reads as ink and a label still reads as a label. Selecting a verse or a passage now selects in the page's own word mark instead of Material's forty percent accent, so the seven colors stay readable through the selection. While listening, the recited word keeps its tint and gains the accent's fine edge, because the tint alone is capped by the seven colors and the place has to be found at a glance. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 17.0

The recitation pill is one row of 64 dp, the height its other voices already wear: the voice and its pace over the place and its key, with play or pause at the end. The two skips left the glass, where they cut the place, and are the actions the mark offers to TalkBack; the notification keeps them for everyone. The pill and the offer now wear the paper's control tone instead of the sheet's white, and the ayah's number lights a pill that keeps the card's air instead of meeting its edge. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.9

The reading's edges are quiet. The ayah's number lights the app's compact pill when pressed, with 8 dp of air on every side, so the flash no longer hugs the digits or the reader's marks. On the page with the translation off, a saved or noted mark rides the verse's first line in a rail of its own, so a marked verse keeps the page's rhythm instead of standing a head taller. The listening panel opens on its first question rather than repeating the place the capsule already says. The word meanings switch is the ask now: turning it on fetches the word list, with the transfer and any failure said under the switch. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.8

The ayah's number says it opens. Every ayah's head now carries the app's one chevron, 4 dp after the number in the same blue, the pair the recitation pill's doors already wear, so the head reads as a door rather than as the verse's citation. The chevron turns up while that ayah's menu is open. The number keeps no capsule, and the printed medallion at the end of the verse is untouched. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.7

The page belongs to the reader again. A tap on an ayah no longer selects it: the verse's number is the one door to its actions, and the menu it opens closes on any tap outside without choosing another verse. In the mushaf, the printed medallion is that door. The five-action capsule inside the verse is gone, and the number stands at the head again in the app's blue. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.5

The recitation pill's doors say their state. The chevron on the playing pill, on the download offer, and on the voice list of a pill with no recitation turns up while its popup is open, and the line speaks Expanded or Collapsed to a screen reader, the words the ayah's door and every disclosure row already use. The pill's three doors are drawn by the app's one chevron now, at their compact 14 dp measure, so their turn is the same rule every other door follows. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.4

The interface is one hand. The ayah's number is the app's blue, not a second gold action. The theme swatches keep a visible edge, every text button, chip, and AM/PM pair is one 36 dp pill, and a button that cannot answer has a real disabled state. Browse and Search share one chip and one disclosure row: a search result no longer carries a down chevron that opened a page, and the tafsir source line is the row name's 15. At 200 percent text, Browse chips keep their gap, the size rails keep their room, and ayah numbers grow instead of clipping. The snackbar's action is a pill and the remove-saved Keep is the solid answer. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.3

The reciter's word is drawn from the file's own voice, not from the export's marks alone. The build listens to every shipped ayah file and records its first and last voiced millisecond; the highlight waits for the first sound and clears at the last, instead of starting at 0:00 and holding through the closing pause. The reading sleeps to each word's own boundary, in the reader's pace, so it keeps up at 0.5x, 1x, and 1.5x, and the surah's word regions are kept from the playlist build, so the wash no longer blanks at an ayah turn. Where the export leaves a gap of more than six seconds, the wash rests instead of lying. The Quran text, both translations, both tafsirs, and the audio are unchanged; the content database is unchanged, and the recitation timing packs are unchanged, with the new edge table shipped beside them.

## 16.2

The recitation offer is a two-row capsule again: its line is a 48 dp door that opens the voice list for the surah at hand, with the chevron back, and Not now and Download stay centered under it. The playing pill is one line of words over the transport: the reciter and its pace, then the surah and its ayah. The word meaning sheet's head takes the page's left edge with the footnote's, its word is the Quran's own size and its gloss the translation's, and the word aid's own size is gone with its role. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.1

The recitation offer is a compact centered capsule: the reciter, the surah, and the size on one line, with Not now and Download centered under it. The reading runs under the status bar again, with no paper band under the clock. The footnote and word meaning sheets name themselves with the app's one sheet title and put the place under it at the meta size, and the Reciters page lists the bundled Al-Fatiha under both voices as a surah on the device. Send feedback opens the reader's mail app on the maker's inbox, with the project repository as the fallback. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 16.0

The page belongs to the text. The quiet folio line at the foot is gone, and with it the duplicate of the surah and juz that the top bar already carries. Aa leaves the bar, so the bar is Browse, the surah and juz, Search, and Settings, and the juz fits again on a phone; the text size lives in Settings with its live sample. The bar leaves when the reader's own drag begins and returns on a tap, with no timer. The recitation pill and the pack card are the only things at the foot, composed only while raised, and the reading ends at its own margin. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 15.9

Pressing and holding a word opens its meaning on its own sheet: the word at the reader's word-meaning size, its meaning under it, and the ayah named above, all on one center line. The reciter's word is a rounded wash again, not a recolored word, so the letters keep their own ink and their tajweed colors while the voice is on them. The wash is set at the strongest tint the seven rule colors can still be read on, and the ayah-level recitation wash is gone because the two together could not. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 15.8

Al-Fatiha's seven ayahs for both reciters now ship inside the app, so the first Play on 1:1 works offline with no download offer. The two reciter timing packs ship too; every other surah still downloads its audio on the reader's word, with the word timings already in the app. The Quran text, both translations, both tafsirs, and the content database are unchanged.

## 15.7

The recitation is the original 128 kbps stereo MP3 set again, the same Al-Minshawi and Al-Husary recordings and word timings the app shipped before 15.6. The 64 kbps Ogg Opus encode is withdrawn from the app; its packages remain published for 15.6. Each surah is about twice the size, and a surah downloaded in 15.6 downloads again. The Quran text, both translations, and both tafsirs are unchanged.

## 15.6

The recitation was re-encoded in Ogg Opus at 64 kbps mono, about half the size, with the same word timings. 15.7 restores the original MP3 set.

## 15.5

The app opens in the phone's language, with both translations already on the device, and no language screen. The reminder is offered after the first surah, not before the text. A quiet folio line keeps the surah and juz on the page; the full chrome is on tap, with no timer. Aa opens the type page, the reading has two sizes, a tap on a word shows its meaning, and a tafsir you do not have is offered where you ask for it. Search shows the verse for a reference result, the ayah menu is paper, and the audio offer has a clear Not now. Tajweed colors and word meanings start off.

## 15.4

The Font size sample is a type specimen again: the ayah and its translation, without the translation's name, and with the translation shown even when the reading's Show translation switch is off, because the page is there to judge the size of the type. The reading still names each translation column when the rule calls for it. The Quran text, every translation, every tafsir, every pack, and the content database are unchanged.

## 15.3

Your language leads. A reader who keeps two translations on reads the one in their language first, in the reading, the daily reminder, and the share card, and a column in the other language always says which pack it is. The Font size sample shows that same lead line and its name, and follows the Show translation switch, and the Translations page lists the reader's language first. The Quran text, every translation, every tafsir, every pack, and the content database are unchanged.

## 15.2

Settings becomes one list. A row says where a setting stands and
opens the page that changes it, so the four reading rows are no longer half a
switch and half a door: the switch stands at the top of the page it governs,
next to the list it shows. The word list gains that page, with its size, its
Add, and its switch. The switch itself is drawn here now, 44 by 24 on the
app's own grid, so the last borrowed shape in the interface is gone and a
switch row and a door row end on one line. One failure, one sentence: a failed
download, a failed save, and a full phone say the same words wherever they
happen, and the reading and Browse share one Snackbar. The store set is
rebuilt around a reader rather than the app's own map. The Quran text, every
translation, every tafsir, every pack, and the content database are unchanged.
