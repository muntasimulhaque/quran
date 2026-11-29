package io.github.muntasimulhaque.quran.playback

/**
 * The slice of one ayah's file the player hears, in the file's own time.
 *
 * The player reports [androidx.media3.common.Player.getCurrentPosition] from
 * the clip's own start, so every reader of the position adds [startMs] before
 * it asks the word segments or the place store, which are both in file time.
 * The arithmetic lives in [clipFilePosition] and [clipPlayPosition] so the two
 * directions are pinned by one test and no screen has to know a clip exists
 * (owner decision, 24.0).
 */
internal data class PlaybackClip(val startMs: Long, val endMs: Long) {

    /** How long the player will run, after the head and tail are trimmed. */
    val durationMs: Long get() = endMs - startMs
}

/**
 * The file's own position for a player position: the clip's head plus what
 * the player has played since it. The wash, the next-word wait, the written
 * place, and the pill all read the file, and a clip is invisible to them.
 */
internal fun clipFilePosition(playerPositionMs: Long, clip: PlaybackClip?): Long =
    playerPositionMs.coerceAtLeast(0L) + (clip?.startMs ?: 0L)

/**
 * Where a resume starts inside the clip, from the file position the place
 * store remembers.
 *
 * A remembered position before the clip is the top of the ayah. A position
 * past the clip is the tail the reader has already heard, so the ayah starts
 * again rather than opening on silence. A file with no clip keeps the file
 * position exactly as it was (owner decision, 24.0).
 */
internal fun clipPlayPosition(rememberedMs: Long, clip: PlaybackClip?): Long {
    if (rememberedMs <= 0L) return 0L
    if (clip == null) return rememberedMs
    if (rememberedMs <= clip.startMs) return 0L
    if (rememberedMs >= clip.endMs) return 0L
    return rememberedMs - clip.startMs
}
