package io.github.muntasimulhaque.quran.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackClipTest {

    private val clip = PlaybackClip(startMs = 1180, endMs = 60_190)

    @Test
    fun `the player position is the file position plus the clip head`() {
        assertEquals(1180, clipFilePosition(playerPositionMs = 0, clip = clip))
        assertEquals(5180, clipFilePosition(playerPositionMs = 4000, clip = clip))
    }

    @Test
    fun `a file with no clip keeps the player position exactly`() {
        assertEquals(4000, clipFilePosition(playerPositionMs = 4000, clip = null))
        assertEquals(0, clipFilePosition(playerPositionMs = -20, clip = null))
    }

    @Test
    fun `a resume before the clip starts at the top`() {
        assertEquals(0, clipPlayPosition(rememberedMs = 0, clip = clip))
        assertEquals(0, clipPlayPosition(rememberedMs = 600, clip = clip))
        assertEquals(0, clipPlayPosition(rememberedMs = 1180, clip = clip))
    }

    @Test
    fun `a resume inside the clip keeps its offset from the head`() {
        assertEquals(820, clipPlayPosition(rememberedMs = 2000, clip = clip))
    }

    @Test
    fun `a resume at or past the clip starts the ayah again`() {
        assertEquals(0, clipPlayPosition(rememberedMs = 60_190, clip = clip))
        assertEquals(0, clipPlayPosition(rememberedMs = 60_500, clip = clip))
    }

    @Test
    fun `a file with no clip resumes at the remembered file position`() {
        assertEquals(2000, clipPlayPosition(rememberedMs = 2000, clip = null))
    }

    @Test
    fun `a negative remembered position is the top`() {
        assertEquals(0, clipPlayPosition(rememberedMs = -1, clip = clip))
        assertEquals(0, clipPlayPosition(rememberedMs = -1, clip = null))
    }
}
