package io.github.muntasimulhaque.quran.core

/**
 * The signs the printed page carries beside its words, each named and shown
 * on a word of the reading.
 *
 * The reading draws the Madinah print's own text, and that text carries signs
 * a reader asks about: the quarter hizb, the sajda, the stop signs, and the
 * saktah. They are explained on one page in Settings, next to the Tajweed
 * colors, and nowhere else: not on the Tajweed page, because that page is
 * about how to pronounce and a sajda is an act; and not on a press of the
 * sign itself, because the sign is one letter wide and sits between a word
 * that answers a hold and the verse's end, so a hold would mostly miss
 * (owner decision, 2.4).
 *
 * Every sample is cut out of an ayah of the audited text, the way the Tajweed
 * legend cuts its words: the sign stays on its word, and nothing is typed
 * here. The ayahs are named by the Book's running number, and the content gate
 * checks that each one still carries its sign.
 *
 * The sajda sign stands alone after the verse's last word, so its sample is
 * that word and the sign together. The verse's ornament is the app's own
 * drawing and not a character of the text, so it has no sign and no sample.
 * The print's rare notes on single words are left to a teacher, as the page's
 * last sentence says.
 */
enum class PageMarkGroup { PLACES, STOPS, PAUSE }

enum class PageMark(val group: PageMarkGroup, val sign: Char?, val sampleAyah: Int) {
    /** The ornament the reading draws after every ayah, with the ayah's number. */
    AYAH_END(PageMarkGroup.PLACES, null, 0),

    /** The start of a quarter hizb. */
    QUARTER(PageMarkGroup.PLACES, '\u06DE', 33),

    /** A verse of prostration. */
    SAJDAH(PageMarkGroup.PLACES, '\u06E9', 4256),

    /** Stop here. */
    STOP(PageMarkGroup.STOPS, '\u06D8', 33),

    /** Do not stop here. */
    NO_STOP(PageMarkGroup.STOPS, '\u06D9', 32),

    /** Stopping and carrying on are both allowed. */
    EITHER(PageMarkGroup.STOPS, '\u06DA', 26),

    /** Carrying on is preferred. */
    CARRY_ON(PageMarkGroup.STOPS, '\u06D6', 12),

    /** Stopping is preferred. */
    STOP_PREFERRED(PageMarkGroup.STOPS, '\u06D7', 20),

    /** Stop at one of the pair, never at both. */
    ONE_OF_PAIR(PageMarkGroup.STOPS, '\u06DB', 9),

    /** A short pause without a breath. */
    SAKTAH(PageMarkGroup.PAUSE, '\u06DC', 252),
    ;

    /**
     * The word of [text] that carries this sign, sign included, or null when
     * the text does not carry it or the mark has no sign.
     */
    fun sample(text: String): String? {
        val mark = sign ?: return null
        val words = text.split(' ')
        val index = words.indexOfFirst { it.indexOf(mark) >= 0 }
        if (index < 0) return null
        if (this == SAJDAH && index > 0) return words[index - 1] + " " + words[index]
        return words[index]
    }

    companion object {
        /** The ayahs the samples are cut from, by the Book's running number, ascending. */
        val SAMPLE_AYAHS: List<Int> = entries.filter { it.sign != null }.map { it.sampleAyah }.distinct().sorted()
    }
}
