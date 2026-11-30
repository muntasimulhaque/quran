package io.github.muntasimulhaque.quran.data

import io.github.muntasimulhaque.quran.core.SearchQuery
import io.github.muntasimulhaque.quran.core.WordGrammar

data class Surah(
    val number: Int,
    val nameArabic: String,
    val nameSimple: String,
    val nameLatin: String,
    val revelationPlace: String,
    val versesCount: Int,
    val bismillahPre: Boolean = false,
    /**
     * The name in Bangla script, the way a Bangla reader says it. The content
     * carries one for every surah; the reading replaces [nameSimple] with it
     * when the reader's language is Bangla, and search matches it in any
     * language (owner decision, 8.2).
     */
    val nameBangla: String = "",
)

data class Word(
    val id: Int,
    val position: Int,
    val text: String,
    val translation: String?,
)

data class Ayah(
    val number: Int,
    val surah: Int,
    val ayah: Int,
    val verseKey: String,
    val text: String,
    /** One QPC rule code per character of [text], '0' for no rule. */
    val tajweed: String = "",
)

data class Footnote(val number: Int, val text: String)

data class TranslationText(val text: String, val footnotes: List<Footnote>)

/**
 * One translation of one ayah, with the pack it came from. More than one may
 * be turned on, and each is drawn in its own column under the ayah, so the
 * line carries the name it belongs to rather than staying anonymous.
 */
data class TranslationLine(
    val pack: String,
    val packName: String,
    val language: String,
    val text: TranslationText,
    /**
     * The pack's Bangla name, the catalog's own second name, so a line drawn
     * under a Bangla interface is announced in Bangla. Empty when the catalog
     * carries none, and the English name stands (owner decision, 20.2).
     */
    val packNameBn: String = "",
)

data class WordMeaning(
    val word: String,
    val meaning: String?,
    /** The ayah's tajweed code, cut to this word's own characters. */
    val tajweed: String = "",
)

data class TafsirPassage(
    val source: String,
    val surah: Int,
    val fromAyah: Int,
    val toAyah: Int,
    val text: String,
)

data class Recitation(
    val id: String,
    val name: String,
    val credit: String,
)

data class WordSegment(
    val wordFrom: Int,
    val wordTo: Int,
    val startMs: Long,
    val endMs: Long,
)

data class RecitationAyah(
    val audioPath: String,
    val segments: List<WordSegment>,
)

/**
 * The word under the reciter, with the ayah it belongs to.
 *
 * The ayah rides beside the word because the wash is one state for a page of
 * many ayahs: at a turn the word a row last read can outlive the ayah it was
 * measured on by a frame, and a value that carries its own ayah cannot light
 * the wrong row, whatever a word number happens to fit (owner decision, 22.7).
 */
data class RecitedWord(val ayahNumber: Int, val position: Int)

sealed interface SearchHit {

    data class SurahHit(val surah: Surah) : SearchHit

    /**
     * A direct hit on a reference the reader typed; always first.
     *
     * [juz] is set when the reader named a juz rather than a surah, so the row
     * can answer in the reader's own word: "Juz 30" is what they asked for,
     * and the ayah under it is where the juz opens (owner decision, 22.3).
     * A reference always lands on an ayah, so this row is never a header with
     * nothing to open.
     */
    data class ReferenceHit(val ayah: Ayah, val juz: Int? = null) : SearchHit

    /**
     * One ayah, with every source that matched it. A row can carry the Arabic
     * match, the selected translation, a word meaning, the reader's own note,
     * and one tafsir at once.
     */
    data class AyahHit(
        val ayah: Ayah,
        val arabicMatchedWords: Set<Int>,
        val translation: TranslationHit?,
        val wordMeaning: String?,
        /**
         * The Arabic of the words whose *meaning* matched, in the ayah's own
         * order. A Latin query never matches the Arabic itself, so before this
         * a word-meaning row carried the gloss with nothing to point at: the
         * reader was told a word meant mercy and could not see which word it
         * was. The words are read from the same batched pass as the meanings,
         * never one query per row.
         */
        val matchedWordText: List<String> = emptyList(),
        /**
         * The reader's own note, when the note carried the match. It is an
         * excerpt around the match, never the whole note: a search row is a
         * list result, and the full note opens on the ayah it belongs to.
         */
        val note: String? = null,
        /** Where the query's terms sit in [note], for the row's wash. */
        val noteRanges: List<IntRange> = emptyList(),
    ) : SearchHit

