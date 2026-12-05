package io.github.muntasimulhaque.quran.core

import java.io.ByteArrayOutputStream

/**
 * The reciter's word regions of one ayah as bytes: four unsigned varints
 * per region, the first drawn word, the last drawn word, the start in
 * milliseconds, and the end in milliseconds, after a varint that counts the
 * regions. The pack used to carry the regions as JSON text, which spent
 * about twenty bytes on a region whose four numbers need eight, and the
 * column is read one ayah at a time and never queried by value, so the
 * bytes are the app's own shape and no index sees them (owner decision, 2.0).
 *
 * A varint is LEB128: seven bits per byte, the high bit set on every byte
 * but the last. A negative number is refused rather than wrapped.
 */
object SegmentCodec {

    /** Encodes [regions], four numbers per region in the stored order. */
    fun encode(regions: LongArray): ByteArray {
        require(regions.size % 4 == 0) { "a region has four numbers" }
        val out = ByteArrayOutputStream(regions.size / 4 * 8 + 2)
        write(out, (regions.size / 4).toLong())
        for (value in regions) {
            require(value >= 0) { "a region's numbers are not negative" }
            write(out, value)
        }
        return out.toByteArray()
    }

    /** The four numbers of every region, flat, in the stored order. */
    fun decode(bytes: ByteArray): LongArray {
        var index = 0
        fun read(): Long {
            var shift = 0
            var value = 0L
            while (true) {
                if (index >= bytes.size) throw IllegalStateException("a region ends early")
                val byte = bytes[index++].toInt()
                value = value or ((byte and 0x7F).toLong() shl shift)
                if (byte and 0x80 == 0) return value
                shift += 7
                if (shift > 63) throw IllegalStateException("a region's number is too long")
            }
        }
        val count = read().toInt()
        if (count < 0 || count > 1_000_000) throw IllegalStateException("a region count out of range")
        val out = LongArray(count * 4)
        for (position in out.indices) out[position] = read()
        if (index != bytes.size) throw IllegalStateException("a region blob carries more than its count")
        return out
    }

    private fun write(out: ByteArrayOutputStream, value: Long) {
        var rest = value
        while (rest >= 0x80) {
            out.write(((rest and 0x7F) or 0x80).toInt())
            rest = rest ushr 7
        }
        out.write(rest.toInt())
    }
}
