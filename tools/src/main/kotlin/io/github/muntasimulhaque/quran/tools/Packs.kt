package io.github.muntasimulhaque.quran.tools

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import io.github.muntasimulhaque.quran.core.RichText
import io.github.muntasimulhaque.quran.core.Search
import io.github.muntasimulhaque.quran.core.SegmentCodec
import java.io.File
import java.sql.Connection

/**
 * Splits the built content database into packs, and describes them in a
 * catalog the app can read.
 *
 * A pack is one unit of content a reader can have, or not have: the core
 * text and layout, a translation, a tafsir, a word list, a script. The app
 * ships the core pack, the two translations, and the two reciter timing
 * packs; the recitation audio itself is downloaded per surah on the reader's
 * word, except Al-Fatiha, whose seven ayahs the app carries as assets in
 * the default voice (owner decision, 15.8; the default voice alone, 22.2).
 *
 * The pack files are derived from the audited database, so there is exactly
 * one place where content is assembled and one set of gates that guard it.
 */
class Packs(private val root: File) {

    /** The search schema this build writes; the app reads it, never guesses. */
    private val SEARCH_SCHEMA = 2

    private val content = File(root, "content")
    private val database = File(content, "quran.db")
    private val directory = File(content, "packs")
    private val catalog = File(content, "catalog.json")

    /** The licenses the pack's own datasets carry, as the manifest records them. */
    private fun licenseOf(manifest: Manifest, id: String): String =
        PackSources.licenses(manifest, id).joinToString(SEPARATOR).ifEmpty { NO_LICENSE }

    /** The same licenses in Bangla, for the catalog's second line. */
    private fun licenseOfBn(manifest: Manifest, id: String): String =
        PackSources.licenses(manifest, id, bangla = true).joinToString(SEPARATOR).ifEmpty { NO_LICENSE }

    /**
     * The catalog's `defaults` block, with every id checked against the packs
     * this run writes. A default that names no pack is a typo that would
     * leave a language reading the wrong content or none, so it stops the
     * build here rather than reaching a reader (owner decision, 20.2).
     */
    private fun defaultsJson(ids: Set<String>): JsonObject = buildJsonObject {
        for (row in PackSources.languageDefaults) {
            for (id in listOf(row.translation, row.tafsir, row.words)) {
                check(id in ids) { "packs: the ${row.tag} defaults name $id, which is not a pack" }
            }
            put(
                row.tag,
                buildJsonObject {
                    put("translation", row.translation)
                    put("tafsir", row.tafsir)
                    put("words", row.words)
                },
            )
        }
    }

    fun run(): Int {
        if (!database.exists()) {
            println("packs: content/quran.db is missing; run tools build first")
            return 2
        }
        val manifest = loadManifest(root)
        directory.mkdirs()
        val entries = mutableListOf<JsonObject>()
        openSqlite(database).use { source ->
            for (pack in PackSources.packs) {
                val file = File(directory, "${pack.id}.db")
                if (file.exists()) file.delete()
                buildPack(source, file, pack)
                entries += catalogEntry(
                    pack,
                    file,
                    licenseOf(manifest, pack.id),
                    licenseOfBn(manifest, pack.id),
                )
                println(
                    "packs: ${pack.id} ${file.length() / 1024} KB sha256 ${sha256(file).substring(0, 12)}" +
                        if (pack.shipped) " (shipped)" else "",
                )
            }
        }
        wordAudioEntry(manifest)?.let { entry ->
            entries += entry
            println("packs: ${PackSources.wordAudio.id} ${entry["bytes"]} bytes, tag $WORD_AUDIO_TAG")
        }
        val json = buildJsonObject {
            put("version", 1)
            put("baseUrl", "https://github.com/muntasimulhaque/quran/releases/download")
            put("defaults", defaultsJson(PackSources.all.map { it.id }.toSet()))
            put("packs", JsonArray(entries))
        }
        catalog.writeText(
            Json { prettyPrint = true }.encodeToString(JsonElement.serializer(), json),
        )
        println("packs: ${entries.size} pack(s) written, catalog at content/catalog.json")
        return 0
    }

