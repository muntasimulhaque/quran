package io.github.muntasimulhaque.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The order a reader reads search results in, pinned without a device.
 *
 * The first cut of this contract was written as an instrumented assertion on
 * one query, and the query returned so many translation matches that the cap
 * hid the other kinds, so the assertion failed on the test's own assumption
 * rather than on the order. The order is a pure function now; this is its
 * test.
 */
class SearchOrderTest {

    private fun ayah(number: Int, arabic: Int = 0, translation: Boolean = false, meaning: String? = null) =
        SearchHit.AyahHit(
            ayah = Ayah(number, 1, number, "1:$number", "text $number"),
            arabicMatchedWords = (1..arabic).toSet(),
            translation = if (translation) {
                TranslationHit("p", "Pack", "text", emptyList(), emptyList())
            } else {
                null
            },
            wordMeaning = meaning,
        )

    private fun tafsir(from: Int, pack: String = "p") = SearchHit.TafsirHitResult(
        pack = pack,
        packName = pack,
        surah = 1,
        surahName = "Al-Fatihah",
        fromAyah = from,
        toAyah = from,
        ayah = Ayah(from, 1, from, "1:$from", "text"),
        text = "excerpt",
        ranges = emptyList(),
    )

    @Test
    fun theKindsRunFromTheVerseOutward() {
        val (hits, capped) = orderSearchHits(
            leading = emptyList(),
            ayahHits = listOf(
                ayah(5, translation = true),
                ayah(3, arabic = 1),
                ayah(9, meaning = "mercy"),
                ayah(1, arabic = 1),
            ),
            tafsirHits = listOf(tafsir(7), tafsir(2)),
            limit = 50,
        )
        assertFalse(capped)
        val numbers = hits.filterIsInstance<SearchHit.AyahHit>().map { it.ayah.number }
        // Arabic 1 and 3 first, then the translation 5, then the meaning 9.
        assertEquals(listOf(1, 3, 5, 9), numbers)
        val tafsirNumbers = hits.filterIsInstance<SearchHit.TafsirHitResult>().map { it.ayah.number }
        assertEquals(listOf(2, 7), tafsirNumbers)
        assertEquals("the tafsir is the last group", 6, hits.size)
    }

    @Test
    fun aSurahAndAReferenceComeBeforeEveryAyah() {
        val reference = SearchHit.ReferenceHit(Ayah(255, 2, 255, "2:255", "text"))
        val surah = SearchHit.SurahHit(Surah(2, "البقرة", "Al-Baqarah", "Al-Baqarah", "madinah", 286))
        val (hits, _) = orderSearchHits(
            leading = listOf(surah, reference),
            ayahHits = listOf(ayah(1, arabic = 1)),
            tafsirHits = emptyList(),
            limit = 50,
        )
        assertEquals(surah, hits[0])
        assertEquals(reference, hits[1])
        assertEquals(1, (hits[2] as SearchHit.AyahHit).ayah.number)
    }

    @Test
    fun anAyahMatchedTwiceRanksByItsStrongestSource() {
        // Matched in both the Arabic and the translation: it ranks with the
        // Arabic group but still carries its translation, so the row loses
        // nothing it used to show.
        val (hits, _) = orderSearchHits(
            leading = emptyList(),
            ayahHits = listOf(ayah(10, arabic = 1, translation = true), ayah(2, translation = true)),
            tafsirHits = emptyList(),
            limit = 50,
        )
        val numbers = hits.filterIsInstance<SearchHit.AyahHit>().map { it.ayah.number }
        assertEquals(listOf(10, 2), numbers)
        assertTrue((hits[0] as SearchHit.AyahHit).translation != null)
    }

    @Test
    fun aPassageIsNotShownOncePerAyahItCovers() {
        val (hits, _) = orderSearchHits(
            leading = emptyList(),
            ayahHits = emptyList(),
            tafsirHits = listOf(tafsir(2), tafsir(2), tafsir(4, pack = "q"), tafsir(4, pack = "q")),
            limit = 50,
        )
        assertEquals(2, hits.size)
    }