    /** A tafsir passage, which usually spans several ayahs. */
    data class TafsirHitResult(
        val pack: String,
        val packName: String,
        val surah: Int,
        val surahName: String,
        val fromAyah: Int,
        val toAyah: Int,
        val ayah: Ayah,
        val text: String,
        val ranges: List<IntRange>,
    ) : SearchHit
}

/** A matched translation, with the ranges to mark inside it. */
data class TranslationHit(
    val pack: String,
    val packName: String,
    val text: String,
    val ranges: List<IntRange>,
    val footnotes: List<Footnote>,
)

/**
 * How much evidence each source found.
 *
 * These are **evidence counts**, not result counts. One ayah can carry the
 * Arabic, a translation, a word meaning, and a matched note at once: it is one
 * row in the list and four facts behind it, and a source count answers a
 * different question than "how many rows will I see". The number the sheet
 * draws is [SearchResults.totalResults], which counts the ordered plan's
 * unique rows (owner decision, 24.4).
 *
 * Each count is the number of distinct ayahs that source reached, except
 * [tafsir], which counts passages, and [surahs] and [reference], which are
 * leading rows. A source can therefore exceed the number of rows on screen,
 * and that is the honest shape of the facts.
 */
data class SearchCounts(
    val arabic: Int = 0,
    val translation: Int = 0,
    val tafsir: Int = 0,
    val words: Int = 0,
    val surahs: Int = 0,
    /** The reader's own notes that carried the query. */
    val notes: Int = 0,
    /**
     * The ayah a typed reference named. It is not one of the searched
     * sources: it is the row the reader asked for, and the status line owes
     * it a count or a pure reference would read "No matches" above its own
     * row (owner report, 19.7).
     */
    val reference: Int = 0,
) {
    /**
     * Every evidence hit added up. Never draw this as a match count: an ayah
     * that four sources reached is four here and one row in the list. Kept for
     * callers that compare sources with each other; the sheet uses
     * [SearchResults.totalResults].
     */
    val evidenceHits: Int get() = arabic + translation + tafsir + words + surahs + notes + reference

}

/**
 * One search's answer, and how much of it the reader is holding.
 *
 * [hits] is one page of the ordered result list, never the whole list. It was
 * capped at two hundred rows and the cap was the end of the search: a reader
 * whose query matched more was told to narrow it. A page is not a cap now, so
 * the sheet asks for the next one as the list comes near its end and every
 * match can be reached (owner decision, 24.4).
 *
 * [counts] is the number of **rows** each source contributes to the ordered
 * list, not the number of raw matches: one ayah that matched both the Arabic
 * and a translation is one row, and a source count that included it twice
 * would promise a number the list never shows. [total] is the number of rows
 * the whole answer holds.
 *
 * [hasMore] says another page exists, and it is read from the ordered list
 * itself, never guessed from a source's limit, because a source that returned
 * exactly its own limit says nothing about whether the next row exists.
 */
data class SearchResults(
    val hits: List<SearchHit> = emptyList(),
    /**
     * The number of rows the whole ordered answer holds: leading rows, unique
     * ayah rows, and unique tafsir passages. This is the only number the sheet
     * draws as "N matches", and it is counted from the plan, never from the
     * sources' evidence (owner decision, 24.4).
     */
    val totalResults: Int = 0,
    val counts: SearchCounts = SearchCounts(),
    /** The whole answer holds more rows than [hits] shows. */
    val hasMore: Boolean = false,
    /**
     * The legacy cap: a build before 24.4 stopped at two hundred rows and said
     * so. Kept so an older caller's shape still compiles, never set by the
     * paged search, which says [hasMore] instead.
     */
    val capped: Boolean = false,
    /**
     * The one word the reader may have meant, when a query found nothing.
     *
     * It rides here rather than in a channel of its own so the sheet's own key,
     * which pins results to the query that produced them, covers it too: a
     * suggestion can never be drawn under a query it does not belong to
     * (owner decision, 22.3).
     */
    val suggestion: SearchSuggestion? = null,
    /** What a well-formed reference past the Book's end is owed instead of silence. */
    val referenceNote: ReferenceNote? = null,
)

/**
 * The one word a zero-match query is offered back.
 *
 * [word] is the word the sheet names, and [query] is the reader's own query
 * with only that word replaced. A reader who typed three words and misspelled
 * one taps once, not three times, and the other words keep the spelling and
 * the case they were typed in (owner decision, 22.3).
 */
data class SearchSuggestion(val word: String, val query: String)