    /**
     * Uploads every pack to its own content-addressed Release. The tag is
     * derived from the pack's hash, so a pack version is never overwritten
     * and an old catalog entry keeps resolving.
     */
    fun publish(): Int {
        if (!catalog.exists()) {
            println("packs: content/catalog.json is missing; run tools packs build first")
            return 2
        }
        val root = Json.parseToJsonElement(catalog.readText()).jsonObject
        val entries = root["packs"]?.jsonArray ?: JsonArray(emptyList())
        var failures = 0
        for (entry in entries) {
            val pack = entry.jsonObject
            val id = pack["id"]?.jsonPrimitive?.content ?: continue
            if (pack["type"]?.jsonPrimitive?.content == "word-audio") continue
            val tag = pack["tag"]?.jsonPrimitive?.content ?: continue
            val file = File(directory, "$id.db")
            if (!file.exists()) {
                println("packs: $id is missing at ${file.path}")
                failures++
                continue
            }
            val exists = runCatching {
                ProcessBuilder("gh", "release", "view", tag, "--repo", REPO)
                    .redirectErrorStream(true).start().waitFor() == 0
            }.getOrDefault(false)
            if (!exists) {
                println("packs: creating release $tag")
                runGh(listOf("gh", "release", "create", tag, "--repo", REPO, "--title", tag, "--notes", "Content pack $id."))
            }
            // The asset name carries the hash, so a re-upload can never
            // collide with a different build of the same pack.
            val folder = File(directory, id).apply { mkdirs() }
            val asset = File(folder, "$id.db")
            file.copyTo(asset, overwrite = true)
            println("packs: uploading ${asset.name} to $tag")
            val code = runGh(listOf("gh", "release", "upload", tag, "--repo", REPO, asset.path, "--clobber"))
            if (code != 0) failures++
        }
        if (failures != 0) {
            println("packs: $failures pack(s) failed")
            return 1
        }
        println("packs: published")
        return 0
    }

    /**
     * The Saheeh pack is the reader's shape of the publisher's translation.
     *
     * QuranEnc exports the notes numbered across the whole book, and its
     * first note belongs to the surah title, which an ayah-keyed file cannot
     * carry. The pack numbers each surah's notes from one and starts the
     * next surah again at one, the rule the Bangla pack follows and the one
     * the reader's page was asked for (owner decision, 14.6). The
     * same pass corrects the export's one printed slip at 3:32, and drops
     * 7:143's marker whose body the export lost. [SaheehText] holds both
     * rules and their reasons.
     *
     * The database keeps the publisher's shape; this pack is the only place
     * the reader's numbering is written, so a full rebuild of `quran.db`
     * still reproduces its own hash.
     */
    private fun buildSaheehTranslation(target: Connection, packId: String) {
        target.createStatement().use { statement ->
            statement.execute(
                "CREATE TABLE translation (ayah_number INTEGER NOT NULL PRIMARY KEY, text TEXT NOT NULL, " +
                    "footnotes TEXT NOT NULL)",
            )
        }
        target.prepareStatement(
            "INSERT INTO translation(ayah_number, text, footnotes) VALUES(?,?,?)",
        ).use { insert ->
            target.prepareStatement(
                "SELECT t.ayah_number, t.text, t.footnotes, a.surah " +
                    "FROM src.translation t JOIN src.ayah a ON a.number = t.ayah_number " +
                    "WHERE t.pack = ? ORDER BY t.ayah_number",
            ).use { select ->
                select.setString(1, packId)
                select.executeQuery().use { rs ->
                    var corrected = 0
                    var dropped = 0
                    var notes = 0
                    var surah = 0
                    var surahNotes = 0
                    while (rs.next()) {
                        val number = rs.getInt(1)
                        val source = rs.getString(2) ?: ""
                        val storedNotes = notesFromJson(rs.getString(3) ?: "[]")
                        val ayahSurah = rs.getInt(4)
                        if (ayahSurah != surah) {
                            surah = ayahSurah
                            surahNotes = 0
                        }
                        val correctedText = saheehCorrected(number, source)
                        if (correctedText != source) corrected += 1
                        val local = localizeSaheeh(correctedText, storedNotes, surahNotes)
                        dropped += local.dropped.size
                        notes += local.notes
                        if (local.unused.isNotEmpty()) {
                            error("Saheeh pack: ayah $number has note(s) ${local.unused} with no marker")
                        }
                        insert.setInt(1, number)
                        insert.setString(2, local.text)
                        insert.setString(3, footnotesJson(local.footnotes))
                        insert.addBatch()
                        surahNotes += local.notes
                    }
                    insert.executeBatch()
                    if (corrected != saheehCorrections.size) {
                        error(
                            "Saheeh pack: expected ${saheehCorrections.size} correction(s), " +
                                "applied $corrected",
                        )
                    }
                    if (dropped != 1) {
                        error("Saheeh pack: expected 1 marker without a note, found $dropped")
                    }
                    println(
                        "packs: Saheeh: $notes notes within their surahs, " +
                            "$corrected correction(s), $dropped dead marker(s) dropped",
                    )
                }
            }
        }
    }

