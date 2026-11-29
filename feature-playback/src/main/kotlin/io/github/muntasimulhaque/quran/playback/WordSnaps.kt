package io.github.muntasimulhaque.quran.playback

import android.content.Context
import io.github.muntasimulhaque.quran.data.WordSegment

/**
 * The word starts measured from the audio, where the shipped table disagrees.
 *
 * The recitation table is quran-align's, cut in 2016. Its author measured his
 * own output at 73 ms mean error and 139 ms standard deviation per span, and
 * the app's own measurement found a median of 40 to 50 ms and a ninetieth
 * percentile of 120 to 140 ms on the boundaries that sit beside a pause. The
 * word regions carry only a start, and the end of nearly every one is the next
 * start less ten milliseconds, so there is no pause in the table to read.
 *
 * This table is the correction that the audio itself can prove: a boundary
 * that lands in a silence is moved to the voice that follows it, a word the
 * aligner left with no region at all is given the onset the audio found for
 * it, and the first word is pinned to the file's measured first voice, so a
 * head that starts after the sound no longer waits for the aligner's later
 * start. Only boundaries the audio can arbitrate are written here; a boundary
 * inside continuous speech is left exactly as the aligner cut it, because no
 * energy envelope can say where one word ends in legato. A correction is
 * written only when the measured onset disagrees by at least
 * [MIN_SHIFT] milliseconds, which is longer than the measuring instrument's
 * own step, so the table never chases its own noise.
 *
 * **The correction travels beside the text, not inside the pack**
 * (owner decision, 24.2). It is the same shape as [AudioEdges]: a small,
 * measured table read from the app's assets, produced by `tools audio snaps`
 * from the recordings the app ships, and applied to the regions as they are
 * read. The recitation packs are untouched, so a correction can be measured
 * again, corrected again, and shipped without republishing a byte of audio or
 * a word of the sacred text. An ayah with no line here reads exactly as it did
 * before, which is also what a missing or corrupt asset leaves: the base table
 * and never a crash.
 *
 * [apply] never invents a boundary. A base region that spans more than one
 * word is left whole, because the table names a single word and the app cannot
 * know where the others sit. A table whose starts do not increase, or whose
 * last start would run past the ayah's own end, leaves the base table in place
 * rather than lighting the wrong word.
 */
internal class WordSnaps private constructor(
    /** Recitation, then ayah number, then 1-based drawn word, to its start. */
    private val starts: Map<String, Map<Int, Map<Int, Long>>>,
) {

    /**
     * The ayah's regions with the measured starts laid over them.
     *
     * The regions are rebuilt from the merged word numbers, so a word the base
     * table left uncovered and this table measured now takes its place in the
     * walk. Every end is the next start, which is the table's own convention
     * and what the reading already reads; the last end is the ayah's own.
     */
    fun apply(
        recitation: String,
        ayahNumber: Int,
        segments: List<WordSegment>,
    ): List<WordSegment> {
        val measured = starts[recitation]?.get(ayahNumber) ?: return segments
        if (measured.isEmpty() || segments.isEmpty()) return segments
        // A span names one word and covers several. The table has no boundary
        // inside the span to place, so the whole region stands as it was.
        if (segments.any { it.wordTo - it.wordFrom != 1 }) return segments
        val words = HashMap<Int, Long>(segments.size + measured.size)
        for (segment in segments) {
            if (segment.wordTo < 1) return segments
            words[segment.wordTo] = segment.startMs
        }
        for ((word, start) in measured) {
            if (word < 1) return segments
            words[word] = start
        }
        val order = words.keys.sorted()
        val out = ArrayList<WordSegment>(order.size)
        for (index in order.indices) {
            val word = order[index]
            val start = words.getValue(word)
            val end = if (index + 1 < order.size) {
                words.getValue(order[index + 1])
            } else {
                segments.last().endMs
            }
            // A table that contradicts the ayah's own end is not a boundary
            // the audio can prove: the base table stands.
            if (end <= start) return segments
            out += WordSegment(wordFrom = word - 1, wordTo = word, startMs = start, endMs = end)
        }
        return out
    }

    companion object {

        const val ASSET = "content/word-snaps.txt"

        /** The book's ayahs, the same bound the other content tables use. */
        private const val AYAH_COUNT = 6236

        /** The longest an ayah's file can be. 2:282 is minutes, never an hour. */
        private const val MAX_START_MS = 3_600_000L

        /**
         * The smallest disagreement the table records. The measuring step's
         * own detector moves in ten-millisecond frames and needs three of
         * them to call a voice, so anything under this is the instrument, not
         * the reciter.
         */
        internal const val MIN_SHIFT = 80L

        /**
         * Reads the table, ignoring anything it cannot explain. A missing or
         * corrupt asset leaves every ayah exactly as the pack cut it.
         */
        fun load(context: Context): WordSnaps =
            runCatching {
                context.assets.open(ASSET).bufferedReader().useLines { parse(it) }
            }.getOrElse { WordSnaps(emptyMap()) }

        fun parse(lines: Sequence<String>): WordSnaps {
            val starts = HashMap<String, HashMap<Int, HashMap<Int, Long>>>()
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val parts = line.split(' ', '\t').filter { it.isNotEmpty() }
                if (parts.size < 4) continue
                val reciter = parts[0]
                val ayah = parts[1].toIntOrNull() ?: continue
                val word = parts[2].toIntOrNull() ?: continue
                val start = parts[3].toLongOrNull() ?: continue
                if (ayah !in 1..AYAH_COUNT) continue
                if (word < 1) continue
                if (start < 0 || start > MAX_START_MS) continue
                starts.getOrPut(reciter) { HashMap() }
                    .getOrPut(ayah) { HashMap() }[word] = start
            }
            return WordSnaps(starts)
        }
    }
}
