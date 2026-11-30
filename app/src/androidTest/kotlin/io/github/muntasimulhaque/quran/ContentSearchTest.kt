package io.github.muntasimulhaque.quran

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.core.Search
import io.github.muntasimulhaque.quran.data.ContentDatabase
import io.github.muntasimulhaque.quran.data.PackCatalog
import io.github.muntasimulhaque.quran.data.PackStore
import io.github.muntasimulhaque.quran.data.PackType
import io.github.muntasimulhaque.quran.data.ReferenceNote
import io.github.muntasimulhaque.quran.data.SearchHit
import io.github.muntasimulhaque.quran.data.SearchPage
import io.github.muntasimulhaque.quran.data.SearchRequest
import io.github.muntasimulhaque.quran.data.SearchSources
import io.github.muntasimulhaque.quran.data.SavedAyah
import io.github.muntasimulhaque.quran.data.SearchArabicLine
import io.github.muntasimulhaque.quran.data.arabicLineFor
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Search runs against the shipped database, through the same code the app
 * calls, in the app's own process where the content assets already live.
 *
 * The Arabic path is checked for exact match ranges over the visible text,
 * the English path for diacritic-insensitive matching, plus surah names,
 * references, word meanings, and the tafsir packs the reader enabled.
 */
@RunWith(AndroidJUnit4::class)
class ContentSearchTest {

