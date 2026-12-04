package io.github.muntasimulhaque.quran.playback

import io.github.muntasimulhaque.quran.data.DownloadError

/**
 * One reciter a reader could hear, with what that reciter would cost for the
 * surah at hand: the word timings and the surah's audio together, in bytes.
 */
data class ListenOption(
    val reciter: String,
    val name: String,
    val bytes: Long,
    /**
     * The same voice's Bangla name, from the catalog; empty when it has none.
     * It rides beside the English name because the pill and the fetch bar are
     * built away from the catalog, and the list picks at draw time so a
     * language change is answered without rebuilding the pill
     * (owner decision, 20.2).
     */
    val nameBn: String = "",
    /**
     * The whole name, where the short one is an informal form: what the
     * chooser draws instead of [name], and never what the pill draws
     * (owner decision, 24.6).
     */
    val nameFull: String = "",
    /** The whole name in Bangla; blank falls back as [nameBn] does. */
    val nameFullBn: String = "",
    /** The recording's style, "Murattal", or empty where it has none. */
    val style: String = "",
    /** The style in Bangla; blank falls back to [style]. */
    val styleBn: String = "",
)

/**
 * A recitation's package on its way: the reciter's word timings and the
 * surah's audio, fetched as one after the reader's Play, named by one line,
 * and measured by one progress bar.
 *
 * It is born with its progress at zero because the tap on Play is the word
 * that fetches it, on whatever network the phone is on: the same word the
 * word sheet's speaker has always taken (owner decision, 18.7). This used to
 * be an offer that asked Download before anything moved, so a reader going
 * from surah to surah tapped twice for every one of them (owner decision,
 * 1.8, overriding 16.1 and 16.2). The surah's name and the size travel with
 * it so the pill can say what is on its way, which is the one rule every
 * transfer in the app keeps (owner report, 9.3).
 */
data class ListenFetch(
    val reciter: String,
    val reciterName: String,
    /**
     * The same voice's Bangla name, read from the catalog when the fetch is
     * built. The pill is built away from the catalog and survives a language
     * change, so the pair travels and the surface picks, rather than a name
     * frozen in the language that built the fetch (owner decision, 20.2).
     */
    val reciterNameBn: String = "",
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val bytes: Long,
    /** 0..1 while downloading, null when it has failed. */
    val progress: Float? = 0f,
    val failed: Boolean = false,
    /** Why the transfer failed, when it did. */
    val failure: DownloadError? = null,
)
