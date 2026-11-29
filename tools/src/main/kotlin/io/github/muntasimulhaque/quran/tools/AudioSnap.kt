package io.github.muntasimulhaque.quran.tools

import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Measures the shipped recitation audio against quran-align's word regions and
 * writes the starts the audio can prove.
 *
 * The pipeline reads the recordings the app ships, from the pinned source
 * files in `content/work/audio-src`, and asks the same question `audio edges`
 * asks: where is the voice and where is the silence. Three corrections come
 * out of it, and each is a measurement rather than an edit of the sacred text:
 *
 * - a boundary the aligner placed inside a silence moves to the voiced onset
 *   that follows it, so the wash never jumps to a word the reciter has not
 *   begun;
 * - a word the aligner left with no region at all takes the onset the audio
 *   found between its neighbours, so it is no longer held by the word before
 *   it;
 * - the first word is pinned to the file's first voice, which the edge table
 *   already measured, so a head that starts after the sound no longer waits.
 *
 * A boundary inside continuous speech is left exactly as the aligner cut it:
 * no energy envelope can say where one word ends in legato, and inventing a
 * boundary is what the sacred-text rule forbids. A correction is written only
 * when the onset disagrees by at least [MIN_SHIFT_MS], which is longer than
 * the instrument's own step, so the table never chases its own noise.
 *
 * The output is `content/word-snaps.txt`, read by the app as an asset beside
 * the voice edges. The recitation packs and the content database are not
 * touched, so this step can run again on a new recording without republishing
 * a byte of audio (owner decision, 24.2).
 */
class AudioSnap(private val root: File) {

    private val database = File(root, "content/quran.db")
    private val source = File(root, "content/work/audio-src")
    private val output = File(root, WordSnapTable.PATH)
    private val pinsFile = File(root, "content/audio-sources.json")

    /** One recitation row as the measurement needs it. */
    private data class Row(
        val reciter: String,
        val ayah: Int,
        val key: String,
        val audioPath: String,
        val segments: String,
        val wordCount: Int,
    )

    /** One row's result: the starts it measured, or the reason it could not. */
    private data class Measured(
        val row: Row,
        val starts: List<Pair<Int, Long>>,
        val moved: Int,
        val added: Int,
        val failure: String?,
    )

    fun run(): Int {
        if (!database.isFile) {
            println("snaps: content/quran.db is missing; run build first")
            return 1
        }
        if (!source.isDirectory) {
            println("snaps: ${source.relativeTo(root)} is missing; run tools audio packs first")
            return 1
        }
        val rows = readRows()
        if (rows.isEmpty()) {
            println("snaps: the database names no recitation rows")
            return 1
        }
        val pins = readPins()
        val voices = VoiceTable.read(root)
        val done = AtomicInteger()
        val results = java.util.Collections.synchronizedList(mutableListOf<Measured>())
        val pool = Executors.newFixedThreadPool(WORKERS)
        try {
            val tasks = rows.map { row ->
                pool.submit(
                    Callable {
                        val measured = measure(row, pins, voices)
                        results += measured
                        val count = done.incrementAndGet()
                        if (count % 250 == 0) println("snaps: $count/${rows.size}")
                        measured
                    },
                )
            }
            tasks.forEach { it.get() }
        } finally {
            pool.shutdown()
            pool.awaitTermination(2, TimeUnit.HOURS)
        }

        val measured = results.filter { it.failure == null }
        var moved = 0
        var added = 0
        val table = ArrayList<WordSnapTable.Row>()
        for (result in measured) {
            moved += result.moved
            added += result.added
            for ((word, start) in result.starts) {
                table += WordSnapTable.Row(result.row.reciter, result.row.ayah, word, start)
            }
        }
        output.writeText(WordSnapTable.format(table, measured.size, rows.size))

        val failures = rows.size - measured.size
        println(
            "snaps: ${measured.size}/${rows.size} files measured, $moved boundary(s) moved, " +
                "$added word(s) added, ${table.size} line(s)",
        )
        println("snaps: wrote ${output.relativeTo(root)}")
        if (failures > 0) {
            println("SNAP FAILURES ($failures)")
            results.filter { it.failure != null }.take(20).forEach {
                println("  - ${it.row.reciter} ${it.row.key}: ${it.failure}")
            }
            return 1
        }
        return 0
    }

