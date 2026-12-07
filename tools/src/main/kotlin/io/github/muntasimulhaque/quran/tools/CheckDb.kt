package io.github.muntasimulhaque.quran.tools

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import io.github.muntasimulhaque.quran.core.PartOfSpeech
import io.github.muntasimulhaque.quran.core.Arabic
import io.github.muntasimulhaque.quran.core.PageMark
import io.github.muntasimulhaque.quran.core.SegmentCodec
import io.github.muntasimulhaque.quran.core.TajweedCodec
import java.io.File

/**
 * Verifies the committed content database against the committed build report:
 * same size, same SHA-256, and the row counts the app relies on. This runs
 * without any raw sources, so a fresh clone and CI can prove the shipped
 * database is exactly the one the pipeline built.
 */
class CheckDb(private val root: File) {

    private data class Expectation(val table: String, val rows: Long)

    private val expectations = listOf(
        Expectation("surah", 114),
        Expectation("ayah", 6236),
        Expectation("word", 83_664),
        // The database carries the two recitations the app ships, Minshawi
        // and Husary, 6,236 rows each.
        Expectation("recitation_ayah", 12_472),
        Expectation("surah_info", 114),
        // Every drawn word has one grammar row, and no row is for a word the
        // page does not draw: the sheet's three study lines and the reading's
        // words are one set (owner decision, 18.0).
        Expectation("word_grammar", 77_429),
        Expectation("grammar_lemma", 4_763),
    )

    fun run(): Int {
        val reportFile = File(root, "content/build-report.json")
        if (!reportFile.exists()) {
            println("checkdb: content/build-report.json is missing")
            return 2
        }
        val report = Json.parseToJsonElement(reportFile.readText()).jsonObject
        val database = File(root, "content/quran.db")
        if (!database.exists()) {
            println("checkdb: content/quran.db is missing; run ./gradlew :tools:run --args=fetch")
            return 2
        }
        var failures = 0
        val catalogFile = File(root, "content/catalog.json")
        val entries = if (catalogFile.exists()) {
            Json.parseToJsonElement(catalogFile.readText()).jsonObject["packs"]
                ?.jsonArray ?: JsonArray(emptyList())
        } else {
            JsonArray(emptyList())
        }
        // The segment gate follows the reciter packs the catalog actually
        // ships. The database carries the other exports the manifest lists,
        // and a source gap in one the app never installs is not a ship stop.
        val catalogReciters = entries
            .map { it.jsonObject }
            .filter { it["type"]?.jsonPrimitive?.content == "recitation" }
            .mapNotNull { it["id"]?.jsonPrimitive?.content?.removePrefix("reciter-") }
            .toSet()
        val expectedBytes = report["databaseBytes"]?.jsonPrimitive?.longOrNull
        val expectedHash = report["databaseSha256"]?.jsonPrimitive?.content
        if (expectedBytes != null && database.length() != expectedBytes) {
            println("checkdb: size ${database.length()} does not match $expectedBytes")
            failures++
        }
        val actualHash = sha256(database)
        if (expectedHash != null && actualHash != expectedHash) {
            println("checkdb: sha256 $actualHash does not match $expectedHash")
            failures++
        }
        // The pack gates read the reader's surah boundary from the core pack,
        // so the number they expect and the number the page draws come from
        // one table.
        val surahByAyah = HashMap<Int, Int>(6236)
        openSqlite(database).use { connection ->
            connection.each("SELECT number, surah FROM ayah") { rs ->
                surahByAyah[rs.getInt(1)] = rs.getInt(2)
            }
            for (expectation in expectations) {
                val rows = connection.count(expectation.table)
                if (rows != expectation.rows) {
                    println("checkdb: ${expectation.table} has $rows rows, expected ${expectation.rows}")
                    failures++
                }
            }
            var badTajweed = 0
            connection.each("SELECT number, text, tajweed FROM ayah") { rs ->
                val number = rs.getInt(1)
                val text = rs.getString(2) ?: ""
                val code = rs.getString(3) ?: ""
                if (code.length != text.length) {
                    println("checkdb: ayah $number has ${code.length} tajweed codes for ${text.length} characters")
                    badTajweed++
                } else if (!TajweedCodec.isWellFormed(code)) {
                    println("checkdb: ayah $number has an unknown tajweed code")
                    badTajweed++
                }
            }
            failures += badTajweed
            if (badTajweed == 0) println("checkdb: every ayah's tajweed code matches its text")
            failures += checkWordsAndMeanings(connection)
            failures += checkWordGrammar(connection)
            failures += checkSkeleton(connection)
            failures += checkSurahNames(connection)
            failures += checkBookMap(connection)
            failures += checkPageMarks(connection)
            failures += checkRecitationSegments(connection, catalogReciters)
            failures += checkPackShapes()
            failures += checkBundledAudio(connection)
            // Every pack must cover every ayah, or the reader would meet a
            // silent hole when that pack is chosen. The number of packs is not
            // pinned: a pack is content, not structure, and the catalog below
            // is what proves the library is complete.
            val packs = mutableListOf<Pair<String, String>>()
            connection.each("SELECT id, type FROM pack ORDER BY id") { rs ->
                packs += rs.getString(1) to rs.getString(2)
            }
            for ((id, type) in packs) {
                val table = if (type == "translation") "translation" else "tafsir_ayah"
                val rows = connection.scalarLong("SELECT COUNT(*) FROM $table WHERE pack = ?", id)
                if (rows != 6236L) {
                    println("checkdb: pack $id covers $rows ayahs through $table, expected 6236")
                    failures++
                }
            }
            println("checkdb: ${packs.size} pack(s): " + packs.joinToString { it.first })
            failures += checkTranslationFootnotes(connection)

            // The catalog the app reads must describe exactly these packs, and
            // the pack files it points at must be the ones on this machine.
            if (catalogFile.exists()) {
                // The database carries the text packs (translations and tafsirs);
                // the catalog also names the core, the word lists, and reciters.
                val catalogIds = entries
                    .map { it.jsonObject }
                    .filter { it["type"]?.jsonPrimitive?.content in listOf("translation", "tafsir") }
                    .mapNotNull { it["id"]?.jsonPrimitive?.content }
                if (catalogIds.toSet() != packs.map { it.first }.toSet()) {
                    println(
                        "checkdb: the catalog names $catalogIds, the database has " +
                            packs.map { it.first },
                    )
                    failures++
                }
                // The word pronunciation pack is not a database: its 114 ZIPs
                // live on their own release, and the manifest beside them is
                // what the app reads. Its total and hash are proven by the
                // tools test, so this gate counts the packs that are files.
                val databaseEntries = entries.filter {
                    it.jsonObject["type"]?.jsonPrimitive?.content != "word-audio"
                }
                for (entry in databaseEntries) {
                    val pack = entry.jsonObject
                    val id = pack["id"]?.jsonPrimitive?.content ?: continue
                    val file = File(root, "content/packs/$id.db")
                    val expectedHash = pack["sha256"]?.jsonPrimitive?.content
                    if (!file.exists()) {
                        println("checkdb: pack file content/packs/$id.db is missing")
                        failures++
                        continue
                    }
                    if (expectedHash != null && sha256(file) != expectedHash) {
                        println("checkdb: pack file content/packs/$id.db does not match the catalog hash")
                        failures++
                    }
                }
                println("checkdb: catalog matches, ${databaseEntries.size} pack file(s) verified")
            }
        }
        failures += checkSaheehPack(surahByAyah)
        failures += checkBayanPack(surahByAyah)
        if (failures != 0) {
            println("checkdb: $failures problem(s)")
            return 1
        }
        println("checkdb: content/quran.db verified, ${database.length()} bytes, $actualHash")
        return 0
    }

