package io.github.muntasimulhaque.quran.ui

import android.app.Application
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.muntasimulhaque.quran.core.Arabic
import io.github.muntasimulhaque.quran.core.EndOfAudio
import io.github.muntasimulhaque.quran.core.PageMark
import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.ShareText
import io.github.muntasimulhaque.quran.core.localizedDigits
import io.github.muntasimulhaque.quran.data.Ayah
import io.github.muntasimulhaque.quran.data.AppTheme
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.ContentPack
import io.github.muntasimulhaque.quran.data.LastReadStore
import io.github.muntasimulhaque.quran.data.LanguagePreference
import io.github.muntasimulhaque.quran.data.LAST_MINUTE_OF_DAY
import io.github.muntasimulhaque.quran.data.PackType
import io.github.muntasimulhaque.quran.data.ReadPlace
import io.github.muntasimulhaque.quran.data.Recitation
import io.github.muntasimulhaque.quran.data.RecitedWord
import io.github.muntasimulhaque.quran.data.SavedAyah
import io.github.muntasimulhaque.quran.data.SavedStore
import io.github.muntasimulhaque.quran.data.SettingsStore
import io.github.muntasimulhaque.quran.data.ReadingRow
import io.github.muntasimulhaque.quran.data.Surah
import io.github.muntasimulhaque.quran.data.TextSize
import io.github.muntasimulhaque.quran.data.TypeRole
import io.github.muntasimulhaque.quran.data.UiLanguage
import io.github.muntasimulhaque.quran.data.WordAudioState
import io.github.muntasimulhaque.quran.data.WordAudioStore
import io.github.muntasimulhaque.quran.data.WordVoice
import io.github.muntasimulhaque.quran.data.forLanguage
import io.github.muntasimulhaque.quran.data.leadingWith
import io.github.muntasimulhaque.quran.data.withLanguage
import io.github.muntasimulhaque.quran.R
import io.github.muntasimulhaque.quran.daily.DailyAyahScheduler
import io.github.muntasimulhaque.quran.playback.PlaybackController
import io.github.muntasimulhaque.quran.playback.ListenFetch
import io.github.muntasimulhaque.quran.playback.ListenOption
import io.github.muntasimulhaque.quran.playback.PlaybackUiState
import io.github.muntasimulhaque.quran.playback.reciterTarget
import io.github.muntasimulhaque.quran.ui.playback.PillMenu
import io.github.muntasimulhaque.quran.uikit.R as UiKitR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * One sentence the reading owes the reader. A save or a removal changes a
 * mark or a row, so it is announced to a screen reader and not drawn again;
 * a note, a failure, or an unavailable share has no visible mark of its own,
 * so it is a Snackbar (owner decision, 13.8).
 */
data class ReaderMessage(
    val text: Int,
    val announceOnly: Boolean = false,
    /** The action a Snackbar offers beside the sentence, if any. */
    val action: Int? = null,
    /** What the action does; null when there is no action. */
    val onAction: (() -> Unit)? = null,
)

/**
 * Holds the reader's place, their choices, and the content they read.
 *
 * The place is one ayah: the reading derives its scroll position from it.
 *
 * **Stable, and it has to stay stable.** The reading hands this object to
 * every ayah's callbacks, and Compose may only remember a lambda that
 * captures stable values: without this, every callback the screen builds is a
 * new object on each rebuild, and a rebuild of the screen for any reason
 * rebuilds every ayah on the glass (owner decision, 19.8). The promise the
 * annotation makes is that every property a composition reads is Compose
 * state. `settings`, the library's own fields, `wordVoice`, `pillReciters`,
 * `listenFetch`, `pillMenu`, `heardPlace`, and `startAtSurahOpening` are all
 * `mutableStateOf`. A plain
 * `var` added here and read from a composable would be read once and never
 * again, so a value a surface draws belongs in state.
 */