    private fun measure(
        row: Row,
        pins: Map<String, String>,
        voices: Map<String, Map<Int, VoiceTable.Voice>>,
    ): Measured {
        val file = File(source, row.audioPath)
        if (!file.isFile) return Measured(row, emptyList(), 0, 0, "the audio is missing")
        val pin = pins[row.audioPath] ?: return Measured(row, emptyList(), 0, 0, "no source pin")
        if (!sha256(file).equals(pin, ignoreCase = true)) {
            return Measured(row, emptyList(), 0, 0, "the audio does not match its source pin")
        }
        val probe = AudioProbe.probe(file)
        if (probe.frames.isEmpty()) return Measured(row, emptyList(), 0, 0, "the audio is unreadable")
        val threshold = AudioProbe.threshold(probe.frames)
        val runs = AudioProbe.speechRuns(probe.frames, threshold)
        if (runs.none { it.voiced }) return Measured(row, emptyList(), 0, 0, "the audio has no voice")
        val regions = RecitationSegments.parse(row.segments)
            ?: return Measured(row, emptyList(), 0, 0, "the regions are unreadable")
        if (regions.isEmpty()) return Measured(row, emptyList(), 0, 0, "the ayah has no regions")
        if (regions.any { it.wordTo < 1 || it.wordTo > row.wordCount }) {
            return Measured(row, emptyList(), 0, 0, "a region names a word outside the ayah")
        }
        val voice = voices[row.reciter]?.get(row.ayah)
        val starts = wordStarts(
            regions = regions,
            runs = runs,
            wordCount = row.wordCount,
            firstMs = voice?.firstMs ?: NO_EDGE_MS,
            lastMs = voice?.lastMs ?: NO_EDGE_MS,
            durationMs = voice?.durationMs?.takeIf { it > 0 } ?: (probe.durationMs ?: 0L),
        )
        val base = regions.mapTo(HashSet(regions.size)) { it.wordTo }
        val moved = starts.count { it.first in base }
        return Measured(row, starts, moved, starts.size - moved, null)
    }

    /** Every recitation row once, with its audio path and drawn word count. */
    private fun readRows(): List<Row> {
        val rows = ArrayList<Row>(12_472)
        openSqlite(database).use { connection ->
            connection.each(
                "SELECT ra.recitation, ra.ayah_number, ra.audio_path, ra.segments, a.surah, a.ayah, " +
                    "(SELECT COUNT(*) FROM word w WHERE w.ayah_number = ra.ayah_number AND w.marker = 0) " +
                    "FROM recitation_ayah ra JOIN ayah a ON a.number = ra.ayah_number " +
                    "ORDER BY ra.recitation, ra.ayah_number",
            ) { rs ->
                val reciter = rs.getString(1) ?: return@each
                val path = rs.getString(3) ?: return@each
                val segments = rs.getString(4) ?: return@each
                rows += Row(
                    reciter = reciter,
                    ayah = rs.getInt(2),
                    key = "${rs.getInt(5)}:${rs.getInt(6)}",
                    audioPath = path,
                    segments = segments,
                    wordCount = rs.getInt(7),
                )
            }
        }
        return rows
    }

    /** The pinned SHA-256 of every source file, as the audio build recorded them. */
    private fun readPins(): Map<String, String> {
        if (!pinsFile.isFile) return emptyMap()
        val json = runCatching {
            Json.parseToJsonElement(pinsFile.readText()).jsonObject
        }.getOrNull() ?: return emptyMap()
        val pins = HashMap<String, String>(json.size)
        for ((path, value) in json) {
            val hash = runCatching { value.jsonPrimitive.content }.getOrNull() ?: continue
            if (hash.length == 64) pins[path] = hash
        }
        return pins
    }

    private companion object {
        const val WORKERS = 6
    }
}

/** No measured voice edge for this file. */
private const val NO_EDGE_MS = -1L

/**
 * The smallest disagreement worth writing. The probe moves in ten
 * millisecond frames and needs three to call a voice, so a shorter shift is
 * the instrument, not the reciter.
 */
private const val MIN_SHIFT_MS = 80L

/** The longest a head correction may move the first word. */
private const val HEAD_WINDOW_MS = 250L

/**
 * A voiced run shorter than this is a breath, not a word. The probe already
 * drops runs under thirty milliseconds; a word after a pause is longer than a
 * hundred, and the breath that sometimes precedes it is not.
 */
private const val MIN_WORD_RUN_MS = 120L

/**
 * The starts this ayah's audio can prove, as `word to start`.
 *
 * Only words whose start differs from [regions] are returned. The function is
 * pure so the arithmetic can be pinned without ffmpeg: [runs] is the file's
 * voiced and quiet stretches, [regions] the aligner's table, [firstMs] and
 * [lastMs] the file's measured voice, and [wordCount] the words the page
 * draws.
 */
