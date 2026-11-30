package io.github.muntasimulhaque.quran.data

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.muntasimulhaque.quran.core.Search
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * The index language a schema 2 pack is written in, on the phone's own SQLite.
 *
 * The tools test proves the pack build and the query expression agree. This
 * proves the device can answer the query at all: FTS4 with SQLite's unicode61
 * tokenizer has to be present in the framework's SQLite, and the danda has to
 * be a boundary there, on the oldest API the app supports and on this one.
 * A tokenizer the phone does not carry would make every new pack unreadable,
 * which is not a thing to discover from a reader's report.
 */
@RunWith(AndroidJUnit4::class)
class SearchTokenizerTest {

    private fun file(): File {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        return File(context.cacheDir, "search-tokenizer-test.db").apply { delete() }
    }

    @Test
    fun unicodePunctuationIsABoundaryOnThisDevice() {
        val path = file()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
            db.execSQL(
                "CREATE VIRTUAL TABLE passage USING fts4(search, tokenize=unicode61 " +
                    "\"remove_diacritics=0\")",
            )
            val text = "আল্লাহ। রহমান ও করুণাময়"
            db.execSQL(
                "INSERT INTO passage(docid, search) VALUES(1, ?)",
                arrayOf(Search.normalizeForIndex(text)),
            )

            val word = Search.parse("রহমান")!!.terms
            val wordExpression = Search.matchExpression(word, legacy = false)!!
            db.rawQuery("SELECT docid FROM passage WHERE passage MATCH ?", arrayOf(wordExpression))
                .use { cursor ->
                    assertTrue("the phone must carry the unicode61 tokenizer", cursor.moveToFirst())
                }

            val phrase = Search.parse("আল্লাহ রহমান")!!.terms
            val phraseExpression =
                Search.matchExpression(emptyList(), listOf(phrase), legacy = false)!!
            db.rawQuery("SELECT docid FROM passage WHERE passage MATCH ?", arrayOf(phraseExpression))
                .use { cursor ->
                    assertTrue(
                        "a phrase across a danda must be two adjacent tokens on this device",
                        cursor.moveToFirst(),
                    )
                }
        }
        path.delete()
    }
}