    private lateinit var content: ContentDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val catalog = PackCatalog.load(context)
        val store = PackStore(context)
        // Development and test builds carry every pack inside the app, so the
        // library can be assembled with no network at all.
        for (id in listOf(
            "translation-saheeh-en",
            "tafsir-ibn-kathir-en",
            "words-en",
            "translation-al-bayan-bn",
        )) {
            store.install(id)
        }
        content = runBlocking {
            ContentDatabase.open(
                context,
                catalog,
                store.installed(),
                listOf(
                    "translation-saheeh-en",
                    "tafsir-ibn-kathir-en",
                    "words-en",
                    "translation-al-bayan-bn",
                ),
            )
        }
    }

    @After
    fun tearDown() {
        content.close()
    }

    private fun request(
        query: String,
        translations: Boolean = true,
        tafsir: Boolean = true,
        limit: Int = 50,
    ): SearchRequest {
        val packs = content.packs().filter { it.installed }
        return SearchRequest(
            query = Search.parse(query)!!,
            translationPacks = if (translations) {
                packs.filter { it.type == PackType.Translation }.map { it.id }
            } else {
                emptyList()
            },
            tafsirPacks = if (tafsir) {
                packs.filter { it.type == PackType.Tafsir }.map { it.id }
            } else {
                emptyList()
            },
            packNames = packs.associate { it.id to it.name },
            packLanguages = packs.associate { it.id to it.language },
            limit = limit,
        )
    }

    @Test
    fun arabicSearchFindsAModernSpellingThroughTheRecallIndex() = runBlocking {
        val results = content.search(request("الشيطان", tafsir = false, limit = 20))
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>().firstOrNull()
        assertNotNull("the recall index must find a verse for الشيطان", hit)
        val found = hit ?: return@runBlocking
        assertTrue("the verse must carry a matched word", found.arabicMatchedWords.isNotEmpty())
        assertTrue("the recall count must be reported", results.counts.arabic > 0)
    }

    @Test
    fun aTypedReferenceIsTheOnlyAnswer() = runBlocking {
        val results = content.search(request("kahf 10"))
        assertTrue(
            "a reference must not drag the tafsir sources with it: " + results.hits,
            results.hits.all { it is SearchHit.ReferenceHit || it is SearchHit.SurahHit },
        )
        assertEquals(1, results.counts.reference)
        val reference = results.hits.filterIsInstance<SearchHit.ReferenceHit>().first()
        assertEquals(18, reference.ayah.surah)
        assertEquals(10, reference.ayah.ayah)
    }

    @Test
    fun arabicSearchFindsTheAyahAndMarksItsLetters() = runBlocking {
        val results = content.search(request("\u0627\u0644\u0631\u062d\u0645\u0646", limit = 50))
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.number == 1 }
        assertNotNull("1:1 must be found for ar-Rahman", hit)
        assertTrue("the Arabic match must be reported", results.counts.arabic > 0)
    }

    @Test
    fun englishSearchIgnoresDiacritics() = runBlocking {
        val results = content.search(request("allah", tafsir = false))
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.number == 1 }
        assertNotNull("1:1 must be found for allah", hit)
        assertTrue("the translation must come back", hit!!.translation != null)
        assertTrue(
            "the matched word must be highlighted in the translation",
            hit.translation!!.ranges.isNotEmpty(),
        )
    }

    @Test
    fun surahNamesAreSearchable() = runBlocking {
        val results = content.search(request("kahf"))
        val surah = results.hits.filterIsInstance<SearchHit.SurahHit>().firstOrNull()
        assertEquals(18, surah?.surah?.number)
    }

    @Test
    fun banglaTranslationSearchKeepsItsVowelSigns() = runBlocking {
        // A Bengali vowel sign is a combining mark, and the index keeps it in
        // its token. "সৃষ্টিকুল" carries the vowel sign "ৃ" and is in Al-Fatiha
        // 1:2, so the row must come back with the Bangla translation and its
        // highlight.
        val results = content.search(request("সৃষ্টিকুল", limit = 50))
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.number == 2 }
        assertNotNull("1:2 must be found for সৃষ্টিকুল", hit)
        assertEquals("translation-al-bayan-bn", hit!!.translation?.pack)
        assertTrue(
            "the Bangla word must be highlighted in the translation",
            !hit.translation!!.ranges.isNullOrEmpty(),
        )
    }

    @Test
    fun theReadersOwnNotesAreSearchable() = runBlocking {
        val saved = SavedAyah(
            ayahNumber = 262,
            note = "the Throne verse",
            createdAt = 1_700_000_000_000L,
            noteAt = 1_700_000_000_000L,
            saved = true,
            savedAt = 1_700_000_000_000L,
            marked = true,
        )
        val request = request("throne", translations = false, tafsir = false)
            .copy(notes = listOf(saved))
        val results = content.search(request)
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.number == 262 }
        assertNotNull("the reader's note must be found", hit)
        assertEquals("the note is the row's evidence", "the Throne verse", hit!!.note)
        assertTrue("the matched word must be highlighted", hit.noteRanges.isNotEmpty())
        assertEquals("the note is counted as its own source", 1, results.counts.notes)
        assertEquals(
            "a note-only row draws the note, not the ayah",
            SearchArabicLine.None,
            arabicLineFor(hit),
        )
    }

    @Test
    fun aSaheehFootnoteNumbersClimbThroughItsSurah() {
        // The pack numbers each surah from 1. Al-Fatihah's three notes are
        // 1, 2, and 3; Al-Baqarah opens again on 1 and carries its own run
        // up to 105. 2:255's six notes are the middle of that run.
        val fatihah = content.translations(listOf(1, 2), "translation-saheeh-en")
        assertEquals(listOf(1, 2), fatihah[1]?.footnotes?.map { it.number })
        assertEquals(listOf(3), fatihah[2]?.footnotes?.map { it.number })
        val baqarah = content.translations(listOf(8, 262), "translation-saheeh-en")
        assertEquals(listOf(1), baqarah[8]?.footnotes?.map { it.number })
        assertEquals(listOf(92, 93, 94, 95, 96, 97), baqarah[262]?.footnotes?.map { it.number })
        assertTrue("1:1 must carry its first marker", fatihah[1]?.text.orEmpty().contains("[1]"))
        assertTrue("2:1 must open Al-Baqarah again at 1", baqarah[8]?.text.orEmpty().contains("[1]"))
        assertTrue("2:255 must carry its 92nd marker", baqarah[262]?.text.orEmpty().contains("[92]"))
        assertTrue(
            "the first note must be the publisher's note on Allah",
            fatihah[1]?.footnotes?.firstOrNull()?.text.orEmpty().contains("Allāh is a proper name"),
        )
    }

    @Test
    fun aDeadSaheehMarkerIsNotDrawn() {
        // 7:143's [403] has no body in the publisher's export, so the pack
        // drops it rather than opening an empty sheet. The ayah's two live
        // notes are the 39th and 40th of Al-A'raf.
        assertEquals("7:143", content.ayah(1097)?.verseKey)
        val line = content.translations(listOf(1097), "translation-saheeh-en")[1097]
        assertEquals(listOf(39, 40), line?.footnotes?.map { it.number })
        assertFalse("the lost note must not leave a number", line?.text.orEmpty().contains("[41]"))
    }

    @Test
    fun theSaheehCorrectionCarriesThePublishedReading() {
        assertEquals("3:32", content.ayah(325)?.verseKey)
        val line = content.translations(listOf(325), "translation-saheeh-en")[325]
        assertTrue(
            "3:32 must read the published third person",
            line?.text.orEmpty().contains("if they turn away"),
        )
        assertFalse(
            "3:32 must not carry the export's second person",
            line?.text.orEmpty().contains("if you turn away"),
        )
    }

    @Test
    fun aTranslationSearchRowCarriesNoFootnoteMarkers() = runBlocking {
        val results = content.search(request("Lord", tafsir = false, limit = 100))
        val hit = results.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.number == 2 && it.translation?.pack == "translation-saheeh-en" }
        assertNotNull("1:2 must be found for Lord", hit)
        val text = hit!!.translation?.text.orEmpty()
        assertTrue("the row must carry the translation", text.isNotEmpty())
        assertFalse(
            "a search row has no marker to tap: $text",
            Regex("\\[\\d+]").containsMatchIn(text),
        )
        assertTrue("the match must stay highlighted", hit.translation!!.ranges.isNotEmpty())
    }

    @Test
    fun aBanglaFootnoteCarriesItsPublisherNote() {
        // 2:1 carries the first note in the pack. The reading needs the
        // marker and the note under the same number, or the marker opens
        // nothing.
        assertEquals("2:1", content.ayah(8)?.verseKey)
        val line = content.translations(listOf(8), "translation-al-bayan-bn")[8]
        assertNotNull("2:1 must carry the Bangla translation", line)
        assertTrue("2:1 must carry its marker", line?.text.orEmpty().contains("[1]"))
        assertEquals(listOf(1), line?.footnotes?.map { it.number })
        assertTrue(
            "the note must be the publisher's note",
            line?.footnotes?.firstOrNull()?.text.orEmpty().contains("এ অক্ষরগুলো কুরআনের"),
        )
    }

    @Test
    fun aQulStarWithNoBodyTakesThePublisherNote() {
        // 34:2's QUL row carries a star and no body; the publisher's Word
        // edition has the note, so the marker opens it.
        assertEquals("34:2", content.ayah(3608)?.verseKey)
        val line = content.translations(listOf(3608), "translation-al-bayan-bn")[3608]
        assertNotNull("34:2 must carry the Bangla translation", line)
        assertTrue("34:2 must carry its marker", line?.text.orEmpty().contains("[1]"))
        assertEquals(listOf(1), line?.footnotes?.map { it.number })
        assertTrue(
            "the note must be 34:2's note",
            line?.footnotes?.firstOrNull()?.text.orEmpty().contains("যমীনে যা প্রবেশ করে"),
        )
    }

    @Test
    fun aBanglaAyahCarriesEveryPublisherNote() {
        // 5:103 names four things, and the publisher explains all four. The
        // pack numbers Al-Ma'idah's notes from 1, so these are 4..7.
        assertEquals("5:103", content.ayah(772)?.verseKey)
        val line = content.translations(listOf(772), "translation-al-bayan-bn")[772]
        assertEquals(listOf(4, 5, 6, 7), line?.footnotes?.map { it.number })
        assertTrue("the sentence must carry the seventh marker", line?.text.orEmpty().contains("[7]"))
        assertTrue(
            "the fourth note must explain হাম",
            line?.footnotes?.lastOrNull()?.text.orEmpty().contains("হাম"),
        )
    }

    @Test
    fun banglaSurahNamesAreSearchableAndFollowTheLanguage() = runBlocking {
        // The name the reader says and the name the interface draws both come
        // from the content: search finds a surah by its Bangla name whatever
        // the interface language, and the drawn name follows the reader's own
        // choice (owner decision, 8.2).
        val bangla = content.search(request("ফুসসিলাত"))
        val hit = bangla.hits.filterIsInstance<SearchHit.SurahHit>().firstOrNull()
        assertEquals(41, hit?.surah?.number)

        content.useLanguage("bn")
        assertEquals("আল-ফাতিহা", content.surah(1)?.nameSimple)
        assertEquals("আল-মাসাদ", content.surah(111)?.nameSimple)
        content.useLanguage("en")
        assertEquals("Al-Fatihah", content.surah(1)?.nameSimple)
    }

    @Test
    fun referencesJumpToTheAyah() = runBlocking {
        val results = content.search(request("2:255"))
        val reference = results.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(2, reference?.ayah?.surah)
        assertEquals(255, reference?.ayah?.ayah)
    }

    /**
     * A place the reader typed is answered whatever the chips say.
     *
     * The filter list offers the places a word can be found, and a reference
     * is not one of them: it is the place itself. Every source off is the
     * state a reader reaches by tapping each chip, and a numbered reference
     * and a named one both still land (owner decision, 23.9).
     */
    @Test
    fun aTypedReferenceIsAnsweredWithEverySourceOff() = runBlocking {
        val nothing = SearchSources(
            text = false,
            surahs = false,
            words = false,
            translations = false,
            tafsirs = false,
            notes = false,
        )
        assertTrue("every chip off is a state the sheet can be in", !nothing.any)
        val numbered = content.search(request("2:255", translations = false, tafsir = false).copy(sources = nothing))
        val hit = numbered.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(2, hit?.ayah?.surah)
        assertEquals(255, hit?.ayah?.ayah)

        val named = content.search(
            request("baqara 255", translations = false, tafsir = false).copy(sources = nothing),
        )
        val namedHit = named.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(2, namedHit?.ayah?.surah)
        assertEquals(255, namedHit?.ayah?.ayah)

        // And a juz, which is the same act in another word.
        val juz = content.search(request("juz 30", translations = false, tafsir = false).copy(sources = nothing))
        assertEquals(30, juz.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()?.juz)
    }

    @Test
    fun namedReferencesJumpToTheAyahToo() = runBlocking {
        // The form the design promises and the reader actually types: the
        // surah by name, the ayah by number.
        val named = content.search(request("baqara 255"))
        val hit = named.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(2, hit?.ayah?.surah)
        assertEquals(255, hit?.ayah?.ayah)

        // A name whose article the reader dropped, and an Arabic name.
        val kahf = content.search(request("al kahf 10"))
        assertEquals(18, kahf.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()?.ayah?.surah)
        val nur = content.search(request("\u0627\u0644\u0646\u0648\u0631 24"))
        val nurHit = nur.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(24, nurHit?.ayah?.surah)
        assertEquals(24, nurHit?.ayah?.ayah)

        // A shorter name that begins another name is the nearer surah.
        val nas = content.search(request("nas 1"))
        assertEquals(114, nas.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()?.ayah?.surah)

        // Words that name no surah, and ayahs past a surah's end, are not
        // references; the query stays whatever else it was searched as.
        assertTrue(
            content.search(request("mercy 2")).hits.filterIsInstance<SearchHit.ReferenceHit>().isEmpty(),
        )
        assertTrue(
            content.search(request("baqara 300")).hits.filterIsInstance<SearchHit.ReferenceHit>().isEmpty(),
        )
    }

    @Test
    fun banglaNamedReferencesJumpToTheAyahToo() = runBlocking {
        // The Bangla interface's own name and digits: a reader types the surah
        // the way the reading draws it and the ayah in their own digits, and
        // the reference row must still open 2:7. The short name resolves
        // through the Bengali article and the digit through Character.digit
        // (owner report, 9.1).
        val results = content.search(request("বাকারা ৭"))
        val hit = results.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(2, hit?.ayah?.surah)
        assertEquals(7, hit?.ayah?.ayah)
    }

    @Test
    fun wordMeaningsAreSearchable() = runBlocking {
        val results = content.search(request("mercy", translations = false, tafsir = false))
        assertTrue("a word meaning must match", results.counts.words > 0)
        assertTrue(
            "the matched meaning must be shown",
            results.hits.filterIsInstance<SearchHit.AyahHit>().any { !it.wordMeaning.isNullOrBlank() },
        )
        assertTrue(
            "the word evidence covers the rows the page drew",
            results.counts.words >= results.hits.filterIsInstance<SearchHit.AyahHit>().size,
        )
    }