    /**
     * The Bangla pack is the reader's shape too. The database numbers each
     * ayah's notes from one, because the QUL row marks them with stars; the
     * pack lets the number climb through the surah and starts the next surah
     * at one, the same rule as Saheeh (owner decision, 14.6). The
     * note bodies and the sentence's markers move together, and the search
     * index keeps its words.
     */
    private fun buildBayanTranslation(target: Connection, packId: String) {
        target.createStatement().use { statement ->
            statement.execute(
                "CREATE TABLE translation (ayah_number INTEGER NOT NULL PRIMARY KEY, text TEXT NOT NULL, " +
                    "footnotes TEXT NOT NULL)",
            )
        }
        target.prepareStatement(
            "INSERT INTO translation(ayah_number, text, footnotes) VALUES(?,?,?)",
        ).use { insert ->
            target.prepareStatement(
                "SELECT t.ayah_number, t.text, t.footnotes, a.surah " +
                    "FROM src.translation t JOIN src.ayah a ON a.number = t.ayah_number " +
                    "WHERE t.pack = ? ORDER BY t.ayah_number",
            ).use { select ->
                select.setString(1, packId)
                select.executeQuery().use { rs ->
                    var surah = 0
                    var surahNotes = 0
                    var notes = 0
                    while (rs.next()) {
                        val number = rs.getInt(1)
                        val source = rs.getString(2) ?: ""
                        val storedNotes = notesFromJson(rs.getString(3) ?: "[]")
                        val ayahSurah = rs.getInt(4)
                        if (ayahSurah != surah) {
                            surah = ayahSurah
                            surahNotes = 0
                        }
                        val expected = (1..storedNotes.size).toList()
                        val markers = Regex("\\[(\\d+)]").findAll(source)
                            .map { it.groupValues[1].toInt() }
                            .toList()
                        if (storedNotes.keys.toList() != expected || markers != expected) {
                            error(
                                "Bangla pack: ayah $number draws $markers for " +
                                    "${storedNotes.size} note(s)",
                            )
                        }
                        val renumbered = LinkedHashMap<Int, String>(storedNotes.size)
                        for ((old, text) in storedNotes) renumbered[surahNotes + old] = text
                        val footnotes = renumbered.entries.joinToString(" ") { (n, text) ->
                            "[$n]- $text"
                        }
                        insert.setInt(1, number)
                        insert.setString(2, bayanSurahMarkers(source, surahNotes))
                        insert.setString(3, footnotesJson(footnotes))
                        insert.addBatch()
                        surahNotes += storedNotes.size
                        notes += storedNotes.size
                    }
                    insert.executeBatch()
                    println("packs: Bangla: $notes notes within their surahs")
                }
            }
        }
    }

