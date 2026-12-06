package io.github.muntasimulhaque.quran.tools

import io.github.muntasimulhaque.quran.core.Arabic
import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.Search
import java.io.File
import java.sql.Connection
import java.util.HashMap
import java.util.TreeMap

/**
 * Proves that search can be trusted on both sides of the content.
 *
 * Arabic: for every hundredth ayah, a word taken from the ayah's own text must
 * find that ayah again through the indexed column and the query normalization.
 *
 * English: the translation writes Allāh, ʿĪsā and Mūsā. Every non-ASCII
 * codepoint is audited to fold to plain ASCII (or to be Arabic, which the
 * Arabic path handles), and plain words a reader would actually type must
 * match something.
 *
 * Readable: a tafsir is stored as a small HTML subset for its own panels to
 * parse, and a search result has no parser behind it, so every excerpt the
 * reader can be shown is checked for markup and for a highlight that lands on
 * words they can see. A surah's introduction is checked the same way, and
 * every reference it carries must open: an anchor has a target the reading
 * parses, the verse exists, and a label that states a verse states the verse
 * it opens. This is the gate that would have caught raw `</p><h2>` in a tafsir
 * result, and the 261 references the introductions wrote without quotes
 * (owner decision, 23.5).
 */
class SearchCheck(private val root: File) {

    /** The search schema this build writes and the app knows how to read. */
    private val SEARCH_SCHEMA = 2

    private val problems = mutableListOf<String>()

    /** Excerpts and introductions checked for readable text. */
    private var readableChecked = 0

    fun run(): Int {
        val database = File(root, "content/quran.db")
        if (!database.exists()) {
            println("search: content/quran.db is missing; run build first")
            return 1
        }

        var arabicChecked = 0
        val translations = ArrayList<Pair<Int, String>>(6236)
        val nonAscii = TreeMap<Int, Int>()
        // The introductions name verses by surah and number, and the packs
        // that carry them do not carry the surah table. The Book's own counts
        // are read once here and handed to the introduction audit.
        val verseCounts = HashMap<Int, Int>()

        openSqlite(database).use { connection ->
            connection.each("SELECT number, verses_count FROM surah ORDER BY number") { rs ->
                verseCounts[rs.getInt(1)] = rs.getInt(2)
            }
            connection.each("SELECT ayah_number, text FROM translation ORDER BY ayah_number") { rs ->
                val raw = rs.getString(2) ?: ""
                for (codepoint in raw.codePoints()) {
                    if (codepoint > 127) nonAscii.merge(codepoint, 1, Int::plus)
                }
                translations += rs.getInt(1) to Search.normalizeEnglish(raw)
            }

            connection.each(
                "SELECT number, text FROM ayah WHERE number % 100 = 1 ORDER BY number",
            ) { rs ->
                val number = rs.getInt(1)
                val term = longestWord(Arabic.normalizeForSearch(rs.getString(2) ?: ""), minimum = 3)
                if (term != null) {
                    arabicChecked++
                    if (!exists(
                            connection,
                            "SELECT 1 FROM ayah WHERE number = ? AND text_search LIKE ? ESCAPE '\\'",
                            listOf(number.toString(), Search.pattern(term)),
                        )
                    ) {
                        problems += "arabic search missed ayah $number for its own word $term"
                    }
                }
            }
        }

        openSqlite(database).use { connection -> auditStandardSpellings(connection) }
        auditSchemaAndText()
        auditCoreIndex()
        auditNonAscii(nonAscii)
        auditArabicColumns()
        auditPageSigns()
        auditScriptRoundTrip("content/quran.db", "bn")
        auditPackIndex()
        auditPlainWords(translations)
        auditReadableText(verseCounts)

        if (problems.isEmpty()) {
            println("search: $arabicChecked arabic round trips passed")
            println("search: ${nonAscii.size} distinct non-ASCII translation codepoints fold cleanly")
            println("search: the Quran's indexed text is words only")
            println("search: plain english words match")
            println("search: every introduction reference opens and states its verse")
            println("search: ${readableChecked} readable excerpts carry no markup")
            return 0
        }
        println("SEARCH FAILURES (${problems.size})")
        problems.forEach { println("  - $it") }
        return 1
    }

