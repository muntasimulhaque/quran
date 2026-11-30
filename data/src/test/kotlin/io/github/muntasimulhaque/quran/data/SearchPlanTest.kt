package io.github.muntasimulhaque.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The plan a paged search builds, pinned without a database.
 *
 * A page is only honest if the thing behind it is: the order is decided once,
 * a row is one key, and the two numbers are different numbers. [SearchPlan.counts]
 * is evidence, one count per source; [SearchPlan.totalResults] is the rows a
 * reader will see. An ayah four sources reached is four evidence facts and one
 * row, and the two may never be confused (owner decision, 24.4).
 */
class SearchPlanTest {

    private fun ayahKey(
        number: Int,
        arabic: Boolean = false,
        translation: Boolean = false,
        meaning: Boolean = false,
        note: Boolean = false,
    ) = AyahKey(number, arabic, translation, meaning, note)

    private fun firstAyah(surah: Int, ayah: Int): Int? =
        if (surah == 1) ayah else null

    @Test
    fun `a row matched by four sources is one result and four evidence facts`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = listOf(
                ayahKey(7, arabic = true),
                ayahKey(7, translation = true),
                ayahKey(7, meaning = true),
                ayahKey(7, note = true),
            ),
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        assertEquals("one ayah is one row", 1, plan.totalResults)
        assertEquals(1, plan.counts.arabic)
        assertEquals(1, plan.counts.translation)
        assertEquals(1, plan.counts.words)
        assertEquals(1, plan.counts.notes)
        assertEquals("the evidence sum is not the row count", 4, plan.counts.evidenceHits)
        val key = plan.keys.single() as SearchPlanKey.Ayah
        assertTrue("every source stays on the row", key.arabic && key.translation && key.meaning && key.note)
        assertEquals("the strongest source names the group", 0, key.kind)
    }

    @Test
    fun `a note only row is a note, not a word meaning`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = listOf(ayahKey(12, note = true)),
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        assertEquals(1, plan.totalResults)
        assertEquals(1, plan.counts.notes)
        assertEquals(0, plan.counts.words)
        assertEquals(0, plan.counts.arabic)
        assertEquals(2, (plan.keys.single() as SearchPlanKey.Ayah).kind)
    }

    @Test
    fun `each kind keeps the Book's own order and the kinds run outward`() {
        val plan = searchPlan(
            leading = listOf(SearchPlanKey.Surah(2), SearchPlanKey.Reference(262)),
            ayahs = listOf(
                ayahKey(9, meaning = true),
                ayahKey(5, translation = true),
                ayahKey(3, arabic = true),
                ayahKey(1, arabic = true),
                ayahKey(2, meaning = true),
            ),
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        assertEquals(
            listOf("Surah(2)", "Reference(262)", "Ayah(1)", "Ayah(3)", "Ayah(5)", "Ayah(2)", "Ayah(9)"),
            plan.keys.map {
                when (it) {
                    is SearchPlanKey.Surah -> "Surah(${it.number})"
                    is SearchPlanKey.Reference -> "Reference(${it.ayah})"
                    is SearchPlanKey.Ayah -> "Ayah(${it.number})"
                    is SearchPlanKey.Tafsir -> "Tafsir(${it.fromAyah})"
                }
            },
        )
        assertEquals(2, plan.counts.arabic)
        assertEquals(1, plan.counts.translation)
        assertEquals(2, plan.counts.words)
        assertEquals(1, plan.counts.surahs)
        assertEquals(1, plan.counts.reference)
        assertEquals(7, plan.totalResults)
        assertEquals("leading rows are results too", 7, plan.keys.size)
    }

    @Test
    fun `a passage is one key and one the Book cannot place is dropped`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = emptyList(),
            tafsir = listOf(
                TafsirKey("p", 1, 3, 4),
                TafsirKey("p", 1, 3, 4),
                TafsirKey("q", 1, 3, 4),
                TafsirKey("p", 2, 1, 1),
            ),
            firstAyahOf = ::firstAyah,
        )
        assertEquals(2, plan.totalResults)
        assertEquals(2, plan.counts.tafsir)
    }

    @Test
    fun `cutting pages from one plan never repeats or skips a row`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = (1..95).map { ayahKey(it, translation = true) },
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        val pages = plan.keys.chunked(40)
        assertEquals(3, pages.size)
        assertEquals(listOf(40, 40, 15), pages.map { it.size })
        assertEquals((1..95).toList(), pages.flatten().map { (it as SearchPlanKey.Ayah).number })
        assertEquals(95, plan.totalResults)
    }

    @Test
    fun `the old ordering and the plan agree on a real shape`() {
        fun row(number: Int, translation: Boolean) = SearchHit.AyahHit(
            ayah = Ayah(number, 1, number, "1:$number", "text $number"),
            arabicMatchedWords = emptySet(),
            translation = if (translation) {
                TranslationHit("p", "Pack", "text", listOf(0..2), emptyList())
            } else {
                null
            },
            wordMeaning = if (translation) null else "mercy",
        )
        val rows = listOf(row(4, true), row(9, false), row(2, true))
        val (hits, _) = orderSearchHits(emptyList(), rows, emptyList(), limit = 10)
        assertEquals(listOf(2, 4, 9), hits.filterIsInstance<SearchHit.AyahHit>().map { it.ayah.number })
    }

    @Test
    fun `a row carrying a translation and a meaning keeps both on its key`() {
        val hit = SearchHit.AyahHit(
            ayah = Ayah(5, 1, 5, "1:5", "text"),
            arabicMatchedWords = emptySet(),
            translation = TranslationHit("p", "Pack", "text", emptyList(), emptyList()),
            wordMeaning = "mercy",
        )
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = listOf(
                AyahKey(
                    number = hit.ayah.number,
                    translation = hit.translation != null,
                    meaning = hit.wordMeaning != null,
                    note = false,
                ),
            ),
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        val key = plan.keys.single() as SearchPlanKey.Ayah
        assertTrue("the translation evidence is kept", key.translation)
        assertTrue("the meaning evidence is kept", key.meaning)
        assertFalse(key.arabic)
        assertEquals(1, plan.totalResults)
        assertEquals(1, plan.counts.translation)
        assertEquals(1, plan.counts.words)
    }
}