@Stable
class ReaderViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application)
    private val languagePreference = LanguagePreference(application)
    private val savedStore = SavedStore(application)
    private val lastReadStore = LastReadStore(application)
    private val wordAudioStore = WordAudioStore(application)
    private val playback = PlaybackController(application, viewModelScope, wordAudio = wordAudioStore)
    private val wordAudio = WordAudioDownloads(
        context = application,
        scope = viewModelScope,
        store = wordAudioStore,
        onInstalled = { surah -> onWordAudioInstalled(surah) },
    )

    /**
     * What the reader is told after an act with no visible result of its own.
     * A save, a note, and a removal each change a mark or a list, but a
     * screen reader needs the sentence, and a sighted reader who looked away
     * needs the Snackbar; a failure that used to be a Toast is a Snackbar too
     * (owner decision, 13.8).
     */
    private val _messages = MutableSharedFlow<ReaderMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<ReaderMessage> = _messages.asSharedFlow()

    /**
     * The reader's library, in its own file: the open content database, the
     * packs on the device, and the downloads that put them there. The reader's
     * choices are the view model's, and the library tells it when a pack
     * arrives or leaves through the callbacks below (owner decision, 6.6).
     */
    private val library = ContentLibrary(
        application = application,
        scope = viewModelScope,
        settingsStore = settingsStore,
        settings = { settings },
        onInstalled = { pack, select -> onPackInstalled(pack, select) },
        onOpened = { opening -> onLibraryOpened(opening) },
        onReopened = { database -> onLibraryReopened(database) },
        onRemoved = { pack, fallback -> onPackRemoved(pack, fallback) },
    )

    /**
     * The reader's choices, seeded from the synchronous mirror the store
     * keeps of the page and its switch: the first frame is composed on the
     * page the reader last chose, and everything else waits for the store's
     * own read in the init below. A plain default would paint a Night
     * reader a frame or two of Paper before the stored page landed.
     */
    var settings by mutableStateOf(settingsStore.snapshot())
        private set
    val surahs: List<Surah> get() = library.surahs
    val packs: List<ContentPack> get() = library.packs
    val recitations: List<Recitation> get() = library.recitations
    val ready: Boolean get() = library.ready

    /** True when the content itself could not be opened on this device. */
    val failure: Boolean get() = library.failure

    /** True when the content failed because the phone is out of space. */
    val failureStorage: Boolean get() = library.failureStorage

    /**
     * The juz of the reader's place, for the bar.
     *
     * It used to be an array of every ayah's juz, built when the library
     * opened from the thirty boundaries. That query is a GROUP BY over the
     * whole ayah table, whose rows carry the Arabic, its search column, and
     * its tajweed code: nine megabytes read before the first frame could be
     * drawn, and the reader only ever sees one juz, the one their place is
     * in. The label is now one rowid lookup, asked once when the library
     * opens and once whenever the place moves (owner decision, 24.6). A
     * scroll moves the place and the label in one breath, because the label
     * follows [settings], the one value the place is written to.
     */
    private var juzOf by mutableStateOf(1)

    val juz: Int get() = juzOf

    val content: ContentDatabase? get() = library.database
    val saved: StateFlow<List<SavedAyah>> = savedStore.saved

    /** Where the reader has been reading, one row per reading, newest first. */
    val lastRead: StateFlow<List<ReadPlace>> = lastReadStore.places
    val playbackState: StateFlow<PlaybackUiState> = playback.state
    val wordAudioState: StateFlow<WordAudioState> = wordAudio.state

    /**
     * What the word sheet says about the word's voice, set by the tap on its
     * speaker. Ready is the rest: a word whose file is here sounds, and the
     * sheet says nothing about it before the tap.
     */
    var wordVoice by mutableStateOf(WordVoice.Ready)
        private set

    /** The word a tap asked for, waiting for its surah's pack to arrive. */
    private var pendingWord: PendingWord? = null

    /**
     * The word the reciter is on at this moment, and the wait to the next
     * moment it can change. The reading sleeps to that wait instead of
     * polling, so the wash is on time at any pace and the page is idle
     * between words (owner decision, 16.3).
     */
    fun playedWordNow(): RecitedWord? = playback.heardWordNow()

    fun millisToNextWord(): Long? = playback.millisToNextWord()

    /**
     * Tells the player whether the reading that draws the wash is on the
     * glass. The shell knows when the window is visible; the player owns the
     * tick and its checkpoint (owner decision, 10.2).
     */
    fun setWordTracking(visible: Boolean) = playback.setWordTracking(visible)

    val translationPacks: List<ContentPack> get() = packs.filter { it.type == PackType.Translation }
    val tafsirPacks: List<ContentPack> get() = packs.filter { it.type == PackType.Tafsir }

    /**
     * The translations the reader turned on and has on the device, the chosen
     * language's first. More than one may be on, and each is drawn in its own
     * column under the ayah; the first is the one share and the Font size
     * sample read.
     *
     * The order is the reader's language and not the catalog's: the catalog
     * sorts by pack name, so Al-Bayan stood above Saheeh under an English
     * interface and the sample, which draws the first line, previewed Bangla
     * (owner report, 15.3).
     */
    val enabledTranslationPacks: List<ContentPack>
        get() = translationPacks
            .filter { it.installed && it.id in settings.translationPacks }
            .leadingWith(readingLanguage)
            // A page holds four columns, and the language's own leads the
            // four; the rest of the shelf keeps its files and its rows
            // (owner decision, 20.5).
            .take(io.github.muntasimulhaque.quran.core.Attachments.COLUMNS)

    val enabledTafsirPacks: List<ContentPack>
        get() = tafsirPacks.filter { it.id in settings.tafsirPacks && it.installed }

    /**
     * The language the reader chose, which is the language the reading reads
     * and the language search reads. The translation, the tafsir, the word
     * meanings, and the surah introductions all follow it, and nothing falls
     * back to another language: a Bangla reader is never handed an English
     * column, an English meaning, or an English introduction because the
     * Bangla content has not arrived yet (owner decision, 6.6). An
     * install that has not been seeded yet answers English, which is the
     * fallback; a fresh open writes the phone's language before the reading
     * is shown.
     */
    val readingLanguage: String
        get() = settings.readingLanguage

    /**
     * The translations search reads: the reader's own on switches, narrowed to
     * the language they chose. A reader who reads in Bangla searches Bangla
     * only, even when they added an English column by hand, because one search
     * field over two languages answers in two voices and the reader asked for
     * one (owner decision, 6.5).
     */
    val searchTranslationPacks: List<ContentPack>
        get() = enabledTranslationPacks.forLanguage(readingLanguage)

    /**
     * The tafsirs search reads: the reader's own packs, narrowed to the
     * language they chose.
     *
     * The packs are the whole of the choice: a tafsir is drawn only where the
     * reader asks for it, from the ayah pill's Tafsir mark, so search has no
     * master switch to follow and reads exactly what the pill would open. The
     * filter row's Tafsir chip follows the same list
     * (owner decision, 12.5).
     */
    val searchTafsirPacks: List<ContentPack>
        get() = enabledTafsirPacks.forLanguage(readingLanguage)

    /** The pack on its way in, owned by the library. */
    val packSetup: ContentLibrary.PackSetup? get() = library.packSetup

    /**
     * The reading's rows, built and kept beside the reader's own state. The
     * cache carries the two caches and the library generation they were read
     * under, so anything that shapes a row clears it in one call:
     * [clearRowCache]. A row cached under one language and read back under
     * another put the Bangla translation in an English Font size sample (owner
     * report, 4.4).
     */
    private val rowsCache = ReadingRowsCache(
        database = { library.database },
        translationPacks = { enabledTranslationPacks },
        language = { readingLanguage },
    )

    /**
     * The reciters the pill's chooser offers, each with what it would still
     * need for the surah the reader is hearing. It is the one list the
     * playing pill's panel carries, read once per surah and per reciter
     * rather than per tap: a menu that did its reading as it opened would
     * show the reader an empty list for a frame.
     *
     * This and the ayah below are declared here, with the rest of the state,
     * and not further down where they were written first, because the
     * collector in `init` reads them. `viewModelScope` runs on the main
     * dispatcher immediately, so that collector's first read happens while
     * the view model is still being built, and a property declared after
     * `init` has no backing value yet: reading one is a crash, not a
     * default. The 3.6 capture run found it on all three legs at once.
     */
    var pillReciters by mutableStateOf<List<ListenOption>>(emptyList())
        private set

    /**
     * The ayah the pill is about: the one the reader last asked to hear.
     * The player knows the ayah it is on, but not the one it was asked for
     * while a package is on its way, and that is the one a reciter chosen
     * now has to be asked about.
     */
    private var listenTarget by mutableIntStateOf(0)

    /**
     * The last place the recitation was heard, kept for the pill to wear
     * while its panel stands open after the sound has stopped. The player
     * clears its own state when a recitation ends, and the panel that
     * outlives it still needs a pill to hang from that says where it was
     * (owner decision, 1.8).
     */
    var heardPlace by mutableStateOf<HeardPlace?>(null)
        private set

    /** The place the pill wears when the player's own state is empty. */
    data class HeardPlace(val name: String?, val reference: String?, val ayah: Int?)

    /**
     * What the pill's chooser offers, read for one surah and one reciter. A
     * surah or a reciter the app cannot name is the same answer as a surah
     * with no package published for anyone: nothing to offer, and an empty
     * menu rather than a menu of dead rows.
     */
    private suspend fun readPillReciters(scope: PillScope) {
        // The recitation is asked before the surah is looked up, so the very
        // first reading, which happens while the library is still opening and
        // the surah index is still empty, stops here rather than caching an
        // empty surah map that the library is about to replace.
        if (scope.recitation == null) {
            pillReciters = emptyList()
            return
        }
        val surah = scope.surah ?: surahOf(listenTarget)?.number
        if (surah == null) {
            pillReciters = emptyList()
            return
        }
        pillReciters = listenOptions(surah)
    }

    /** The one reading the chooser's numbers belong to: who, and which surah. */
    private data class PillScope(val recitation: String?, val surah: Int?)

    init {
        // The library opens first: everything the reader is shown comes out
        // of it, and the frame before it is ready is the app's own paper.
        library.open()
        viewModelScope.launch { savedStore.load() }
        viewModelScope.launch { lastReadStore.load() }
        // Settings are read once while the library opens. After that the view
        // model owns them: it writes every change and keeps the in-memory copy
        // in step, so a late echo of an earlier write can never reach back and
        // move the reader's place.
        viewModelScope.launch {
            settingsStore.settings.collect { next ->
                if (library.database == null) settings = next
            }
        }
        // The bar's juz follows the place: one rowid lookup per move, and
        // never the thirty boundaries at launch (owner decision, 24.6). The
        // answer is kept only if the place and the library it was read from
        // are still the ones the reader is on.
        viewModelScope.launch {
            snapshotFlow { settings.ayah }
                .distinctUntilChanged()
                .collect { ayah ->
                    val database = library.database ?: return@collect
                    val juz = withContext(Dispatchers.IO) { database.juzOf(ayah) }
                    if (library.database === database && settings.ayah == ayah) juzOf = juz
                }
        }
        // The reader follows the recitation when they asked to.
        viewModelScope.launch {
            playback.state
                .map { Triple(it.ayahNumber, it.isPlaying, settings.followReciter) }
                .distinctUntilChanged()
                .collect { (ayahNumber, playing, follow) ->
                    if (!playing || ayahNumber == null || library.database == null || !follow) return@collect
                    // Following the reciter is an arrival the app made, so the
                    // place moves to the ayah being heard and the reading lands
                    // on its own top. A repeat of the place the reader is
                    // already on is not a second write.
                    if (settings.ayah != ayahNumber) {
                        settingsStore.setAyah(ayahNumber)
                        settings = settings.copy(ayah = ayahNumber)
                    }
                }
        }
        // The pill's chooser names every reciter with that reciter's price for
        // the surah under the reader's finger, so the list is read again
        // when the surah or the reciter changes and never on a player event:
        // a directory listing on that cadence would be a listing the reader
        // never asked for.
        viewModelScope.launch {
            playback.state
                .map { PillScope(it.recitation, it.surah ?: it.pendingDownloadSurah) }
                .distinctUntilChanged()
                .collect { scope -> readPillReciters(scope) }
        }
        // The last place the recitation was heard is kept for the pill to
        // wear while its panel stands open after the sound has stopped
        // (owner decision, 1.8).
        viewModelScope.launch {
            playback.state
                .filter { it.ayahNumber != null }
                .map { HeardPlace(it.placeName, it.reference, it.ayahInSurah) }
                .distinctUntilChanged()
                .collect { heardPlace = it }
        }
    }

    /**
     * The library is open: the player attaches to it, the reader's settings
     * are taken from the one read, and the Book's index is built.
     */
    private suspend fun onLibraryOpened(opening: ContentLibrary.Opening) {
        playback.attach(opening.database)
        settings = opening.settings
        // The reader's pace and their answer to what happens at the end of
        // the audio are theirs from the last session, and the player must be
        // told before the first ayah.
        playback.setSpeed(opening.settings.playbackSpeed)
        playback.setEndOfAudio(opening.settings.endOfAudio)
        indexSurahs(opening.surahs)
        val openingAyah = opening.settings.ayah
        juzOf = withContext(Dispatchers.IO) { opening.database.juzOf(openingAyah) }
        activePlaceId = lastReadStore.record(openingAyah, surahOf(openingAyah)?.number ?: 1)
        wordAudio.setEnabled(opening.settings.wordByWord)
        wordAudio.onSurah(surahOf(openingAyah)?.number ?: 1)
    }

    /** The library turned over: the player attaches to the new one. */
    private fun onLibraryReopened(database: ContentDatabase) {
        playback.attach(database)
        // The surah names may have changed with the interface language, so
        // the by-number index is rebuilt from the fresh list on its next
        // read (owner decision, 8.2).
        surahIndexByNumber = null
        clearRowCache()
        wordAudio.onSurah(surahOf(settings.ayah)?.number ?: 1)
    }

    /**
     * Adding a pack is also choosing it, but only when the reader asked for
     * it in this act (owner decision, 14.8). [select] is that ask: a
     * tap on Add, or the word list's own switch. A pack the queue fetched
     * because a former language asked for it, or because a chosen pack's file
     * went missing, is installed and left alone: an arrival is not a choice,
     * so a download can never change the page by itself
     * (owner report, 14.8).
     */
    private fun onPackInstalled(pack: ContentPack, select: Boolean) {
        if (!select) return
        when (pack.type) {
            PackType.Translation -> if (pack.id !in settings.translationPacks) {
                toggleTranslationPack(pack.id)
            }
            PackType.Tafsir -> if (pack.id !in settings.tafsirPacks) toggleTafsirPack(pack.id)
            PackType.Recitation ->
                selectRecitation(pack.id.removePrefix(ContentDatabase.RECITER_PREFIX))
            PackType.Words -> {
                if (!settings.wordByWord) {
                    settings = settings.copy(wordByWord = true)
                    viewModelScope.launch { settingsStore.setWordByWord(true) }
                }
                wordAudio.setEnabled(true)
            }
            else -> Unit
        }
    }

    /**
     * A pack left the device. The reader's own choices that pointed at it go
     * with it, and a removed reciter never stays the default: the library
     * names the fallback, and the choice is written down before the library
     * closes over the new packs.
     */
    private fun onPackRemoved(pack: ContentPack, fallbackReciter: String?) {
        if (pack.id in settings.translationPacks) {
            setTranslationPacks(settings.translationPacks - pack.id)
        }
        if (pack.id in settings.tafsirPacks) toggleTafsirPack(pack.id)
        if (pack.type == PackType.Words) {
            wordAudio.setEnabled(false)
            if (settings.wordByWord) {
                settings = settings.copy(wordByWord = false)
                clearRowCache()
                viewModelScope.launch {
                    settingsStore.setWordByWord(false)
                    settingsStore.removePendingPacks(setOf(ContentDatabase.WORD_ROOT_PACK))
                }
            }
        }
        if (fallbackReciter != null) {
            settings = settings.copy(recitation = fallbackReciter)
            // The voice the page was measured under is gone, so the rows are
            // read again under the one that replaced it (owner decision,
            // 17.7).
            clearRowCache()
            viewModelScope.launch { settingsStore.setRecitation(fallbackReciter) }
        }
    }

    /** After the content could not be opened, this tries again from the start. */
    fun retryOpen() {
        library.retry()
    }

    private fun indexSurahs(index: List<Surah>) {
        val byAyah = IntArray(TOTAL_AYAHS + 1)
        val firstAyah = IntArray(115)
        var next = 1
        for (surah in index) {
            firstAyah[surah.number] = next
            val end = (next + surah.versesCount).coerceAtMost(TOTAL_AYAHS + 1)
            for (number in next until end) byAyah[number] = surah.number
            next = end
        }
        surahAt = byAyah
        firstAyahOf = firstAyah
        surahIndexByNumber = null
    }

    private var surahAt: IntArray = IntArray(0)
    private var firstAyahOf: IntArray = IntArray(0)

    /**
     * The surah of an ayah, from the index already in memory. One array read,
     * and never a disk lookup.
     */
    fun surahOf(ayah: Int): Surah? {
        val clamped = ayah.coerceIn(1, TOTAL_AYAHS)
        val number = surahAt.getOrNull(clamped) ?: 0
        return surahByNumber[number]
    }

    /**
     * The surah and the ayah inside it for a running number, from the index the
     * library already built. It is a list's first frame: the database's own
     * labels arrive on a worker, and a row drawn before them must not call the
     * running number an ayah of its surah (owner report, 19.6).
     */
    fun ayahPlace(number: Int): Pair<Surah, Int>? {
        val surah = surahOf(number) ?: return null
        val first = firstAyahOf.getOrNull(surah.number)?.takeIf { it > 0 } ?: return null
        val inside = number - first + 1
        if (inside !in 1..surah.versesCount) return null
        return surah to inside
    }

    private val surahByNumber: Map<Int, Surah>
        get() = surahIndexByNumber ?: surahs.associateBy { it.number }.also { surahIndexByNumber = it }

    private var surahIndexByNumber: Map<Int, Surah>? = null

    /**
     * The reader scrolled the reading and stopped: the ayah at the head of the
     * reading is the place.
     *
     * The place used to carry a pixel depth inside the ayah; [AppSettings.ayah]
     * records why it does not any more (owner decision, 13.1). A settle
     * that lands on the ayah already written is not a second write, so a still
     * thumb costs the store nothing.
     */
    fun onReadingSettled(ayah: Int) {
        if (settings.ayah == ayah) return
        settings = settings.copy(ayah = ayah)
        viewModelScope.launch { settingsStore.setAyah(ayah) }
        notePlace(ayah)
        wordAudio.onSurah(surahOf(ayah)?.number ?: 1)
    }

    /**
     * The reader opened a word's sheet: the one gesture the words' aid asks
     * for, and the answer to the sentence the surah head stood there to teach.
     *
     * The sentence is the head's and the store's, not the page's, because a
     * reader who never returns to that surah must not meet it again: the
     * reading says it once, on the first surah opened with the words on the
     * device, and this write is what takes it away for good (owner decision,
     * 23.9). Nothing is said back: the sheet arriving under the finger is the
     * answer the reader asked for.
     */
    fun markWordHoldTaught() {
        if (settings.wordHoldTaught) return
        settings = settings.copy(wordHoldTaught = true)
        viewModelScope.launch { settingsStore.setWordHoldTaught(true) }
    }

    /**
     * Notes that the reader has opened an ayah's door, so the sentence that
     * said what the number opens leaves the reading for good (owner decision,
     * 2.2). Nothing is said back: the menu arriving under the number is the
     * answer the reader asked for.
     */
    fun markDoorTaught() {
        if (settings.doorTaught) return
        settings = settings.copy(doorTaught = true)
        viewModelScope.launch { settingsStore.setDoorTaught(true) }
    }

    /**
     * Notes that the reader rested on this ayah. A scroll writes many of
     * these in a row, so only the last one inside a short window is kept: the
     * list is readings the reader moved through, not a log of every ayah
     * their finger crossed. The reading stays one row: the ayah joins the
     * reading the reader is in and moves it, wherever the scroll carried
     * them, even a fling across the surah.
     */
    private fun notePlace(ayah: Int) {
        placeJob?.cancel()
        placeJob = viewModelScope.launch {
            delay(PLACE_SETTLE_MS)
            val surah = surahOf(ayah)?.number ?: return@launch
            activePlaceId = lastReadStore.extend(ayah, surah, activePlaceId)
        }
    }

    /** The reading the reader is in, for the next settle to extend. */
    private var activePlaceId: Long? = null

    private var placeJob: Job? = null

    /**
     * The ayah, its translation, and its reference, for the share text. The
     * shape and the direction mark are `core/ShareText`, where the reason for
     * the mark lives and its test pins it. The Arabic is the portable form:
     * the message leaves the app for another font, which cannot be assumed to
     * draw the print's encoding (owner decision, 10.6). The
     * share card's image still draws the print itself.
     */
    suspend fun ayahShareText(ayah: Ayah): String {
        val translation = withContext(Dispatchers.IO) {
            readingRow(ayah.number)?.translations?.firstOrNull()?.text?.text
        }
        val surahName = library.surahs.firstOrNull { it.number == ayah.surah }?.nameSimple
            ?: getApplication<Application>().getString(R.string.surah_fallback_name, ayah.surah)
        return ShareText.ayah(
            arabic = Arabic.portableText(ayah.text),
            translation = translation
                ?.takeIf { it.isNotBlank() }
                ?.let { RichText.plain(it) },
            reference = localizedDigits(
                "$surahName ${ayah.surah}:${ayah.ayah}",
                Locale.forLanguageTag(readingLanguage),
            ),
        )
    }

    fun jumpToAyah(ayah: Int) {
        if (library.database == null) return
        val clamped = ayah.coerceIn(1, 6236)
        val surah = surahOf(clamped)?.number
        // A settle still in its window belongs to the reading before the
        // jump; it must not land on the reading this jump is about to select.
        placeJob?.cancel()
        leaveSurah(surah)
        // A jump lands on the ayah's own top. The place is the ayah alone, so
        // there is no depth to carry across.
        settings = settings.copy(ayah = clamped)
        wordAudio.onSurah(surah ?: 1)
        viewModelScope.launch {
            settingsStore.setAyah(clamped)
            if (surah != null) activePlaceId = lastReadStore.record(clamped, surah)
        }
    }

    /**
     * Opens one ayah for reading. A tap on the daily reminder asks for a verse
     * to read, and the place is written down the same way any other jump writes
     * it (owner decision, 2.1).
     */
    fun jumpToAyahInReading(ayah: Int) {
        jumpToAyah(ayah.coerceIn(1, 6236))
    }

    /**
     * Opens one ayah named as a reference, from a link or a shortcut. The
     * reference speaks the reader's own numbers; the running number the
     * reading uses is the surah's first ayah plus the one inside it.
     */
    fun jumpToReference(surah: Int, ayah: Int) {
        val count = if (surah in 1..TOTAL_SURAHS) surahByNumber[surah]?.versesCount else null
        if (count == null || ayah < 1 || ayah > count) {
            // A link or a typed reference the Book does not contain is said,
            // not silently dropped. The reading stays where it is (owner
            // decision, 19.7).
            _messages.tryEmit(ReaderMessage(R.string.reference_not_found))
            return
        }
        val first = firstAyahOf.getOrNull(surah)?.takeIf { it > 0 }
        if (first == null) {
            _messages.tryEmit(ReaderMessage(R.string.reference_not_found))
            return
        }
        jumpToAyah(first + ayah - 1)
    }

    /** The reader's Retry after a failed playback, on the same ayah. */
    fun retryPlayback() = playback.retryPlayback()

    /**
     * A recitation's fetch belongs to the surah it was asked for. Moving to
     * another surah takes it away: a request for one surah's audio must never
     * sit over a different surah, waiting for a tap that no longer means what
     * its own text said. The surah is read from the in-memory index, so a
     * page turn pays nothing for the check.
     */
    private fun leaveSurah(surah: Int?) {
        if (surah == null) return
        listenFetch?.takeIf { it.surah != surah }?.let { cancelListen() }
        playback.state.value.pendingDownloadSurah?.takeIf { it != surah }?.let {
            playback.cancelDownload()
        }
    }

    fun jumpToSurah(surah: Int) {
        val first = library.database?.firstAyahOfSurah(surah) ?: return
        // Moving to a surah by its name or by the end-of-surah door lands on
        // its opening, not on the first ayah with the basmalah hidden above
        // the fold. The place written is still the first ayah.
        startAtSurahOpening = surah
        jumpToAyah(first)
    }

    /**
     * The surah whose opening item the reading should land on, once.
     * Browse asks for the top of a surah and the list answers by scrolling to
     * the surah's opening; the request is then cleared, so neither a later
     * place change nor a recomposition is pulled up with it.
     */
    var startAtSurahOpening by mutableStateOf<Int?>(null)
        private set

    /**
     * Opens a surah from Browse. A reader who has a place in that surah lands
     * on the place; a reader who does not lands on the top of the surah, its
     * opening item. The first ayah is still the place written down, so the next
     * launch returns there.
     */
    fun openSurah(surah: Int) {
        val database = library.database ?: return
        val place = lastRead.value.firstOrNull { surahOf(it.ayahNumber)?.number == surah }
        if (place != null) {
            jumpToAyah(place.ayahNumber)
            return
        }
        startAtSurahOpening = surah
        jumpToAyah(database.firstAyahOfSurah(surah) ?: return)
    }

    /**
     * The top of the surah the reader is in: its opening, which is where a
     * reader flips to when they want the beginning of a surah rather than the
     * place they had got to in it. It is the same landing [openSurah] gives a
     * surah the reader has never been in, and it never carries them back down
     * to a remembered place first.
     */
    fun jumpToSurahOpening(ayah: Int) {
        val database = library.database ?: return
        val surah = surahOf(ayah)?.number ?: return
        startAtSurahOpening = surah
        jumpToAyah(database.firstAyahOfSurah(surah) ?: return)
    }

    /** The reading has landed on the surah's opening; the request is done. */
    fun consumeSurahOpening(surah: Int) {
        if (startAtSurahOpening == surah) startAtSurahOpening = null
    }

    fun setTheme(theme: AppTheme) {
        settings = settings.copy(theme = theme)
        viewModelScope.launch { settingsStore.setTheme(theme) }
    }

    /** One kind of text changes size; nothing else moves with it. */
    fun setTypeSize(role: TypeRole, step: Float) {
        val value = TextSize.step(step)
        settings = when (role) {
            TypeRole.Arabic -> settings.copy(arabicSize = value)
            TypeRole.Translation -> settings.copy(translationSize = value)
            TypeRole.Tafsir -> settings.copy(tafsirSize = value)
        }
        viewModelScope.launch { settingsStore.setTypeSize(role, value) }
    }

    fun setFollowReciter(follow: Boolean) {
        settings = settings.copy(followReciter = follow)
        viewModelScope.launch { settingsStore.setFollowReciter(follow) }
    }

    /** The reader's pace for the recitation; it is remembered and applied. */
    fun setPlaybackSpeed(speed: Float) {
        settings = settings.copy(playbackSpeed = speed)
        playback.setSpeed(speed)
        viewModelScope.launch { settingsStore.setPlaybackSpeed(speed) }
    }

    /**
     * What happens at the end of the audio: the ayah again, the surah again,
     * or the next surah.
     *
     * One setter for all three, because they are one answer and the plan behind
     * them keeps at most one on (owner decision, 3.4). Turning one on leaves
     * the other two off, so a reader can never be waiting for a surah that a
     * repeating one will never end. The continuation is the reader's word for
     * the packages that follow, and it still announces itself on the pill with
     * its size and a cancel (owner decision, 3.4).
     */
    fun setEndOfAudio(choice: EndOfAudio) {
        settings = settings.copy(endOfAudio = choice)
        playback.setEndOfAudio(choice)
        viewModelScope.launch { settingsStore.setEndOfAudio(choice) }
    }

    /** The reading keeps the reader's chosen translation; this only shows or hides it. */
    fun setShowTranslation(show: Boolean) {
        settings = settings.copy(showTranslation = show)
        viewModelScope.launch { settingsStore.setShowTranslation(show) }
    }

    /** The reading draws the QPC tajweed colors until the reader says otherwise. */
    fun setTajweed(tajweed: Boolean) {
        settings = settings.copy(tajweed = tajweed)
        viewModelScope.launch { settingsStore.setTajweed(tajweed) }
    }

    /**
     * The daily reminder, held or cleared where it is chosen. Turning it on
     * also asks for the notification permission, because a switch that
     * cannot speak is not a working switch; the schedule itself is set on
     * the reminder's own worker, so the main thread never waits on it.
     */
    fun setDailyAyah(enabled: Boolean, onPermission: () -> Unit) {
        if (enabled) onPermission()
        // Setting the reminder is the reader's answer to the one-time offer,
        // whether they turned it on or off here; the card must not return after
        // it (owner report, 19.6).
        settings = settings.copy(dailyAyah = enabled, reminderAnswered = true)
        viewModelScope.launch {
            settingsStore.setDailyAyah(enabled)
            withContext(Dispatchers.IO) {
                DailyAyahScheduler.apply(
                    getApplication(),
                    enabled = enabled,
                    minuteOfDay = settings.dailyAyahMinute,
                )
            }
        }
    }

    /**
     * Not now, the reader's answer to the offer standing at one surah's
     * end: the ask moves off that boundary and stands at the end of the
     * next surah the reader finishes, wherever that is. The second Not
     * now is the final answer, so the offer never returns after it
     * (owner decision, 21.9).
     */
    fun answerReminderNotNow(surah: Int) {
        if (settings.reminderAnswered) return
        if (settings.reminderDismissedSurah != 0) {
            markReminderAnswered()
            return
        }
        settings = settings.copy(reminderDismissedSurah = surah)
        viewModelScope.launch { settingsStore.setReminderDismissedSurah(surah) }
    }

    /**
     * The one-time reminder offer's final answer: Turn on, the second Not
     * now, or the reminder set in Settings.
     */
    fun markReminderAnswered() {
        if (settings.reminderAnswered) return
        settings = settings.copy(reminderAnswered = true)
        viewModelScope.launch { settingsStore.setReminderAnswered(true) }
    }

    /**
     * The moment the daily reminder arrives, in the reader's own local time.
     *
     * Moving the moment asks for the notification permission too, on the same
     * terms as the switch: a reader who came to set five in the morning wants
     * five in the morning to arrive, and the phone's answer is worth having
     * before the reminder silently does not. It is not asked when the page is
     * merely opened, only at these two acts of setting (owner decision, 2.3).
     */
    fun setDailyAyahTime(minuteOfDay: Int, onPermission: () -> Unit = {}) {
        val safe = minuteOfDay.coerceIn(0, LAST_MINUTE_OF_DAY)
        settings = settings.copy(dailyAyahMinute = safe)
        if (settings.dailyAyah) onPermission()
        viewModelScope.launch {
            settingsStore.setDailyAyahTime(safe)
            if (!settings.dailyAyah) return@launch
            withContext(Dispatchers.IO) {
                DailyAyahScheduler.apply(getApplication(), enabled = true, minuteOfDay = safe)
            }
        }
    }

    fun setWordByWord(show: Boolean) {
        if (!show) {
            settings = settings.copy(wordByWord = false)
            wordAudio.setEnabled(false)
            clearRowCache()
            viewModelScope.launch {
                settingsStore.setWordByWord(false)
                // A root still to come was the aid's other half, so it
                // leaves the queue with the aid. Bytes already here stay
                // (owner report, 17.8).
                settingsStore.removePendingPacks(setOf(ContentDatabase.WORD_ROOT_PACK))
            }
            return
        }
        // The meanings speak the reader's own language, the same one search
        // reads. When that language's word list is not on the device, turning
        // the aid on is asking for it: the list is fetched through the same
        // sized offer every other pack uses, and the aid turns on when it has
        // landed. A language the catalog offers no list for never turns the
        // aid on, because a switch that shows nothing is not a working switch.
        val wanted = wantedWordsPack()
        val pack = library.pack(wanted) ?: return
        // The root travels with the meanings: the sheet names it under the
        // gloss, and a reader who asked for the words asked for what the words
        // are. It is asked for before the list's own check, because a list
        // downloaded before this build has no root beside it and the switch is
        // the one door that fetches the pair (owner report, 17.8).
        library.installIfMissing(ContentDatabase.WORD_ROOT_PACK, select = false)
        if (library.isInstalled(wanted)) {
            settings = settings.copy(wordByWord = true)
            clearRowCache()
            viewModelScope.launch { settingsStore.setWordByWord(true) }
            wordAudio.setEnabled(true)
            return
        }
        library.install(pack.id, select = true)
    }

    /**
     * The word list the reading speaks: the reader's own language's list, and
     * nothing else. There is no fallback to English, exactly as there is none
     * for the translation, the tafsir, or search (owner decision, 6.6). The
     * id is answered even when the catalog does not carry the
     * list, so a caller can tell "not here yet" from "not offered".
     */
    fun wantedWordsPack(): String = ContentDatabase.wordsPackId(readingLanguage)

    /**
     * The reader's language: the interface switches at once, and the content
     * follows it. The language's own translation and tafsir replace the other
     * offered language's defaults, so a reader who moves from Bangla to
     * English never keeps two defaults fighting; a pack the reader added by
     * hand, like the second translation, is left exactly where it was.
     *
     * The language is changed from Settings only; a fresh install is seeded
     * from the phone before the first page, with no screen. A change moves
     * the content and leaves the reader's place exactly where it was (owner
     * decision, 15.5).
     *
     * The language's reading is fetched without another question: the
     * language's translation joins the queue, and its tafsir joins only when
     * the reader has chosen one, so a language change swaps a chosen tafsir
     * and never introduces one (owner decision, 22.2); the queue brings them
     * one at a time, the tafsir on an unmetered connection. The language
     * the reader left takes its packs with it, so a former language's download
     * can never come back (owner decision, 14.8). The word list is not
     * fetched here: it is off by default, and the toggle is its own ask when
     * the reader wants it.
     */
    fun chooseLanguage(language: UiLanguage) {
        val previous = UiLanguage.of(settings.uiLanguage)
        val next = settings.withLanguage(language, library.catalogContent)
        settings = next
        clearRowCache()
        // The boot-time mirror lands before anything else, so the Activity
        // that recreates for the new locale comes up speaking it.
        languagePreference.set(language.tag)
        viewModelScope.launch {
            settingsStore.setLanguage(
                language = language,
                translationPacks = next.translationPacks,
                tafsirPacks = next.tafsirPacks,
            )
            // The surah names are content, and the content now answers in the
            // new language: the library is read again so the names change
            // with the words around them (owner decision, 8.2).
            library.refresh()
            // The queue is the language's, not the install's: the language
            // the reader left takes its packs with it, so a former language's
            // translation can never come back when an update detaches it
            // (owner decision, 14.8).
            settingsStore.setPendingForLanguage(
                previous,
                language,
                library.catalogContent,
                next.tafsirPacks,
            )
            library.drainPending()
        }
        // A reader who already reads with word meanings is given the word
        // list of the new language, through the same door the toggle uses.
        if (next.wordByWord) library.installIfMissing(wantedWordsPack(), select = true)
    }

    fun setTranslationPacks(packs: Set<String>) {
        settings = settings.copy(translationPacks = packs)
        clearRowCache()
        viewModelScope.launch { settingsStore.setTranslationPacks(packs) }
    }

    /**
     * Turns one translation on or off. A reader may read more than one; the
     * first one on is the one search, share, and the word by word aid read.
     */
    fun toggleTranslationPack(pack: String) {
        if (pack !in settings.translationPacks &&
            settings.translationPacks.size >= io.github.muntasimulhaque.quran.core.Attachments.COLUMNS
        ) {
            // Four columns are the page's room; a fifth is refused here as
            // well as at the row, so no other door can pass the limit
            // (owner decision, 20.5).
            return
        }
        val next = if (pack in settings.translationPacks) {
            settings.translationPacks - pack
        } else {
            settings.translationPacks + pack
        }
        setTranslationPacks(next)
        // The columns are what the library attaches: a pack turned on is
        // read by the next query, and one turned off stops taking a slot
        // (owner decision, 20.5).
        viewModelScope.launch { library.refresh() }
    }

    fun toggleTafsirPack(pack: String) {
        val next = if (pack in settings.tafsirPacks) {
            settings.tafsirPacks - pack
        } else {
            settings.tafsirPacks + pack
        }
        settings = settings.copy(tafsirPacks = next)
        viewModelScope.launch { settingsStore.setTafsirPacks(next) }
        // The card offers the enabled tafsirs, so the enabled set is what
        // the library attaches beside the reading (owner decision, 20.5).
        viewModelScope.launch { library.refresh() }
    }

    /** The reader's tap on a pack: the library brings it in and selects it. */
    fun installPack(id: String) = library.install(id, select = true)

    fun cancelPackSetup() = library.cancelPackSetup()

    /** The reader's tap to remove a pack: the library takes it off. */
    fun removePack(id: String) = library.remove(id)

    /**
     * The reader's reciter, chosen on the playing pill, or the voice of a
     * reciter pack the library has just installed at the reader's ask: it
     * becomes the default, and an ayah already playing moves to it. The move
     * goes through the same door Play uses, so a reciter whose timings or
     * audio are not on the device is offered, never reported as unavailable.
     */
    fun selectRecitation(id: String) {
        if (!setRecitation(id)) return
        // The audio a surah has is the audio one voice has: a new reciter
        // reads the rows again, so a word sheet's speaker is never drawn for
        // a voice that has nothing to play (owner decision, 17.7).
        clearRowCache()
        // The chosen voice's timing pack is the one schema attached beside
        // the core, so the choice is what reopens the library over it, and
        // the ayah that is playing is asked for again once the new voice's
        // rows are attached (owner decision, 20.0).
        viewModelScope.launch {
            library.refresh()
            playback.state.value.ayahNumber?.let { playAyah(it) }
        }
    }

    /**
     * Writes the default reciter down, and answers whether it changed. The
     * playing pill's chooser picks through this too, so a reader who chooses
     * a reciter there is heard from that reciter from then on.
     */
    private fun setRecitation(id: String): Boolean {
        if (id == settings.recitation) return false
        settings = settings.copy(recitation = id)
        viewModelScope.launch { settingsStore.setRecitation(id) }
        return true
    }

    /**
     * Every row of one surah in a single pass, from [ReadingRowsCache]: the
     * ayahs, their words, every translation the reader turned on, and the
     * word by word aid. The cache is the one place the rows are built, so
     * the reading list, the size sample, and the share card all read the
     * same rows and a change to their shape is a change in one file.
     */
    suspend fun readingRows(surah: Int, wordByWord: Boolean): List<ReadingRow> =
        rowsCache.rows(surah, wordByWord)

    fun readingRow(ayahNumber: Int): ReadingRow? =
        rowsCache.row(ayahNumber, settings.wordByWord)

    /**
     * The ayah the font size page shows above its steps. It is short on
     * purpose: the sample is there to judge a size, and a long ayah would
     * push the steps off the screen before the reader reached them.
     */
    suspend fun sizePreviewRow(): ReadingRow? =
        withContext(Dispatchers.IO) { readingRow(SIZE_PREVIEW_AYAH) }

    /**
     * The ayah the Tajweed legend samples, An-Nisa 4:11: its words carry
     * all seven families, so the legend shows a real word for each of them.
     *
     * The reader never sees the ayah as a page, only seven of its words in the
     * settings, each in its family color. It is read from the same content the
     * reading draws, so the sample is audited text and audited code, and a
     * word typed into the app can never stand in for it (owner decision,
     * 10.9).
     */
    suspend fun tajweedSampleAyah(): Ayah? = withContext(Dispatchers.IO) {
        library.database?.ayah(TAJWEED_SAMPLE_AYAH)
    }

    /**
     * The ayahs the Marks page samples, by the numbers PageMark names. They
     * are read from the same audited content the reading draws, so a sample
     * on that page is the print's own word and never a word typed into the
     * app (owner decision, 2.4).
     */
    suspend fun pageMarksAyahs(): List<Ayah> = withContext(Dispatchers.IO) {
        val database = library.database ?: return@withContext emptyList()
        PageMark.SAMPLE_AYAHS.mapNotNull { database.ayah(it) }
    }

    /**
     * The read-ahead copy of one surah's rows, when the library has not
     * turned over since they were read.
     *
     * Null on the first arrival at a surah and after any change of packs,
     * which is when the database is the only honest answer. It is read during
     * composition, so it must stay a plain field read and nothing more.
     */
    fun cachedRows(surah: Int): List<ReadingRow>? = rowsCache.cached(surah)

    /**
     * Reads the surah after [surah] while the reader is still in this one, so
     * the turn at the end of a surah lands on text that is already measured
     * instead of on the paper.
     */
    fun readAheadSurah(surah: Int) {
        viewModelScope.launch { rowsCache.readAhead(surah, settings.wordByWord) }
    }

    private fun clearRowCache() {
        rowsCache.clear()
    }

    fun toggleSaved(ayah: Ayah) {
        viewModelScope.launch {
            val row = saved.value.firstOrNull { it.ayahNumber == ayah.number }
            val wasMarked = row?.marked == true
            if (savedStore.toggle(ayah.number)) {
                if (wasMarked) {
                    _messages.tryEmit(
                        ReaderMessage(
                            text = R.string.action_removed,
                            action = UiKitR.string.action_undo,
                            onAction = { restoreSaved(row) },
                        ),
                    )
                } else {
                    // A save is a mark the page does not draw, so the sentence
                    // is the only answer a sighted reader gets: without it the
                    // menu closed and nothing on the glass had changed. It is
                    // the same sentence a removal gets, with the same Undo, so
                    // the one act reads the same way whichever way it went
                    // (owner decision, 23.9).
                    _messages.tryEmit(
                        ReaderMessage(
                            text = R.string.action_saved,
                            action = UiKitR.string.action_undo,
                            onAction = { unmarkSaved(ayah.number) },
                        ),
                    )
                }
            } else {
                _messages.tryEmit(ReaderMessage(UiKitR.string.failure_save))
            }
        }
    }

    /**
     * Takes back a Save the reader has just made, which the sentence's Undo is
     * for. It is the Save's own undo and not the row's removal: an ayah that
     * also carries a note keeps both, and only the mark goes. The row that had
     * no mark before the tap (a note's own row) leaves with the mark it never
     * asked for, exactly as [SavedStore.setNote] takes a keep the note made
     * when the note is cleared.
     */
    private fun unmarkSaved(ayahNumber: Int) {
        viewModelScope.launch {
            val row = saved.value.firstOrNull { it.ayahNumber == ayahNumber }
            val keepsANote = !row?.note.isNullOrBlank()
            val done = if (keepsANote) savedStore.unmark(ayahNumber) else savedStore.unsave(ayahNumber)
            if (!done) _messages.tryEmit(ReaderMessage(UiKitR.string.failure_save))
        }
    }

    /** A reading the reader is done with, dropped from Last read. */
    fun forgetPlace(ayahNumber: Int) {
        viewModelScope.launch {
            val removed = lastRead.value.firstOrNull { it.ayahNumber == ayahNumber }
            lastReadStore.remove(ayahNumber)
            if (removed?.id == activePlaceId) activePlaceId = null
        }
    }

    /**
     * Writes the reader's note on one ayah. It is keyed by number because
     * the note sheet opens both from the reading and from a Notes row.
     *
     * The result is handed back to the sheet when it asks. A failed write no
     * longer closes the editor and leaves a Toast behind: the sheet keeps the
     * words and says what went wrong, and only a successful write takes the
     * sheet away (owner decision, 13.8).
     */
    fun setNote(ayahNumber: Int, note: String?, onResult: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val previous = saved.value.firstOrNull { it.ayahNumber == ayahNumber }
            val written = savedStore.setNote(ayahNumber, note)
            if (written) {
                val cleared = note.isNullOrBlank() && previous?.note != null
                _messages.tryEmit(
                    ReaderMessage(
                        text = if (note.isNullOrBlank()) R.string.note_cleared else R.string.note_saved,
                        action = if (cleared) UiKitR.string.action_undo else null,
                        onAction = if (cleared) {
                            { restoreSaved(previous) }
                        } else {
                            null
                        },
                    ),
                )
            } else if (onResult == null) {
                _messages.tryEmit(ReaderMessage(UiKitR.string.failure_save))
            }
            onResult?.invoke(written)
        }
    }

    /**
     * Puts a removed row back exactly as it was. The Undo action on a removed
     * save or a cleared note calls this; a restored row keeps its words and
     * the moments they were written, not a fresh copy.
     *
     * An Undo is the reader taking back the sentence they just read, so the
     * row is restored and nothing more is said: a second sentence about the
     * first sentence's own answer was two answers to one tap (owner decision,
     * 23.9).
     */
    fun restoreSaved(row: SavedAyah) {
        viewModelScope.launch {
            if (!savedStore.restore(row)) {
                _messages.tryEmit(ReaderMessage(UiKitR.string.failure_save))
            }
        }
    }

    /**
     * Removes the reader's save, and the note written on the ayah with it.
     * The screen asks before this when a note exists.
     *
     * [undoable] is false when the removal was made from Browse: that sheet
     * draws its own Undo over the list it changed, and the reading's Snackbar
     * is behind a window the reader cannot see.
     */
    fun removeSaved(ayahNumber: Int, undoable: Boolean = true) {
        viewModelScope.launch {
            val previous = saved.value.firstOrNull { it.ayahNumber == ayahNumber }
            if (savedStore.unsave(ayahNumber)) {
                _messages.tryEmit(
                    ReaderMessage(
                        text = R.string.action_removed,
                        announceOnly = !undoable,
                        action = if (undoable) UiKitR.string.action_undo else null,
                        onAction = if (undoable) {
                            previous?.let { row -> { restoreSaved(row) } }
                        } else {
                            null
                        },
                    ),
                )
            } else {
                _messages.tryEmit(ReaderMessage(UiKitR.string.failure_save))
            }
        }
    }

    fun playAyah(ayahNumber: Int) {
        listenTarget = ayahNumber
        viewModelScope.launch {
            val database = library.database ?: return@launch
            val ayah = database.ayah(ayahNumber) ?: return@launch
            val recitation = settings.recitation
            val missing = missingForListen(recitation, ayah)
            if (missing == null) {
                playback.play(recitation, ayahNumber)
                return@launch
            }
            // The tap on Play is the reader's word: the package is fetched at
            // once, under the pill's one line, and nothing asks a second time
            // (owner decision, 1.8).
            fetchForListen(fetchFor(recitation, ayah, missing))
        }
    }

    /**
     * Listening needs two things that may both be missing: the reciter's word
     * timings, and the surah's own audio. The reader's Play is the word that
     * fetches them, at once and on whatever network the phone is on, and the
     * pill names what is on its way with its size: nothing asks a second time
     * (owner decision, 1.8, overriding 16.1). A surah whose audio is already
     * in the app's assets, whole, is not missing anything.
     */
    private suspend fun missingForListen(recitation: String, ayah: Ayah): Long? {
        val timingsId = ContentDatabase.reciterPack(recitation)
        val timingsMissing = !library.isInstalled(timingsId)
        val audioMissing = !library.hasSurahAudio(recitation, ayah.surah)
        val audioBytes = library.packageFor(recitation, ayah.surah)?.bytes
        if (!timingsMissing && !audioMissing) return null
        // A surah with no published package is not a download, it is an
        // answer: playback says so itself, and no fetch stands in for it.
        if (audioMissing && audioBytes == null) return null
        val bytes = (if (timingsMissing) library.pack(timingsId)?.bytes ?: 0L else 0L) +
            (if (audioMissing) audioBytes ?: 0L else 0L)
        return bytes.takeIf { it > 0 }
    }

    private suspend fun fetchFor(recitation: String, ayah: Ayah, bytes: Long): ListenFetch {
        // The name is the catalog's, not the timing pack's own row: the
        // content names the voice in full ("Mishari Rashid al-Afasy,
        // murattal"), and the reader has always been offered the short name
        // the catalog carries. The row's name is the answer only when the
        // catalog has no pack for this voice (owner decision, 20.2).
        val pack = library.pack(ContentDatabase.reciterPack(recitation))
        return ListenFetch(
            reciter = recitation,
            reciterName = pack?.name
                ?: library.recitations.firstOrNull { it.id == recitation }?.name
                ?: recitation,
            reciterNameBn = pack?.nameBn.orEmpty(),
            surah = ayah.surah,
            surahName = library.surahs.firstOrNull { it.number == ayah.surah }?.nameSimple
                ?: getApplication<Application>().getString(R.string.surah_fallback_name, ayah.surah),
            ayah = ayah.number,
            bytes = bytes,
        )
    }

    /** What one reciter would still need for one surah, in bytes. */
    private suspend fun listenBytes(recitation: String, surah: Int): Long {
        val timingsId = ContentDatabase.reciterPack(recitation)
        val timings = if (library.isInstalled(timingsId)) 0L else library.pack(timingsId)?.bytes ?: 0L
        val audio = if (library.hasSurahAudio(recitation, surah)) {
            0L
        } else {
            library.packageFor(recitation, surah)?.bytes ?: 0L
        }
        return timings + audio
    }

    /** Every reciter, with what it would still need for one surah. */
    private suspend fun listenOptions(surah: Int): List<ListenOption> =
        library.recitations.map { reciter ->
            // The catalog's short name, with the timing pack's own full one
            // as the answer when the catalog has no pack for this voice; the
            // Bangla name is the catalog's second name (owner decision, 20.2).
            val pack = library.pack(ContentDatabase.reciterPack(reciter.id))
            ListenOption(
                reciter = reciter.id,
                name = pack?.name ?: reciter.name,
                bytes = listenBytes(reciter.id, surah),
                nameBn = pack?.nameBn.orEmpty(),
                nameFull = pack?.nameFull.orEmpty(),
                nameFullBn = pack?.nameFullBn.orEmpty(),
                style = pack?.style.orEmpty(),
                styleBn = pack?.styleBn.orEmpty(),
            )
        }

    /** The reader's Retry after the transfer failed: the same package, through the same door. */
    fun retryListen() {
        val fetch = listenFetch ?: return
        if (fetch.progress != null) return
        listenJob?.cancel()
        listenJob = viewModelScope.launch { fetchForListen(fetch) }
    }

    private suspend fun fetchForListen(fetch: ListenFetch) {
        val timingsId = ContentDatabase.reciterPack(fetch.reciter)
        val timings = library.pack(timingsId)
        val timingsBytes = if (library.isInstalled(timingsId)) 0L else timings?.bytes ?: 0L
        val audioBytes = if (library.hasSurahAudio(fetch.reciter, fetch.surah)) {
            0L
        } else {
            library.packageFor(fetch.reciter, fetch.surah)?.bytes ?: 0L
        }
        val total = (timingsBytes + audioBytes).coerceAtLeast(1L)
        listenFetch = fetch.copy(progress = 0f, failed = false, failure = null)
        if (timingsBytes > 0L && timings != null) {
            val timingsError = library.installFromAssetsOrNetwork(timings) { fraction ->
                setListenProgress(timingsBytes * fraction / total)
            }
            if (timingsError != null) {
                listenFetch = listenFetch?.copy(progress = null, failed = true, failure = timingsError)
                return
            }
            library.refresh()
            setRecitation(fetch.reciter)
        }
        if (audioBytes > 0L) {
            val audioError = playback.fetchSurahAudio(fetch.reciter, fetch.surah) { fraction ->
                setListenProgress((timingsBytes + audioBytes * fraction) / total)
            }
            if (audioError != null) {
                listenFetch = listenFetch?.copy(progress = null, failed = true, failure = audioError)
                return
            }
        }
        listenFetch = null
        playback.play(fetch.reciter, fetch.ayah)
    }

    private fun setListenProgress(value: Float) {
        listenFetch = listenFetch?.copy(progress = value.coerceIn(0f, 1f))
    }


    fun cancelListen() {
        listenJob?.cancel()
        listenJob = null
        listenFetch = null
    }

    /**
     * A recitation's package on its way. It lives in the view model rather
     * than in the player because it may cover a pack as well as a surah, and
     * the reader should see one transfer, not two. It is born already on its
     * way: the tap on Play is the reader's word, on whatever network the
     * phone is on, the word the word sheet's speaker has always taken, and
     * the offer that used to ask a second time is gone (owner decision, 1.8,
     * overriding 16.1 and 16.2).
     */
    var listenFetch by mutableStateOf<ListenFetch?>(null)
        private set
    private var listenJob: Job? = null

    /**
     * Which of the pill's two popups is open: the listening panel or the
     * voice list. It lives here, and not in the pill's own composition,
     * because the panel is the reader's and outlives the pill's state: it
     * stays open through the ayah, the surah, the voice, and the end of the
     * recitation, and closes on an answer, on the page, or when the pill
     * itself is put away (owner decision, 1.8, overriding 9.7).
     */
    var pillMenu by mutableStateOf<PillMenu?>(null)

    /**
     * The reader chose a reciter on the pill rather than in the settings:
     * it becomes their reciter, and the ayah they are hearing moves to it
     * through the same door Play uses, so a reciter whose audio is not on
     * the device is fetched under the pill's own line instead of reported as
     * unavailable (owner decision, 1.8).
     *
     * The ayah is the one being heard now, and the one Play was pressed on
     * only when nothing is playing yet: [listenTarget] is a snapshot and the
     * audio moves on by itself, so a voice chosen three ayahs in was heard
     * from the ayah the reader started on, and a surah the audio had carried
     * on into was left entirely (owner report, 17.7).
     */
    fun choosePillReciter(reciter: String) {
        val target = reciterTarget(playback.state.value.ayahNumber, listenTarget)
        if (target <= 0 || reciter == settings.recitation) return
        // The choice is a request now, so a package still on its way is asked
        // about the ayah the reader is actually on.
        listenTarget = target
        setRecitation(reciter)
        viewModelScope.launch {
            // The chosen voice's timing pack is the one schema attached
            // beside the core, so the choice is what reopens the library
            // over it, and the price is read once the new voice's rows are
            // attached, the same door `selectRecitation` uses (owner
            // decision, 20.0; 20.4 gave the pill's chooser the same
            // refresh).
            library.refresh()
            val ayah = library.database?.ayah(target) ?: return@launch
            val bytes = listenBytes(reciter, ayah.surah)
            if (bytes <= 0L) {
                listenFetch = null
                playback.play(reciter, target)
                return@launch
            }
            // The choice is a request now, so the chosen voice's package is
            // fetched at once, the same way Play fetches it (owner decision,
            // 1.8).
            fetchForListen(fetchFor(reciter, ayah, bytes))
        }
    }

    /**
     * The word sheet's speaker. Every word offers it, so the tap is the ask:
     * a word whose file is here sounds, a word whose surah has not arrived
     * fetches the surah and sounds when it lands, and a word the aligner cut
     * no clip for says so instead of playing nothing.
     *
     * The file, the pack, and the manifest are disk work, so the three
     * answers are read on a worker and the sheet answers on the next frame
     * (owner decision, 18.7).
     */
    fun hearWord(ayahNumber: Int, position: Int) {
        viewModelScope.launch {
            val ask = withContext(Dispatchers.IO) {
                if (position < 1) return@withContext null
                val ayah = library.database?.ayah(ayahNumber) ?: return@withContext null
                // The pack is asked first, and the word only when the pack is
                // here: a pack that has just finished is one the word's file
                // is checked against, and a pack that is still on its way is
                // one listing rather than two (owner decision, 18.7).
                val installed = wordAudio.isInstalled(ayah.surah)
                WordAsk(
                    surah = ayah.surah,
                    installed = installed,
                    hasFile = installed && wordAudio.hasWord(ayah.surah, ayah.ayah, position),
                    hasPack = wordAudio.hasPack(ayah.surah),
                )
            } ?: return@launch
            when {
                ask.hasFile -> {
                    pendingWord = null
                    wordVoice = WordVoice.Ready
                    playback.hearWord(ayahNumber, position)
                }
                ask.installed -> {
                    // The surah's voices are on the device and this word has
                    // none of its own: the reciter runs it into the next.
                    pendingWord = null
                    wordVoice = WordVoice.Missing
                }
                !ask.hasPack -> {
                    // The published manifest names no package for this surah,
                    // so there is nothing to wait for (a broken asset, never
                    // the shipped app).
                    pendingWord = null
                    wordVoice = WordVoice.Failed
                }
                else -> {
                    pendingWord = PendingWord(ayahNumber, position, ask.surah)
                    wordVoice = WordVoice.Preparing
                    wordAudio.request(ask.surah, unmeteredOnly = false)
                }
            }
        }
    }

    /**
     * The surah's voices arrived. A tap that was waiting for them sounds now,
     * and only while the sheet is still on that word: a reader who closed the
     * sheet is not handed a voice they are no longer looking at (owner
     * decision, 18.7).
     */
    private fun onWordAudioInstalled(surah: Int) {
        val waiting = pendingWord ?: return
        if (waiting.surah != surah) return
        pendingWord = null
        wordVoice = WordVoice.Ready
        viewModelScope.launch { playback.hearWord(waiting.ayah, waiting.position) }
    }

    /** The word sheet closed: a tap waiting on a pack is forgotten, not played. */
    fun closeWordSheet() {
        pendingWord = null
        wordVoice = WordVoice.Ready
    }

    private data class PendingWord(val ayah: Int, val position: Int, val surah: Int)

    private data class WordAsk(
        val surah: Int,
        val hasFile: Boolean,
        val installed: Boolean,
        val hasPack: Boolean,
    )

    fun togglePlayback() = playback.toggle()

    fun nextAyah() = playback.next()

    fun previousAyah() = playback.previous()

    fun stopPlayback() {
        // The pill is put away, so its panel and the place it wore go with it
        // (owner decision, 1.8).
        pillMenu = null
        heardPlace = null
        playback.stop()
    }

    fun confirmDownload() = playback.confirmDownload()

    /** The reader answered the mobile-data question with "Download anyway". */
    fun confirmMeteredDownload() = playback.confirmDownloadAnyway()

    /** The reader answered the mobile-data question with "Wait for Wi-Fi". */
    fun waitForWifi() = playback.waitForWifi()

    fun cancelDownload() {
        // The pill's own download is put away, so its panel goes with it
        // (owner decision, 1.8).
        pillMenu = null
        playback.cancelDownload()
    }

    override fun onCleared() {
        // The controller is a live connection to the playback service, and a
        // finished reading has no more use for it. The service keeps playing
        // if the reader left it playing; only this window's bind is released.
        playback.release()
        // The reader's own databases are left to the process: a close here
        // can land while a save or a note is still being written on a worker
        // (cancelling the scope does not interrupt a blocking SQLite call),
        // and a closed helper under an in-flight write is a crash. The
        // process closes them when it goes, which is the standard life of a
        // single-activity app's SQLiteOpenHelper. The library retires its own
        // connection without waiting on the main thread.
        library.retire()
        wordAudio.retire()
    }

    private companion object {
        /** The Quran's ayah count; the numbering is one ascending run. */
        const val TOTAL_AYAHS = 6236

        /** The Quran's surah count. */
        const val TOTAL_SURAHS = 114

        /** Al-Ikhlas 112:1, the short ayah the size page previews. */
        const val SIZE_PREVIEW_AYAH = 6222

        /** An-Nisa 4:11, the ayah whose words carry all seven families. */
        const val TAJWEED_SAMPLE_AYAH = 504

        /**
         * How long a place waits before it is written down. A reader who is
         * scrolling passes an ayah every few hundred milliseconds; a place is
         * where they stopped, so the write waits for them to stop.
         */
        const val PLACE_SETTLE_MS = 1_200L
    }
}