    private fun buildPack(source: Connection, file: File, pack: PackSources.Pack) {
        openSqlite(file).use { target ->
            target.createStatement().use { statement ->
                statement.execute("PRAGMA journal_mode=OFF")
                statement.execute("PRAGMA synchronous=OFF")
                target.prepareStatement("ATTACH DATABASE ? AS src").use { attach ->
                    attach.setString(1, sourcePath())
                    attach.execute()
                }
            }
            target.autoCommit = false
            target.createStatement().use { statement ->
                when (pack.type) {
                    "script" -> {
                        statement.execute("CREATE TABLE meta AS SELECT * FROM src.meta")
                        // The recitation map, one row per voice's audio
                        // folder, so the app can name any voice's files
                        // without attaching that voice's timing pack. SQLite
                        // allows ten attached databases, and a library that
                        // held the core, both translations, both tafsirs,
                        // both word lists, the root, and both voices would
                        // cross the ceiling, so the map is what keeps the
                        // unchosen voice's files nameable without its pack
                        // (owner decision, 20.0).
                        statement.execute("CREATE TABLE recitation AS SELECT * FROM src.recitation")
                        statement.execute("CREATE TABLE surah AS SELECT * FROM src.surah")
                        // The ayah table is keyed by its running number, so
                        // the rowid is the number the full text index and
                        // every lookup by ayah already use, and the separate
                        // index over the number is gone. The two search
                        // columns stay in the library and never enter the
                        // pack: both indexes are built from them at this
                        // build, and the one read that matched words by them
                        // is folded on the phone (owner decision, 2.0).
                        statement.execute(
                            "CREATE TABLE ayah (number INTEGER PRIMARY KEY, surah INTEGER NOT NULL, " +
                                "ayah INTEGER NOT NULL, verse_key TEXT NOT NULL, words_count INTEGER NOT NULL, " +
                                "juz INTEGER NOT NULL, hizb INTEGER NOT NULL, rub INTEGER NOT NULL, " +
                                "manzil INTEGER NOT NULL, ruku INTEGER NOT NULL, sajdah INTEGER NOT NULL, " +
                                "sajdah_type TEXT, text TEXT NOT NULL, tajweed TEXT NOT NULL)",
                        )
                        statement.execute(
                            "INSERT INTO ayah SELECT number, surah, ayah, verse_key, words_count, juz, hizb, " +
                                "rub, manzil, ruku, sajdah, sajdah_type, text, tajweed FROM src.ayah ORDER BY number",
                        )
                        // The words are keyed by the ayah and the position
                        // inside it, which is the one order the reading reads
                        // them in, so the table is its own index and the second
                        // copy of that pair the pack used to carry is gone.
                        // Opening a surah and reading a search's matched words
                        // stay one lookup each, as they were with the index
                        // (owner decision, 2.0).
                        statement.execute(
                            "CREATE TABLE word (id INTEGER NOT NULL, ayah_number INTEGER NOT NULL, " +
                                "surah INTEGER NOT NULL, ayah INTEGER NOT NULL, position INTEGER NOT NULL, " +
                                "marker INTEGER NOT NULL, text TEXT NOT NULL, " +
                                "PRIMARY KEY (ayah_number, position)) WITHOUT ROWID",
                        )
                        statement.execute(
                            "INSERT INTO word SELECT id, ayah_number, surah, ayah, position, marker, text " +
                                "FROM src.word ORDER BY ayah_number, position",
                        )
                        statement.execute("CREATE INDEX ayah_surah ON ayah(surah, ayah)")
                        // The introductions are core content: every reader
                        // meets them, whether or not a word list is on the
                        // device. They used to travel only with words-en, so
                        // a fresh install and a Bangla word list had no door
                        // to them at all.
                        statement.execute("CREATE TABLE surah_info AS SELECT * FROM src.surah_info")
                        // The exact index is built from the library's folded
                        // column, read by the number, never from the pack.
                        createFts(
                            statement, "ayah_fts", "text_search", "ayah",
                            rows = "SELECT p.rowid, s.text_search FROM ayah p JOIN src.ayah s ON s.number = p.number",
                        )
                        // The recall index: the print's long vowels and hamza
                        // seat removed, so a modern spelling meets a word the
                        // print writes another way. The app asks it only when
                        // the exact index names no ayah (owner decision, 19.7).
                        createFts(
                            statement, "ayah_skeleton_fts", "text_skeleton", "ayah",
                            rows = "SELECT p.rowid, s.text_skeleton FROM ayah p JOIN src.ayah s ON s.number = p.number",
                        )
                        stampSearchSchema(target)
                        createVocabulary(target, withoutRowId = true)
                        writeVocabulary(target, "src.ayah", "text_search")
                    }
                    "translation" -> {
                        when (pack.id) {
                            "translation-saheeh-en" -> buildSaheehTranslation(target, pack.id)
                            "translation-al-bayan-bn" -> buildBayanTranslation(target, pack.id)
                            else -> {
                                statement.execute(
                                    "CREATE TABLE translation (ayah_number INTEGER NOT NULL PRIMARY KEY, " +
                                        "text TEXT NOT NULL, footnotes TEXT NOT NULL)",
                                )
                                statement.execute(
                                    "INSERT INTO translation SELECT ayah_number, text, footnotes " +
                                        "FROM src.translation WHERE pack = '${pack.id}' ORDER BY ayah_number",
                                )
                            }
                        }
                        // The search column is not stored. The index is built
                        // from the fold of the text the reader sees, the same
                        // fold a query goes through, and the vocabulary is
                        // counted from the same strings, so the pack carries
                        // one copy of its words and the fold stays the one
                        // 24.4 settled (owner decision, 2.0).
                        val rows = normalizedRows(target, "translation", "text")
                        createFts(statement, "translation_fts", "text_search", "translation", rows = null)
                        insertFtsRows(target, "translation_fts", "text_search", rows)
                        stampSearchSchema(target)
                        createVocabulary(target, withoutRowId = true)
                        writeVocabulary(target, rows.map { it.second })
                    }
                    "tafsir" -> {
                        statement.execute(
                            "CREATE TABLE tafsir_passage AS SELECT source_id, surah, from_ayah, to_ayah, text, " +
                                "text_search FROM src.tafsir_passage WHERE pack = '${pack.id}'",
                        )
                        statement.execute(
                            "CREATE TABLE tafsir_ayah AS SELECT ayah_number, passage_id FROM src.tafsir_ayah " +
                                "WHERE pack = '${pack.id}'",
                        )
                        statement.execute("CREATE INDEX tafsir_ayah_ayah ON tafsir_ayah(ayah_number)")
                        statement.execute("CREATE INDEX tafsir_ayah_passage ON tafsir_ayah(passage_id)")
                        // A matched passage's text is read back by its own id,
                        // and the table is tens of megabytes of prose: without
                        // this index the read is a whole scan of the pack,
                        // which is what made a warm tafsir search slow even
                        // after the search itself became an index read (owner
                        // report, 6.5).
                        statement.execute("CREATE INDEX tafsir_passage_source ON tafsir_passage(source_id)")
                        // A tafsir is stored as a small HTML subset for its own
                        // panels, and the index holds the prose that subset
                        // draws. Indexing the markup let a query match `<p>`
                        // or an attribute name and reach a passage whose visible
                        // text did not carry it (owner decision, 24.4).
                        recomputeSearchColumn(target, "tafsir_passage", "text")
                        createFts(statement, "tafsir_passage_fts", "text_search", "tafsir_passage")
                        stampSearchSchema(target)
                    }
                    "words" -> {
                        statement.execute(
                            "CREATE TABLE word_meaning AS SELECT word_id, ayah_number, position, meaning, " +
                                "meaning_search FROM src.word_meaning WHERE language = '${pack.language}'",
                        )
                        statement.execute("CREATE INDEX word_meaning_ayah ON word_meaning(ayah_number, position)")
                        createFts(statement, "word_meaning_fts", "meaning_search", "word_meaning")
                        stampSearchSchema(target)
                        createVocabulary(target)
                        writeVocabulary(target, "word_meaning", "meaning_search", distinctRows = true)
                        // The word's grammar and lemma travel with the list
                        // that opens the sheet, so the reader who turns word
                        // meanings on gets the study lines in the same
                        // download (owner decision, 18.0).
                        statement.execute(
                            "CREATE TABLE grammar_lemma AS SELECT id, text, words_count, forms_count " +
                                "FROM src.grammar_lemma",
                        )
                        statement.execute(
                            "CREATE TABLE word_grammar AS SELECT ayah_number, position, lemma_id, pos, " +
                                "inflection, form, passive, pattern FROM src.word_grammar",
                        )
                        // The places page reads one dictionary form's words
                        // across the Book; the index makes that read one
                        // lookup. A pack built before it answers the same
                        // rows through a scan (owner decision, 18.9).
                        statement.execute(
                            "CREATE INDEX word_grammar_lemma ON word_grammar(lemma_id)",
                        )
                        // The surah introductions travel with the English list,
                        // so a second language does not carry them twice.
                        if (pack.language == "en") {
                            statement.execute("CREATE TABLE surah_info AS SELECT * FROM src.surah_info")
                        }
                    }
                    "recitation" -> {
                        val reciter = pack.id.removePrefix("reciter-")
                        statement.execute(
                            "CREATE TABLE recitation AS SELECT id, name, credit FROM src.recitation " +
                                "WHERE id = '$reciter'",
                        )
                        // The regions are bytes, not JSON text: four varints
                        // per region where the text spent about twenty bytes,
                        // and the row is keyed by the ayah it times so the
                        // separate index over that number is gone (owner
                        // decision, 2.0).
                        statement.execute(
                            "CREATE TABLE recitation_ayah (ayah_number INTEGER NOT NULL PRIMARY KEY, " +
                                "audio_path TEXT NOT NULL, segments BLOB NOT NULL)",
                        )
                        target.prepareStatement(
                            "SELECT ayah_number, audio_path, segments FROM src.recitation_ayah " +
                                "WHERE recitation = ? ORDER BY ayah_number",
                        ).use { select ->
                            select.setString(1, reciter)
                            target.prepareStatement(
                                "INSERT INTO recitation_ayah(ayah_number, audio_path, segments) VALUES(?,?,?)",
                            ).use { insert ->
                                select.executeQuery().use { rs ->
                                    while (rs.next()) {
                                        val ayah = rs.getInt(1)
                                        val regions = RecitationSegments.parse(rs.getString(3) ?: "")
                                            ?: throw IllegalStateException(
                                                "reciter $reciter ayah $ayah has unreadable regions",
                                            )
                                        val flat = LongArray(regions.size * 4)
                                        for ((index, region) in regions.withIndex()) {
                                            flat[index * 4] = region.wordFrom.toLong()
                                            flat[index * 4 + 1] = region.wordTo.toLong()
                                            flat[index * 4 + 2] = region.startMs
                                            flat[index * 4 + 3] = region.endMs
                                        }
                                        insert.setInt(1, ayah)
                                        insert.setString(2, rs.getString(2) ?: "")
                                        insert.setBytes(3, SegmentCodec.encode(flat))
                                        insert.addBatch()
                                    }
                                    insert.executeBatch()
                                }
                            }
                        }
                    }
                    "word-root" -> {
                        // The count is the pack's own rows, not the source's
                        // field: the number the sheet names and the places
                        // the door opens are one number. The source's field
                        // disagreed for fourteen roots, and the rows are what
                        // the reader sees (owner decision, 18.9).
                        statement.execute(
                            "CREATE TABLE word_root AS SELECT r.ayah_number, r.position, r.arabic, " +
                                "r.latin, c.words_count FROM src.word_root r " +
                                "JOIN (SELECT arabic, COUNT(*) AS words_count FROM src.word_root " +
                                "GROUP BY arabic) c ON c.arabic = r.arabic",
                        )
                        statement.execute("CREATE INDEX word_root_ayah ON word_root(ayah_number, position)")
                        // The places page looks a root up by its letters.
                        statement.execute("CREATE INDEX word_root_arabic ON word_root(arabic)")
                    }
                }
            }
            target.commit()
            target.autoCommit = true
        }
    }
    /**
     * The full text index over one pack's searchable column, so a search
     * reads an index instead of scanning every row of the pack. The tafsir
     * alone is tens of megabytes of prose, and scanning it on every settled
     * keystroke was the one search a reader could feel
     * (owner decision, 6.5).
     *
     * The table is external content: the tokens are indexed and the text is
     * read from the content table only by the functions the app never calls
     * (`offsets`, `snippet`); the app's two reads select the docid and the
     * rowid alone. The shipped packs therefore carry no content column: the
     * rows are inserted from wherever the build keeps the folded text, the
     * library for the core pack and a list folded at this build for a
     * translation (owner decision, 2.0). [rows] is the SELECT that names
     * them, or null when the caller inserts the rows itself.
     */
    internal fun createFts(
        statement: java.sql.Statement,
        table: String,
        column: String,
        content: String,
        rows: String? = "SELECT rowid, $column FROM $content",
    ) {
        statement.execute(
            "CREATE VIRTUAL TABLE $table USING fts4($column, tokenize=unicode61 " +
                "\"remove_diacritics=0\", content='$content')",
        )
        if (rows != null) statement.execute("INSERT INTO $table(docid, $column) $rows")
    }