    /**
     * The QPC print's own letter bodies must not make a word unsearchable.
     *
     * A reader types the ordinary Uthmani spelling: "هدى" for
     * "هَدَٮٰكُمۡ", "التورية" for "ٱلتَّوۡرَٮٰةَ", "داود" for
     * "دَاوُۥدَ". The Arabic normalizer folds the print's base letters
     * for the index; this gate is what proves each of those queries reaches
     * the ayah that carries the word. A future print letter that the
     * normalizer forgets fails here, not on a reader's screen.
     */
    private fun auditStandardSpellings(connection: Connection) {
        // Each probe names the ayah by its reference, not by a global index.
        val references = listOf(
            Triple(2, 185, "هدى"),
            Triple(2, 29, "فسويهن"),
            Triple(3, 3, "التورية"),
            Triple(69, 3, "أدرى"),
            Triple(34, 13, "داود"),
        )
        var checked = 0
        for ((surah, ayah, typed) in references) {
            val query = Search.parse(typed) ?: continue
            val condition = query.terms.joinToString(" AND ") { "text_search LIKE ? ESCAPE '\\'" }
            val found = exists(
                connection,
                "SELECT 1 FROM ayah WHERE surah = ? AND ayah = ? AND $condition",
                listOf(surah.toString(), ayah.toString()) + query.terms.map { Search.pattern(it) },
            )
            checked++
            if (!found) problems += "standard spelling $typed missed $surah:$ayah"
        }
        println("search: $checked standard spellings passed")
    }

    /**
     * The ayah index must find an ayah by the word a reader types, even when
     * the print stands a page sign beside that word. The rub el hizb is glued
     * to the first word of 199 ayahs; the first four probes are those words.
     * The sajdah probes prove the sign at the end of an ayah disturbs nothing.
     * A probe goes through [Search.parse] and [Search.matchExpression], the
     * same two calls the app makes, and asks the core pack's own index.
     */
    private fun auditCoreIndex() {
        val file = File(root, "content/packs/core.db")
        if (!file.isFile) {
            println("search: content/packs/core.db is missing; the ayah index probes are skipped")
            return
        }
        openSqlite(file).use { connection ->
            val references = listOf(
                Triple(3, 15, "قل"),
                Triple(2, 177, "ليس"),
                Triple(36, 60, "الم"),
                Triple(2, 106, "ما"),
                Triple(32, 15, "يستكبرون"),
                Triple(53, 62, "فاسجدوا"),
            )
            var checked = 0
            var passed = 0
            for ((surah, ayah, typed) in references) {
                val query = Search.parse(typed) ?: continue
                val expression = Search.matchExpression(query.terms) ?: continue
                checked++
                val found = exists(
                    connection,
                    "SELECT 1 FROM ayah WHERE surah = ? AND ayah = ? AND rowid IN " +
                        "(SELECT docid FROM ayah_fts WHERE ayah_fts MATCH ?)",
                    listOf(surah.toString(), ayah.toString(), expression),
                )
                if (found) {
                    passed++
                } else {
                    problems += "the ayah index missed $surah:$ayah for \"$typed\""
                }
            }
            println("search: $passed of $checked ayah index probes passed")
            // The recall index: the modern spelling of a word finds verses
            // even where the print writes the long vowel differently. The
            // list is the words the audit found missing from the exact
            // index; a new print letter that the recall shape forgets fails
            // here (owner decision, 19.7).
            val modern = listOf(
                "الصلاة", "الشيطان", "القرآن", "إبراهيم", "القيامة", "الكتاب", "الملائكة",
            )
            var recallChecked = 0
            var recallPassed = 0
            for (typed in modern) {
                val query = Search.parse(typed) ?: continue
                val expression = Search.skeletonExpression(query.terms) ?: continue
                recallChecked++
                val found = exists(
                    connection,
                    "SELECT 1 FROM ayah WHERE rowid IN " +
                        "(SELECT docid FROM ayah_skeleton_fts WHERE ayah_skeleton_fts MATCH ?)",
                    listOf(expression),
                )
                if (found) {
                    recallPassed++
                } else {
                    problems += "the recall index missed \"$typed\""
                }
            }
            println("search: $recallPassed of $recallChecked recall probes passed")
            // The app reads the ayah index by its own docid, which is the
            // running ayah number, so the two must be one number for every
            // row. The direct read is what makes an Arabic query a single
            // index walk instead of a join (owner decision, 24.4).
            val drifted = count(
                connection,
                "SELECT COUNT(*) FROM ayah WHERE rowid <> number",
            )
            if (drifted != 0) {
                problems += "the core pack has $drifted ayah row(s) whose rowid is not its number"
            } else {
                println("search: every ayah's rowid is its running number")
            }
        }
    }