    /**
     * The grammar table says only what the app draws: a known part of speech
     * on every row, a passive flag that is a flag, and a row for every drawn
     * word and no other.
     */
    private fun checkWordGrammar(connection: java.sql.Connection): Int {
        var failures = 0
        var unknown = 0
        var badPassive = 0
        connection.each("SELECT pos, passive FROM word_grammar") { rs ->
            if (PartOfSpeech.ofOrNull(rs.getString(1)) == null) unknown++
            val passive = rs.getInt(2)
            if (passive != 0 && passive != 1) badPassive++
        }
        if (unknown != 0) {
            println("checkdb: $unknown grammar row(s) name a part of speech the app does not know")
            failures++
        }
        if (badPassive != 0) {
            println("checkdb: $badPassive grammar row(s) carry a passive flag that is not 0 or 1")
            failures++
        }
        val unjoined = connection.scalarLong(
            "SELECT COUNT(*) FROM word_grammar g LEFT JOIN word w " +
                "ON w.ayah_number = g.ayah_number AND w.position = g.position AND w.marker = 0 " +
                "WHERE w.id IS NULL",
        )
        if (unjoined != 0L) {
            println("checkdb: $unjoined grammar row(s) name a word the page does not draw")
            failures++
        }
        val badLemma = connection.scalarLong(
            "SELECT COUNT(*) FROM word_grammar g LEFT JOIN grammar_lemma l ON l.id = g.lemma_id " +
                "WHERE g.lemma_id IS NOT NULL AND l.id IS NULL",
        )
        if (badLemma != 0L) {
            println("checkdb: $badLemma grammar row(s) name a lemma that is not there")
            failures++
        }
        val deadLemma = connection.scalarLong(
            "SELECT COUNT(*) FROM grammar_lemma l LEFT JOIN word_grammar g ON g.lemma_id = l.id " +
                "WHERE g.position IS NULL",
        )
        if (deadLemma != 0L) {
            println("checkdb: $deadLemma lemma(s) are named by no word")
            failures++
        }
        if (failures == 0) println("checkdb: grammar rows meet the drawn words, every part of speech known")
        return failures
    }

    /**
     * The five English names are reviewed app data, not the source's simple
     * line: a list that says "Al-Anbya" cannot be searched by the name a
     * reader knows (owner decision, 19.7).
     */
    private fun checkSurahNames(connection: java.sql.Connection): Int {
        val expected = mapOf(
            21 to "Al-Anbiya",
            42 to "Ash-Shura",
            58 to "Al-Mujadilah",
            61 to "As-Saff",
            93 to "Ad-Duha",
        )
        var failures = 0
        for ((number, name) in expected) {
            val actual = connection.prepareStatement(
                "SELECT name_simple FROM surah WHERE number = ?",
            ).use { statement ->
                statement.setInt(1, number)
                statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
            }
            if (actual != name) {
                println("checkdb: surah $number is named $actual, expected $name")
                failures++
            }
        }
        if (failures == 0) println("checkdb: the five reviewed surah names are in place")
        return failures
    }