/**
 * A row's evidence is read with the grammar that found it.
 *
 * The meaning was once re-tested with a substring after the index had
 * already matched the ayah, so a row could be a result with no gloss on it.
 * Finding and evidence now ask one question (owner decision, 24.4).
 */
@Test
fun aWordMeaningResultKeepsItsGlossAndItsWords() = runBlocking {
    val results = content.search(
        request("mercy", translations = false, tafsir = false, limit = SearchPage.SIZE),
    )
    val rows = results.hits.filterIsInstance<SearchHit.AyahHit>()
    assertTrue("a word meaning must match", rows.isNotEmpty())
    for (row in rows) {
        assertNotNull("a meaning row must carry its gloss: " + row.ayah.verseKey, row.wordMeaning)
        assertTrue(
            "a meaning row must carry the words that earned it: " + row.ayah.verseKey,
            row.matchedWordText.isNotEmpty(),
        )
    }
}

/**
 * A missing word list must not cost a reader their suggestions.
 *
 * The sheet always warms one vocabulary. When the reader has no word list
 * for their language on the device, the translations and the surah names
 * still answer, because those are the words they typed (owner decision,
 * 24.4).
 */
@Test
fun aMissingWordPackStillSuggestsAWord() = runBlocking {
    val packs = content.packs().filter { it.installed }
    content.warmSuggestion(
        translations = packs.filter { it.type == PackType.Translation }.map { it.id },
        wordsPack = "words-none-on-this-device",
        sources = SearchSources.ALL,
    )
    val results = content.search(request("mrecy", tafsir = false, limit = 20))
    val suggestion = results.suggestion
    assertNotNull("a misspelling is still offered back without a word list", suggestion)
    assertEquals("mercy", suggestion?.word)
}