/**
 * What a reference that names no ayah is owed instead of "No matches".
 *
 * "2:999" is not a place, but it is a question with an answer Al-Baqarah
 * already carries: two hundred and eighty-six ayahs. The sheet draws the count
 * where a search with no matches would otherwise teach query syntax to a
 * reader whose query was well formed (owner decision, 22.3).
 */
sealed interface ReferenceNote {

    /** A surah that exists, and an ayah past its last. */
    data class SurahAyahs(val surah: Int, val ayahs: Int) : ReferenceNote

    /** A surah past the hundred and fourteenth. */
    data class BookSurahs(val surahs: Int) : ReferenceNote
}

/**
 * Which sources one search reads. Everything is on until the reader turns it
 * off: the promise of the search sheet is one field over everything the
 * reader has, and the filters are there for the reader who is drowning in
 * results, not for one who is looking.
 *
 * **A typed reference is not one of these** (owner decision, 23.9). The six
 * fields below are places a word can be found. A reference is the answer
 * itself: a reader who typed 2:255 named one verse, and there is nothing
 * left to narrow, so a chip for it could only ever mean "do not understand
 * 2:255", which is a broken field and not a filter. The typed forms are read
 * on every query by `ContentDatabase.search`, whatever is off here, and the
 * Surah names field keeps its place because a name is a source as well as a
 * place: it also matches names written inside the text.
 */
data class SearchSources(
    val text: Boolean = true,
    val surahs: Boolean = true,
    val words: Boolean = true,
    val translations: Boolean = true,
    val tafsirs: Boolean = true,
    /** The reader's own notes. On by default, like every other source. */
    val notes: Boolean = true,
) {
    /** True while at least one source is on; a search with none has nothing to read. */
    val any: Boolean
        get() = text || surahs || words || translations || tafsirs || notes

    /** The whole library, which is where every search starts. */
    companion object {
        val ALL = SearchSources()

        /**
         * The set a saved window left behind, in the order the flags were
         * written.
         *
         * Six flags is the shape this build saves. Seven is a window saved by
         * the build that still offered a References chip: that flag stood
         * second, and it is dropped rather than shifted into a neighbor, since
         * a reference is not a source any more and the chips after it keep
         * their own answers (owner decision, 23.9). Five is the shape from
         * before notes existed, and a restored window from it has no notes to
         * search, which is the state it was saved in.
         *
         * The arithmetic lives here, beside the six fields it reads, so the
         * JVM suite can pin it without a window: a rotation is the one moment
         * a reader's chips are read back from numbers, and a flag landing in
         * the wrong slot would silently change what their next query read.
         */
        fun fromSavedFlags(flags: List<Boolean>): SearchSources {
            fun on(index: Int) = flags.getOrElse(index) { true }
            return when (flags.size) {
                7 -> SearchSources(
                    text = on(0),
                    surahs = on(1),
                    words = on(3),
                    translations = on(4),
                    tafsirs = on(5),
                    notes = on(6),
                )
                else -> SearchSources(
                    text = on(0),
                    surahs = on(1),
                    words = on(2),
                    translations = on(3),
                    tafsirs = on(4),
                    notes = on(5),
                )
            }
        }
    }
}

/** Everything one search reads, already resolved against the reader's choices. */
data class SearchRequest(
    val query: SearchQuery,
    val translationPacks: List<String> = emptyList(),
    val tafsirPacks: List<String> = emptyList(),
    val packNames: Map<String, String> = emptyMap(),
    val packLanguages: Map<String, String> = emptyMap(),
    /**
     * The word list to read meanings from; English when the reader has none
     * of their language. The default is the companion's own convention for
     * English, so no pack is named by a literal outside the one place that
     * spells ids (owner decision, 20.2).
     */
    val wordsPack: String = ContentDatabase.wordsPackId("en"),
    /** The sources the reader has not filtered out. */
    val sources: SearchSources = SearchSources.ALL,
    /**
     * The reader's own saved notes. They live in the reader's database, not
     * in the content database, so the search sheet hands them in with the
     * request and the content pass matches them beside the packs. The list is
     * small (one row per kept ayah), and only a note with the query's terms
     * becomes a hit.
     */
    val notes: List<SavedAyah> = emptyList(),
    /**
     * How many ordered rows one answer returns. The sheet asks for a page at
     * a time and appends it, so this is a page size and not a cap (owner
     * decision, 24.4).
     */
    val limit: Int = SearchPage.SIZE,
)

