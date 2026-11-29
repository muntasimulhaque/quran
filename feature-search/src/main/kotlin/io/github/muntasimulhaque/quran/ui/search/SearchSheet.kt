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

/** More than a screenful of scroll is not a search; the rest is a narrower query. */
internal const val LIMIT = 200

/**
 * How long a query has to sit still before it is run.
 *
 * A reader's hand outruns their typing: "mercy" arrives as five queries, and
 * each one is a pass over the whole of the reader's library. Five passes at
 * once on a phone are five scans contending for the same four cores, so the
 * results that land are the results of a busy machine rather than a fast one,
 * and the search the owner reported as slow was mostly this (owner report).
 * One search per settled query is both the promise this sheet has
 * always made in its own words and the fastest thing to hand a reader.
 *
 * The wait is short enough to read as instant and long enough to be past the
 * gap between two keys of a fast typist, and the first keystroke pays it too:
 * a reader who types one letter and waits is answered by a real search, not
 * by a search that is still settling.
 */
private const val SETTLE_MILLIS = 120L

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
 * one cancels the one before it (owner report).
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
     * Settled means settled: the query waits [SETTLE_MILLIS] before it runs,
     * because a search per key is a search per word five times over, and a
     * search that gives up early when it is superseded (see `search`) cannot
     * give up work that has already been handed to the database.
     */
    LaunchedEffect(text, content, sources, attempt) {
        val query = Search.parse(text)
        // A typed reference is answered by the grammar itself, so it never
        // needs a source and never asks for one: the chips name where a word
        // can be found, and a place the reader typed is found without them
        // (owner decision, 23.9).
        if (query == null || (!sources.any && !typedReference)) {
            results = SearchResults()
            resultKey = null
            searching = false
            failed = false
            return@LaunchedEffect
        }
        val key = SearchKey(query, sources)
        failed = false
        // Searching starts now, not after the settle: the old results are
        // hidden while the pause runs, so the page never shows an answer to
        // the previous query under the new one.
        searching = true
        delay(SETTLE_MILLIS)
        // The search is blocking work over the reader's whole library, so it
        // runs on a worker; the delay above is where a superseded query is
        // dropped, and the database checks for the same thing between its own
        // passes so a query already inside SQLite gives up at the next source.
        val found = withContext(Dispatchers.IO) {
            runCatching {
                content.search(
                    SearchRequest(
                        query = query,
                        translationPacks = translationPacks,
                        tafsirPacks = tafsirPacks,
                        packNames = packNames,
                        packLanguages = packLanguages,
                        wordsPack = wordsPack,
                        sources = sources,
                        notes = notes,
                        limit = LIMIT,
                    ),
                )
            }
        }
        failed = found.isFailure
        results = found.getOrElse { SearchResults() }
        resultKey = key
        searching = false
    }

    /*
     * The tafsir is the one source too big to read per keystroke, so the app
     * keeps a folded copy of the enabled packs in memory and builds it when
     * the sheet opens rather than inside the reader's first query: opening the
     * sheet is the moment they have said they mean to search, and the build
     * then happens while the field is still empty (owner report).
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