@Test
fun aMissingWordPackStillSuggestsASurahName() = runBlocking {
    val packs = content.packs().filter { it.installed }
    content.warmSuggestion(
        translations = packs.filter { it.type == PackType.Translation }.map { it.id },
        wordsPack = "words-none-on-this-device",
        sources = SearchSources.ALL,
    )
    val results = content.search(request("bakara", tafsir = false, limit = 20))
    assertEquals("Al-Baqarah", results.suggestion?.word)
}

    @Test
    fun tafsirPacksAreSearchableWhenEnabled() = runBlocking {
        val results = content.search(request("hypocrites", translations = false))
        assertTrue("Ibn Kathir must match", results.counts.tafsir > 0)
        val hit = results.hits.filterIsInstance<SearchHit.TafsirHitResult>().firstOrNull()
        assertNotNull(hit)
        assertEquals("tafsir-ibn-kathir-en", hit!!.pack)
        assertTrue("the excerpt must carry the match", hit.ranges.isNotEmpty())
        assertTrue("the excerpt must carry a range label", hit.fromAyah >= 1)
    }

    /**
     * The kinds run from the verse outward, each still in Quran order
     * inside itself (owner decision, 28). The exact ordering is
     * pinned by `SearchOrderTest` in the JVM suite, which does not depend on
     * how many of one kind a query happens to return; what this checks is
     * that a real query against the shipped database comes back in that
     * order.
     */
    @Test
    fun resultsRunFromTheVerseOutward() = runBlocking {
        val results = content.search(request("mercy", limit = 200))
        val kinds = results.hits.map { hit ->
            when (hit) {
                is SearchHit.AyahHit -> when {
                    hit.arabicMatchedWords.isNotEmpty() -> 0
                    hit.translation != null -> 1
                    else -> 2
                }
                is SearchHit.TafsirHitResult -> 3
                else -> -1
            }
        }
        val ranked = kinds.filter { it >= 0 }
        assertTrue("a common word must match something", ranked.isNotEmpty())
        assertEquals("the kinds must never run backwards, got: " + kinds, ranked.sorted(), ranked)
        // Within one kind the Book's own order is kept.
        val numbers = results.hits
            .filterIsInstance<SearchHit.AyahHit>()
            .filter { it.translation != null }
            .map { it.ayah.number }
        assertEquals(numbers.sorted(), numbers)
    }

    /**
     * One page, measured from the first statement to the last.
     *
     * The number the reader feels is the time to the first page, not the time
     * to a list of two hundred rows built before any of it was drawn. The
     * ceilings are generous on purpose: this runs on a shared emulator, and a
     * threshold that a loaded machine can miss is a flake rather than a gate.
     * The point of the line is to catch a search that has really regressed,
     * and the printed numbers are the evidence a person reads (owner decision,
     * 24.4).
     */
    @Test
    fun firstPageIsFastWhenWarm() = runBlocking {
        suspend fun measure(label: String, query: String, tafsir: Boolean): Long {
            // Warm the page cache and the tafsir index, then take the median of
            // five runs: one loaded run is a fact about the machine.
            repeat(2) { content.search(request(query, tafsir = tafsir, limit = SearchPage.SIZE)) }
            val times = (1..5).map {
                val started = android.os.SystemClock.uptimeMillis()
                content.search(request(query, tafsir = tafsir, limit = SearchPage.SIZE))
                android.os.SystemClock.uptimeMillis() - started
            }.sorted()
            println("SEARCH_PAGE $label median=${times[2]}ms all=${times.joinToString(",")}")
            return times[2]
        }
        measure("mercy", "mercy", tafsir = true)
        val reference = measure("reference", "2:255", tafsir = true)
        val common = measure("common", "mercy", tafsir = true)
        val broad = measure("broad", "the", tafsir = false)
        assertTrue("a typed reference must be a direct hit, took $reference ms", reference < 500)
        assertTrue("a warm page must stay under two seconds on an emulator, took $common ms", common < 2000)
        assertTrue("a broad query's first page must stay under three seconds, took $broad ms", broad < 3000)
    }

    /**
     * A page is a page of ayahs, not of raw gloss rows.
     *
     * The word list's first eight hundred rows for "the" reached only 178
     * ayahs, so a page of two hundred was underfilled before the reader
     * scrolled (owner report). A page of the query now asks the ayahs.
     */
    @Test
    fun aBroadGlossQueryFillsItsPage() = runBlocking {
        val results = content.search(
            request("the", translations = false, tafsir = false, limit = SearchPage.SIZE),
        )
        assertEquals(
            "a page of forty must hold forty rows when the Book has more",
            SearchPage.SIZE,
            results.hits.size,
        )
        assertTrue("and it must say another page follows", results.hasMore)
    }

    /** Every match can be reached, not only the first two hundred. */
    @Test
    fun aSearchCanBePagedPastTwoHundredRows() = runBlocking {
        val session = content.session(request("the", tafsir = false, limit = SearchPage.SIZE))
        val seen = LinkedHashSet<String>()
        var pages = 0
        var rows = 0
        while (pages < 8) {
            val page = session.page()
            if (page.hits.isEmpty()) break
            for (hit in page.hits) {
                assertTrue("a row must not repeat across pages: ${hit}", seen.add(hit.toString()))
            }
            rows += page.hits.size
            pages++
            if (!page.hasMore) break
        }
        assertTrue("six pages must be reachable, got $rows rows in $pages pages", rows > 200)
    }

    /**
     * A one letter Arabic word is a word.
     *
     * ق opens Surah Qaf. The field used to refuse it as too short, and a prefix
     * of one letter would answer with most of the Book (owner decision, 24.4).
     */
    @Test
    fun aOneLetterArabicQueryFindsItsVerse() = runBlocking {
        val results = content.search(
            request("ق", translations = false, tafsir = false, limit = SearchPage.SIZE),
        )
        assertTrue("ق must be a search the field accepts", results.totalResults > 0)
        assertTrue(
            "and it must find Surah Qaf's opening verses: ${results.hits}",
            results.hits.filterIsInstance<SearchHit.AyahHit>()
                .any { it.ayah.surah == 50 },
        )
    }

    /** A Bangla word is reachable in both index languages, danda or not. */
    @Test
    fun aBanglaWordIsReachable() = runBlocking {
        // The word this probe takes from the pack's own text, folded the way a
        // query is folded. The phrase across a danda is a schema 2 promise and
        // is gated in tools; this holds for a pack of either schema.
        val results = content.search(
            request("রহমান", translations = true, tafsir = false, limit = SearchPage.SIZE),
        )
        assertTrue(
            "a Bangla word must find its verse",
            results.hits.filterIsInstance<SearchHit.AyahHit>().isNotEmpty(),
        )
    }

    /** Every tafsir row says why it is here, and says it in visible words. */
    @Test
    fun aTafsirResultCarriesVisibleEvidence() = runBlocking {
        val results = content.search(request("hypocrites", translations = false, limit = SearchPage.SIZE))
        val hits = results.hits.filterIsInstance<SearchHit.TafsirHitResult>()
        assertTrue("the tafsir must match", hits.isNotEmpty())
        for (hit in hits) {
            assertTrue("a tafsir row must carry a highlight", hit.ranges.isNotEmpty())
            assertTrue("a tafsir row must not draw markup: ${hit.text.take(60)}", !hit.text.contains("<p>"))
            assertTrue("the excerpt must be the passage's text", hit.text.isNotBlank())
        }
    }

    @Test
    fun disabledPacksStayOutOfTheResults() = runBlocking {
        val results = content.search(request("hypocrites", translations = false, tafsir = false))
        assertEquals(0, results.counts.tafsir)
    }

    @Test
    fun everythingReportsWhereItMatched() = runBlocking {
        val results = content.search(request("mercy"))
        assertTrue("the answer must hold rows", results.totalResults > 0)
        val sources = results.counts
        assertTrue(
            "at least two sources should match a common word",
            listOf(sources.arabic, sources.translation, sources.words, sources.tafsir)
                .count { it > 0 } >= 2,
        )
        assertTrue(
            "the rows a reader holds cannot exceed the plan row count",
            results.hits.size <= results.totalResults,
        )
        assertTrue(
            "the evidence sum is a different number from the row count",
            results.counts.evidenceHits > 0,
        )
    }

    /**
     * Quotes ask for adjacency, not for the same words somewhere in the ayah.
     * The Night of Decree is 97:1; the same three words in another order are
     * not the phrase the reader quoted, and must not land there.
     */
    @Test
    fun aQuotedPhraseMatchesOnlyAdjacentWords() = runBlocking {
        val phrase = content.search(request("\"night of decree\"", tafsir = false, limit = 50))
        val found = phrase.hits.filterIsInstance<SearchHit.AyahHit>()
            .firstOrNull { it.ayah.surah == 97 && it.ayah.ayah == 1 }
        assertNotNull("the quoted phrase must find 97:1", found)
        val reversed = content.search(request("\"decree night of\"", tafsir = false, limit = 50))
        assertTrue(
            "the same words in another order are not the phrase",
            reversed.hits.filterIsInstance<SearchHit.AyahHit>()
                .none { it.ayah.surah == 97 && it.ayah.ayah == 1 },
        )
    }

    @Test
    fun aJuzReferenceLandsOnItsFirstAyah() = runBlocking {
        val results = content.search(request("juz 30", tafsir = false))
        val hit = results.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertNotNull("juz 30 must land on its first ayah", hit)
        assertEquals("juz 30 opens An-Naba", 78, hit?.ayah?.surah)
        assertEquals(1, hit?.ayah?.ayah)
        assertEquals(30, hit?.juz)
        assertEquals(1, results.counts.reference)
        val bangla = content.search(request("\u09AA\u09BE\u09B0\u09BE \u09E9\u09E6", tafsir = false))
        val banglaHit = bangla.hits.filterIsInstance<SearchHit.ReferenceHit>().firstOrNull()
        assertEquals(30, banglaHit?.juz)
        assertEquals(hit?.ayah?.number, banglaHit?.ayah?.number)
        val past = content.search(request("juz 31", tafsir = false))
        assertTrue(
            "a juz past the thirtieth is not a place",
            past.hits.filterIsInstance<SearchHit.ReferenceHit>().isEmpty(),
        )
    }

    @Test
    fun aReferencePastTheSurahsEndCarriesItsNote() = runBlocking {
        val results = content.search(
            request("2:287", translations = false, tafsir = false)
                .copy(sources = SearchSources(text = true, surahs = true)),
        )
        assertEquals(0, results.totalResults)
        assertEquals(ReferenceNote.SurahAyahs(2, 286), results.referenceNote)
    }

    @Test
    fun aSurahPastTheBookCarriesItsNote() = runBlocking {
        val results = content.search(
            request("999:1", translations = false, tafsir = false)
                .copy(sources = SearchSources(text = true, surahs = true)),
        )
        assertEquals(0, results.totalResults)
        assertEquals(ReferenceNote.BookSurahs(114), results.referenceNote)
    }

    @Test
    fun aMisspellingCarriesOneSuggestion() = runBlocking {
        // The sheet warms the vocabulary when it opens; the test does what the
        // reader's sheet does, so the number below is the number a reader
        // meets on their first misspelling.
        val packs = content.packs().filter { it.installed }
        content.warmSuggestion(
            translations = packs.filter { it.type == PackType.Translation }.map { it.id },
            wordsPack = ContentDatabase.wordsPackId("en"),
            sources = SearchSources.ALL,
        )
        val warm = android.os.SystemClock.uptimeMillis()
        val results = content.search(request("mrecy", tafsir = false, limit = 20))
        println("SUGGEST_TIMING warm=" + (android.os.SystemClock.uptimeMillis() - warm))
        assertEquals(0, results.totalResults)
        val suggestion = results.suggestion
        assertNotNull("a misspelled word must be offered back", suggestion)
        assertEquals("mercy", suggestion?.word)
        assertEquals("mercy", suggestion?.query)
    }

    @Test
    fun aMisspelledSurahNameIsOfferedAsItself() = runBlocking {
        // The reader who typed bakara meant Al-Baqarah, and the sheet says so
        // as one tap: the name is offered in the shape the interface draws it
        // in, and the search the tap runs finds the surah.
        val packs = content.packs().filter { it.installed }
        content.warmSuggestion(
            translations = packs.filter { it.type == PackType.Translation }.map { it.id },
            wordsPack = ContentDatabase.wordsPackId("en"),
            sources = SearchSources.ALL,
        )
        val results = content.search(request("bakara", tafsir = false, limit = 20))
        assertEquals(0, results.totalResults)
        val suggestion = results.suggestion
        assertNotNull("a misspelled surah name must be offered back", suggestion)
        assertEquals("Al-Baqarah", suggestion?.word)
        assertEquals("Al-Baqarah", suggestion?.query)
    }

    @Test
    fun aSurahTypedAsOneWordIsFound() = runBlocking {
        val results = content.search(request("yasin", tafsir = false))
        val hit = results.hits.filterIsInstance<SearchHit.SurahHit>().firstOrNull()
        assertNotNull("yasin must find Ya-Sin, whose stored name carries a hyphen", hit)
        assertEquals(36, hit?.surah?.number)
    }

    @Test
    fun aQualifierWordDoesNotHideTheSurah() = runBlocking {
        val results = content.search(request("surah baqarah", tafsir = false))
        val hit = results.hits.filterIsInstance<SearchHit.SurahHit>().firstOrNull()
        assertNotNull("surah baqarah must find Al-Baqarah", hit)
        assertEquals(2, hit?.surah?.number)
    }
}