    /** Nothing in the translation may fold away or stay non-ASCII and unsupported. */
    private fun auditNonAscii(nonAscii: TreeMap<Int, Int>) {
        for ((codepoint, count) in nonAscii) {
            if (RichText.isArabic(codepoint)) continue
            // Scripts that are not Latin are not expected to fold to ASCII;
            // they are checked by their own round trip below.
            if (!isLatinFolding(codepoint)) continue
            val folded = Search.normalizeEnglish(String(Character.toChars(codepoint)))
            // The ayn and hamza marks are meant to disappear from a query.
            val isMark = codepoint == 0x02BF || codepoint == 0x02BE
            val staysNonAscii = folded.codePoints().anyMatch { it > 127 }
            if (folded.isEmpty() && !isMark) {
                problems += "U+${hex(codepoint)} (x$count) folds away to nothing"
            } else if (folded.isNotEmpty() && staysNonAscii) {
                problems += "U+${hex(codepoint)} (x$count) does not fold to ASCII"
            }
        }
    }

    /**
     * The Quran's own indexed columns hold nothing but Arabic, and that
     * Arabic is already in the search shape.
     *
     * A query that is not Arabic is made of Latin letters and digits alone
     * (`Search.parse`), so a Latin query cannot match a row of a column that
     * holds no Latin letter and no digit, and the app skips that scan on every
     * keystroke (owner report, 3.4). This gate is where that fact about the
     * content is held rather than assumed: a Latin letter or a digit in this
     * column would make the app's own short cut quietly wrong, and the only
     * place it can be caught is before the content is committed. The same pass
     * proves the column is already folded, so a mark, a page sign, or a letter
     * form the query would fold cannot hide inside a token.
     */
    private fun auditArabicColumns() {
        openSqlite(File(root, "content/quran.db")).use { connection ->
            for ((table, key, column) in listOf(
                Triple("ayah", "number", "text_search"),
                Triple("ayah", "number", "text_skeleton"),
                Triple("word", "id", "text_search"),
                Triple("word", "id", "text_skeleton"),
            )) {
                connection.each("SELECT $key, $column FROM $table WHERE $column <> '' ORDER BY $key") { rs ->
                    val id = rs.getInt(1)
                    for (codepoint in (rs.getString(2) ?: "").codePoints()) {
                        if (Character.isWhitespace(codepoint)) continue
                        if (!RichText.isArabic(codepoint)) {
                            problems += "$table $id indexes U+${hex(codepoint)}, which a Latin query could match"
                            continue
                        }
                        if (Arabic.isSkippedForSearch(codepoint) ||
                            Arabic.foldForSearch(codepoint) != codepoint
                        ) {
                            problems += "$table $id indexes U+${hex(codepoint)}, which is not the search shape"
                        }
                        if (column == "text_skeleton" &&
                            (codepoint == 'ا'.code || codepoint == 'و'.code ||
                                codepoint == 'ي'.code || codepoint == 0x0621)
                        ) {
                            problems += "$table $id keeps U+${hex(codepoint)} in its recall shape"
                        }
                    }
                }
            }
        }
    }

