package io.github.muntasimulhaque.quran.tools

import io.github.muntasimulhaque.quran.core.Search
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.sql.Connection

/**
 * The index language the packs are written in, and the query language the app
 * answers with.
 *
 * The two must be one story. A pack before search schema 2 tokenizes on ASCII
 * punctuation alone, so a Bangla sentence's last word keeps its danda glued to
 * it; a schema 2 pack uses unicode61 and the danda is a boundary. The app
 * speaks whichever language the pack carries, and this is where both are
 * proved against a real SQLite index rather than assumed (owner decision,
 * 24.4).
 */
class SearchSchemaTest {

    private lateinit var directory: File
    private lateinit var database: File

    @Before
    fun setUp() {
        directory = kotlin.io.path.createTempDirectory("quran-search-schema").toFile()
        database = File(directory, "pack.db")
    }

    @After
    fun tearDown() {
        directory.deleteRecursively()
    }

    /** The probe, in the shape the Bangla pack stores its text. */
    private val bangla = "আল্লাহ। রহমান ও করুণাময়, কর্তা"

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

    /**
     * One text under both tokenizers, the same query: the schema 2 index
     * reaches a word the danda ends and the legacy index does not, which is the
     * reason the schema exists.
     */
    @Test
    fun `unicode punctuation is a boundary in a schema two index and not in a legacy one`() {
        val packs = Packs(directory)
        open().use { connection ->
            connection.createStatement().use { statement ->
                statement.execute(
                    "CREATE TABLE translation (ayah_number INTEGER NOT NULL, text TEXT NOT NULL, " +
                        "text_search TEXT NOT NULL)",
                )
                statement.execute(
                    "CREATE VIRTUAL TABLE legacy_fts USING fts4(text_search, content='translation')",
                )
            }
            connection.prepareStatement(
                "INSERT INTO translation(ayah_number, text, text_search) VALUES(1, ?, ?)",
            ).use { insert ->
                insert.setString(1, bangla)
                insert.setString(2, Search.normalizeForIndex(bangla))
                insert.executeUpdate()
            }
            connection.createStatement().use { statement ->
                statement.execute(
                    "INSERT INTO legacy_fts(docid, text_search) SELECT rowid, text_search FROM translation",
                )
            }
            packs.createVocabulary(connection)
            packs.createFts(connection.createStatement(), "translation_fts", "text_search", "translation")
            packs.writeVocabulary(connection, "translation", "text_search")
            connection.commit()

            // Every term is read the way the app reads it. A raw word would
            // test a spelling no reader can type.
            val word = Search.parse("রহমান")!!.terms
            val phrase = Search.parse("আল্লাহ রহমান")!!.terms

            assertEquals(
                "the schema 2 index reaches the word the danda ends",
                1,
                matches(connection, "translation_fts", Search.matchExpression(word, legacy = false)!!),
            )
            // The legacy index keeps the danda inside the token, and a prefix
            // query is what reaches the word beside it: the shortcut that keeps
            // old packs useful (owner decision, 24.4).
            assertEquals(
                "the legacy index only reaches it as a prefix",
                1,
                matches(connection, "legacy_fts", Search.matchExpression(word, legacy = true)!!),
            )

            // A phrase across the sentence's punctuation is two adjacent tokens
            // in the schema 2 index and one impossible token in the legacy one.
            val expression = Search.matchExpression(emptyList(), listOf(phrase), legacy = false)
            assertNotNull("a two word phrase is an expression", expression)
            assertEquals(
                "the schema 2 index reads the danda as a boundary",
                1,
                matches(connection, "translation_fts", expression!!),
            )
            assertEquals(
                "the legacy tokenizer keeps the danda inside the first word",
                0,
                matches(
                    connection,
                    "legacy_fts",
                    Search.matchExpression(emptyList(), listOf(phrase), legacy = true)!!,
                ),
            )
        }
    }

    /** The vocabulary is the index's own words, counted once per document. */
    @Test
    fun `the vocabulary counts documents and not repetitions`() {
        val packs = Packs(directory)
        open().use { connection ->
            connection.createStatement().use { statement ->
                statement.execute(
                    "CREATE TABLE translation (ayah_number INTEGER NOT NULL, text TEXT NOT NULL, " +
                        "text_search TEXT NOT NULL)",
                )
            }
            connection.prepareStatement(
                "INSERT INTO translation(ayah_number, text, text_search) VALUES(?,?,?)",
            ).use { insert ->
                for ((index, text) in listOf(
                    "mercy mercy mercy",
                    "mercy and mercy",
                    "the lord",
                ).withIndex()) {
                    insert.setInt(1, index + 1)
                    insert.setString(2, text)
                    insert.setString(3, Search.normalizeForIndex(text))
                    insert.addBatch()
                }
                insert.executeBatch()
            }
            packs.createVocabulary(connection)
            packs.writeVocabulary(connection, "translation", "text_search")
            connection.commit()

            val counts = HashMap<String, Int>()
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT term, documents FROM term_frequency").use { rs ->
                    while (rs.next()) counts[rs.getString(1)] = rs.getInt(2)
                }
            }
            assertEquals("mercy is in two rows, however often it repeats", 2, counts["mercy"])
            assertEquals(1, counts["lord"])
            assertTrue("no empty term is written", counts.keys.none { it.isEmpty() })
        }
    }

    /** The stamp the app reads, and only the schema it knows. */
    @Test
    fun `the pack carries the schema it was written with`() {
        val packs = Packs(directory)
        open().use { connection ->
            packs.stampSearchSchema(connection)
            connection.commit()
            val version = connection.createStatement().use { statement ->
                statement.executeQuery("SELECT version FROM search_schema").use { rs ->
                    if (rs.next()) rs.getInt(1) else null
                }
            }
            assertNotNull("the stamp must be written", version)
            assertEquals(2, version)
        }
    }
}