    @Test
    fun theCapKeepsTheOrderAndSaysItWasCapped() {
        val (hits, capped) = orderSearchHits(
            leading = emptyList(),
            ayahHits = (1..10).map { ayah(it, arabic = 1) },
            tafsirHits = emptyList(),
            limit = 4,
        )
        assertTrue(capped)
        assertEquals(listOf(1, 2, 3, 4), hits.filterIsInstance<SearchHit.AyahHit>().map { it.ayah.number })
    }
}

/**
 * The one thing the filter list does not offer, pinned without a device.
 *
 * A typed reference is a place the reader asked for, not a kind of source; it
 * is read on every query and never gated by the chips (owner decision, 23.9).
 * A chip for it could only ever mean "this field does not understand 2:255",
 * so the sheet offers none, and the six it does offer name places a word can
 * be found. Removing a field from the data class is what makes the rule hold:
 * there is no flag left to consult.
 */
class SearchSourcesTest {

    @Test
    fun everySourceNamesAPlaceAWordCanBeFound() {
        // Six fields, and none of them is a reference: the list is the whole
        // set a reader can narrow, and each one is a column a word matches.
        val all = SearchSources.ALL
        assertTrue(all.text)
        assertTrue(all.surahs)
        assertTrue(all.words)
        assertTrue(all.translations)
        assertTrue(all.tafsirs)
        assertTrue(all.notes)
    }

    @Test
    fun aSourceTheReaderHasNotGotIsNotCounted() {
        // Turning everything off is the one state the sheet answers by asking
        // for a source; nothing else may make the set look empty.
        assertTrue(SearchSources.ALL.any)
        val one = SearchSources(text = true, surahs = false, words = false, translations = false, tafsirs = false, notes = false)
        assertTrue(one.any)
        val none = SearchSources(text = false, surahs = false, words = false, translations = false, tafsirs = false, notes = false)
        assertFalse(none.any)
    }

    @Test
    fun aWindowSavedBeforeThisBuildKeepsEveryChipItCouldHaveMeant() {
        // Seven flags is the shape the References chip left: text, surahs,
        // REFERENCES, words, translations, tafsirs, notes. The reference flag
        // is dropped, and every chip after it keeps its own answer rather than
        // sliding one slot and silently turning the wrong source off.
        val seven = listOf(true, false, false, true, false, true, false)
        val restored = SearchSources.fromSavedFlags(seven)
        assertTrue("the text chip keeps its own answer", restored.text)
        assertFalse("the source names chip is off", restored.surahs)
        assertTrue("words keep the fourth flag, not the third", restored.words)
        assertFalse("translations keep the fifth flag", restored.translations)
        assertTrue("tafsirs keep the sixth flag", restored.tafsirs)
        assertFalse("notes keep the seventh flag", restored.notes)
    }

    @Test
    fun thisBuildsOwnSavedWindowReadsBackAsItWasWritten() {
        val saved = listOf(false, true, false, true, false, true)
        val restored = SearchSources.fromSavedFlags(saved)
        assertEquals(
            SearchSources(
                text = false,
                surahs = true,
                words = false,
                translations = true,
                tafsirs = false,
                notes = true,
            ),
            restored,
        )
    }

    @Test
    fun aWindowThatPredatesNotesReadsAsTheNotesItNeverHad() {
        // Five flags: there was no notes source when it was written, so the
        // list restores with no notes to search and everything else intact.
        val five = listOf(true, false, true, false, false)
        val restored = SearchSources.fromSavedFlags(five)
        assertTrue(restored.text)
        assertFalse(restored.surahs)
        assertTrue(restored.words)
        assertFalse(restored.translations)
        assertFalse(restored.tafsirs)
        assertTrue("a source the window never had reads as on, its default", restored.notes)
    }
}
