package io.github.muntasimulhaque.quran.playback

import android.content.Context

/**
 * Where the voice starts and stops in each ayah's own file.
 *
 * The recitation export starts almost every first word at 0 and lets the last
 * word run to the end of the file, so a wash taken from it alone sits on a
 * word through the lead-in and through the closing pause. The content build
 * listens to every shipped file and writes this table: two numbers per ayah,
 * the first and last voiced millisecond, and the file's own duration. The app
 * reads it from its own assets and the wash holds its tongue outside those
 * edges.
 *
 * The table is `content/audio-edges.txt`, one line per recitation and ayah:
 * `reciter ayah firstMs lastMs durationMs`. The duration was kept for the
 * build's gate alone until the player began to clip its items; a clip cannot
 * end past the file, and the fifth column is the only place the app knows
 * where the file ends (owner decision, 24.0).
 *
 * A file with no line, or a line the audio cannot explain, has no edge and
 * reads exactly as it did before (owner decision, 16.3).
 */
internal class AudioEdges private constructor(
    private val recitations: Map<String, LongArray>,
    private val durations: Map<String, LongArray>,
) {

    fun firstMs(recitation: String, ayahNumber: Int): Long {
        val packed = recitations[recitation]?.getOrNull(ayahNumber) ?: return NO_EDGE_MS
        if (packed == NO_EDGE_MS) return NO_EDGE_MS
        return packed ushr 32
    }

    fun lastMs(recitation: String, ayahNumber: Int): Long {
        val packed = recitations[recitation]?.getOrNull(ayahNumber) ?: return NO_EDGE_MS
        if (packed == NO_EDGE_MS) return NO_EDGE_MS
        return packed and 0xffff_ffffL
    }

    /** The file's own length, or zero when the line did not carry one. */
    fun durationMs(recitation: String, ayahNumber: Int): Long {
        val duration = durations[recitation]?.getOrNull(ayahNumber) ?: return 0L
        return if (duration == NO_EDGE_MS) 0L else duration
    }

    /**
     * The slice of one ayah's file the player should hear.
     *
     * The head keeps [HEAD_PRE_ROLL_MS] before the first voice so a soft
     * attack is not cut. The tail keeps [TAIL_KEEP_MS] after the last voice:
     * a short guard so a soft final letter is not cut, and a natural pause
     * between two ayahs instead of the uneven room tone the recording left.
     * The next item's head is trimmed to its own first voice, so the reader
     * hears one controlled pause and not two.
     *
     * A file whose edges the audio cannot explain, a one-word ayah shorter
     * than [MIN_CLIP_MS], and a file whose duration would leave no voice all
     * have no clip and play exactly as before (owner decision, 24.0).
     */
    fun clipFor(recitation: String, ayahNumber: Int): PlaybackClip? {
        val first = firstMs(recitation, ayahNumber)
        val last = lastMs(recitation, ayahNumber)
        if (first == NO_EDGE_MS || last == NO_EDGE_MS) return null
        if (last <= first) return null
        // A clip must end inside the file. A line that carries no duration is
        // a table the app cannot place, so it plays as it always did rather
        // than risk a clip past the last byte (owner decision, 24.0).
        val duration = durationMs(recitation, ayahNumber)
        if (duration <= 0) return null
        val start = (first - HEAD_PRE_ROLL_MS).coerceAtLeast(0L)
        val end = minOf(last + TAIL_KEEP_MS, duration)
        if (end - start < MIN_CLIP_MS) return null
        return PlaybackClip(start, end)
    }

    companion object {

        const val ASSET = "content/audio-edges.txt"

        private const val AYAH_COUNT = 6236

        /** The longest an ayah's file can be. 2:282 is a few minutes, never an hour. */
        private const val MAX_EDGE_MS = 3_600_000L

        /** The quiet kept before the first voice, so a soft attack survives. */
        internal const val HEAD_PRE_ROLL_MS = 20L

        /**
         * The quiet kept after the last voice: a 60 ms guard against cutting
         * a soft final letter, then a 250 ms pause between two ayahs
         * (owner decision, 24.0).
         */
        internal const val TAIL_KEEP_MS = 310L

        /** A voice shorter than this is not a clip; it is a file to leave alone. */
        internal const val MIN_CLIP_MS = 200L

        /**
         * Reads the table, ignoring anything it cannot explain. A missing or
         * corrupt asset leaves every ayah without an edge, which is the old
         * reading and never a crash.
         */
        fun load(context: Context): AudioEdges =
            runCatching {
                context.assets.open(ASSET).bufferedReader().useLines { parse(it) }
            }.getOrElse { AudioEdges(emptyMap(), emptyMap()) }

        fun parse(lines: Sequence<String>): AudioEdges {
            val recitations = HashMap<String, LongArray>()
            val durations = HashMap<String, LongArray>()
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val parts = line.split(' ', '\t').filter { it.isNotEmpty() }
                if (parts.size < 4) continue
                val reciter = parts[0]
                val ayah = parts[1].toIntOrNull() ?: continue
                val first = parts[2].toLongOrNull() ?: continue
                val last = parts[3].toLongOrNull() ?: continue
                val duration = parts.getOrNull(4)?.toLongOrNull() ?: NO_EDGE_MS
                if (ayah !in 1..AYAH_COUNT) continue
                if (first < 0 || last <= first || last > MAX_EDGE_MS) continue
                if (duration != NO_EDGE_MS && (duration < last || duration > MAX_EDGE_MS)) continue
                val edges = recitations.getOrPut(reciter) {
                    LongArray(AYAH_COUNT + 1) { NO_EDGE_MS }
                }
                edges[ayah] = (first shl 32) or (last and 0xffff_ffffL)
                val lengths = durations.getOrPut(reciter) {
                    LongArray(AYAH_COUNT + 1) { NO_EDGE_MS }
                }
                lengths[ayah] = duration
            }
            return AudioEdges(recitations, durations)
        }
    }
}
