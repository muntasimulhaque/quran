package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SegmentCodecTest {

    @Test
    fun `four regions numbers become eight bytes and come back`() {
        val bytes = SegmentCodec.encode(longArrayOf(0, 1, 50, 510, 1, 2, 520, 1180))
        assertArrayEquals(
            byteArrayOf(
                0x02, 0x00, 0x01, 0x32, 0xFE.toByte(), 0x03,
                0x01, 0x02, 0x88.toByte(), 0x04, 0x9C.toByte(), 0x09,
            ),
            bytes,
        )
        assertArrayEquals(longArrayOf(0, 1, 50, 510, 1, 2, 520, 1180), SegmentCodec.decode(bytes))
    }

    @Test
    fun `a long millisecond takes three bytes and an empty list takes one`() {
        val bytes = SegmentCodec.encode(longArrayOf(0, 1, 0, 600_000))
        assertEquals(1 + 1 + 1 + 1 + 3, bytes.size)
        assertArrayEquals(byteArrayOf(0x00), SegmentCodec.encode(LongArray(0)))
    }

    @Test
    fun `a truncated or trailing blob is refused`() {
        val bytes = SegmentCodec.encode(longArrayOf(0, 1, 50, 510))
        for (bad in listOf(bytes.copyOf(3), bytes + byteArrayOf(0x01))) {
            try {
                SegmentCodec.decode(bad)
                fail("a malformed blob decoded")
            } catch (expected: IllegalStateException) {
                assertTrue(expected.message.orEmpty().startsWith("a region"))
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a negative number is refused`() {
        SegmentCodec.encode(longArrayOf(0, 1, -1, 510))
    }
}
