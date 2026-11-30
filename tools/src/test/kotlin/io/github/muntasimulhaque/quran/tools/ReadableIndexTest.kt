package io.github.muntasimulhaque.quran.tools

import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.Search
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.sql.Connection

/**
 * What a prose source is indexed under: the words a reader can see.
 *
 * A tafsir is stored as a small HTML subset so its own panels can parse it,
 * and a translation carries bracketed footnote markers. Neither is part of
 * what the reader reads, and indexing the stored bytes let a query match a tag
 * name or a marker number and reach a row whose visible text did not carry it
 * (owner decision, 24.4). This proves the derivation on a real SQLite index,
 * for both the prose kinds and for the schema 2 tokenizer.
 */
class ReadableIndexTest {

    private lateinit var directory: File
    private lateinit var database: File

    @Before
    fun setUp() {
        directory = kotlin.io.path.createTempDirectory("quran-readable-index").toFile()
        database = File(directory, "pack.db")
    }

    @After
    fun tearDown() {
        directory.deleteRecursively()
    }

    private fun open(): Connection {
        val connection = openSqlite(database)
        connection.createStatement().use { it.execute("PRAGMA journal_mode=OFF") }
        connection.autoCommit = false
        return connection
    }

    private fun matches(connection: Connection, table: String, expression: String): Int =
        connection.prepareStatement("SELECT COUNT(*) FROM $table WHERE $table MATCH ?").use { statement ->
            statement.setString(1, expression)
            statement.executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }
        }

    @Test
    fun `a tafsir is indexed by its prose and never by its markup`() {
        val packs = Packs(directory)
        val stored = "<p>The <b>mercy</b> of Allah</p><h2 id=\"href\">Commentary</h2>"
        open().use { connection ->
            connection.createStatement().use { statement ->
                statement.execute(
                    "CREATE TABLE tafsir_passage (source_id INTEGER NOT NULL, text TEXT NOT NULL, " +
                        "text_search TEXT NOT NULL)",
                )
            }
            connection.prepareStatement(
                "INSERT INTO tafsir_passage(source_id, text, text_search) VALUES(1, ?, ?)",
            ).use { insert ->
                insert.setString(1, stored)
                insert.setString(2, Search.readableForIndex(stored))
                insert.executeUpdate()
            }
            packs.createFts(connection.createStatement(), "tafsir_passage_fts", "text_search", "tafsir_passage")
            connection.commit()

            assertEquals(
                "the prose is the index",
                1,
                matches(
                    connection,
                    "tafsir_passage_fts",
                    Search.matchExpression(listOf("mercy"), legacy = false)!!,
                ),
            )
            assertEquals(
                "a heading is prose and stays searchable",
                1,
                matches(
                    connection,
                    "tafsir_passage_fts",
                    Search.matchExpression(listOf("commentary"), legacy = false)!!,
                ),
            )
            for (markup in listOf("href", "p", "h2", "id")) {
                assertEquals(
                    "\"$markup\" is not a word of the passage",
                    0,
                    matches(
                        connection,
                        "tafsir_passage_fts",
                        Search.matchExpression(listOf(markup), legacy = false)!!,
                    ),
                )
            }
        }
    }

    @Test
    fun `a footnote marker is not part of the indexed sentence`() {
        val prose = "The mercy of Allah[2] is near."
        val indexed = Search.readableForIndex(prose)
        assertFalse("the marker is furniture", indexed.contains("2"))
        assertTrue(indexed.contains("mercy"))
        assertEquals(
            "the index and the drawn text are one derivation",
            Search.normalizeForIndex(RichText.plain(prose)),
            indexed,
        )
    }

    @Test
    fun `a bangla sentence is indexed without its danda as part of the word`() {
        val prose = "আল্লাহ। রহমান ও করুণাময়"
        val indexed = Search.readableForIndex(prose)
        assertTrue("the danda is punctuation, not a letter", indexed.contains("।"))
        val tokens = Search.indexTokens(indexed, legacy = false)
        assertFalse("the tokenizer breaks at the danda", tokens.any { it.contains("।") })
    }
}