    /** The ayah-number rows in the QUL word lists, in either numeral set. */
    private val markerMeaning = Regex("^\\((?:(?:\\d+)|[\u0660-\u0669]+)\\)$")

    /**
     * The recall column is the exact search shape with the long vowels and
     * the hamza seat removed, in both tables. The app asks it only when the
     * exact index names no ayah, so a drift here is the difference between a
     * reader's modern spelling finding the verse and finding nothing (owner
     * decision, 19.7).
     */
    private fun checkSkeleton(connection: java.sql.Connection): Int {
        var failures = 0
        for ((table, key) in listOf("ayah" to "number", "word" to "id")) {
            connection.each("SELECT $key, text_search, text_skeleton FROM $table") { rs ->
                val expected = Arabic.recallShape(rs.getString(2) ?: "")
                val actual = rs.getString(3) ?: ""
                if (expected != actual) {
                    failures++
                    if (failures <= 5) {
                        println("checkdb: $table ${rs.getInt(1)} has a recall shape that is not its search shape")
                    }
                }
            }
        }
        if (failures == 0) println("checkdb: every recall column is its search shape")
        return failures
    }

    /**
     * The reading's two halves must meet: the ayah's text is its drawn words
     * joined by single spaces, and every drawn word has a meaning in both word
     * lists. The merge that joins two source words must carry its source
     * position into the meaning lookup, and no ayah-number row may become a
     * gloss (owner report, 10.4: the QPC rebuild audit).
     */
    private fun checkWordsAndMeanings(connection: java.sql.Connection): Int {
        var failures = 0
        val joined = HashMap<Int, StringBuilder>()
        connection.each("SELECT ayah_number, text FROM word WHERE marker = 0 ORDER BY ayah_number, position") { rs ->
            val ayah = rs.getInt(1)
            val word = rs.getString(2) ?: ""
            val line = joined.getOrPut(ayah) { StringBuilder() }
            if (line.isNotEmpty()) line.append(' ')
            line.append(word)
        }
        connection.each("SELECT number, text FROM ayah ORDER BY number") { rs ->
            val number = rs.getInt(1)
            val text = rs.getString(2) ?: ""
            if (joined[number]?.toString() != text) {
                println("checkdb: ayah $number text does not join its word rows")
                failures++
            }
        }
        // The meaning list is read once into a set. The correlated NOT EXISTS
        // this replaced scanned the whole meaning table for every word row, so
        // a green gate took a quarter of an hour; the set is the same check in
        // one pass (owner report, 10.5: the QPC rendering audit).
        val meanings = HashSet<String>(200_000)
        connection.each("SELECT ayah_number, position, language FROM word_meaning") { rs ->
            meanings += "${rs.getInt(1)}:${rs.getInt(2)}:${rs.getString(3)}"
        }
        for (language in listOf("en", "bn")) {
            var missing = 0
            connection.each("SELECT ayah_number, position FROM word WHERE marker = 0") { rs ->
                if ("${rs.getInt(1)}:${rs.getInt(2)}:$language" !in meanings) missing++
            }
            if (missing != 0) {
                println("checkdb: $missing drawn word(s) have no $language meaning")
                failures++
            }
        }
        var markersAsMeanings = 0
        connection.each("SELECT language, meaning FROM word_meaning") { rs ->
            val meaning = rs.getString(2)?.trim() ?: ""
            if (markerMeaning.matches(meaning)) {
                if (markersAsMeanings < 5) {
                    println("checkdb: ${rs.getString(1)} meaning is an ayah number: $meaning")
                }
                markersAsMeanings++
            }
        }
        if (markersAsMeanings != 0) failures += markersAsMeanings
        if (failures == 0) println("checkdb: every word joins its ayah and has a meaning in both lists")
        return failures
    }

    /**
     * The database's translation rows still in their source shape: the
     * Bangla rows number each ayah from 1, so every marker and every note
     * must run 1..n. The Saheeh rows keep the publisher's book-wide
     * numbering. The reader's surah numbering is written into the pack files,
     * so it is checked there by [checkSaheehPack] and [checkBayanPack].
     */
    private fun checkTranslationFootnotes(connection: java.sql.Connection): Int {
        var failures = 0
        var ayahs = 0
        var notes = 0
        connection.each(
            "SELECT pack, ayah_number, text, footnotes FROM translation " +
                "WHERE pack <> 'translation-saheeh-en' ORDER BY pack, ayah_number",
        ) { rs ->
            ayahs++
            val pack = rs.getString(1) ?: ""
            val number = rs.getInt(2)
            val text = rs.getString(3) ?: ""
            val noteNumbers = runCatching {
                Json.parseToJsonElement(rs.getString(4) ?: "[]").jsonArray.map {
                    it.jsonObject["n"]?.jsonPrimitive?.content?.toIntOrNull()
                        ?: error("a note has no number")
                }
            }.getOrElse {
                println("checkdb: $pack $number has unreadable footnotes")
                failures++
                emptyList()
            }
            val markerNumbers = Regex("\\[(\\d+)]").findAll(text)
                .map { it.groupValues[1].toInt() }
                .toList()
            if (markerNumbers != (1..noteNumbers.size).toList()) {
                println("checkdb: $pack $number draws $markerNumbers for ${noteNumbers.size} note(s)")
                failures++
            }
            if (noteNumbers != (1..noteNumbers.size).toList()) {
                println("checkdb: $pack $number numbers its notes $noteNumbers")
                failures++
            }
            notes += noteNumbers.size
        }
        if (failures == 0) println("checkdb: $ayahs translation ayahs, $notes notes, all numbered within their ayah")
        return failures
    }