    /** The rows of an index whose text the build folded in memory. */
    private fun insertFtsRows(
        target: Connection,
        table: String,
        column: String,
        rows: List<Pair<Int, String>>,
    ) {
        target.prepareStatement("INSERT INTO $table(docid, $column) VALUES(?, ?)").use { insert ->
            for ((id, text) in rows) {
                insert.setInt(1, id)
                insert.setString(2, text)
                insert.addBatch()
            }
            insert.executeBatch()
        }
    }

    /**
     * The stamp that says which tokenizer an index was built with.
     *
     * The app speaks two index languages: a pack before schema 2 tokenizes on
     * ASCII punctuation alone, and a pack from schema 2 tokenizes on Unicode
     * punctuation. A pack on the device may be older than the app, so the app
     * answers whichever language the pack carries. This table is how it knows
     * without guessing (owner decision, 24.4).
     */
    internal fun stampSearchSchema(target: Connection) {
        target.createStatement().use { statement ->
            statement.execute("CREATE TABLE search_schema (version INTEGER NOT NULL)")
            statement.execute("INSERT INTO search_schema(version) VALUES($SEARCH_SCHEMA)")
        }
    }

    /**
     * The vocabulary a suggestion is chosen from, counted once at build time.
     *
     * The phone used to walk every indexed text to count its words the first
     * time a query found nothing: a few hundred thousand tokens for a reader
     * who may never mistype. The build has already read every one of those
     * texts to make the index, so it counts them here and the phone reads the
     * answer (owner decision, 24.4).
     *
     * The count is a document frequency, the number of rows that carry the
     * word, which is what the suggester ranks by. A token is counted once per
     * row however often it repeats, so a verse that says a word twice does not
     * outrank two verses that each say it once.
     */
    internal fun writeVocabulary(
        target: Connection,
        table: String,
        column: String,
        distinctRows: Boolean = false,
    ) {
        val counts = java.util.TreeMap<String, Int>()
        target.createStatement().use { statement ->
            val distinct = if (distinctRows) "DISTINCT " else ""
            statement.executeQuery("SELECT ${distinct}$column FROM $table").use { rs ->
                while (rs.next()) countInto(rs.getString(1), counts)
            }
        }
        insertVocabulary(target, counts)
    }

