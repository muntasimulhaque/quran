package io.github.muntasimulhaque.quran.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import io.github.muntasimulhaque.quran.core.Search
import io.github.muntasimulhaque.quran.core.SearchQuery
import io.github.muntasimulhaque.quran.data.Ayah
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.SavedAyah
import io.github.muntasimulhaque.quran.data.SearchHit
import io.github.muntasimulhaque.quran.data.SearchHistoryStore
import io.github.muntasimulhaque.quran.data.SearchPage
import io.github.muntasimulhaque.quran.data.SearchRequest
import io.github.muntasimulhaque.quran.data.SearchResults
import io.github.muntasimulhaque.quran.data.SearchSources
import io.github.muntasimulhaque.quran.data.Surah
import io.github.muntasimulhaque.quran.feature.search.R
import io.github.muntasimulhaque.quran.ui.kit.AppSheet
import io.github.muntasimulhaque.quran.ui.kit.EmptyNote
import io.github.muntasimulhaque.quran.ui.kit.SectionHead
import io.github.muntasimulhaque.quran.ui.kit.SheetDragGate
import io.github.muntasimulhaque.quran.ui.kit.localizedDigits
import io.github.muntasimulhaque.quran.ui.kit.rememberExpandedSheetState
import io.github.muntasimulhaque.quran.ui.kit.sheetDragGate
import io.github.muntasimulhaque.quran.ui.theme.Space
import io.github.muntasimulhaque.quran.ui.theme.rememberHafs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * How long a query has to sit still before it is run.
 *
 * A reader's hand outruns their typing: "mercy" arrives as five queries. One
 * search per settled query is the promise this sheet has always made, and a
 * superseded search is cancelled in SQLite now rather than allowed to finish,
 * so the pause no longer has to be long enough to hide a stale query's work
 * (owner decision, 24.4). Forty milliseconds is under the gap between two keys
 * of a fast typist and over the frame a reader reads as instant.
 *
 * The first keystroke pays it too, except for the two queries that need no
 * search at all: a typed reference is answered by the grammar, and a query the
 * sheet has already answered is answered from memory. Neither waits.
 */
private const val SETTLE_MILLIS = 40L

/**
 * A page is forty rows (owner decision, 24.4). The sheet asks for the next
 * page while the reader is still a few rows above the end, so the rows arrive
 * before the scroll reaches them.
 */
private const val PAGE = SearchPage.SIZE

/** How close to the end of the list the next page is asked for. */
private const val PREFETCH_ROWS = 6

/** How many answered first pages the sheet keeps for a backspace. */
private const val PAGE_CACHE = 8

/** One query and the sources it read, so a result can never be shown under a different question. */
private data class SearchKey(val query: SearchQuery, val sources: SearchSources)

/**
 * The source flags as six booleans in the saved state: the chips survive the
 * window with the query they were applied to, so a rotation cannot silently
 * turn a source back on (owner decisions, 14.7 and 23.9). The flag list a
 * window from another build left behind is read by
 * [SearchSources.fromSavedFlags], where the arithmetic and its test live.
 */
private val SearchSourcesSaver: Saver<SearchSources, List<Boolean>> = Saver(
    save = {
        listOf(
            it.text,
            it.surahs,
            it.words,
            it.translations,
            it.tafsirs,
            it.notes,
        )
    },
    restore = { flags -> SearchSources.fromSavedFlags(flags) },
)

