package io.github.muntasimulhaque.quran.playback

import io.github.muntasimulhaque.quran.data.WordSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class WordSnapsTest {

    @Test
    fun `a measured start replaces the word it names`() {
        val snaps = parse("husary 262 2 1000")
        val base = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        val applied = snaps.apply("husary", 262, base)
        assertEquals(listOf(0L, 1000L), applied.map { it.startMs })
        assertEquals(1000L, applied[0].endMs)
        assertEquals(1440L, applied[1].endMs)
    }

    @Test
    fun `a word the aligner left out takes its measured place`() {
        val snaps = parse("husary 262 2 1000")
        val base = listOf(segment(1, 0, 840), segment(3, 1040, 1440))
        val applied = snaps.apply("husary", 262, base)
        assertEquals(listOf(1, 2, 3), applied.map { it.wordTo })
        assertEquals(listOf(0L, 1000L, 1040L), applied.map { it.startMs })
        assertEquals(1000L, applied[0].endMs)
        assertEquals(1040L, applied[1].endMs)
    }

    @Test
    fun `a table that would run past the ayah leaves the base table`() {
        val snaps = parse("husary 262 2 5000")
        val base = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        val applied = snaps.apply("husary", 262, base)
        assertSame(base, applied)
    }

    @Test
    fun `a span is left whole`() {
        val snaps = parse("husary 262 2 1000")
        val span = listOf(
            WordSegment(wordFrom = 0, wordTo = 2, startMs = 0, endMs = 2000),
            segment(3, 2000, 3000),
        )
        assertSame(span, snaps.apply("husary", 262, span))
    }

    @Test
    fun `a correction belongs to its own recitation and ayah`() {
        val snaps = parse("husary 262 2 1000")
        val base = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertSame(base, snaps.apply("minshawi", 262, base))
        assertSame(base, snaps.apply("husary", 263, base))
    }

    @Test
    fun `an unreadable line is ignored`() {
        val snaps = parse(
            """
            # reciter ayah word startMs
            husary 262 2 1000
            husary 262 x 1000
            husary 7000 2 1000
            husary 262 0 1000
            husary 262 2 -1
            """.trimIndent(),
        )
        val base = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(listOf(0L, 1000L), snaps.apply("husary", 262, base).map { it.startMs })
    }

    private fun parse(table: String) = WordSnaps.parse(table.lineSequence())

    private fun segment(word: Int, startMs: Long, endMs: Long) =
        WordSegment(wordFrom = word - 1, wordTo = word, startMs = startMs, endMs = endMs)
}
