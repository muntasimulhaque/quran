# Quran: The Noble Book

<img align="right" width="96" src="play-store/icon-512.png" alt="The app icon: an open book on its stand, drawn in warm paper and old gold on deep blue">

A free Quran reader for Android, built to be read. It opens on the ayah you
left, with the QPC Hafs text, color-coded tajweed, the Saheeh International and
Al-Bayan translations, word-by-word meanings with roots and grammar, Tafsir Ibn
Kathir, and recitation by Minshawi and Husary. In
English and বাংলা.

There is one reading and no home screen. No ads, no trackers, no accounts, and
no network beyond the project's own release page.

- **Platform:** Android 7.0 and newer (API 24), phone and tablet, either orientation
- **Package:** `io.github.muntasimulhaque.quran`, app name `Quran`
- **Price:** free, no ads, no purchases, no account, no donations
- **License:** MIT for the code; each content dataset keeps its own, recorded in [`content/manifest.json`](content/manifest.json)
- **Privacy policy:** [online](https://muntasimulhaque.github.io/quran/privacy.html) · [in this repo](docs/privacy.html)

<p align="center">
  <img src="play-store/screenshots/phone/01-reading.png" width="180" alt="Quran reading with Arabic text, English translation, tajweed colors, and the surah and juz above.">
  <img src="play-store/screenshots/phone/02-recitation.png" width="180" alt="Al-Fatihah with the recitation pill and the word being recited highlighted on the page.">
  <img src="play-store/screenshots/phone/03-word-meaning.png" width="180" alt="A held Arabic word with its English meaning, root, dictionary form, and pronunciation.">
  <img src="play-store/screenshots/phone/04-search.png" width="180" alt="Search results for mercy with matching words highlighted in English translations.">
</p>
<p align="center">
  <img src="play-store/screenshots/phone/05-tafsir.png" width="180" alt="Ibn Kathir tafsir in English open on Al-Baqarah 2:255.">
  <img src="play-store/screenshots/phone/06-tajweed.png" width="180" alt="The Tajweed colors page explaining each color family with an Arabic example and its rules.">
  <img src="play-store/screenshots/phone/07-dark-reading.png" width="180" alt="The same Quran reading in the night theme, with calm text and tajweed colors on a dark page.">
  <img src="play-store/screenshots/phone/08-share-card.png" width="180" alt="The ayah share sheet with a designed image card, English translation, and Share image action.">
</p>

The same reading on a 7 inch and a 10 inch tablet:

<p align="center">
  <img src="play-store/screenshots/tablet7/01-reading.png" width="230" alt="The reading on a 7 inch tablet">
  <img src="play-store/screenshots/tablet10/01-reading.png" width="230" alt="The reading on a 10 inch tablet standing up">
</p>

Every screen inside every card is a real capture from an Android system, taken
by the project's own screenshot test on a phone and on two tablets. The card
around it, its caption, its gold rule, and its device outline are drawn by the
project's own tools from the app's own fonts and the theme's own colors. The
capture is scaled uniformly to the card's width and, on most cards, runs past
the card's foot, so the page is the picture and the paper is its margin. The
system bar is dropped at paint time, so the card starts at the app's own head;
the recitation and share cards fit their whole page because their action is at
the foot. The frame itself is the whole display, unretouched. No screen is a
mockup.

## The reading

The app opens where you left off. The bar is the page's head: it carries the
surah and the juz, it steps aside as you read forward, and it comes back on your
first backward scroll or a tap. Browse, Search, and Settings are raised from it
as sheets, so nothing stands between you and the text.

| | |
|---|---|
| **The page** | The QPC Hafs print, word by word, set in the King Fahd Complex's own typeface. Every ayah's number is the door to its card. |
| **Translations** | Saheeh International in English and Al-Bayan in Bangla ship inside the app, so the first page is readable offline with no download and no language screen. More than one may be on at once, and each column says which pack it is. |
| **Tajweed** | The printed mushaf's seven color families, drawn on the words themselves, with a Tajweed page that explains every color and its rules in English and Bangla. |
| **Word by word** | Press and hold any word for its meaning, its root, its dictionary form, its grammar, and its own pronunciation. A root or a form says how often it stands in the Book. |
| **Tafsir** | Ibn Kathir opens in the ayah card, in English or Bangla, with the Quran quotations set apart from the commentary. |
| **Search** | Arabic is read without diacritics, and a spelling the print does not carry still finds its verse; English is read without accents. A reference like `2:255` or `kahf 10` goes straight to the ayah, whatever the filters say, because a place you typed is not a place to narrow. Search in the Quran text, translations, word meanings, tafsirs, your notes, or surah names. |
| **Saved and notes** | Keep any ayah, write your own note on it, and find both again under Browse. Last read keeps the places you have been reading, newest first. |
| **Recitation** | Minshawi and Husary, with the page following the reciter and the word being recited washed as it sounds. Five speeds, repeat the ayah or the surah, stop after this ayah, or continue to the next surah. |
| **Share** | Send the verse as text, or as one image card in the app's own paper and type. |
| **Daily ayah** | One ayah a day, around an hour you choose, dealt by the day number from a reshuffled deck of all 6,236. A notification, no streaks and no guilt. |
| **Type and theme** | Light, dark, or the phone's own setting, with five sizes each for the Quran text, the translation, and the tafsir, and the system font scale honored on top of them. |

## Reader first

- **No screen before the text.** No wizard, no dialog, and no feature that
  asks for a choice before the reading. A cold start lands on readable text
  with no spinner, and the reading is a scroll through rows already measured.
- **The chrome steps aside.** There is no home screen, no dashboard, and no
  permanent tab bar. The bar carries the place and is the page's head, and it
  leaves as you read forward.
- **Built for TalkBack.** Every control is named, an ayah's card is spoken as
  one, and the reading works end to end without sight.
- **Measured, not eyeballed.** Contrast targets live in the theme and a test
  measures them. The seven tajweed families sit in one band of lightness, so
  no rule outshouts its neighbor over a long sitting.
- **Nothing borrowed.** Every icon is drawn for this app, the switch and the
  pill are its own shapes, and the typefaces are chosen rather than inherited
  from the platform.

## What ships inside, and what arrives on your word

The Book is here before the first tap. The app installs with the QPC Hafs text
and its tajweed, both translations, the surah names, the recitation timings for
every reciter, and Al-Fatiha's audio in the default voice, so the first Play
on 1:1 works with the phone in airplane mode.

Everything else is fetched from this project's GitHub Releases, only when you
ask for it:

| What | When | Size |
|---|---|---|
| Tafsir Ibn Kathir | When you open the ayah card and ask for it, in the language you read | 30 MB English, 56 MB Bangla |
| Word meanings | With the switch that turns word by word on | 11 MB English, 13 MB Bangla, plus 3 MB of roots |
| Word pronunciation | The surah being read, when you press a word's speaker or turn the feature on | 352 MB for the Book, one surah at a time |
| Recitation | One surah, fetched when you tap Play, with its size and progress on the pill (Al-Fatiha is already here in Husary's voice) | Under 1 MB to 186 MB for Al-Baqarah |

A pack you already hold refreshes quietly when a newer version of the app ships,
on an unmetered connection only, and only after the first page is readable.
Nothing is ever streamed: a downloaded surah works offline forever after. A
download that is in progress continues while you read or switch apps, and a
dropped connection resumes from the part already here. The app checks the
phone's free space before it starts and asks before a recitation spends mobile
data.

## Private by construction

- **No ads, no trackers, no analytics, no crash reporting, no accounts.** There
  is no third-party SDK. The reader's own work, the saved ayahs, the notes, and
  the reading place, never leaves the phone.
- **No backup, no export, no import.** The app asks the platform not to copy its
  data, on old and new Android alike.
- **Six permissions, each with one reason.** `INTERNET` for content from this
  project's releases, `POST_NOTIFICATIONS` for the daily ayah, the media
  foreground-service permission for recitation, the data-sync foreground-service
  permission for a download that outlives the window, and
  `RECEIVE_BOOT_COMPLETED` to put that reminder back after a restart.
  `USE_EXACT_ALARM` and `SCHEDULE_EXACT_ALARM` are deliberately not declared:
  the daily ayah is an inexact nudge at an hour you choose, not an
  appointment. The app asks for the notification once, at the reminder card.
  The download service starts only from a download the reader asked for, and
  its notification carries progress and Cancel.
- **One host.** Every request goes to this project's own GitHub Releases page,
  and to the storage GitHub redirects it to, over HTTPS, carrying nothing but
  the request itself. See the [privacy policy](docs/privacy.html).
- **No WebView.** The reading is native Jetpack Compose end to end.

## Two languages, one Book

English is the default and the fallback, and the app follows the phone's
language silently: no language screen stands before the reading. English and
Bangla ship together, interface and content alike, including Tafsir Ibn Kathir
and the word meanings, with the surah names written in Bengali script. A reader
who wants the other language chooses it in Settings, where it also sets the
translation, the tafsir, and the word meanings. On Android 13 and later the
same choice stands in the phone's own per-app language settings, and either
row sets the other. Arabic is data, not a locale, so
right-to-left stays on.

## The Book is not ours to change

Not one byte of the Quran text, the translations, or the tafsir is edited by
hand. Every dataset travels through `tools/`, which verifies and rebuilds the
content database, and each one records its source, version, checksum, and
license in [`content/manifest.json`](content/manifest.json), the one place those
facts live. The app's About page reads that record and names every source.

| Dataset | Source | Terms, as the source gives them |
|---|---|---|
| Quran text and tajweed | King Fahd Glorious Quran Printing Complex, via the Quranic Universal Library | Permission, 3 December 2026: the QPC Hafs text and the Hafs font are used unmodified and credited, and are not sold or used commercially |
| Saheeh International | Noor International Center, via QuranEnc, version 1.1.2 | Republishing terms: unchanged, credited, version shown, footnotes kept |
| Al-Bayan Simple Translation | Al-Bayan Foundation Bangladesh, via QUL and IslamHouse.com | IslamHouse.com permission, 29 November 2026: text and footnotes unchanged, source named with the material page (https://islamhouse.com/bn/books/263558/), free app |
| Tafsir Ibn Kathir, English and Bangla | Quranic Universal Library by Tarteel | QUL lists no license; rights unverified |
| Word by word and word roots | Quranic Universal Library | QUL lists no license; rights unverified |
| Grammar and dictionary forms | Quranic Arabic Corpus by Dr. Kais Dukes, via Quranpedia | GNU GPL, attribution required |
| Recitations | Sheikh Muhammad Siddiq Al-Minshawi and Sheikh Mahmoud Khalil Al-Husary, via QUL, with word timings by quran-align | QUL lists no license for the recordings; timings CC BY 4.0 |
| Word pronunciation | Mishari Rashid al-Afasy, via QUL, with word timings by quran-align | Audio: rights unverified; timings: CC BY 4.0 |
| Uthmani reference text | Tanzil Project | CC BY 3.0, unmodified, credited |
| Bangla surah names | Compiled and reviewed for this app after Dr. Abu Bakr Muhammad Zakaria's index | No verse text is copied |

**A note on the footnotes.** Saheeh International's note 403 is missing from the
source of 7:143: both QuranEnc and the QUL copy carry 401 and 402 and no 403.
The app draws 403 as a plain superscript that opens nothing, and no note was
invented to fill the gap. A verified note from a Saheeh source would travel
through `tools/` like every other content change.

## Build it

`JAVA_HOME` must point at the Android Studio JBR; it is not on `PATH`.

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"

# the release gates: the JVM suite, the content gates, the store cards, lint
./gradlew :core:test :tools:test :data:testDebugUnitTest :ui-kit:testDebugUnitTest \
  :feature-browse:testDebugUnitTest :feature-playback:testDebugUnitTest \
  :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew :tools:run --args="checkdb"
./gradlew :tools:run --args="search"
./gradlew :tools:run --args="storecards --check"

# the content pipeline, every step and its arguments
./gradlew :tools:run --args="help"
```

An Android SDK is needed, and `local.properties` must carry its `sdk.dir`. A
release build signs from a keystore outside the tree and degrades to unsigned
when that keystore is absent, so a fresh clone still builds. Some content gates
read `content/raw/`, the owner's own exports, which are not in the repository.

## How the code is laid out

| Module | What is there |
|---|---|
| `core/` | Pure JVM Kotlin, zero `android.*`: references, search normalization, rich text, the deck, the models |
| `data/` | Read-only content access, the downloads that fetch a pack from this project's Releases, the saved-ayah and last-read stores, preferences |
| `ui-kit/` | The theme and palettes, the hand-drawn icons, the shared rows and shapes, the rich text and tajweed views, the small formatters |
| `feature-reading/`, `feature-search/`, `feature-browse/`, `feature-playback/`, `feature-settings/` | One surface each: the reading, the search sheet, Surahs and Juz and Last read and Saved, the pill and the player, the settings hub and its pages |
| `app/` | The shell: the one activity, the view model, the screen that composes the features, the daily ayah's scheduler and notification |
| `content-assets/` | The typefaces the app ships |
| `tools/` | The offline pipeline that builds every dataset; `graphic` draws the store's feature graphic from the content database, and `tools/icons/forge.py` draws every icon |
| `benchmark/` | The startup profile's generator, development only, never in the bundle |

Every settled design decision lives in the KDoc beside the code it decided,
tagged `owner decision`, and a test measures the ones that can be measured, so
`git grep "owner decision"` is the record of why the app is the way it is.

## Status

**2.3 (versionCode 264).** The app icon's Book is lit. Its pages are solid
warm paper, filled in the line that already drew their edge, so the icon reads
as an open Book on its stand at the smallest launcher sizes, where the outline
had thinned to a gray ring. The stand stays gold line art, and the drawing's
outline did not move: every path the launcher, the store icon, and the mark
carry is the one they carried. The share card and the shortcut door keep the
ink outline, and the notification keeps its one-color silhouette, because
those grounds ask for ink and not for a lit page. The reading is untouched.

**The numbering.** The name is the reader's number and the code is Play's,
which never goes back. 1.0 was the first public release, on 251, and the line
goes 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9, 2.0, 2.1, 2.2, 2.3, and on,
up one tenth within the major line.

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
December 2026, and every one of those copies is already gone.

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

**What changed in 1.8.** A reader going from surah to surah tapped Play and
then Download every time, because a surah whose audio was not on the device was
offered rather than fetched. Play is now the word: the timings and the surah's
audio come at once, on whatever network the phone is on, under the pill's one
line with the surah, the size, and the percent, and the X stops the download
itself. The listening panel used to close when the ayah changed, the surah
changed, or the recitation ended, so a slow reader had a few seconds to choose
a reciter or a pace; it now stays until it is answered or put away, and after
the last ayah the pill stays as its anchor. The carry-on into the next surah
still asks on mobile data, because nobody tapped.

**What changed in 1.7.** The store's eight frames were drawn again around the
app's two differences: the recitation that follows every word, and the word
sheet that explains it. They stand second and third, ahead of search, tafsir,
tajweed, the night page, and the share card. Every card is 9:16, the app fills
most of the card, the system bar is dropped at paint time, and the 10 inch set
is a portrait capture. The app itself did not move: the same Quran text, both
translations, both tafsirs, the recitations, the word lists, and the content
database.

**What changed in 1.6.** The app carries the King Fahd Complex's permission of
3 December 2026. The QPC Hafs text and the Hafs font are used unmodified and
credited to the Complex, and neither is sold or used commercially. The About
page's content terms and the font credit name the Complex, the font's version,
and the no-sale condition. The README and the store listing state the same
terms, and the app is free, with no ads, purchases, accounts, or donations.
Only the SIL Open Font License text ships with the six open faces; the
correspondence and the rights register stay in the repository, and the build
now refuses a Hafs font that is not the official 2.2 file.

**What changed in 1.1.** The app icon and the store's feature graphic wear the
cover's palette, and the mark stands one step larger on the store and legacy
tiles. The drawing's outline did not move: every path the launcher, the store
icon, and the share card carry is the one they carried. Text, translations,
tafsirs, recitations, and the content database are unchanged.

**What changed in 1.0.** The version starts here. This is the first public
release: the app is the one 24.8 shipped, and the numbering begins the public
line, 1.0, then 1.1, 1.2, and on. Every version before 1.0 was the private
pre-release line. The Quran text, translations, tafsirs, recitations, and
content database are unchanged.

**What changed in 24.8.** The Bangla interface is audited end to end, its
six wrong or unclear sentences are set right, the word তাফসীর is spelled one way
everywhere, and the store set is captured again at all three form factors.

**What changed in 24.7.** The Book's own map is a release gate, the player's
two shared-state races are closed, the reading's face is kept with the reason
recorded beside it, and the minified build is measured against the unminified
one.

**What changed in 24.6.** The launch reads its choices once and asks the Book
for one juz, search opens on Android 7, the chooser names the whole voice and
its style, and the first word's wash begins with the voice.

**What changed in 24.4.** Search is a page instead of a pass: forty rows read
on demand, every match reachable, a count that is the answer's, a 40 ms
pause, cancellation that reaches SQLite, and indexes rebuilt for Unicode
punctuation, readable tafsir prose, and a vocabulary made at build time.

**What changed in 24.3.** The store's feature graphic is the cover drawn from
the content database: the app's lapis field, its mark and name, one gold rule,
and 96:1 with its translation and its reference, every mark inside the band
Google keeps, with the old crop of the ten inch capture gone from the
generator.

**What changed in 22.7.** The page follows the reciter by measured time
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

**What changed in 22.6.** The app offers two recitation voices, Husary and
Minshawi (owner decision, 22.6). Alafasy and Abdul Basit are retired: their
catalog rows, shipped timing packs, database rows, voice edges, source pins,
published manifest entries, About page credits, and tests are gone, and the
core pack moves to version 8, whose recitation map names the two voices the
catalog offers. The word pronunciation pack is unchanged. The Quran text,
both translations, both tafsirs, and the word lists are unchanged.

**What changed in 22.5.** Search says what the reader meant (owner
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

**What changed in 22.4.** The store set is the app's own face (owner
decision, 22.4). The eight screenshots Play shows are cards now: each is a
real capture from the screenshot test, whole and unedited, laid on the app's
own paper inside an outline drawn in its ink, under one line set in the app's
Literata with the app's Inter beneath it. The card's gold rule is the feature
graphic's, so the icon, the graphic, and the cards read as one face.
`./gradlew :tools:run --args="storecards"` composes all three sets from the
captures committed under `play-store/frames/`, and `storecards --check` is a
release gate: it compares the pictures the command would draw with the ones
the repository holds, at a tolerance wide enough for a platform's own font
rasterizer and narrow enough that one changed word fails. The app itself is
unchanged, and the accessibility classes were not owed: the diff touches
`tools/`, `play-store/`, and the records, and no path the trigger names.

## Corrections and contributions

Please say so; it is far more use as an issue than as a review. Open a
[content correction](https://github.com/muntasimulhaque/quran/issues/new) with
the reference (`2:255`), what the app shows, and what it should say. From inside
the app, About, then Send feedback, opens an email instead.

Pull requests are welcome. A change to the reading must keep the gates above
green and is checked against the decisions in the KDoc. Content is never edited
by hand: it changes through `tools/`, with its source, version, checksum, and
license recorded.

## License

**The code is MIT**: see [LICENSE](LICENSE). Take it, build on it, ship it.

**The content is not ours to license.** Every dataset in `content/` belongs to
the source that published it, under the terms that source states, and those
terms are recorded per dataset in [`content/manifest.json`](content/manifest.json)
and shown in the app's About page. Nothing in the MIT grant covers the Quran
text, the translations, the tafsir, the recitations, or the word lists.

**The typefaces** are the SIL Open Font License 1.1 for six of them, and the
King Fahd Glorious Quran Printing Complex's own terms for the Hafs face. The
Complex's permission of 3 December 2026 covers the QPC Hafs text and the Hafs
font: both are used unmodified and credited to the Complex, and neither is sold
or used commercially. See [licenses/](licenses/).

**The KFGQPC content is non-commercial.** The permission forbids any commercial
purpose or financial income. A fork that sells the app must remove the QPC Hafs
text and the Hafs font or obtain separate permission from the Complex. The MIT
grant covers the code and nothing else.
