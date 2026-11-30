package io.github.muntasimulhaque.quran.playback

import io.github.muntasimulhaque.quran.data.WordSegment

/**
 * The word under the reciter at [positionMs].
 *
 * The content build has already folded QUL's leading fragment and its ayah
 * number into the drawn words, so this is only the reading: the last region
 * that has started is the word being recited, and it stays marked through a
 * breath or a madd until the next region starts. [segments] is in the
 * export's own order, which is the ayah's order.
 *
 * [firstSpeechMs] and [lastSpeechMs] are the file's own voice edges, read from
 * the audio and shipped beside the timings: a file begins before its first
 * word and ends after its last one, so a reading taken from the word regions
 * alone sits on a word through the lead-in and the closing pause. Before the
 * first sound there is no word, and at the last sound's own millisecond the
 * wash rests, because the reading can wake exactly on it. [NO_EDGE_MS] means
 * the file has no measured edge, and the regions alone are read.
 *
 * One table disagrees with its own audio: on thirty-six ayahs the first
 * region begins as much as two seconds after the file's measured first
 * voice, so the reader heard the reciter and saw nothing marked. The first
 * voiced millisecond is the first word's own beginning, so the wash takes it
 * whatever the region says. It is the audio's measurement and never an
 * alignment guess, and no pack is republished for it (owner decision, 24.6).
 *
 * [holdMaxMs] is the longest a word may stay marked without the next one
 * starting. The export sometimes leaves a gap of twenty seconds where the
 * reciter repeats a phrase; holding the word that was last named is a lie the
 * reader can hear, so past this many milliseconds the wash rests instead. A
 * real word is never this long, including its madd. The last word of an ayah
 * has no next region and is ended by [lastSpeechMs] instead
 * (owner decision, 16.3).
 */
internal fun recitedWordAt(
    segments: List<WordSegment>,
    positionMs: Long,
    firstSpeechMs: Long = NO_EDGE_MS,
    lastSpeechMs: Long = NO_EDGE_MS,
    holdMaxMs: Long = HOLD_MAX_MS,
): Int? {
    if (firstSpeechMs != NO_EDGE_MS && lastSpeechMs != NO_EDGE_MS && lastSpeechMs < firstSpeechMs) {
        // An edge pair the audio cannot explain is no edge at all.
        return recitedWordAt(segments, positionMs, NO_EDGE_MS, NO_EDGE_MS, holdMaxMs)
    }
    if (firstSpeechMs != NO_EDGE_MS && positionMs < firstSpeechMs) return null
    // The table's last voice is one past the last voiced millisecond, and the
    // reading can wake exactly on it. Resting at that wake is the same rule
    // the position after it already had, and it is what keeps the last word
    // from standing through the closing pause until the next ayah
    // (owner decision, 22.7).
    if (lastSpeechMs != NO_EDGE_MS && positionMs >= lastSpeechMs) return null
    var word: Int? = null
    var wordStart = 0L
    var nextStart: Long? = null
    for ((index, segment) in segments.withIndex()) {
        val start = startedAt(segment, index, firstSpeechMs)
        if (start > positionMs) {
            nextStart = segment.startMs
            break
        }
        word = segment.wordTo
        wordStart = start
    }
    if (word != null && nextStart != null &&
        nextStart - wordStart > holdMaxMs &&
        positionMs - wordStart > holdMaxMs
    ) {
        return null
    }
    return word
}

/**
 * How long the wash may sleep before its next change, in media milliseconds.
 *
 * The wash changes only at a word boundary, at the first voice, at the last,
 * and at the resting hold, so asking the player every frame is work for a
 * change that comes every half second. This is the wait to the next of those
 * moments; null means nothing can change until the player moves to another
 * item. The reading scales it by the reader's pace and sleeps exactly that
 * long, which keeps a 1.5x recitation on time without a poll
 * (owner decision, 16.3).
 */
internal fun nextWordChangeMs(
    segments: List<WordSegment>,
    positionMs: Long,
    firstSpeechMs: Long = NO_EDGE_MS,
    lastSpeechMs: Long = NO_EDGE_MS,
    holdMaxMs: Long = HOLD_MAX_MS,
): Long? {
    if (segments.isEmpty()) return null
    var current: WordSegment? = null
    var currentStart = 0L
    var nextStart: Long? = null
    for ((index, segment) in segments.withIndex()) {
        val start = startedAt(segment, index, firstSpeechMs)
        if (start > positionMs) {
            nextStart = segment.startMs
            break
        }
        current = segment
        currentStart = start
    }
    val candidates = ArrayList<Long>(4)
    if (firstSpeechMs != NO_EDGE_MS && firstSpeechMs > positionMs) candidates += firstSpeechMs
    if (lastSpeechMs != NO_EDGE_MS && lastSpeechMs > positionMs) candidates += lastSpeechMs
    if (nextStart != null) candidates += nextStart
    val now = current
    if (now != null && nextStart != null && nextStart - currentStart > holdMaxMs) {
        val cap = currentStart + holdMaxMs
        if (cap > positionMs) candidates += cap
    }
    return candidates.filter { it > positionMs }.minOrNull()?.let { it - positionMs }
}

/**
 * When a region begins for the reader.
 *
 * Every region begins when the table says, except the first when the table
 * trails the file's measured first voice: the voice began at that
 * millisecond, and the first word is what sounds first (owner decision,
 * 24.6). With no measured edge the table's own start stands.
 */
private fun startedAt(segment: WordSegment, index: Int, firstSpeechMs: Long): Long =
    if (index == 0 && firstSpeechMs != NO_EDGE_MS && segment.startMs > firstSpeechMs) {
        firstSpeechMs
    } else {
        segment.startMs
    }

/** No measured voice edge for this file. */
internal const val NO_EDGE_MS = -1L

/**
 * The longest a word may stay marked while the reciter has moved on in the
 * audio but the export has not named the next word. Six seconds is longer
 * than the longest madd in either recitation and shorter than the export's
 * repeated-phrase holes, the largest of which is over twenty seconds.
 */
internal const val HOLD_MAX_MS = 6_000L