    /**
     * The print's page signs are furniture, not words, and the search shape
     * drops them. An index that keeps one makes the word beside it unreachable
     * through the full text index, whose tokenizer keeps every non-ASCII code
     * point inside its token: "۞قُلۡ" indexed as it stands is never found by a
     * reader typing "قل". This is the gate that would have caught it before a
     * reader did, and it names the table rather than the query.
     */
    private fun auditPageSigns() {
        val targets = listOf(
            Triple("ayah", "number", "text_search"),
            Triple("word", "id", "text_search"),
            Triple("translation", "rowid", "text_search"),
            Triple("tafsir_passage", "rowid", "text_search"),
            Triple("word_meaning", "rowid", "meaning_search"),
        )
        openSqlite(File(root, "content/quran.db")).use { connection ->
            var found = 0
            for ((table, key, column) in targets) {
                for (sign in listOf(0x06DD, 0x06DE, 0x06E9)) {
                    connection.prepareStatement(
                        "SELECT $key FROM $table WHERE instr($column, ?) > 0 LIMIT 5",
                    ).use { statement ->
                        statement.setString(1, String(Character.toChars(sign)))
                        statement.executeQuery().use { rs ->
                            while (rs.next()) {
                                found++
                                problems += "$table ${rs.getInt(1)} indexes U+${hex(sign)}, a page sign, not a word"
                            }
                        }
                    }
                }
            }
            if (found == 0) println("search: the indexed columns carry no page sign")
        }
    }

    /**
     * A second script must round trip like the first: the longest word of a
     * sample of its ayahs, normalized the way a query is, must find its own
     * ayah. This is what makes a Bangla (or Urdu, or Turkish) translation
     * searchable the day it is installed.
     */
    private fun auditScriptRoundTrip(path: String, language: String) {
        openSqlite(File(root, path)).use { connection ->
            val rows = ArrayList<Pair<Int, String>>()
            connection.prepareStatement(
                "SELECT t.ayah_number, t.text FROM translation t " +
                    "JOIN pack p ON p.id = t.pack WHERE p.language = ? ORDER BY t.ayah_number",
            ).use { statement ->
                statement.setString(1, language)
                statement.executeQuery().use { rs ->
                    while (rs.next()) rows += rs.getInt(1) to (rs.getString(2) ?: "")
                }
            }
            if (rows.isEmpty()) {
                println("search: no $language translation in the database")
                return
            }
            var checked = 0
            for ((number, text) in rows.filter { it.first % 97 == 1 }) {
                // The same shape the app gives a query in this script.
                val term = longestWord(Search.normalizeForIndex(text), minimum = 3) ?: continue
                if (term.codePoints().noneMatch { it > 127 }) continue
                checked++
                if (!exists(
                        connection,
                        "SELECT 1 FROM translation WHERE ayah_number = ? AND text_search LIKE ? ESCAPE '\\'",
                        listOf(number.toString(), Search.pattern(term)),
                    )
                ) {
                    problems += "$language search missed ayah $number for its own word $term"
                }
            }
            println("search: $checked $language round trips passed")
        }
    }

    /**
     * The packs carry the full text index the app actually queries, so the
     * round trip is proved there and not only through LIKE. A word taken from
     * a pack's own translation goes through `Search.parse` and
     * `Search.matchExpression`, the same two calls the app makes, and the
     * pack's index must find the ayah that holds it. This is the gate that
     * would have caught the Bengali term that split on its vowel sign into a
     * phrase no token could match (owner report, 8.5).
     */
    private fun auditPackIndex() {
        val packs = File(root, "content/packs")
        if (!packs.isDirectory) return
        val files = packs.listFiles { file ->
            file.isFile && file.name.startsWith("translation-") && file.name.endsWith(".db")
        }?.sortedBy { it.name } ?: return
        for (file in files) {
            openSqlite(file).use { connection ->
                if (!hasTable(connection, "translation_fts")) {
                    println("search: ${file.name} carries no index; fts round trip skipped")
                    return@use
                }
                val legacy = !hasTable(connection, "search_schema")
                var checked = 0
                connection.each(
                    "SELECT ayah_number, text FROM translation WHERE ayah_number % 97 = 1 ORDER BY ayah_number",
                ) { rs ->
                    val number = rs.getInt(1)
                    val term = longestWord(RichText.plain(rs.getString(2) ?: ""), minimum = 3) ?: return@each
                    val query = Search.parse(term) ?: return@each
                    val expression = Search.matchExpression(query.terms, legacy = legacy) ?: return@each
                    checked++
                    if (!exists(
                            connection,
                            "SELECT 1 FROM translation WHERE ayah_number = ? AND rowid IN " +
                                "(SELECT docid FROM translation_fts WHERE translation_fts MATCH ?)",
                            listOf(number.toString(), expression),
                        )
                    ) {
                        problems += "${file.name} fts missed ayah $number for its own word $term"
                    }
                }
                println("search: $checked ${file.name} fts round trips passed")
                if (!legacy) auditPunctuationPhrase(connection, file.name)
            }
        }
    }

