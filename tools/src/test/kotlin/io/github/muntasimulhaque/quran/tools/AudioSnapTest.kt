package io.github.muntasimulhaque.quran.tools

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The arithmetic of the measured word starts, without ffmpeg.
 *
 * The audio decides only where it can: a boundary in a silence moves to the
 * voice that follows, a boundary inside continuous speech is left alone, and
 * a shift shorter than the instrument's own step is not a correction. These
 * four facts are the whole of the table, so they are pinned here rather than
 * only in a device run that needs a gigabyte of audio.
 */
class AudioSnapTest {

    @Test
    fun `a boundary in a silence moves to the voice that follows it`() {
        val regions = listOf(region(1, 0), region(2, 700))
        val runs = listOf(voiced(0, 500), quiet(500, 900), voiced(900, 1400))
        assertEquals(listOf(2 to 900L), wordStarts(regions, runs, 2, 0, 1400, 1400))
    }

    @Test
    fun `a boundary inside the voice is left alone`() {
        val regions = listOf(region(1, 0), region(2, 700))
        val runs = listOf(voiced(0, 1400))
        assertEquals(emptyList<Pair<Int, Long>>(), wordStarts(regions, runs, 2, 0, 1400, 1400))
    }

    @Test
    fun `a shift shorter than the instrument is not a correction`() {
        val regions = listOf(region(1, 0), region(2, 820))
        val runs = listOf(voiced(0, 800), quiet(800, 860), voiced(860, 1400))
        assertEquals(emptyList<Pair<Int, Long>>(), wordStarts(regions, runs, 2, 0, 1400, 1400))
    }

    @Test
    fun `a word with no region takes the onset between its neighbours`() {
        val regions = listOf(region(1, 0), region(3, 1200))
        val runs = listOf(
            voiced(0, 400), quiet(400, 700), voiced(700, 1000),
            quiet(1000, 1200), voiced(1200, 1600),
        )
        assertEquals(listOf(2 to 700L), wordStarts(regions, runs, 3, 0, 1600, 1600))
    }

    @Test
    fun `the first word is pinned to the first voice`() {
        val regions = listOf(region(1, 300), region(2, 1000))
        val runs = listOf(voiced(200, 1400))
        assertEquals(listOf(1 to 200L), wordStarts(regions, runs, 2, 200, 1400, 1400))
    }

    @Test
    fun `a long lead-in is not a head correction`() {
        val regions = listOf(region(1, 2000), region(2, 3000))
        val runs = listOf(voiced(100, 1400), quiet(1400, 2000), voiced(2000, 3400))
        assertEquals(emptyList<Pair<Int, Long>>(), wordStarts(regions, runs, 2, 100, 3400, 3400))
    }

    @Test
    fun `a word after the last region takes its onset`() {
        val regions = listOf(region(1, 0), region(2, 500))
        val runs = listOf(
            voiced(0, 400), quiet(400, 700), voiced(700, 1000),
            quiet(1000, 1200), voiced(1200, 1600),
        )
        assertEquals(
            listOf(2 to 700L, 3 to 1200L),
            wordStarts(regions, runs, 3, 0, 1600, 1600),
        )
    }

    @Test
    fun `a breath before the word is not the onset`() {
        val regions = listOf(region(1, 0), region(2, 800))
        val runs = listOf(
            voiced(0, 500), quiet(500, 650), voiced(650, 720),
            quiet(720, 900), voiced(900, 1400),
        )
        assertEquals(listOf(2 to 900L), wordStarts(regions, runs, 2, 0, 1400, 1400))
    }

    private fun region(word: Int, startMs: Long) =
        RecitationSegments.Region(
            wordFrom = word - 1,
            wordTo = word,
            startMs = startMs,
            endMs = startMs,
        )

    private fun voiced(startMs: Long, endMs: Long) =
        AudioProbe.Run(voiced = true, startMs = startMs, endMs = endMs)

    private fun quiet(startMs: Long, endMs: Long) =
        AudioProbe.Run(voiced = false, startMs = startMs, endMs = endMs)
}