internal fun wordStarts(
    regions: List<RecitationSegments.Region>,
    runs: List<AudioProbe.Run>,
    wordCount: Int,
    firstMs: Long,
    lastMs: Long,
    durationMs: Long,
): List<Pair<Int, Long>> {
    if (regions.isEmpty() || wordCount < 1) return emptyList()
    val base = regions.associate { it.wordTo to it.startMs }
    val end = when {
        lastMs > 0 -> lastMs
        durationMs > 0 -> durationMs
        else -> runs.lastOrNull()?.endMs ?: regions.last().startMs
    }
    val snapped = LinkedHashMap<Int, Long>()

    fun voicedOnset(fromMs: Long, toMs: Long): Long? =
        runs.firstOrNull {
            it.voiced && it.startMs >= fromMs && it.startMs < toMs && it.lengthMs >= MIN_WORD_RUN_MS
        }?.startMs

    // The first sound is the first word. When the aligner dropped that word,
    // the voice the edge table measured is still its onset.
    val first = regions.first()
    val head = when {
        firstMs >= 0 -> firstMs
        else -> voicedOnset(0L, first.startMs) ?: NO_EDGE_MS
    }
    if (first.wordTo > 1 && head >= 0 && head < first.startMs) {
        snapped[1] = head
        var from = head
        for (word in 2 until first.wordTo) {
            val onset = voicedOnset(from + 1, first.startMs) ?: break
            if (onset >= first.startMs) break
            snapped[word] = onset
            from = onset
        }
    } else if (first.wordTo == 1 && head >= 0) {
        val shift = abs(head - first.startMs)
        if (shift >= MIN_SHIFT_MS && shift <= HEAD_WINDOW_MS) snapped[1] = head
    }

    // A boundary inside a silence moves to the onset that follows it. The
    // silence may be long: that is exactly the boundary the eye catches.
    for (index in 1 until regions.size) {
        val region = regions[index]
        val start = region.startMs
        val quiet = runs.firstOrNull { !it.voiced && start >= it.startMs && start < it.endMs }
            ?: continue
        val onset = voicedOnset(quiet.endMs, end) ?: continue
        if (abs(onset - start) < MIN_SHIFT_MS) continue
        val previousWord = regions[index - 1].wordTo
        if (onset <= (snapped[previousWord] ?: regions[index - 1].startMs)) continue
        val nextWord = regions.getOrNull(index + 1)?.wordTo
        val next = snapped[nextWord] ?: regions.getOrNull(index + 1)?.startMs ?: end
        if (onset >= next) continue
        snapped[region.wordTo] = onset
    }

    // A word with no region of its own takes the next onset the audio found
    // between the region before it and the region after it. A span's words are
    // exactly this gap in the aligner's word numbers.
    for (index in regions.indices) {
        val region = regions[index]
        val next = regions.getOrNull(index + 1)
        val nextWord = next?.wordTo ?: (region.wordTo + 1)
        if (nextWord <= region.wordTo + 1) continue
        var from = snapped[region.wordTo] ?: region.startMs
        val to = next?.let { snapped[it.wordTo] ?: it.startMs } ?: end
        if (to <= from) continue
        for (word in (region.wordTo + 1) until nextWord) {
            if (word > wordCount) break
            val onset = voicedOnset(from + 1, to) ?: break
            if (onset <= from || onset >= to) break
            snapped[word] = onset
            from = onset
        }
    }

    // A word after the last region.
    val lastWord = regions.last().wordTo
    if (lastWord < wordCount) {
        var from = snapped[lastWord] ?: regions.last().startMs
        for (word in (lastWord + 1)..wordCount) {
            val onset = voicedOnset(from + 1, end) ?: break
            if (onset <= from || onset >= end) break
            snapped[word] = onset
            from = onset
        }
    }

    // A snap that would run past its next word is not a boundary the audio
    // can prove. Drop it and keep the aligner's own order.
    val full = HashMap<Int, Long>(base.size + snapped.size)
    full.putAll(base)
    for ((word, start) in snapped) full[word] = start
    var guard = 0
    while (guard++ < 16) {
        val words = full.keys.sorted()
        var conflict = -1
        for (index in 1 until words.size) {
            if (full.getValue(words[index]) <= full.getValue(words[index - 1])) {
                conflict = words[index]
                break
            }
        }
        if (conflict < 0) break
        if (conflict in snapped) {
            if (base[conflict] != null) full[conflict] = base.getValue(conflict) else full.remove(conflict)
            snapped.remove(conflict)
        } else {
            val previous = words[words.indexOf(conflict) - 1]
            if (previous in snapped) {
                if (base[previous] != null) full[previous] = base.getValue(previous) else full.remove(previous)
                snapped.remove(previous)
            } else {
                break
            }
        }
    }

    val out = ArrayList<Pair<Int, Long>>(snapped.size)
    for (word in full.keys.sorted()) {
        if (word !in 1..wordCount) continue
        val start = full[word] ?: continue
        if (base[word] == start) continue
        out += word to start
    }
    return out
}
