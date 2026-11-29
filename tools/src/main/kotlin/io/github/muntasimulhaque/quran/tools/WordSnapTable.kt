package io.github.muntasimulhaque.quran.tools

import java.io.File

/**
 * `content/word-snaps.txt`, the word starts the shipped audio proved where
 * quran-align's table disagrees.
 *
 * One line per corrected word: `reciter ayah word startMs`. The file is written
 * by `tools audio snaps`, never by hand, and it is the app's asset beside
 * `content/audio-edges.txt`: the correction travels with the reading rather
 * than inside a republished recitation pack (owner decision, 24.2).
 *
 * The second line is the coverage the run measured, `# measured 12472 of
 * 12472 files`. A table measured from only part of the corpus is still safe
 * to ship, because an ayah with no line reads as it did, but it is not the
 * whole correction the release claims: the test reads that line and fails a
 * short table rather than letting a partial run look complete.
 */
object WordSnapTable {

    const val PATH = "content/word-snaps.txt"

    private const val AYAH_COUNT = 6236

    private const val MAX_START_MS = 3_600_000L

    /** One corrected start, keyed as the app reads it. */
    data class Row(val reciter: String, val ayah: Int, val word: Int, val startMs: Long)

    /** The coverage line's numbers, or null when the line is not there. */
    data class Coverage(val measured: Int, val expected: Int)

    /**
     * The table text, sorted so two runs of the same audio write the same
     * bytes. The coverage line is the run's own count.
     */
    fun format(rows: List<Row>, measured: Int, expected: Int): String {
        val out = StringBuilder()
        out.append("# reciter ayah word startMs\n")
        out.append("# measured ").append(measured).append(" of ").append(expected).append(" files\n")
        out.append("# read from the shipped audio by tools audio snaps; do not edit by hand\n")
        for (row in rows.sortedWith(compareBy({ it.reciter }, { it.ayah }, { it.word }))) {
            out.append(row.reciter).append(' ')
                .append(row.ayah).append(' ')
                .append(row.word).append(' ')
                .append(row.startMs).append('\n')
        }
        return out.toString()
    }

    /** Every line as a row, or an empty list when the table is absent. */
    fun read(root: File): List<Row> {
        val file = File(root, PATH)
        if (!file.isFile) return emptyList()
        val rows = ArrayList<Row>()
        file.forEachLine { line ->
            if (line.isBlank() || line.startsWith("#")) return@forEachLine
            val parts = line.trim().split(' ', '\t').filter { it.isNotEmpty() }
            if (parts.size < 4) return@forEachLine
            val ayah = parts[1].toIntOrNull() ?: return@forEachLine
            val word = parts[2].toIntOrNull() ?: return@forEachLine
            val start = parts[3].toLongOrNull() ?: return@forEachLine
            if (ayah !in 1..AYAH_COUNT || word < 1 || start < 0 || start > MAX_START_MS) return@forEachLine
            rows += Row(parts[0], ayah, word, start)
        }
        return rows
    }

    /** The coverage line, or null when a table was written without one. */
    fun coverage(root: File): Coverage? {
        val file = File(root, PATH)
        if (!file.isFile) return null
        val line = file.useLines { lines ->
            lines.firstOrNull { it.startsWith("# measured ") }
        } ?: return null
        val match = Regex("""# measured (\d+) of (\d+) files""").find(line) ?: return null
        val measured = match.groupValues[1].toIntOrNull() ?: return null
        val expected = match.groupValues[2].toIntOrNull() ?: return null
        return Coverage(measured, expected)
    }
}
