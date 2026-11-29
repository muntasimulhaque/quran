package io.github.muntasimulhaque.quran.tools

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The gate on the measured word starts.
 *
 * The table is the app's asset, not a pack, so no `checkdb` run sees it. This
 * test is the gate: it must have been measured from the whole corpus, every
 * row must name a word the ayah draws and a start inside the ayah's file, and
 * the measured starts, laid over the pack's own table, must keep the ayah's
 * word order. A short table passes as an unchanged reading, which is why the
 * coverage line is asserted before the rows.
 */
class WordSnapTableTest {

    private val root = projectRoot()

    @Test
    fun `the table covers every file it was measured from`() {
        val coverage = WordSnapTable.coverage(root)
        assertNotNull("content/word-snaps.txt is missing; run tools audio snaps", coverage)
        assertEquals("the table must name the corpus it measured", 12_472, coverage!!.expected)
        assertEquals(
            "a partial run is not the correction the release claims",
            coverage.expected,
            coverage.measured,
        )
    }

    @Test
    fun `every measured word is a drawn word of its ayah`() {
        val rows = WordSnapTable.read(root)
        assertTrue("the table is empty", rows.isNotEmpty())
        val words = HashMap<Int, Int>()
        openSqlite(File(root, "content/quran.db")).use { connection ->
            connection.each(
                "SELECT ayah_number, COUNT(*) FROM word WHERE marker = 0 GROUP BY ayah_number",
            ) { rs -> words[rs.getInt(1)] = rs.getInt(2) }
        }
        val edges = VoiceTable.read(root)
        for (row in rows) {
            val count = words[row.ayah] ?: error("${row.reciter} ${row.ayah} is not an ayah")
            assertTrue("${row.reciter} ${row.ayah} names word ${row.word} of $count", row.word in 1..count)
            val voice = edges[row.reciter]?.get(row.ayah)
                ?: error("${row.reciter} ${row.ayah} has no measured voice")
            assertTrue(
                "${row.reciter} ${row.ayah} starts word ${row.word} past its file",
                row.startMs in 0 until voice.lastMs,
            )
        }
    }

    @Test
    fun `the measured starts keep each ayah's word order`() {
        val rows = WordSnapTable.read(root)
        val base = HashMap<Pair<String, Int>, Map<Int, Long>>()
        openSqlite(File(root, "content/quran.db")).use { connection ->
            connection.each("SELECT recitation, ayah_number, segments FROM recitation_ayah") { rs ->
                val reciter = rs.getString(1) ?: return@each
                val ayah = rs.getInt(2)
                val regions = RecitationSegments.parse(rs.getString(3) ?: "") ?: return@each
                base[reciter to ayah] = regions.associate { it.wordTo to it.startMs }
            }
        }
        val byAyah = rows.groupBy { it.reciter to it.ayah }
        for ((key, measured) in byAyah) {
            val pack = base[key] ?: error("${key.first} ${key.second} has no pack row")
            val merged = HashMap<Int, Long>(pack)
            for (row in measured) {
                val before = pack[row.word]
                assertTrue(
                    "${key.first} ${key.second} word ${row.word} must change the pack's start",
                    before != row.startMs,
                )
                merged[row.word] = row.startMs
            }
            val starts = merged.keys.sorted().map { merged.getValue(it) }
            assertEquals(
                "${key.first} ${key.second} does not keep its word order",
                starts.sorted(),
                starts,
            )
            assertEquals("${key.first} ${key.second} repeats a start", starts.toSet().size, starts.size)
        }
    }

    private fun projectRoot(): File {
        var directory = File(".").canonicalFile
        while (directory.parentFile != null && !File(directory, "content/quran.db").isFile) {
            directory = directory.parentFile ?: break
        }
        return directory
    }
}