    /** The same count over texts the build folded in memory. */
    internal fun writeVocabulary(target: Connection, texts: List<String>) {
        val counts = java.util.TreeMap<String, Int>()
        for (text in texts) countInto(text, counts)
        insertVocabulary(target, counts)
    }

    private fun countInto(text: String?, counts: java.util.TreeMap<String, Int>) {
        if (text == null) return
        for (token in Search.indexTokens(text, legacy = false).toSet()) {
            if (token.length < 2) continue
            counts[token] = (counts[token] ?: 0) + 1
        }
    }

    private fun insertVocabulary(target: Connection, counts: java.util.TreeMap<String, Int>) {
        target.prepareStatement("INSERT INTO term_frequency(term, documents) VALUES(?, ?)").use { insert ->
            for ((term, documents) in counts) {
                insert.setString(1, term)
                insert.setInt(2, documents)
                insert.addBatch()
            }
            insert.executeBatch()
        }
    }

    /**
     * The vocabulary table's shape, beside the stamp that promises it. A
     * shipped pack stores each term once, as the key of a table without a
     * rowid, where the shape it had kept every term twice, once in the table
     * and once in its own index. A downloadable word list keeps the shape it
     * was published with, so its hash and its release tag stay as they are
     * (owner decision, 2.0).
     */
    internal fun createVocabulary(target: Connection, withoutRowId: Boolean = false) {
        target.createStatement().use { statement ->
            statement.execute(
                "CREATE TABLE term_frequency (term TEXT PRIMARY KEY, documents INTEGER NOT NULL)" +
                    if (withoutRowId) " WITHOUT ROWID" else "",
            )
        }
    }