    /**
     * One translation pack's notes climb through each surah and start the
     * next surah at one. [surahOf] is the core pack's ayah-to-surah map, so
     * the gate reads the boundary the reader reads. The function reports its
     * own failures; the caller names the pack and its extra rules.
     */
    private fun checkSurahNumberedPack(
        file: File,
        label: String,
        expectedNotes: Int,
        surahOf: Map<Int, Int>,
    ): Int {
        var failures = 0
        var ayahs = 0
        var notes = 0
        var surah = 0
        var surahNotes = 0
        openSqlite(file).use { connection ->
            connection.each("SELECT ayah_number, text, footnotes FROM translation ORDER BY ayah_number") { rs ->
                ayahs++
                val number = rs.getInt(1)
                val text = rs.getString(2) ?: ""
                val noteNumbers = runCatching {
                    Json.parseToJsonElement(rs.getString(3) ?: "[]").jsonArray.map {
                        it.jsonObject["n"]?.jsonPrimitive?.content?.toIntOrNull()
                            ?: error("a note has no number")
                    }
                }.getOrElse {
                    println("checkdb: $label pack $number has unreadable footnotes")
                    failures++
                    emptyList()
                }
                val markerNumbers = Regex("\\[(\\d+)]").findAll(text)
                    .map { it.groupValues[1].toInt() }
                    .toList()
                val ayahSurah = surahOf[number]
                if (ayahSurah == null) {
                    println("checkdb: $label pack ayah $number is not in the core pack")
                    failures++
                    return@each
                }
                if (ayahSurah != surah) {
                    surah = ayahSurah
                    surahNotes = 0
                }
                val expected = (surahNotes + 1..surahNotes + noteNumbers.size).toList()
                if (markerNumbers != expected) {
                    println(
                        "checkdb: $label pack $number draws $markerNumbers " +
                            "for ${noteNumbers.size} note(s), expected $expected",
                    )
                    failures++
                }
                if (noteNumbers != expected) {
                    println(
                        "checkdb: $label pack $number numbers its notes $noteNumbers, " +
                            "expected $expected",
                    )
                    failures++
                }
                surahNotes += noteNumbers.size
                notes += noteNumbers.size
            }
            if (ayahs != 6236) {
                println("checkdb: $label pack has $ayahs ayahs, expected 6236")
                failures++
            }
            if (notes != expectedNotes) {
                println("checkdb: $label pack carries $notes notes, expected $expectedNotes")
                failures++
            }
        }
        return failures
    }

    /**
     * The Saheeh pack is the reader's shape: each surah's notes run from 1
     * and reset at the next surah, 3:32 reads the published "they", and
     * 7:143 no longer draws the marker whose note the export lost. The pack
     * file is what the app installs, so this is the gate that proves the
     * reader's page, not the database's source shape.
     */
    private fun checkSaheehPack(surahOf: Map<Int, Int>): Int {
        val file = File(root, "content/packs/translation-saheeh-en.db")
        if (!file.exists()) return 0
        var failures = checkSurahNumberedPack(file, "Saheeh", 1903, surahOf)
        openSqlite(file).use { connection ->
            val first = connection.scalarLong(
                "SELECT COUNT(*) FROM translation WHERE ayah_number = 1 " +
                    "AND text LIKE '%[1]%' AND text LIKE '%[2]%'",
            )
            if (first != 1L) {
                println("checkdb: Saheeh pack 1:1 does not start its notes at 1")
                failures++
            }
            val corrected = connection.scalarLong(
                "SELECT COUNT(*) FROM translation WHERE ayah_number = 325 " +
                    "AND text LIKE '%if they turn away%' AND text NOT LIKE '%if you turn away%'",
            )
            if (corrected != 1L) {
                println("checkdb: Saheeh pack 3:32 does not carry the published reading")
                failures++
            }
            val dead = connection.scalarLong(
                "SELECT COUNT(*) FROM translation WHERE ayah_number = 1097 AND text LIKE '%[403]%'",
            )
            if (dead != 0L) {
                println("checkdb: Saheeh pack 7:143 still draws the source marker with no note")
                failures++
            }
        }
        if (failures == 0) {
            println("checkdb: the Saheeh pack numbers 1903 notes within their surahs, 3:32 corrected")
        }
        return failures
    }