/**
 * The search sheet: one field, no modes, everything the reader has turned on.
 * Results are computed on a worker thread from index columns, one search per
 * settled query, so the first query and the hundredth cost the same and a new
 * one cancels the one before it (owner report, 3.4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(
    content: ContentDatabase,
    /** The reader's own saved notes, searched beside the packs. */
    notes: List<SavedAyah>,
    /** The surah's name in the reader's language, for a reference result. */
    surahName: (Int) -> String? = { null },
    translationPacks: List<String>,
    tafsirPacks: List<String>,
    packNames: Map<String, String>,
    packLanguages: Map<String, String>,
    wordsPack: String,
    /** Whether the reader's own word list is on the device. */
    wordsInstalled: Boolean,
    /** The reader's own Arabic step, so the results follow the reading. */
    arabicStep: Float,
    /** The reader's own translation size, so a snippet is the reading's own text. */
    proseSp: Float,
    proseLineSp: Float,
    onDismiss: () -> Unit,
    onAyah: (SearchArrival) -> Unit,
    onSurah: (Surah) -> Unit,
    /** The reader is still typing: the page stays awake for another window. */
    onInteraction: () -> Unit = {},
) {
    val sheetState = rememberExpandedSheetState()
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val hafs = rememberHafs()

    var text by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf(SearchResults()) }
    // The key the results belong to. The old results stay in memory while a
    // new query runs, but they are never drawn under a query that did not
    // produce them (owner decision, 13.8).
    var resultKey by remember { mutableStateOf<SearchKey?>(null) }
    // The queries the reader acted on before, newest first. The list is read
    // from the phone's own shelf when the sheet opens and written back as a
    // result is opened, so a word typed and abandoned is never kept: the
    // reader's hand outruns their intent, and a list of half-typed words is
    // noise (owner decision, 13.5).
    val context = LocalContext.current
    val history = remember(context) { SearchHistoryStore(context) }
    var recents by remember { mutableStateOf(history.read()) }
    val keepQuery: () -> Unit = {
        if (text.isNotBlank()) recents = history.record(text)
    }
    var searching by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    // The session holds the whole ordered answer and hands back one page at a
    // time. It belongs to the query on screen: a new query is a new session,
    // and the one before it is cancelled with its coroutine (owner decision,
    // 24.4).
    var session by remember { mutableStateOf<ContentDatabase.SearchSession?>(null) }
    var hasMore by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    // The first page of the last few queries, so a backspace or a query the
    // reader returns to is answered without a search at all. Keyed by the
    // library's identity and the enabled packs, so a pack arriving, leaving,
    // or a note being written cannot show an answer from the library before
    // it (owner decision, 24.4).
    val pageCache = remember(content, translationPacks, tafsirPacks, wordsPack, notes) {
        LinkedHashMap<SearchKey, SearchResults>()
    }
    // A retry is the same query asked again, not a new query: the counter is
    // part of the search's key, so the effect runs once more without the
    // reader touching the field (owner decision, 15.0).
    var attempt by remember { mutableStateOf(0) }
    // The source flags survive the window like the query does: a rotation
    // with a chip turned off must not silently turn it back on and change
    // the results under the reader (owner decision, 7.6).
    var sources by rememberSaveable(stateSaver = SearchSourcesSaver) {
        mutableStateOf(SearchSources.ALL)
    }
    // The result list wears the same drag gate Browse does, so a scroll back
    // to the top can never turn into a pull that closes the sheet.
    val resultsList = rememberLazyListState()
    val resultsGate = remember(resultsList) { SheetDragGate(resultsList) }
    val currentQuery = remember(text) { Search.parse(text) }
    val currentKey = remember(currentQuery, sources) {
        currentQuery?.let { SearchKey(it, sources) }
    }
    val resultsCurrent = currentKey != null && resultKey == currentKey
    val queryTerms = currentQuery?.terms.orEmpty()
    // Whether the reader's input names a place in the Book rather than a word
    // to look for: a numbered reference, a juz, or a surah named in words.
    // A place is answered by the grammar and not by a source, so the sheet
    // never asks for a chip on its behalf and draws no "choose a source"
    // line under it (owner decision, 23.9).
    val typedReference = remember(text) {
        Search.reference(text) != null ||
            Search.juzReference(text) != null ||
            Search.nameReference(text) != null
    }
    LaunchedEffect(sheetState.currentValue) {
        if (sheetState.currentValue == SheetValue.Expanded) {
            // Type into a fresh search; return from a result to read the
            // results, not to type over them. The keyboard is the difference
            // the reader feels (owner decision, 13.8).
            if (text.isBlank()) {
                focus.requestFocus()
            } else {
                focusManager.clearFocus()
            }
        }
    }

    /*
     * One search per settled keystroke, or per changed filter: a new query
     * cancels the one before it instead of queueing behind it, so the reader
     * always sees the results of what they last asked for.
     *
     * Settled means settled: the query waits [SETTLE_MILLIS] before it runs.
     * A typed place and a query the sheet already answered do not wait at all,
     * because neither needs a search (owner decision, 24.4).
     */
    LaunchedEffect(text, content, sources, attempt, notes) {
        val query = Search.parse(text)
        // A typed reference is answered by the grammar itself, so it never
        // needs a source and never asks for one: the chips name where a word
        // can be found, and a place the reader typed is found without them
        // (owner decision, 23.9).
        if (query == null || (!sources.any && !typedReference)) {
            results = SearchResults()
            resultKey = null
            session = null
            hasMore = false
            loadingMore = false
            searching = false
            failed = false
            return@LaunchedEffect
        }
        val key = SearchKey(query, sources)
        failed = false
        val request = SearchRequest(
            query = query,
            translationPacks = translationPacks,
            tafsirPacks = tafsirPacks,
            packNames = packNames,
            packLanguages = packLanguages,
            wordsPack = wordsPack,
            sources = sources,
            notes = notes,
            limit = PAGE,
        )
        // A query the sheet has already answered is drawn from memory: no
        // pause and no statement, so a reader who backspaced one letter is
        // looking at the page they just left (owner decision, 24.4). The
        // cached page is the first page only. Asking for the next page builds
        // a plan once for this session and hydrates its rows; the session
        // object itself costs nothing, and it is what makes that page
        // possible without a second state machine.
        val remembered = pageCache[key]
        val fresh = content.session(request)
        session = fresh
        if (remembered != null) {
            results = remembered
            hasMore = remembered.hasMore
            loadingMore = false
            resultKey = key
            searching = false
            return@LaunchedEffect
        }
        // Searching starts now, not after the settle: the old results are
        // hidden while the pause runs, so the page never shows an answer to
        // the previous query under the new one.
        searching = true
        hasMore = false
        if (!typedReference) delay(SETTLE_MILLIS)
        // The search is blocking work over the reader's whole library, so its
        // page is built on a worker. The coroutine's cancellation reaches the
        // SQLite statement itself, so a superseded query stops where it is
        // rather than finishing beside the new one.
        val found = runCatching { fresh.page() }
        failed = found.isFailure
        val page = found.getOrElse { SearchResults() }
        results = page
        hasMore = page.hasMore
        loadingMore = false
        resultKey = key
        searching = false
        if (found.isSuccess) {
            if (pageCache.size >= PAGE_CACHE) pageCache.remove(pageCache.keys.first())
            pageCache[key] = page
        }
    }

    /*
     * The next page, asked for while the reader is still above the end.
     *
     * A page is forty rows, so the sheet asks for the next one [PREFETCH_ROWS]
     * before the list ends and the rows are already laid out when the scroll
     * reaches them. The effect re-runs when the page it appended changed the
     * list's size, which is what makes a second page possible without a second
     * state machine.
     */
    val nearEnd by remember(resultsList) {
        derivedStateOf {
            val layout = resultsList.layoutInfo
            val last = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= 0 && last >= layout.totalItemsCount - 1 - PREFETCH_ROWS
        }
    }
    LaunchedEffect(currentKey, nearEnd, results.hits.size, hasMore, resultKey) {
        val active = session ?: return@LaunchedEffect
        if (!nearEnd || !hasMore || loadingMore || resultKey != currentKey) return@LaunchedEffect
        loadingMore = true
        val more = runCatching { active.page() }
        if (more.isSuccess) {
            val page = more.getOrThrow()
            results = results.copy(
                hits = results.hits + page.hits,
                counts = page.counts,
                totalResults = page.totalResults,
                hasMore = page.hasMore,
            )
            hasMore = page.hasMore
        } else {
            failed = true
        }
        loadingMore = false
    }

    /*
     * The tafsir is the one source too big to read per keystroke, so the app
     * keeps a folded copy of the enabled packs in memory and builds it when the
     * sheet opens rather than inside the reader's first query: opening the
     * sheet is the moment they have said they mean to search, and the build
     * then happens while the field is still empty (owner report, 3.4).
     */
    LaunchedEffect(content, tafsirPacks) {
        content.warmTafsir(tafsirPacks)
    }

    /*
     * The suggester's vocabulary is the one other read too heavy for the frame
     * a reader's first misspelling lands on, so it is warmed here beside the
     * tafsir, while the field is still empty: the first miss is answered in a
     * frame, and a reader who never mistypes has paid a worker read and
     * nothing on the screen (owner decision, 22.3). The warm is for the shape
     * the sheet opens on, every source on; a reader who narrowed the sources
     * before typing builds their own vocabulary on the spot, once.
     */
    LaunchedEffect(content, translationPacks, wordsPack) {
        content.warmSuggestion(translationPacks, wordsPack, SearchSources.ALL)
    }

    AppSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        name = stringResource(R.string.search_sheet_name),
    ) {
        // The results stand on the app's one page, which is the sheet, which
        // is the glass: a row's words stop at Space.Gutter and its own card
        // reaches outside that line, the same grammar the settings sheet and
        // the reading keep (owner decision, 12.3).
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .testTag("search-sheet"),
            ) {
                SearchField(
                    value = text,
                    onChange = {
                        text = it
                        onInteraction()
                    },
                    // The field's own clear mark empties the query. The sheet
                    // itself ends by its handle, the scrim, or Back, like
                    // every other sheet; a Close beside the field was the only
                    // one of its kind and took the field's own room (owner
                    // decision, 9.0).
                    focus = focus,
                )
                FilterRow(
                    sources = sources,
                    hasQuery = queryTerms.isNotEmpty(),
                    hasTranslations = translationPacks.isNotEmpty(),
                    hasTafsirs = tafsirPacks.isNotEmpty(),
                    hasWords = wordsInstalled,
                    hasNotes = notes.any { !it.note.isNullOrBlank() },
                    onChange = { sources = it },
                )
                // Before a query the sheet is the field, the filter door, and the
                // note that says what the field can be asked, so a reader who
                // opens the search with a reference in hand does not have to
                // guess that a reference is a query (owner decision, 12.9).
                // The note is the app's one empty page, drawn by
                // Browse's lists too, and it goes the moment the field holds a
                // word: it teaches, it does not stand beside an answer.
                //
                // It is the results list's first item rather than a block above
                // it, because the list is the one part of the sheet that is
                // measured against what is left of the glass: a phone on its side
                // with the keyboard up leaves the sheet shorter than the field,
                // the door, and the note together, and a note in the list can
                // still be scrolled to where a note above it would be cut off.
                //
                // The sentence names the language the reader reads in only
                // when the reader has prose on the device. A translation, a
                // tafsir, or the word list is what a Latin word can match, so
                // with none of the three installed the note asks for a word
                // from the Quran and promises nothing that would return
                // nothing.
                val prose = translationPacks.isNotEmpty() ||
                    tafsirPacks.isNotEmpty() ||
                    wordsInstalled
                StatusLine(
                    query = currentQuery,
                    results = results,
                    searching = searching,
                    // The line asks for a source only when the query is one a
                    // source could answer: a typed place needs none.
                    hasSources = sources.any || typedReference,
                    failed = failed,
                    current = resultsCurrent,
                    onRetry = { attempt++ },
                    // The correction rewrites the field, and the sheet's own
                    // effect runs the query again from there: one path for a
                    // typed word and a tapped one, so the two can never
                    // disagree about what was searched (owner decision, 22.3).
                    onSuggest = { corrected ->
                        text = corrected
                        onInteraction()
                    },
                )
                LazyColumn(
                    state = resultsList,
                    modifier = Modifier
                        .weight(1f)
                        .sheetDragGate(resultsGate),
                    contentPadding = PaddingValues(bottom = Space.SheetFoot),
                ) {
                    if (text.isBlank()) {
                        if (recents.isNotEmpty()) {
                            item(key = "recent") {
                                RecentSearches(
                                    queries = recents,
                                    onQuery = { text = it },
                                    onRemove = { recents = history.remove(it) },
                                )
                            }
                        }
                        item(key = "note") {
                            EmptyNote(
                                title = stringResource(R.string.search_empty_title),
                                body = localizedDigits(
                                    stringResource(
                                        if (prose) {
                                            R.string.search_empty_body
                                        } else {
                                            R.string.search_empty_body_quran
                                        },
                                    ),
                                ),
                                modifier = Modifier.padding(top = Space.Section),
                            )
                        }
                    }
                    if (resultsCurrent) {
                        items(results.hits, key = { key(it) }) { hit ->
                            when (hit) {
                            is SearchHit.ReferenceHit -> ReferenceRow(
                                ayah = hit.ayah,
                                surahName = surahName(hit.ayah.surah),
                                hafs = hafs,
                                arabicStep = arabicStep,
                                juz = hit.juz,
                            ) {
                                keepQuery()
                                onAyah(SearchArrival.AyahMatch(hit.ayah))
                            }
                            is SearchHit.SurahHit -> SurahRow(hit.surah) { surah ->
                                keepQuery()
                                onSurah(surah)
                            }
                            is SearchHit.AyahHit -> AyahRow(
                                hit = hit,
                                hafs = hafs,
                                terms = queryTerms,
                                showSource = translationPacks.size > 1,
                                arabicStep = arabicStep,
                                proseSp = proseSp,
                                proseLineSp = proseLineSp,
                                onOpen = {
                                    keepQuery()
                                    onAyah(
                                        SearchArrival.AyahMatch(
                                            ayah = hit.ayah,
                                            arabicWords = hit.arabicMatchedWords,
                                            meaningWords = hit.matchedWordText,
                                            translationPack = hit.translation?.pack,
                                            note = hit.note,
                                        ),
                                    )
                                },
                            )
                                is SearchHit.TafsirHitResult -> TafsirRow(
                                    hit = hit,
                                    proseSp = proseSp,
                                    proseLineSp = proseLineSp,
                                ) {
                                    keepQuery()
                                    onAyah(SearchArrival.TafsirMatch(hit.ayah, hit.pack))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun key(hit: SearchHit): String = when (hit) {
    is SearchHit.ReferenceHit -> "ref-${hit.ayah.number}"
    is SearchHit.SurahHit -> "surah-${hit.surah.number}"
    is SearchHit.AyahHit -> "ayah-${hit.ayah.number}"
    is SearchHit.TafsirHitResult -> "tafsir-${hit.pack}-${hit.surah}-${hit.fromAyah}"
}