/**
 * The size of one page of search results, and the first page's own number.
 *
 * Forty rows is about a screen and a half of a phone and is a page a reader
 * reaches the end of in one gesture: the next page is asked for while the
 * list is still moving, and the wait lands on a row the reader has not
 * reached yet (owner decision, 24.4). The size is here, beside the request
 * that carries it, so the sheet and the database cannot disagree about what a
 * page is.
 */
object SearchPage {
    /** The rows one page returns. */
    const val SIZE = 40
}

enum class PackType {
    Translation,
    Tafsir,
    Script,
    Recitation,
    Words,

    /** A word's root, one table for the whole Book. */
    WordRoot,

    /** The word pronunciation pack: one audio file for each drawn word. */
    WordAudio;

    companion object {
        fun of(raw: String): PackType = ofOrNull(raw) ?: Translation

        /** The type the catalog names, or null when it names none we know. */
        fun ofOrNull(raw: String): PackType? = when (raw) {
            "translation" -> Translation
            "tafsir" -> Tafsir
            "script" -> Script
            "recitation" -> Recitation
            "words" -> Words
            "word-root" -> WordRoot
            "word-audio" -> WordAudio
            else -> null
        }
    }
}

/**
 * One unit of content the reader can have, or not have: the core Quran text,
 * a translation, a tafsir, a word list, a script. The catalog
 * in the app says what exists; the store says what is on this device.
 */
data class ContentPack(
    val id: String,
    val type: PackType,
    val name: String,
    /**
     * The name in Bangla, written by the content build beside the English
     * one. A Bangla interface draws it, and an empty one means the pack has
     * no Bangla name and the English one stands, so a pack added later is
     * never nameless (owner decision, 20.2).
     */
    val nameBn: String = "",
    /**
     * The whole name where the short one is an informal form, a reciter's
     * full name as the credit names it. Blank for every pack that has none,
     * and the chooser falls back to [name] (owner decision, 24.6).
     */
    val nameFull: String = "",
    /** The whole name in Bangla; blank falls back as [nameBn] does. */
    val nameFullBn: String = "",
    /** How the recording is recited: Murattal, Mujawwad, Muallim. */
    val style: String = "",
    /** The style in Bangla; blank falls back to [style]. */
    val styleBn: String = "",
    val language: String,
    val credit: String,
    val license: String,
    val version: String,
    val shipped: Boolean,
    val ayahs: Int,
    val bytes: Long,
    val sha256: String = "",
    val url: String? = null,
    val installed: Boolean = false,
    /**
     * The credit and the license in Bangla, read by the About page when the
     * reader's interface is Bangla and the catalog carries them. Empty when
     * it does not, and the About page then reads the English pair, so a pack
     * added later is never credited in a language nobody wrote for it (owner
     * decision, 8.8).
     */
    val creditBn: String = "",
    val licenseBn: String = "",
)

/**
 * The first ayah of one juz: the whole Book's ayah it lands on, the surah it
 * opens, the ayah within that surah, and the reference it lands on.
 */
data class JuzStart(
    val juz: Int,
    val ayah: Int,
    val surah: Int,
    val surahAyah: Int,
    val verseKey: String,
)

/**
 * One surah of one reciter that is on the device, either downloaded by the
 * reader or bundled in the app's own assets.
 *
 * [bundled] is the one fact the settings page needs to tell the two apart: a
 * bundled surah cannot be removed, because its files travel with the app, so
 * the page shows the word instead of a Remove that would do nothing.
 */
data class DownloadedSurah(
    val surah: Int,
    val name: String,
    val bytes: Long,
    val bundled: Boolean = false,
)

/** Everything one reading row needs: the ayah, its words, and its translations. */
data class ReadingRow(
    val ayah: Ayah,
    val words: List<Word>,
    val translations: List<TranslationLine> = emptyList(),
    val meanings: List<WordMeaning> = emptyList(),
    /** Each drawn word's root, in the verse's order; null where it has none. */
    val roots: List<WordRoot?> = emptyList(),
    /**
     * Each drawn word's grammar and lemma, in the verse's order; null where
     * the held word list has no grammar row, so a sheet from an older pack is
     * the word, its meaning, and its root (owner decision, 18.0).
     */
    val grammar: List<WordGrammar?> = emptyList(),
)

/**
 * A word's triliteral root: the letters as the page writes them, the same
 * letters read out, and how many words in the Quran carry them, so a reader
 * who does not read Arabic script still meets the root the sheet is
 * describing (owner decision, 18.0).
 */
data class WordRoot(val arabic: String, val latin: String, val wordsCount: Int = 0)