    /**
     * The fold of every row's drawn text, by rowid: the shape the index is
     * built from and the vocabulary is counted from.
     *
     * The source database's search column is built by the content pipeline
     * for its own gates, and a pack is the reader's shape of the same text:
     * the two can differ because the pack drops footnote markers, renumbers
     * notes, or stores markup that a panel parses. Folding here makes the
     * index and the drawn text one story, and the fold is the same
     * [Search.readableForIndex] a query goes through, so the two sides meet
     * (owner decision, 24.4).
     */
    private fun normalizedRows(target: Connection, table: String, textColumn: String): List<Pair<Int, String>> {
        val rows = ArrayList<Pair<Int, String>>()
        target.createStatement().use { statement ->
            statement.executeQuery("SELECT rowid, $textColumn FROM $table").use { rs ->
                while (rs.next()) rows += rs.getInt(1) to Search.readableForIndex(rs.getString(2) ?: "")
            }
        }
        return rows
    }

    /**
     * Rewrites a downloadable pack's `text_search` column in place, from the
     * words a reader can see.
     *
     * The tafsir is the pack that keeps its column: its release tag is its
     * hash, so a tafsir whose shape changed would be a new download for every
     * reader, and the index it carries was built from this column and is
     * published as it stands. The fold is the same [Search.readableForIndex] a
     * query goes through, so the index and the drawn text meet (owner
     * decision, 24.4). The shipped packs derive their indexes without the
     * column (owner decision, 2.0).
     */
    private fun recomputeSearchColumn(target: Connection, table: String, textColumn: String) {
        val rows = normalizedRows(target, table, textColumn)
        target.prepareStatement("UPDATE $table SET text_search = ? WHERE rowid = ?").use { update ->
            for ((id, search) in rows) {
                update.setString(1, search)
                update.setInt(2, id)
                update.addBatch()
            }
            update.executeBatch()
        }
    }