    /**
     * The Bangla pack is the reader's shape too: each surah's notes run from
     * 1 and reset at the next surah. The database keeps the QUL export's
     * per-ayah numbers; the pack is what the app installs.
     */
    private fun checkBayanPack(surahOf: Map<Int, Int>): Int {
        val file = File(root, "content/packs/translation-al-bayan-bn.db")
        if (!file.exists()) return 0
        val failures = checkSurahNumberedPack(file, "Bangla", 206, surahOf)
        if (failures == 0) {
            println("checkdb: the Bangla pack numbers 206 notes within their surahs")
        }
        return failures
    }

    /** The regions of one packed recitation row, or null when the bytes are not a readable list. */
    private fun parseRegions(blob: ByteArray): List<RecitationSegments.Region>? {
        val flat = runCatching { SegmentCodec.decode(blob) }.getOrNull() ?: return null
        return buildList(flat.size / 4) {
            var index = 0
            while (index + 3 < flat.size) {
                add(
                    RecitationSegments.Region(
                        wordFrom = flat[index].toInt(),
                        wordTo = flat[index + 1].toInt(),
                        startMs = flat[index + 2],
                        endMs = flat[index + 3],
                    ),
                )
                index += 4
            }
        }
    }

    /**
     * The shipped packs' shape, as the app reads it: the core pack carries no
     * search columns and no second index over its words, its ayah rowid is
     * its number, both translations carry no search column, and the reciters'
     * regions are bytes. The shape is a contract the app's queries and this
     * gate read together (owner decision, 2.0).
     */
    private fun checkPackShapes(): Int {
        val packs = File(root, "content/packs")
        var failures = 0
        fun columns(connection: java.sql.Connection, table: String): Set<String> =
            connection.prepareStatement("PRAGMA table_info($table)").use { statement ->
                statement.executeQuery().use { rs ->
                    buildSet { while (rs.next()) add(rs.getString("name")) }
                }
            }
        fun primaryKey(connection: java.sql.Connection, table: String): List<String> =
            connection.prepareStatement("PRAGMA table_info($table)").use { statement ->
                statement.executeQuery().use { rs ->
                    buildList { while (rs.next()) if (rs.getInt("pk") > 0) add(rs.getString("name")) }
                }
            }
        fun exists(connection: java.sql.Connection, sql: String): Boolean =
            connection.prepareStatement(sql).use { statement ->
                statement.executeQuery().use { rs -> rs.next() }
            }
        fun scalar(connection: java.sql.Connection, sql: String): Int =
            connection.prepareStatement(sql).use { statement ->
                statement.executeQuery().use { rs -> rs.next(); rs.getInt(1) }
            }
        fun sql(connection: java.sql.Connection, name: String): String =
            connection.prepareStatement("SELECT sql FROM sqlite_master WHERE name = ?").use { statement ->
                statement.setString(1, name)
                statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) ?: "" else "" }
            }
        fun report(problem: String) {
            println("checkdb: $problem")
            failures++
        }
        openSqlite(File(packs, "core.db")).use { connection ->
            for (table in listOf("ayah", "word")) {
                for (column in listOf("text_search", "text_skeleton")) {
                    if (column in columns(connection, table)) report("core $table still carries $column")
                }
            }
            if (primaryKey(connection, "ayah") != listOf("number")) report("core ayah is not keyed by number")
            if (primaryKey(connection, "word") != listOf("ayah_number", "position")) {
                report("core word is not keyed by ayah_number and position")
            }
            if (!sql(connection, "word").contains("WITHOUT ROWID", ignoreCase = true)) {
                report("core word is not WITHOUT ROWID")
            }
            if (exists(
                    connection,
                    "SELECT 1 FROM sqlite_master WHERE type = 'index' AND name IN ('word_ayah', 'ayah_number')",
                )
            ) {
                report("core carries an index the new shape replaces")
            }
            if (scalar(connection, "SELECT COUNT(*) FROM ayah WHERE rowid != number") != 0) {
                report("core ayah rowid is not its number")
            }
            if (scalar(connection, "SELECT COUNT(*) FROM word") != 83664) report("core word does not hold 83664 rows")
            if (scalar(connection, "SELECT COUNT(*) FROM ayah") != 6236) report("core ayah does not hold 6236 rows")
        }
        for (name in listOf("translation-saheeh-en.db", "translation-al-bayan-bn.db")) {
            openSqlite(File(packs, name)).use { connection ->
                if ("text_search" in columns(connection, "translation")) report("$name still carries text_search")
                if (primaryKey(connection, "translation") != listOf("ayah_number")) {
                    report("$name is not keyed by ayah_number")
                }
                if (scalar(connection, "SELECT COUNT(*) FROM translation") != 6236) {
                    report("$name does not hold 6236 rows")
                }
            }
        }
        for (name in listOf("reciter-husary.db", "reciter-minshawi.db")) {
            val reciter = name.removePrefix("reciter-").removeSuffix(".db")
            // The pack's bytes must carry exactly the regions the library's
            // own row names, row for row: the encoding is the app's, and this
            // is the gate that keeps it from drifting from the audited text
            // (owner decision, 2.0).
            val expected = HashMap<Int, List<RecitationSegments.Region>>()
            openSqlite(File(root, "content/quran.db")).use { library ->
                library.prepareStatement(
                    "SELECT ayah_number, segments FROM recitation_ayah WHERE recitation = ?",
                ).use { statement ->
                    statement.setString(1, reciter)
                    statement.executeQuery().use { rs ->
                        while (rs.next()) {
                            expected[rs.getInt(1)] = RecitationSegments.parse(rs.getString(2) ?: "") ?: emptyList()
                        }
                    }
                }
            }
            openSqlite(File(packs, name)).use { connection ->
                var rows = 0
                var mismatched = 0
                connection.prepareStatement("SELECT ayah_number, segments FROM recitation_ayah").use { statement ->
                    statement.executeQuery().use { rs ->
                        while (rs.next()) {
                            rows++
                            val ayah = rs.getInt(1)
                            val packed = parseRegions(rs.getBytes(2))
                            if (packed != expected[ayah]) {
                                if (mismatched < 5) println("checkdb: $name ayah $ayah does not carry its library regions")
                                mismatched++
                            }
                        }
                    }
                }
                if (rows != expected.size) report("$name has $rows ayahs, the library names ${expected.size}")
                if (mismatched != 0) report("$name has $mismatched ayahs whose bytes are not their regions")
                if (scalar(connection, "SELECT COUNT(*) FROM recitation_ayah WHERE typeof(segments) != 'blob'") != 0) {
                    report("$name carries regions that are not bytes")
                }
            }
        }
        if (failures == 0) println("checkdb: the shipped packs carry their new shape")
        return failures
    }

    /**
     * Every region the app reads must name a word the reading draws, and every
     * drawn word must either have a region or be pinned as resting in
     * [QuranAlignSegments.UNCOVERED]. The build folds the aligner's spans and its
     * failed matches into that range; this gate is what proves it did, on the
     * database alone and without the raw sources.
     *
     * The head gate beside it is the one measurement the pipeline cannot repeat
     * without the audio: the first region must stand within two seconds of the
     * file's measured first voice. A voice that starts later than that is the
     * fault this change exists to remove, and a table that drifts from its audio
     * is a release stop rather than a reader's surprise (owner decision, 22.7).
     */
    private fun checkRecitationSegments(connection: java.sql.Connection, reciters: Set<String>): Int {
        if (reciters.isEmpty()) {
            println("checkdb: no recitation packs in the catalog; segments not checked")
            return 0
        }
        var failures = 0
        var rows = 0
        var resting = 0
        val seen = HashMap<String, Int>(reciters.size)
        val placeholders = reciters.joinToString(",") { "?" }
        val sql = "SELECT ra.recitation, ra.ayah_number, ra.segments, a.surah, a.ayah, " +
            "(SELECT COUNT(*) FROM word w WHERE w.ayah_number = ra.ayah_number AND w.marker = 0) " +
            "FROM recitation_ayah ra JOIN ayah a ON a.number = ra.ayah_number " +
            "WHERE ra.recitation IN ($placeholders) ORDER BY ra.recitation, ra.ayah_number"
        connection.prepareStatement(sql).use { statement ->
            reciters.forEachIndexed { index, reciter -> statement.setString(index + 1, reciter) }
            statement.executeQuery().use { rs ->
                while (rs.next()) {
                    rows++
                    val recitation = rs.getString(1)
                    seen[recitation] = (seen[recitation] ?: 0) + 1
                    val ayah = rs.getInt(2)
                    val key = "${rs.getInt(4)}:${rs.getInt(5)}"
                    val regions = RecitationSegments.parse(rs.getString(3) ?: "")
                    val words = rs.getInt(6)
                    if (regions == null) {
                        println("checkdb: $recitation $key has unreadable segments")
                        failures++
                        continue
                    }
                    if (words <= 0) {
                        println("checkdb: $recitation $key has no drawn words")
                        failures++
                        continue
                    }
                    val covered = HashSet<Int>(words)
                    var outside = false
                    for (region in regions) {
                        if (region.wordTo !in 1..words) {
                            println("checkdb: $recitation $key has word ${region.wordTo} outside 1..$words")
                            failures++
                            outside = true
                            break
                        }
                        covered += region.wordTo
                    }
                    if (outside) continue
                    // The words a pinned ayah rests on are the list itself: a word
                    // that leaves it, or a word that joins it, stops the release just
                    // as a missing region does (owner decision, 22.7).
                    val pinned = QuranAlignSegments.UNCOVERED[recitation]?.get(key).orEmpty()
                    val missing = (1..words).filterNot { it in covered }
                    val unexpected = missing.filterNot { it in pinned }
                    val resolved = pinned.filterNot { it in missing }
                    if (unexpected.isNotEmpty()) {
                        println("checkdb: $recitation $key has no region for word(s) ${unexpected.take(5)}")
                        failures++
                    }
                    if (resolved.isNotEmpty()) {
                        println("checkdb: $recitation $key pins word(s) ${resolved.sorted().take(5)} that have a region")
                        failures++
                    }
                    resting += missing.count { it in pinned }
                }
            }
        }
        for (reciter in reciters) {
            val count = seen[reciter] ?: 0
            if (count != 6236) {
                println("checkdb: $reciter has $count recitation rows, expected 6236")
                failures++
            }
        }
        if (failures == 0) {
            println("checkdb: $rows recitation rows, every word in range and covered, $resting pinned words resting")
        }
        return failures + checkRecitationHeads(connection, reciters)
    }

    /**
     * The first region must stand where the voice does.
     *
     * The QUL export began 284 Husary and 283 Minshawi ayahs some hundreds of
     * milliseconds after the voice, and no reader-side rule could repair a late
     * head: the page simply waited through the first word. The distance from the
     * file's measured first voice to its first region is therefore a gate. Two
     * seconds is a voice the table cannot explain; the forty-plus ayahs inside
     * that bound are measured, and their lead-in is the reciter's own breath
     * or the ta'awwudh some ayahs open with, which the page rightly rests
     * through: 60:10 opens with two seconds of it (owner decision, 22.7).
     */
    private fun checkRecitationHeads(connection: java.sql.Connection, reciters: Set<String>): Int {
        val edges = VoiceTable.read(root)
        if (edges.isEmpty()) {
            println("checkdb: content/audio-edges.txt is missing; the head gate did not run")
            return 1
        }
        var failures = 0
        for (reciter in reciters.sorted()) {
            val spoken = edges[reciter]
            if (spoken == null) {
                println("checkdb: $reciter has no measured voice edges")
                failures++
                continue
            }
            var trailing = 0
            connection.each(
                "SELECT ra.ayah_number, ra.segments, a.surah, a.ayah FROM recitation_ayah ra " +
                    "JOIN ayah a ON a.number = ra.ayah_number WHERE ra.recitation = '$reciter'",
            ) { rs ->
                val key = "${rs.getInt(3)}:${rs.getInt(4)}"
                val voice = spoken[rs.getInt(1)] ?: return@each
                val first = RecitationSegments.parse(rs.getString(2) ?: "")?.firstOrNull() ?: return@each
                val gap = first.startMs - voice.firstMs
                if (gap > HEAD_SLACK_MS) {
                    println("checkdb: $reciter $key begins $gap ms after its first voice")
                    failures++
                } else if (gap > HEAD_REPORT_MS) {
                    trailing++
                }
            }
            if (trailing > 0) {
                println(
                    "checkdb: $reciter has $trailing ayahs whose first region trails the voice " +
                        "by over $HEAD_REPORT_MS ms",
                )
            }
        }
        if (failures == 0) println("checkdb: every first region stands with its voice")
        return failures
    }

    /**
     * The app's bundled Al-Fatiha files must be exactly the default reciter's
     * surah 1 paths, and nothing else (owner decision, 22.2). A missing file
     * is a first Play that falls back to a download; an extra file is
     * content the app carries without the database saying so.
     */
    private fun checkBundledAudio(connection: java.sql.Connection): Int {
        val expected = mutableSetOf<String>()
        connection.each(
            "SELECT ra.audio_path FROM recitation_ayah ra " +
                "JOIN ayah a ON a.number = ra.ayah_number " +
                "WHERE a.surah = 1 ORDER BY ra.recitation, a.ayah",
        ) { rs -> expected += rs.getString(1) ?: "" }
        // The bundle is the default voice's alone (owner decision, 22.2):
        // the other voices' Fatiha is a download like their every other
        // surah, so only Husary's folder is expected here.
        expected.retainAll { it.startsWith("husary/") }
        val bundle = File(root, "content/bundled/audio/recitation")
        val found = bundle.walkTopDown()
            .filter { it.isFile }
            .map { it.relativeTo(bundle).invariantSeparatorsPath }
            .toSet()
        if (expected != found) {
            println("checkdb: bundled audio has $found, the database names $expected")
            return 1
        }
        println("checkdb: ${found.size} bundled ayah file(s) match the database's surah 1 paths")
        return 0
    }

    /**
     * The Book's own map, pinned as a fact the gate proves at every release:
     * the 114 surahs' verse counts, the thirty juz openings, the fifteen
     * sajdah ayahs with their types, and the bounds of hizb, rub, manzil, and
     * ruku. The gates above prove the database is built as the pipeline
     * builds it; this one proves the map it carries is the Book's own, so a
     * metadata refresh that moved a boundary cannot ship silently
     * (owner decision, 24.7).
     *
     * The numbers are the Hafs count, the standard thirty juz openings, and the
     * fifteen sajdah ayahs of the mushaf, verified ayah by ayah against the
     * committed database in the 24.7 audit before they were written down here.
     */
    private fun checkBookMap(connection: java.sql.Connection): Int {
        var failures = 0
        val counts = HashMap<Int, Int>(128)
        connection.each("SELECT surah, COUNT(*) FROM ayah GROUP BY surah ORDER BY surah") { rs ->
            counts[rs.getInt(1)] = rs.getInt(2)
        }
        if (counts.size != 114) {
            println("checkdb: the ayah table names ${counts.size} surahs, expected 114")
            failures++
        }
        for (surah in 1..114) {
            val expected = canonicalSurahAyahs[surah - 1]
            if (counts[surah] != expected) {
                println("checkdb: surah $surah has ${counts[surah]} ayahs, expected $expected")
                failures++
            }
        }
        val juzOpens = ArrayList<Pair<Int, Int>>(30)
        connection.each("SELECT juz, surah, ayah FROM ayah GROUP BY juz ORDER BY juz") { rs ->
            juzOpens.add(rs.getInt(2) to rs.getInt(3))
        }
        if (juzOpens != canonicalJuzOpens.toList()) {
            println("checkdb: the thirty juz openings do not match the Book's own map")
            failures++
        }
        val broken = connection.scalarLong(
            "SELECT COUNT(*) FROM (SELECT juz, LAG(juz) OVER (ORDER BY number) p FROM ayah) " +
                "WHERE p IS NOT NULL AND (juz < p OR juz > p + 1)",
        )
        if (broken != 0L) {
            println("checkdb: $broken ayah(s) break the juz order along the Book")
            failures++
        }
        val sajdah = ArrayList<Triple<Int, Int, String>>(15)
        connection.each(
            "SELECT surah, ayah, sajdah_type FROM ayah WHERE sajdah > 0 ORDER BY number",
        ) { rs -> sajdah.add(Triple(rs.getInt(1), rs.getInt(2), rs.getString(3) ?: "")) }
        if (sajdah != canonicalSajdah) {
            println("checkdb: the fifteen sajdah ayahs or their types do not match the Book's own map")
            failures++
        }
        val outside = connection.scalarLong(
            "SELECT COUNT(*) FROM ayah WHERE juz NOT BETWEEN 1 AND 30 " +
                "OR hizb NOT BETWEEN 1 AND 60 OR rub NOT BETWEEN 1 AND 240 " +
                "OR manzil NOT BETWEEN 1 AND 7 OR ruku NOT BETWEEN 1 AND 558",
        )
        if (outside != 0L) {
            println("checkdb: $outside ayah(s) carry a bound outside the Book's own")
            failures++
        }
        if (failures == 0) {
            println("checkdb: the Book's own map is pinned: 114 surahs, 30 juz, 15 sajdah")
        }
        return failures
    }

    /**
     * The Marks page cuts its samples out of named ayahs of this database, so
     * every sign the page names must still stand on the ayah it reads, and the
     * sajda sign must stand on exactly the fifteen verses of prostration the
     * map above pins (owner decision, 2.4).
     */
    private fun checkPageMarks(connection: java.sql.Connection): Int {
        var failures = 0
        for (mark in PageMark.entries) {
            if (mark.sign == null) continue
            val text = connection.prepareStatement("SELECT text FROM ayah WHERE number = ?").use { statement ->
                statement.setInt(1, mark.sampleAyah)
                statement.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
            }.orEmpty()
            if (mark.sample(text) == null) {
                println("checkdb: the ${mark.name} mark is not on ayah ${mark.sampleAyah}")
                failures++
            }
        }
        val signAyahs = ArrayList<Int>(15)
        connection.each(
            "SELECT number FROM ayah WHERE instr(text, char(1769)) > 0 ORDER BY number",
        ) { rs -> signAyahs.add(rs.getInt(1)) }
        if (signAyahs.size != 15) {
            println("checkdb: ${signAyahs.size} ayah(s) carry the sajda sign, expected 15")
            failures++
        }
        val marked = ArrayList<Int>(15)
        connection.each("SELECT number FROM ayah WHERE sajdah > 0 ORDER BY number") { rs ->
            marked.add(rs.getInt(1))
        }
        if (signAyahs.sorted() != marked.sorted()) {
            println("checkdb: the sajda sign and the sajdah map name different verses")
            failures++
        }
        if (failures == 0) {
            println("checkdb: every page mark stands on its sample ayah, and the sajda sign on all fifteen")
        }
        return failures
    }

    /** The Hafs verse count of each surah, in the Book's order. */
    private val canonicalSurahAyahs = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99,
        128, 111, 110, 98, 135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34,
        30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89, 59, 37, 35, 38, 29,
        18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12,
        30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25,
        22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9,
        5, 4, 7, 3, 6, 3, 5, 4, 5, 6,
    )

    /** The thirty juz openings, each the first surah:ayah of its juz. */
    private val canonicalJuzOpens = arrayOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111,
        7 to 88, 8 to 41, 9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75,
        21 to 1, 23 to 1, 25 to 21, 27 to 56, 29 to 46, 33 to 31, 36 to 28,
        39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1,
    )

    /** The fifteen sajdah ayahs with their sajdah type. */
    private val canonicalSajdah = listOf(
        Triple(7, 206, "optional"), Triple(13, 15, "optional"), Triple(16, 50, "optional"),
        Triple(17, 109, "optional"), Triple(19, 58, "optional"), Triple(22, 18, "optional"),
        Triple(22, 77, "optional"), Triple(25, 60, "optional"), Triple(27, 26, "optional"),
        Triple(32, 15, "required"), Triple(38, 24, "optional"), Triple(41, 38, "required"),
        Triple(53, 62, "required"), Triple(84, 21, "optional"), Triple(96, 19, "required"),
    )
}

// The head gate's two distances. Two seconds is a voice the table cannot
// explain; four hundred milliseconds is the trail worth naming in the run's
// own words (owner decision, 22.7).
private const val HEAD_SLACK_MS = 2_000L
private const val HEAD_REPORT_MS = 400L