    /**
     * A phrase whose words are separated by a Unicode punctuation mark.
     *
     * This is the one thing a schema 2 index buys a Bangla reader: the danda
     * at a sentence's end is a boundary, so the two words on either side of it
     * are adjacent tokens and a quoted phrase reaches them. A legacy pack keeps
     * the danda inside the first word, which is why it is never asked this
     * question (owner decision, 24.4).
     */
    private fun auditPunctuationPhrase(connection: Connection, name: String) {
        var probes = 0
        var passed = 0
        // The danda is a character of the visible text, so the row it picks is
        // found by the text itself: a shipped pack carries no search column to
        // ask, and the probe below reads its own window from this column too
        // (owner decision, 2.0).
        connection.createStatement().use { statement ->
            statement.executeQuery(
                "SELECT ayah_number, text FROM translation WHERE text LIKE '%।%' LIMIT 40",
            ).use { rs ->
                while (rs.next() && probes < 5) {
                    val number = rs.getInt(1)
                    val text = RichText.plain(rs.getString(2) ?: "")
                    val window = text.split('।').firstOrNull()?.trim().orEmpty()
                    val words = window.split(Regex("\\s+")).filter { it.length >= 3 }.takeLast(2)
                    if (words.size < 2) continue
                    val query = Search.parse(words.joinToString(" ")) ?: continue
                    val expression = Search.matchExpression(
                        emptyList(),
                        listOf(query.terms),
                        legacy = false,
                    ) ?: continue
                    probes++
                    val found = exists(
                        connection,
                        "SELECT 1 FROM translation WHERE ayah_number = ? AND rowid IN " +
                            "(SELECT docid FROM translation_fts WHERE translation_fts MATCH ?)",
                        listOf(number.toString(), expression),
                    )
                    if (found) passed++ else {
                        problems += "$name lost a phrase across a danda at ayah $number: $expression"
                    }
                }
            }
        }
        if (probes > 0) println("search: $passed of $probes punctuation phrases passed in $name")
    }

    private fun hasTable(connection: Connection, name: String): Boolean =
        connection.prepareStatement(
            "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
        ).use { statement ->
            statement.setString(1, name)
            statement.executeQuery().use { rs -> rs.next() }
        }

    private fun hasColumn(connection: Connection, table: String, column: String): Boolean {
        var found = false
        connection.prepareStatement("PRAGMA table_info($table)").use { statement ->
            statement.executeQuery().use { rs ->
                while (rs.next()) if (rs.getString("name") == column) found = true
            }
        }
        return found
    }