    private fun catalogEntry(
        pack: PackSources.Pack,
        file: File,
        license: String,
        licenseBn: String,
    ): JsonObject {
        val hash = sha256(file)
        val tag = "pack-${pack.id}-${hash.substring(0, 8)}"
        return buildJsonObject {
            put("id", pack.id)
            put("type", pack.type)
            put("name", pack.name)
            if (pack.nameBn.isNotBlank()) put("nameBn", pack.nameBn)
            if (pack.nameFull.isNotBlank()) put("nameFull", pack.nameFull)
            if (pack.nameFullBn.isNotBlank()) put("nameFullBn", pack.nameFullBn)
            if (pack.style.isNotBlank()) put("style", pack.style)
            if (pack.styleBn.isNotBlank()) put("styleBn", pack.styleBn)
            put("language", pack.language)
            put("credit", pack.credit)
            if (pack.creditBn.isNotBlank()) put("creditBn", pack.creditBn)
            put("license", license)
            if (licenseBn.isNotBlank()) put("licenseBn", licenseBn)
            put("version", pack.version)
            put("shipped", pack.shipped)
            put("ayahs", pack.ayahs)
            put("bytes", file.length())
            put("sha256", hash)
            put("tag", tag)
            put("url", "https://github.com/muntasimulhaque/quran/releases/download/$tag/${pack.id}.db")
        }
    }

    private fun wordAudioEntry(manifest: Manifest): JsonObject? {
        val file = File(content, "word-audio/manifest.json")
        if (!file.isFile) return null
        val header = runCatching { Json.parseToJsonElement(file.readText()).jsonObject }.getOrNull()
            ?: return null
        val total = header["totalBytes"]?.jsonPrimitive?.longOrNull ?: 0L
        val hash = sha256(file)
        return buildJsonObject {
            put("id", PackSources.wordAudio.id)
            put("type", PackSources.wordAudio.type)
            put("name", PackSources.wordAudio.name)
            put("language", PackSources.wordAudio.language)
            put("credit", PackSources.wordAudio.credit)
            put("creditBn", PackSources.wordAudio.creditBn)
            put("license", licenseOf(manifest, PackSources.wordAudio.id))
            put("licenseBn", licenseOfBn(manifest, PackSources.wordAudio.id))
            put("version", PackSources.wordAudio.version)
            put("shipped", PackSources.wordAudio.shipped)
            put("ayahs", PackSources.wordAudio.ayahs)
            put("bytes", total)
            put("sha256", hash)
            put("tag", WORD_AUDIO_TAG)
        }
    }

    private fun sourcePath(): String = database.absolutePath.replace('\\', '/')

    private fun runGh(command: List<String>): Int = runCatching {
        val process = ProcessBuilder(command).redirectErrorStream(true).start()
        process.inputStream.bufferedReader().forEachLine { println("gh: $it") }
        process.waitFor()
    }.getOrDefault(1)

    private companion object {
        const val REPO = "muntasimulhaque/quran"

        /** Two licenses of one pack read as one line. */
        const val SEPARATOR = " · "

        /** Only reached when a pack has no dataset recorded. */
        const val NO_LICENSE = "No license recorded"

        /** The release the word pronunciation pack is published to. */
        const val WORD_AUDIO_TAG = "word-audio-alafasy"
    }
}
