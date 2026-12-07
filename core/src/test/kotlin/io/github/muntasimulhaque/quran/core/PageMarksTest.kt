package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The samples the page cuts out of the reading's own words, and the eight
 * ayahs it reads to cut them: a sign the text does not carry yields nothing,
 * and the verse's ornament, which the app draws, has no sign at all
 * (owner decision, 2.4).
 */
class PageMarksTest {

    @Test
    fun `every sign is found on the word that carries it`() {
        assertEquals("مَثَلًا\u200Cۘ", PageMark.STOP.sample("قَبْلَ مَثَلًا\u200Cۘ بَعْدَ"))
        assertEquals("۞إِنَّ", PageMark.QUARTER.sample("۞إِنَّ ٱللَّهَ"))
        assertEquals("رَيۡبَ\u200Cۛ", PageMark.ONE_OF_PAIR.sample("لَا رَيۡبَ\u200Cۛ فِيهِ\u200Cۛ"))
        assertEquals("ٱلۡمَوۡتِ\u200Cۚ", PageMark.EITHER.sample("حَذَرَ ٱلۡمَوۡتِ\u200Cۚ وَٱللَّهُ"))
    }

    @Test
    fun `the sajda sample is the last word and the sign`() {
        assertEquals("يَسۡــَٔمُونَ ۩", PageMark.SAJDAH.sample("وَهُمۡ لَا يَسۡــَٔمُونَ ۩"))
    }

    @Test
    fun `a sign the text does not carry yields no sample`() {
        assertNull(PageMark.SAKTAH.sample("مَثَلًا\u200Cۘ"))
        assertNull(PageMark.STOP.sample(""))
    }

    @Test
    fun `the verse's ornament has no sign and no sample`() {
        assertNull(PageMark.AYAH_END.sign)
        assertNull(PageMark.AYAH_END.sample("anything"))
    }

    @Test
    fun `the sample ayahs are the eight the page reads`() {
        assertEquals(listOf(9, 12, 20, 26, 32, 33, 252, 4256), PageMark.SAMPLE_AYAHS)
    }

    @Test
    fun `every mark belongs to one of the three groups`() {
        assertEquals(
            listOf(PageMark.AYAH_END, PageMark.QUARTER, PageMark.SAJDAH),
            PageMark.entries.filter { it.group == PageMarkGroup.PLACES },
        )
        assertEquals(
            listOf(
                PageMark.STOP,
                PageMark.NO_STOP,
                PageMark.EITHER,
                PageMark.CARRY_ON,
                PageMark.STOP_PREFERRED,
                PageMark.ONE_OF_PAIR,
            ),
            PageMark.entries.filter { it.group == PageMarkGroup.STOPS },
        )
        assertEquals(
            listOf(PageMark.SAKTAH),
            PageMark.entries.filter { it.group == PageMarkGroup.PAUSE },
        )
    }
}