    /**
     * The vocabulary a pack stores against a recount from its own visible
     * text, folded the way the build folds it. The vocabulary is counted from
     * exactly the strings the index was built from, so a recount that matches
     * proves every row's fold and not a sample of them (owner decision, 2.0).
     * Zero when the pack carries no vocabulary, which the caller reports
     * on its own.
     */
    private fun vocabularyAgainstText(connection: Connection, table: String, textColumn: String): Int {
        if (!hasTable(connection, "term_frequency")) return 0
        val markup = table == "tafsir_passage" || table == "translation"
        val counted = HashMap<String, Int>()
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT $textColumn FROM $table").use { rs ->
                while (rs.next()) {
                    val raw = rs.getString(1) ?: ""
                    val visible = if (markup) Search.readableForIndex(raw) else Search.normalizeForIndex(raw)
                    for (token in Search.indexTokens(visible, legacy = false).toSet()) {
                        if (token.length < 2) continue
                        counted[token] = (counted[token] ?: 0) + 1
                    }
                }
            }
        }
        var differing = 0
        val seen = HashSet<String>()
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT term, documents FROM term_frequency").use { rs ->
                while (rs.next()) {
                    val term = rs.getString(1) ?: continue
                    seen += term
                    if (counted[term] != rs.getInt(2)) differing++
                }
            }
        }
        return differing + counted.keys.count { it !in seen }
    }

    /**
     * The pack's search schema, and the promise it makes about its text.
     *
     * A pack built by schema 2 carries three things a pack before it does not:
     * a stamp the app reads, a unicode61 index whose tokens break on Unicode
     * punctuation, and the vocabulary the suggester reads instead of walking
     * the library. A pack that carries the stamp is held to all three, and a
     * pack that does not is named as legacy: the app answers it in the legacy
     * shape, and the gate must not pretend otherwise (owner decision, 24.4).
     *
     * The index must also hold exactly the words a reader can see. The
     * tafsir's stored text is a small HTML subset, and a search column built
     * from it matched markup the panel never drew: a result with no visible
     * reason is worse than no result at all.
     */
    private fun auditSchemaAndText() {
        val packs = File(root, "content/packs")
        if (!packs.isDirectory) return
        val files = packs.listFiles { file -> file.isFile && file.name.endsWith(".db") }
            ?.sortedBy { it.name } ?: return
        var legacy = 0
        for (file in files) {
            openSqlite(file).use { connection ->
                val stamp = if (hasTable(connection, "search_schema")) {
                    connection.createStatement().use { statement ->
                        statement.executeQuery("SELECT version FROM search_schema LIMIT 1").use { rs ->
                            if (rs.next()) rs.getInt(1) else null
                        }
                    }
                } else {
                    null
                }
                if (stamp == null) {
                    legacy++
                    continue
                }
                if (stamp != SEARCH_SCHEMA) {
                    problems += "${file.name} carries search schema $stamp; this build writes $SEARCH_SCHEMA"
                    return@use
                }
                // Only the packs a suggestion is chosen from carry a vocabulary:
                // the Quran's own words, the translations, and the word list.
                // A tafsir is not read for a suggestion, because a misspelled
                // word is not hiding in a commentary (owner decision, 22.3).
                val feedsSuggestions = hasTable(connection, "ayah") ||
                    hasTable(connection, "translation") ||
                    hasTable(connection, "word_meaning")
                if (feedsSuggestions) {
                    if (!hasTable(connection, "term_frequency")) {
                        problems += "${file.name} is a suggestion source and carries no vocabulary"
                    } else {
                        val terms = count(connection, "SELECT COUNT(*) FROM term_frequency")
                        if (terms == 0) problems += "${file.name} carries an empty vocabulary"
                    }
                }
                for ((table, column) in listOf(
                    "ayah_fts" to "text_search",
                    "ayah_skeleton_fts" to "text_skeleton",
                    "translation_fts" to "text_search",
                    "tafsir_passage_fts" to "text_search",
                    "word_meaning_fts" to "meaning_search",
                )) {
                    if (!hasTable(connection, table)) continue
                    val ddl = connection.prepareStatement(
                        "SELECT sql FROM sqlite_master WHERE name = ?",
                    ).use { statement ->
                        statement.setString(1, table)
                        statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
                    } ?: continue
                    if (!ddl.contains("unicode61")) {
                        problems += "${file.name} $table is not a unicode61 index: $ddl"
                    }
                    if (!ddl.contains(column)) {
                        problems += "${file.name} $table does not index $column"
                    }
                }
                // The index column is the readable text, folded the way a query
                // is folded. A mismatch is a row the reader can be shown with
                // nothing on it that explains why.
                val readable = when {
                    hasTable(connection, "tafsir_passage") -> "tafsir_passage" to "text"
                    hasTable(connection, "translation") -> "translation" to "text"
                    hasTable(connection, "word_meaning") -> "word_meaning" to "meaning"
                    hasTable(connection, "ayah") -> "ayah" to "text"
                    else -> null
                }
                if (readable != null) {
                    val (table, textColumn) = readable
                    val indexColumn = if (table == "word_meaning") "meaning_search" else "text_search"
                    // The shipped packs carry no stored search column: the
                    // index is built from the fold at build time and the
                    // vocabulary is counted from the same strings, so the
                    // stored shape is proved by recounting the vocabulary from
                    // the text, row for row, and the round trips below prove
                    // the index answers a reader's own words (owner decision,
                    // 2.0). A downloadable pack still carries its column, and
                    // this is where it is held to the text.
                    val stored = hasColumn(connection, table, indexColumn)
                    if (!stored) {
                        println("search: ${file.name} $table derives its index text; the round trips prove it")
                        val differing = vocabularyAgainstText(connection, table, textColumn)
                        if (differing != 0) {
                            problems += "${file.name}: $differing vocabulary term(s) do not match a recount of the $table text"
                        }
                    } else {
                        var bad = 0
                        connection.createStatement().use { statement ->
                            statement.executeQuery("SELECT $textColumn, $indexColumn FROM $table").use { rs ->
                                // A tafsir and a translation are stored as a markup subset, so
                                // their indexed column is the words a reader sees. The Quran's
                                // own text and a gloss are already plain: reading them through
                                // the markup stripper would test a transformation nobody applies.
                                val markup = table == "tafsir_passage" || table == "translation"
                                while (rs.next()) {
                                    val raw = rs.getString(1) ?: ""
                                    val visible = Search.normalizeForIndex(if (markup) RichText.plain(raw) else raw)
                                    if (visible != (rs.getString(2) ?: "")) bad++
                                }
                            }
                        }
                        if (bad != 0) {
                            problems += "${file.name}: $bad $table row(s) index text a reader cannot see"
                        }
                    }
                    if (table == "ayah" && hasColumn(connection, "ayah", "text_skeleton")) {
                        var recall = 0
                        connection.createStatement().use { statement ->
                            statement.executeQuery("SELECT text, text_skeleton FROM ayah").use { rs ->
                                while (rs.next()) {
                                    val expected = Search.skeletonForIndex(rs.getString(1) ?: "")
                                    if (expected != (rs.getString(2) ?: "")) recall++
                                }
                            }
                        }
                        if (recall != 0) {
                            problems += "${file.name}: $recall ayah row(s) carry a recall shape that is not the text's"
                        }
                    }
                }
            }
        }
        if (legacy != 0) {
            println("search: $legacy pack(s) are legacy; the app answers them in the legacy shape")
        }
        println("search: ${files.size - legacy} pack(s) carry search schema $SEARCH_SCHEMA")
    }

    private fun count(connection: Connection, sql: String): Int =
        connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { rs -> if (rs.next()) rs.getInt(1) else 0 }
        }

    /**
     * Every excerpt the reader can be shown, and every surah introduction,
     * comes out readable: no tag, no footnote marker where a marker belongs to
     * a footnote, and a highlight that still lands on a word. A tafsir result
     * used to print `</p><h2>` because the excerpt was cut from the stored
     * HTML, which is exactly what this checks.
     *
     * The probe term goes through `Search.parse` and not raw, because that is
     * what the app does with the reader's typing: a raw term would fold
     * differently from the stored column and report a missing highlight that
     * the reader would never meet.
     */
    private fun auditReadableText(verses: Map<Int, Int>) {
        val packs = File(root, "content/packs")
        if (!packs.isDirectory) return
        val probes = listOf(
            "tafsir-ibn-kathir-en" to "tafsir_passage",
            "tafsir-ibn-kathir-bn" to "tafsir_passage",
            "translation-saheeh-en" to "translation",
            "translation-al-bayan-bn" to "translation",
        )
        for ((id, table) in probes) {
            val file = File(packs, "$id.db")
            if (!file.isFile) {
                println("search: $id is not built; readable check skipped for it")
                continue
            }
            openSqlite(file).use { connection ->
                val probe = readableProbe(connection, table) ?: run {
                    println("search: $id has no text to check")
                    return@use
                }
                // Fold the probe the way the app folds what the reader types:
                // a raw term folds differently from the stored column and would
                // report a missing highlight the reader would never meet.
                val terms = listOf(Search.normalizeForIndex(probe.window))
                connection.each(
                    "SELECT text FROM ${probe.table} WHERE text LIKE '%${probe.window}%' LIMIT 200",
                ) { rs ->
                    val raw = rs.getString(1) ?: return@each
                    val (excerpt, ranges) = Search.excerpt(raw, terms, arabic = false)
                    readableChecked++
                    if (RichText.hasMarkup(excerpt)) {
                        problems += "$id leaked markup into an excerpt: " +
                            excerpt.take(90).replace('\n', ' ')
                    }
                    if (ranges.isEmpty()) {
                        problems += "$id excerpt lost its highlight for \"${probe.window}\""
                    } else {
                        for (range in ranges) {
                            val matched = excerpt.substring(range.first, range.last + 1)
                            if (matched.isBlank()) {
                                problems += "$id highlight is empty in: ${excerpt.take(60)}"
                            }
                        }
                    }
                }
            }
        }

        // A surah's introduction is drawn block by block, heading over its
        // own paragraph, so it must read as prose: no tag survives into the
        // reading's "About this surah". Every reference it carries must also
        // open: the target is one the reading parses, the verse exists, and
        // a label that states its verse states the verse the target opens.
        // The introduction travels in two packs, the shipped core and the
        // English word list, and the two are checked alike so neither can
        // drift from the other (owner decision, 23.5).
        for (id in listOf("core", "words-en")) {
            val infoPack = File(packs, "$id.db")
            if (!infoPack.isFile) {
                println("search: $id is not built; introduction check skipped for it")
                continue
            }
            openSqlite(infoPack).use { connection ->
                connection.each("SELECT surah, text FROM surah_info ORDER BY surah") { rs ->
                    val surah = rs.getInt(1)
                    val html = rs.getString(2) ?: ""
                    val drawn = RichText.paragraphs(html)
                    readableChecked++
                    if (RichText.hasMarkup(drawn)) {
                        problems += "$id: surah $surah introduction leaked markup: " +
                            drawn.take(90)
                    }
                    if (drawn.isBlank()) problems += "$id: surah $surah introduction is empty"
                    val audit = SurahInfo.audit(surah, html, verses)
                    for (problem in audit.problems) problems += "$id: $problem"
                    for (note in audit.notes) println("search: $id: $note")
                }
            }
        }
    }

    private data class ReadableProbe(val table: String, val window: String)

    /**
     * A word to search for that is actually in this pack, and that a reader
     * could type: English gets a word of the app's own language, and another
     * script gets the longest word of its own first row.
     */
    private fun readableProbe(connection: Connection, table: String): ReadableProbe? {
        for (candidate in listOf("mercy", "merciful")) {
            val found = connection.prepareStatement(
                "SELECT text FROM $table WHERE text LIKE ? LIMIT 1",
            ).use { statement ->
                statement.setString(1, "%$candidate%")
                statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
            }
            if (found != null) return ReadableProbe(table, candidate)
        }
        val first = connection.prepareStatement("SELECT text FROM $table LIMIT 1").use { statement ->
            statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
        } ?: return null
        val word = longestWord(RichText.plain(first), minimum = 4) ?: return null
        return ReadableProbe(table, word)
    }

    /** Codepoints whose job is to fold to a plain Latin letter. */    private fun isLatinFolding(codepoint: Int): Boolean = when (codepoint) {
        in 0x00A0..0x024F -> true // Latin-1 supplement and Latin extended A/B
        in 0x1E00..0x1EFF -> true // Latin extended additional
        0x2018, 0x2019, 0x201C, 0x201D -> true // typographic quotes
        in 0x2010..0x2015 -> true // typographic dashes
        else -> false
    }

    private fun auditPlainWords(translations: List<Pair<Int, String>>) {
        for (word in listOf("allah", "mercy", "moses", "paradise", "pharaoh")) {
            val matches = translations.count { (_, text) -> text.contains(word) }
            if (matches == 0) problems += "english search finds nothing for \"$word\""
        }
    }

    private fun longestWord(text: String, minimum: Int): String? =
        text.split(Regex("\\s+"))
            .map { it.replace(Regex("^[^\\p{L}\\p{N}\\p{M}]+|[^\\p{L}\\p{N}\\p{M}]+$"), "") }
            .filter { it.length >= minimum }
            .maxByOrNull { it.length }

    private fun exists(connection: Connection, sql: String, args: List<String>): Boolean =
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, value -> statement.setString(index + 1, value) }
            statement.executeQuery().use { rs -> rs.next() }
        }

    private fun hex(codepoint: Int): String = codepoint.toString(16).uppercase().padStart(4, '0')
}
