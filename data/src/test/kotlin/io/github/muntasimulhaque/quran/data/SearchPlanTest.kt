package io.github.muntasimulhaque.quran.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The plan a paged search builds, pinned without a database.
 *
 * A page is only honest if the thing behind it is: the order is decided once,
 * a row is one key, and the counts are counted from the same keys the pages are
 * cut from. That is arithmetic, so it is tested here rather than on a device
 * (owner decision, 24.4).
 */
class SearchPlanTest {

    private fun ayahKey(number: Int, kind: Int, meaning: Boolean = false, note: Boolean = false) =
        AyahKey(number, kind, meaning, note)

    private fun firstAyah(surah: Int, ayah: Int): Int? =
        if (surah == 1) ayah else null

    @Test
    fun `a row matched by three sources is one row counted once`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = listOf(
                ayahKey(7, kind = 0),
                ayahKey(7, kind = 1),
                ayahKey(7, kind = 2, meaning = true),
            ),
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        assertEquals("one ayah is one row", 1, plan.keys.size)
        assertEquals("the strongest source owns the row", 1, plan.counts.arabic)
        assertEquals(0, plan.counts.translation)
        assertEquals(0, plan.counts.words)
        assertEquals(1, plan.counts.total)
        // The row keeps the evidence the other sources found.
        val key = plan.keys.single() as SearchPlanKey.Ayah
        assertTrue("the meaning is still evidence", key.meaning)
        assertEquals(0, key.kind)
    }

    @Test
    fun `each kind keeps the Book's own order and the kinds run outward`() {
        val plan = searchPlan(
            leading = listOf(SearchPlanKey.Surah(2), SearchPlanKey.Reference(262)),
            ayahs = listOf(
                ayahKey(9, kind = 2),
                ayahKey(5, kind = 1),
                ayahKey(3, kind = 0),
                ayahKey(1, kind = 0),
                ayahKey(2, kind = 2),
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
        assertEquals(2, plan.keys.size)
        assertEquals(2, plan.counts.tafsir)
    }

    @Test
    fun `cutting pages from one plan never repeats or skips a row`() {
        val plan = searchPlan(
            leading = emptyList(),
            ayahs = (1..95).map { ayahKey(it, kind = 1) },
            tafsir = emptyList(),
            firstAyahOf = ::firstAyah,
        )
        val pages = plan.keys.chunked(40)
        assertEquals(3, pages.size)
        assertEquals(listOf(40, 40, 15), pages.map { it.size })
        assertEquals((1..95).toList(), pages.flatten().map { (it as SearchPlanKey.Ayah).number })
        assertEquals(95, plan.counts.total)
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
}
