package io.github.muntasimulhaque.quran.playback

import io.github.muntasimulhaque.quran.data.WordSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecitedWordTest {

    @Test
    fun `nothing is marked before the recitation starts`() {
        val segments = listOf(segment(1, 720, 1200), segment(2, 1280, 1920))
        assertNull(recitedWordAt(segments, 0))
        assertNull(recitedWordAt(segments, 719))
    }

    @Test
    fun `the word stays marked through the gap after its region`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(1, recitedWordAt(segments, 500))
        assertEquals(1, recitedWordAt(segments, 900))
        assertEquals(2, recitedWordAt(segments, 1040))
    }

    @Test
    fun `the last word stays marked to the end of the ayah without an edge`() {
        val segments = listOf(segment(1, 0, 1000), segment(2, 1000, 2000))
        assertEquals(2, recitedWordAt(segments, 1500))
        assertEquals(2, recitedWordAt(segments, 5000))
    }

    @Test
    fun `a repeated phrase walks back with the reciter`() {
        val segments = listOf(
            segment(1, 0, 1000),
            segment(2, 1000, 2000),
            segment(1, 2000, 3000),
            segment(2, 3000, 4000),
        )
        assertEquals(1, recitedWordAt(segments, 2500))
        assertEquals(2, recitedWordAt(segments, 3500))
    }

    @Test
    fun `no word is marked before the first sound, whatever the export says`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertNull(recitedWordAt(segments, 0, firstSpeechMs = 540))
        assertNull(recitedWordAt(segments, 539, firstSpeechMs = 540))
        assertEquals(1, recitedWordAt(segments, 540, firstSpeechMs = 540))
    }

    @Test
    fun `no word is marked from the last sound's own millisecond`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 2880, 4920))
        assertEquals(2, recitedWordAt(segments, 4199, lastSpeechMs = 4200))
        assertNull(recitedWordAt(segments, 4200, lastSpeechMs = 4200))
        assertNull(recitedWordAt(segments, 4201, lastSpeechMs = 4200))
        assertNull(recitedWordAt(segments, 4900, lastSpeechMs = 4200))
    }

    @Test
    fun `a wake on the last sound rests instead of holding the last word`() {
        // The reading schedules its next change at the last sound, so the wake
        // lands exactly on it: the rest must be the same at that millisecond as
        // after it, which is what keeps the last word off the closing pause.
        val segments = listOf(segment(1, 0, 1000), segment(2, 1000, 2000))
        assertNull(recitedWordAt(segments, 2000, lastSpeechMs = 2000))
        assertEquals(2, recitedWordAt(segments, 1999, lastSpeechMs = 2000))
        assertNull(nextWordChangeMs(segments, 2000, lastSpeechMs = 2000))
    }

    @Test
    fun `a gap the export cannot explain rests instead of lying`() {
        val segments = listOf(segment(1, 0, 1000), segment(2, 20_000, 21_000))
        assertEquals(1, recitedWordAt(segments, 5_900))
        assertNull(recitedWordAt(segments, 6_100))
        assertNull(recitedWordAt(segments, 15_000))
        assertEquals(2, recitedWordAt(segments, 20_000))
    }

    @Test
    fun `an edge pair that contradicts itself is no edge`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(1, recitedWordAt(segments, 500, firstSpeechMs = 900, lastSpeechMs = 300))
    }

    @Test
    fun `the first sound at zero is still an edge`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(1, recitedWordAt(segments, 0, firstSpeechMs = 0, lastSpeechMs = 2000))
    }

    @Test
    fun `the first word begins with the measured voice, not a late region`() {
        // Thirty-six ayahs carry a first region that trails the file's own
        // first voice; the reader heard the reciter and saw nothing marked
        // (owner decision, 24.6).
        val segments = listOf(segment(1, 800, 1400), segment(2, 1500, 2000))
        assertNull(recitedWordAt(segments, 199, firstSpeechMs = 200))
        assertEquals(1, recitedWordAt(segments, 200, firstSpeechMs = 200))
        assertEquals(1, recitedWordAt(segments, 799, firstSpeechMs = 200))
        assertEquals(2, recitedWordAt(segments, 1500, firstSpeechMs = 200))
    }

    @Test
    fun `after the voice the next change is the second word`() {
        val segments = listOf(segment(1, 800, 1400), segment(2, 1500, 2000))
        assertEquals(200L, nextWordChangeMs(segments, 0, firstSpeechMs = 200))
        assertEquals(1_300L, nextWordChangeMs(segments, 200, firstSpeechMs = 200))
    }

    @Test
    fun `a first region that already begins at the voice keeps its own bounds`() {
        val segments = listOf(segment(1, 200, 900), segment(2, 1000, 1500))
        assertEquals(1, recitedWordAt(segments, 200, firstSpeechMs = 200))
        assertEquals(1, recitedWordAt(segments, 899, firstSpeechMs = 200))
        assertEquals(2, recitedWordAt(segments, 1000, firstSpeechMs = 200))
    }

    @Test
    fun `without an edge the late region still starts its own word`() {
        val segments = listOf(segment(1, 800, 1400), segment(2, 1500, 2000))
        assertNull(recitedWordAt(segments, 400))
        assertEquals(1, recitedWordAt(segments, 800))
    }

    @Test
    fun `the next change is the first sound`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(540L, nextWordChangeMs(segments, 0, firstSpeechMs = 540))
        assertEquals(1040L, nextWordChangeMs(segments, 0))
    }

    @Test
    fun `the next change is the next word`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(140L, nextWordChangeMs(segments, 900))
    }

    @Test
    fun `the last sound ends the wash`() {
        val segments = listOf(segment(1, 0, 840), segment(2, 1040, 1440))
        assertEquals(560L, nextWordChangeMs(segments, 1440, lastSpeechMs = 2000))
    }

    @Test
    fun `a long gap rests at the hold and wakes again at the next word`() {
        val segments = listOf(segment(1, 0, 1000), segment(2, 20_000, 21_000))
        assertEquals(6_000L, nextWordChangeMs(segments, 0))
        assertEquals(13_000L, nextWordChangeMs(segments, 7_000))
    }

    @Test
    fun `nothing can change after the last word without an edge`() {
        val segments = listOf(segment(1, 0, 1000), segment(2, 1000, 2000))
        assertNull(nextWordChangeMs(segments, 2_000))
    }

    private fun segment(word: Int, startMs: Long, endMs: Long) =
        WordSegment(wordFrom = word - 1, wordTo = word, startMs = startMs, endMs = endMs)
}
