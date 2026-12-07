package io.github.muntasimulhaque.quran.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.muntasimulhaque.quran.core.EndOfAudio
import io.github.muntasimulhaque.quran.core.RepeatPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "reading",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * The pages the reader can read on. Light and Dark: one warm ground for the day
 * and the dark ground for the night, and System, which follows the phone's own
 * day and night. There is no fourth light page and no pure black: a second
 * light page is a choice a reader cannot articulate against Light, and a page
 * that only differs from Dark by its blackness is one they cannot articulate
 * either. Pure black is the ground the reading science argues against (owner
 * decision, 6.0: the dark gray of Dark reads for longer without halation, and
 * the OLED power a true black saves over a near-black is a rounding error on a
 * page of text).
 *
 * System is the third value rather than a switch beside the two (owner
 * decision, 6.0): one choice the whole industry already knows, in
 * place of a swatch and a toggle whose interaction a reader had to work out,
 * and it deletes the state where a Night choice sat under a light system day.
 */
enum class AppTheme { Light, Dark, System }

/**
 * The minute the daily reminder arrives when the reader has never chosen one:
 * eight in the morning, before the day's work starts.
 */
const val DEFAULT_DAILY_MINUTE = 8 * 60

/** The last minute a day has, 23:59. */
const val LAST_MINUTE_OF_DAY = 24 * 60 - 1

/** True for the theme that turns the page over into the dark. */
fun AppTheme.isDark(): Boolean = this == AppTheme.Dark

/**
 * The page the reader actually reads on, once the system has a say.
 *
 * System follows the phone's own dark mode: a dark system is Dark and a
 * light one is Light. Light and Dark are the reader's own and never move,
 * which is the whole of the difference from the switch this replaced (owner
 * decision, 6.0).
 */
fun AppTheme.resolved(systemDark: Boolean): AppTheme = when (this) {
    AppTheme.System -> if (systemDark) AppTheme.Dark else AppTheme.Light
    else -> this
}

/**
 * Everything the reader has chosen, in one place: where they are, how the
 * page looks, how big each kind of text is, which reciter they hear, and
 * which content packs are on. Page is not stored; the ayah is the place.
 */
data class AppSettings(
    /**
     * Where the reader is: the ayah, and nothing else.
     *
     * The place used to carry how many pixels into the ayah the reader had
     * scrolled, tagged with the width and font scale it was measured in. A
     * pixel is a fact about one layout, and every change the app invites (a
     * rotation, one of the five text sizes, the translation, a new phone) made
     * it meaningless. The app answered a meaningless depth by throwing it away
     * and putting the ayah at the top, which landed on the reader as a jump in
     * the middle of their reading (owner report, 13.0: the landscape reading
     * stepped ayah by ayah). The place is an ayah now, so there is nothing to
     * expire and nothing to correct. A reader who stops inside a long ayah
     * comes back to the top of that ayah, and everything else the app keeps
     * already speaks in ayahs: the Juz label, the history, the arrivals, the
     * reminders, the links (owner decision, 13.1).
     */
    val ayah: Int = 1,
    /**
     * The page the app opens on. Light until the reader chooses a ground,
     * so the Book opens as its own warm page, the page the printed Book
     * reads on; System, which follows the phone's own day and night, stays
     * one row away, and Dark with it (owner decision, 22.2, superseding
     * 13.5's System: the older readers this app is for are the ones least
     * likely to look for a settings row, and dark ink on a warm ground is
     * the page their eyes read easiest).
     */
    val theme: AppTheme = AppTheme.Light,
    /**
     * The language the interface is written in, and the content it reads.
     * Null only on an install from before the phone seed; a fresh install
     * writes the phone's language on its first open, without a screen.
     */
    val uiLanguage: String? = null,
    val arabicSize: Float = TextSize.DEFAULT,
    val translationSize: Float = TextSize.DEFAULT,
    val tafsirSize: Float = TextSize.DEFAULT,
    /**
     * The reader's reciter. Husary is the default for a new install (owner
     * decision, 4.5): the murattal voice most readers know, with the quiet
     * second voice kept as the fallback when a reciter is removed.
     */
    val recitation: String = "husary",
    val followReciter: Boolean = true,
    /** How fast the recitation plays: the reader's own pace, remembered. */
    val playbackSpeed: Float = 1f,
    /**
     * What happens as the recitation being heard moves on: the next ayah,
     * nothing further after this one, the ayah again, the surah again, or the
     * surah after this one.
     *
     * One value and not four switches, because two of them on at once is a
     * promise the player cannot keep: a surah that repeats never ends, so the
     * continuation would never come (owner decision, 4.2). Continuing to the
     * next ayah is the default; turning it off is the stop, and a download
     * still waits for the reader's word: the continuation is that word, given
     * once for every surah that follows (owner decision, 4.2).
     */
    val endOfAudio: EndOfAudio = EndOfAudio.CONTINUE_AYAH,
    val translationPacks: Set<String> = emptySet(),
    val tafsirPacks: Set<String> = emptySet(),
    /**
     * Whether the reading draws what the reader has chosen. The packs say
     * what they have; this says what the page shows. On by default: a
     * reader who added a translation means to see it until they say
     * otherwise.
     *
     * The tafsir has no such switch. It is drawn only where the reader asks
     * for it, from the ayah pill's own Tafsir mark, so the packs are its one
     * setting, the way the reciter's voice is the recitation's (owner
     * decision, 12.5).
     */
    val showTranslation: Boolean = true,
    val wordByWord: Boolean = false,

    /**
     * Whether the reading draws the QPC tajweed colors. Off on a fresh
     * install, so the first page is the Quran in one ink; the reader turns
     * the print's colors on when they want them
     * (owner decision, 15.5).
     */
    val tajweed: Boolean = false,
    /**
     * The daily reminder: one ayah, once a day, at the reader's own time.
     * Off on a fresh install, and offered after the first surah. A reminder
     * is a small commitment, so the reader makes it rather than inheriting
     * it (owner decision, 15.5).
     */
    val dailyAyah: Boolean = false,
    /**
     * Whether the one-time reminder offer was answered for good. The store's
     * own default is true, and an install from before the first open's seed
     * keeps it, so an update never asks again; the seed writes false on a
     * fresh install, so the offer stands at the end of the first surah the
     * reader finishes. The final answer writes it true: Turn on, the second
     * Not now, or the reminder set in Settings
     * (owner decision, 15.5; the second Not now, 21.9).
     */
    val reminderAnswered: Boolean = true,
    /**
     * Whether the reader has been taught the one gesture the words' aid asks
     * for. The word sheet opens by pressing and holding a word, and nothing
     * on the page says so: the aid's own settings page teaches it, and a
     * reader who never opens that page owns the aid without knowing how to
     * use it. The reading says it once, in the surah head's own slot, the
     * first time the surah is read with the words on the device, and the
     * reader's answer is the sheet itself: opening one writes this true
     * (owner decision, 23.9).
     *
     * A store's own default is true, so an install from before this sentence
     * keeps it and is never taught a gesture it already knows; the fresh
     * install's seed writes false, and the sentence stands instead of a door
     * on the words' settings page until the aid is turned on.
     */
    val wordHoldTaught: Boolean = true,
    /**
     * Whether the reader has opened an ayah's door since the door came back.
     * The reading says once, under the number of the ayah the reader is on,
     * what that number opens, and opening one door is the answer that takes
     * the sentence away for good (owner decision, 2.2).
     *
     * The store's own default is false and the fresh install's seed writes
     * nothing, so every reader who has not opened a door in this version is
     * taught: an older install cannot be known to have found the door, and
     * 2.1 taught the opposite.
     */
    val doorTaught: Boolean = false,
    /**
     * The one boundary the reader has answered with Not now: the surah whose
     * end the offer was standing on when they tapped it. Zero means no Not
     * now yet, so the offer stands at every boundary; the first Not now
     * moves the ask to the end of the next surah the reader finishes, so
     * only one surah is ever kept here (owner decision, 21.9).
     */
    val reminderDismissedSurah: Int = 0,
    /**
     * The minute of the day the reminder arrives, in the reader's own local
     * time: minutes from midnight, so one whole number carries the hour and
     * the minute and the picker has nothing to reconcile.
     */
    val dailyAyahMinute: Int = DEFAULT_DAILY_MINUTE,
) {
    /**
     * Whether the one-time reminder offer stands at this surah's end. It
     * stands before the final answer and while the reminder is not already
     * on: setting the reminder in Settings is the final answer, so the card
     * must not return after it, and a reader who already asked for the
     * reminder is not offered it again. It never stands at the one boundary
     * the reader answered with Not now: the first moves the ask to the end
     * of the next surah the reader finishes, wherever that is, and the
     * second is the final answer (owner decision, 21.9).
     */
    fun reminderOfferAt(surah: Int): Boolean =
        !reminderAnswered && !dailyAyah && surah != reminderDismissedSurah

    /**
     * The language the reader chose, or English before the choice.
     *
     * One question with one answer: the reading, the order of the translation
     * columns, and the names all ask it here, so no screen can answer it a
     * second way. A null tag is a fresh install before the first open's
     * seed, and English is the fallback.
     */
    val readingLanguage: String
        get() = UiLanguage.of(uiLanguage)?.tag ?: UiLanguage.English.tag

    val arabicSp: Float get() = TextSize.sp(TypeRole.Arabic, arabicSize)
    val arabicLineSp: Float get() = TextSize.lineSp(TypeRole.Arabic, arabicSize)
    /**
     * The Arabic beside prose, in the translation and in the tafsir alike:
     * the one rule [TextSize.inlineArabic] keeps.
     */
    val arabicInlineSp: Float get() = TextSize.inlineArabic(arabicSize)

    /**
     * The line the prose takes per em: the script's own, never a borrowed
     * one. The sizes are the same in both scripts; only the line differs,
     * because Bengali stacks its vowel marks above and below the letters and
     * needs its own box (owner decision, 13.7).
     */
    private val proseLine: Float
        get() = if (UiLanguage.of(uiLanguage) == UiLanguage.Bangla) {
            TextSize.BENGALI_PROSE_RATIO
        } else {
            TextSize.LATIN_PROSE_RATIO
        }

    val translationSp: Float get() = TextSize.sp(TypeRole.Translation, translationSize)
    val translationLineSp: Float get() = translationSp * proseLine
    val tafsirSp: Float get() = TextSize.sp(TypeRole.Tafsir, tafsirSize)
    val tafsirLineSp: Float get() = tafsirSp * proseLine

    fun sizeOf(role: TypeRole): Float = when (role) {
        TypeRole.Arabic -> arabicSize
        TypeRole.Translation -> translationSize
        TypeRole.Tafsir -> tafsirSize
    }
}

/**
 * The sizes and switches the reading draws at, in the reader's own script,
 * taken out of [AppSettings] as one value of their own.
 *
 * The reading hands this to every ayah it draws instead of the whole settings
 * object. A settled scroll writes a new [AppSettings] with the reader's place
 * in it, so the object is unequal to itself on every turn of the wheel, and a
 * parameter that changed invalidates the composable that holds it: handing
 * the whole object to every ayah on the page recomposed every one of them to
 * redraw nothing. A size or a switch the reader actually changed still moves
 * every ayah, because that is what it is for.
 */
data class ReadingMetrics(
    val showTranslation: Boolean,
    val wordByWord: Boolean,
    val tajweed: Boolean,
    /** Whether the reading follows the reciter as it moves from ayah to ayah. */
    val followReciter: Boolean,
    /**
     * The reader's reciter. The word sheet's speaker is the one control on a
     * row that depends on it: the surah's audio is on the device under one
     * voice and not another, so a voice the reader changed has to read the
     * rows again or the mark outlives the audio it was drawn for (owner
     * decision, 17.7).
     */
    val recitation: String,
    /** The packs the reading draws, which shape every row it loads. */
    val translationPacks: Set<String>,
    /**
     * The reader's language, which the translation columns lead with and
     * which decides whether a column is named when it is the only one.
     */
    val readingLanguage: String,
    val arabicSp: Float,
    val arabicLineSp: Float,
    val arabicInlineSp: Float,
    val translationSp: Float,
    val translationLineSp: Float,
)

/**
 * The reading's own view of the reader's choices, in the script they are
 * drawn in.
 *
 * The sizes are the getters above, which carry the reader's script's line:
 * a Bangla reading takes the translation and the tafsir at the same sizes as
 * English but at its 1.722 line, while the Arabic does not move, because the
 * Quran's text is data and not a locale. The word meaning sheet draws its
 * word at the Arabic size and its gloss at the translation size, so a second
 * size role for the aid is not carried (owner decision, 16.2).
 */
fun AppSettings.readingMetrics(): ReadingMetrics = ReadingMetrics(
    showTranslation = showTranslation,
    wordByWord = wordByWord,
    tajweed = tajweed,
    followReciter = followReciter,
    recitation = recitation,
    translationPacks = translationPacks,
    readingLanguage = readingLanguage,
    arabicSp = arabicSp,
    arabicLineSp = arabicLineSp,
    arabicInlineSp = arabicInlineSp,
    translationSp = translationSp,
    translationLineSp = translationLineSp,
)

/**
 * What an open of the stored file has to do, from the shape it read.
 *
 * The rule is what makes a settled launch write nothing: a file that has
 * decided its page default and carries neither retired key is read and left
 * alone (owner decision, 24.6). It is a function of the stored shape and not
 * of the store, so the rule can be read and measured without a file.
 */
internal fun openCarry(
    pageDecided: Boolean,
    theme: String?,
    language: String?,
    legacyTafsirSwitch: Boolean?,
    hasRetiredWordSize: Boolean,
): SettingsStore.OpenCarry {
    val decidePage = !pageDecided
    return SettingsStore.OpenCarry(
        carryTafsirSwitch = legacyTafsirSwitch == false,
        carryWordSize = hasRetiredWordSize,
        decidePage = decidePage,
        pinSystem = decidePage && theme == null && language != null,
    )
}

/**
 * Reads and writes the reader's choices. It stores an ayah, not a page.
 */
class SettingsStore(private val context: Context) {

    /**
     * The synchronous mirror of the page and its switch, read by a launch
     * before the DataStore has answered. It is written beside every write
     * above, so the two can never drift.
     */
    private val themePreference = ThemePreference(context)

    /**
     * The settings as they stood at launch: the page and its automatic
     * switch, read before any coroutine runs, so the first frame is
     * composed on the page the reader last chose. Everything else stays at
     * its default until the store's own read lands below.
     */
    fun snapshot(): AppSettings = themePreference.snapshot()

    /**
     * The reader's choices, as the store holds them.
     *
     * The flow is a plain map now. The retired keys are carried once by
     * [openSettings], the one read a launch pays for, rather than by an
     * effect on this flow: the carry used to run on every first collection
     * and each of its two branches was an unconditional edit, so a settled
     * launch wrote the reader's file twice before the Book was open
     * (owner decision, 24.6).
     */
    val settings: Flow<AppSettings> = context.settingsStore.data.map { readSettings(it) }

    /** One stored file's choices, read the one way every reader of them reads it. */
    private fun readSettings(preferences: Preferences): AppSettings {
        val choices = preferences.asMap()
        val ayah = preferences[AYAH] ?: 1
        // The sizes arrived after the one size did, so a reader who had
        // chosen one keeps that choice for every kind of text, and a step
        // stored as an index by the build that shipped it keeps its scale.
        val legacy = sizeOf(choices, TEXT_SIZE)
        return AppSettings(
            ayah = ayah.coerceIn(1, 6236),
            theme = storedTheme(preferences),
            uiLanguage = preferences[UI_LANGUAGE],
            arabicSize = sizeOf(choices, ARABIC_SIZE, legacy),
            translationSize = sizeOf(choices, TRANSLATION_SIZE, legacy),
            tafsirSize = sizeOf(choices, TAFSIR_SIZE, legacy),
            recitation = preferences[RECITATION] ?: "husary",
            followReciter = preferences[FOLLOW_RECITER] ?: true,
            playbackSpeed = (preferences[PLAYBACK_SPEED] ?: 1f).coerceIn(MIN_SPEED, MAX_SPEED),
            endOfAudio = storedEnd(preferences),
            translationPacks = translationPacks(preferences),
            tafsirPacks = tafsirPacks(preferences),
            showTranslation = preferences[SHOW_TRANSLATION] ?: true,
            wordByWord = preferences[WORD_BY_WORD] ?: false,
            tajweed = preferences[TAJWEED] ?: false,
            dailyAyah = preferences[DAILY_AYAH] ?: false,
            reminderAnswered = preferences[REMINDER_ANSWERED] ?: true,
            wordHoldTaught = preferences[WORD_HOLD_TAUGHT] ?: true,
            doorTaught = preferences[DOOR_TAUGHT] ?: false,
            reminderDismissedSurah = preferences[REMINDER_DISMISSED_SURAH] ?: 0,
            dailyAyahMinute = storedDailyMinute(preferences),
        )
    }

    /**
     * Writes the reader's place. It is one number, the ayah, because a place
     * that carried a pixel depth had to be corrected whenever the page changed
     * shape, and the correction landed on the reader as a jump
     * (owner decision, 13.1).
     */
    suspend fun setAyah(ayah: Int) {
        context.settingsStore.edit { it[AYAH] = ayah.coerceIn(1, 6236) }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.settingsStore.edit {
            it[THEME] = when (theme) {
                AppTheme.Light -> "light"
                AppTheme.Dark -> "dark"
                AppTheme.System -> "system"
            }
        }
        themePreference.setTheme(theme)
    }

    /**
     * The reader's choices for the library's open: the one read a launch
     * pays for, with the retired keys carried and the page default pinned in
     * the same pass.
     *
     * The open used to read the store once for the page default and once
     * more for the choices, and the choices' flow carried two retired keys
     * with an unconditional edit each, so a settled launch read the reader's
     * file twice and wrote it twice before the Book was open. A launch that
     * has nothing to carry and has already chosen a page now reads once and
     * writes nothing (owner decision, 24.6).
     *
     * What the one write still does, on the launch that needs it: the
     * retired tafsir master switch becomes the empty tafsir set
     * (owner decision, 12.5), the retired word-aid size is removed
     * (owner decision, 16.2), and the page default is decided once. The page
     * a reader from before the Light default keeps is System, written before
     * the Light default can move it, because a reader who updated must never
     * find their page moved for a reason they cannot see (the creed of 6.0's
     * migration, held through 22.2). The decision is written down beside the
     * write, once, so the pin can never fire on the second open of a fresh
     * install, whose seeded language would otherwise look like the history
     * the pin reads. The one frame the pin costs: a never-chooser on a dark
     * phone opens this update's first launch on the mirror's Light for the
     * moment the DataStore read takes, then turns over to System once the pin
     * lands. One launch, one moment, and only ever on the update itself.
     */
    suspend fun openSettings(): AppSettings {
        val stored = context.settingsStore.data.first()
        val carry = openCarry(
            pageDecided = stored[PAGE_DEFAULT_DECIDED] == true,
            theme = stored[THEME],
            language = stored[UI_LANGUAGE],
            legacyTafsirSwitch = stored[LEGACY_SHOW_TAFSIR],
            hasRetiredWordSize = stored.contains(LEGACY_WORDS_SIZE),
        )
        if (!carry.writes) return readSettings(stored)
        val carried = context.settingsStore.edit { preferences ->
            if (preferences[LEGACY_SHOW_TAFSIR] == false) {
                preferences[TAFSIR_PACKS] = emptySet()
                preferences[LEGACY_SHOW_TAFSIR] = true
            }
            preferences.remove(LEGACY_WORDS_SIZE)
            if (preferences[PAGE_DEFAULT_DECIDED] != true) {
                if (carry.pinSystem) preferences[THEME] = "system"
                preferences[PAGE_DEFAULT_DECIDED] = true
            }
        }
        if (carry.pinSystem) themePreference.setTheme(AppTheme.System)
        return readSettings(carried)
    }

    /**
     * What an open of the stored file has to do, from the shape it read.
     *
     * The rule is what makes a settled launch write nothing: a file that has
     * decided its page default and carries neither retired key is read and
     * left alone (owner decision, 24.6). [writes] is the whole question the
     * open asks before it touches the file.
     */
    internal data class OpenCarry(
        /** The retired tafsir master switch is present and off. */
        val carryTafsirSwitch: Boolean,
        /** The retired word-aid size is still stored. */
        val carryWordSize: Boolean,
        /** The page default has never been decided for this install. */
        val decidePage: Boolean,
        /**
         * The page default is decided here as System: an install from before
         * the Light default that never chose a page keeps the System it read
         * under (owner decision, 22.2).
         */
        val pinSystem: Boolean,
    ) {
        val writes: Boolean get() = carryTafsirSwitch || carryWordSize || decidePage
    }

    suspend fun setUiLanguage(tag: String) {
        LanguagePreference(context).set(tag)
        context.settingsStore.edit { it[UI_LANGUAGE] = tag }
    }

    /**
     * The language and the content it reads, in one write, so a process that
     * dies mid-choice can never keep a Bangla interface over English
     * defaults: the language and the packs it brings land together or not at
     * all. The boot-time mirror is written first, because the Activity that
     * recreates for the new locale reads it synchronously.
     */
    suspend fun setLanguage(
        language: UiLanguage,
        translationPacks: Set<String>,
        tafsirPacks: Set<String>,
    ) {
        LanguagePreference(context).set(language.tag)
        context.settingsStore.edit {
            it[UI_LANGUAGE] = language.tag
            it[TRANSLATION_PACKS] = translationPacks
            it[TAFSIR_PACKS] = tafsirPacks
        }
    }

    /**
     * The one write that turns a fresh install into a reading: the phone's
     * language, the language's own translation on, the reminder off and
     * unanswered, and the place at Al-Fatiha. The language screen is gone,
     * so this is the first decision the app makes on the reader's behalf,
     * and it makes only the ones the phone already answered
     * (owner decision, 15.5).
     */
    suspend fun bootstrapLanguage(
        language: UiLanguage,
        translationPacks: Set<String>,
        tafsirPacks: Set<String>,
    ) {
        LanguagePreference(context).set(language.tag)
        context.settingsStore.edit {
            it[UI_LANGUAGE] = language.tag
            it[TRANSLATION_PACKS] = translationPacks
            it[TAFSIR_PACKS] = tafsirPacks
            it[AYAH] = 1
            it[DAILY_AYAH] = false
            it[REMINDER_ANSWERED] = false
            it[WORD_HOLD_TAUGHT] = false
        }
    }

    suspend fun setTypeSize(role: TypeRole, value: Float) {
        context.settingsStore.edit {
            it[keyOf(role)] = value
            it.remove(TEXT_SIZE)
        }
    }

    suspend fun setRecitation(recitation: String) {
        context.settingsStore.edit { it[RECITATION] = recitation }
    }

    suspend fun setFollowReciter(follow: Boolean) {
        context.settingsStore.edit { it[FOLLOW_RECITER] = follow }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.settingsStore.edit { it[PLAYBACK_SPEED] = speed.coerceIn(MIN_SPEED, MAX_SPEED) }
    }

    /**
     * What happens as the reading moves on, written as the keys it has always
     * been written as, in one edit.
     *
     * The keys move together or not at all: a process that died between two
     * writes would leave a reader with the ayah repeating and the next surah
     * being fetched behind it, which is the impossible pair the value above
     * exists to prevent (owner decision, 3.4).
     */
    suspend fun setEndOfAudio(end: EndOfAudio) {
        val plan = RepeatPlan().with(end)
        context.settingsStore.edit {
            it[CONTINUE_AYAH] = plan.continueAyah
            it[REPEAT_AYAH] = plan.ayah
            it[REPEAT_SURAH] = plan.surah
            it[CONTINUE_SURAH] = plan.next
        }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.settingsStore.edit { it[SHOW_TRANSLATION] = show }
    }

    suspend fun setTajweed(tajweed: Boolean) {
        context.settingsStore.edit { it[TAJWEED] = tajweed }
    }

    suspend fun setWordByWord(show: Boolean) {
        context.settingsStore.edit { it[WORD_BY_WORD] = show }
    }

    suspend fun setDailyAyah(enabled: Boolean) {
        context.settingsStore.edit {
            it[DAILY_AYAH] = enabled
            // Setting the reminder is the reader's answer to the one-time
            // offer, either way; the card must not return after it.
            it[REMINDER_ANSWERED] = true
        }
    }

    /** Writes the one-time reminder offer as answered, once. */
    suspend fun setReminderAnswered(answered: Boolean) {
        context.settingsStore.edit { it[REMINDER_ANSWERED] = answered }
    }

    /**
     * Writes the words' gesture as taught. The reading draws the sentence
     * until this is true, and the sheet opening is what writes it, so the
     * sentence leaves the moment the reader has done the thing it says
     * (owner decision, 23.9).
     */
    suspend fun setWordHoldTaught(taught: Boolean) {
        context.settingsStore.edit { it[WORD_HOLD_TAUGHT] = taught }
    }

    /**
     * Writes the ayah's door as taught. The reading draws the sentence until
     * this is true, and opening one door is what writes it (owner decision,
     * 2.2).
     */
    suspend fun setDoorTaught(taught: Boolean) {
        context.settingsStore.edit { it[DOOR_TAUGHT] = taught }
    }

    /**
     * Writes the one boundary the reader answered with Not now, so the ask
     * moves off it and stands at the end of the next surah the reader
     * finishes. Zero clears it.
     */
    suspend fun setReminderDismissedSurah(surah: Int) {
        context.settingsStore.edit { it[REMINDER_DISMISSED_SURAH] = surah.coerceIn(0, 114) }
    }

    /** The moment the daily reminder arrives: minutes from midnight. */
    suspend fun setDailyAyahTime(minuteOfDay: Int) {
        context.settingsStore.edit { it[DAILY_AYAH_MINUTE] = minuteOfDay.coerceIn(0, LAST_MINUTE_OF_DAY) }
    }

    suspend fun setTranslationPacks(packs: Set<String>) {
        context.settingsStore.edit { it[TRANSLATION_PACKS] = packs }
    }

    suspend fun setTafsirPacks(packs: Set<String>) {
        context.settingsStore.edit { it[TAFSIR_PACKS] = packs }
    }

    /**
     * The packs a language choice asked for, kept across a launch: the reader
     * chose a language, so its reading arrives without another question, and a
     * download interrupted by the process or the connection continues on the
     * next attempt instead of being forgotten.
     */
    suspend fun pendingPacks(): Set<String> =
        context.settingsStore.data.first()[PENDING_PACKS] ?: emptySet()

    suspend fun addPendingPacks(packs: Set<String>) {
        if (packs.isEmpty()) return
        context.settingsStore.edit {
            it[PENDING_PACKS] = (it[PENDING_PACKS] ?: emptySet()) + packs
        }
    }

    suspend fun removePendingPacks(packs: Set<String>) {
        if (packs.isEmpty()) return
        context.settingsStore.edit {
            it[PENDING_PACKS] = (it[PENDING_PACKS] ?: emptySet()) - packs
        }
    }

    /**
     * The queue after a language choice, written in one edit: the language the
     * reader left takes its packs with it and the new language asks for its
     * own, its tafsir only when the reader's choice names it (owner decision,
     * 22.2). A pack the reader added by hand is not a language's default and
     * is left exactly where it was (owner decision, 14.8).
     */
    suspend fun setPendingForLanguage(
        previous: UiLanguage?,
        next: UiLanguage,
        content: CatalogContent,
        chosenTafsir: Set<String>,
    ) {
        context.settingsStore.edit {
            it[PENDING_PACKS] = pendingAfterLanguage(
                previous = previous,
                next = next,
                pending = it[PENDING_PACKS].orEmpty(),
                content = content,
                chosenTafsir = chosenTafsir,
            )
        }
    }

    /**
     * One stored size as a scale. The preference is read by name off the raw
     * map, not through a typed key, because the build that shipped 0.2 wrote
     * these as step indices: reading an Int through a Float key throws, and a
     * reader who updated the app must never meet a crash for a text size.
     *
     * A stored scale keeps its own meaning (1.6 becomes the largest step of
     * today's list, not the third one); an index is looked up in the list the
     * index was written against.
     */
    private fun sizeOf(
        choices: Map<Preferences.Key<*>, Any?>,
        key: Preferences.Key<Float>,
        legacy: Float? = null,
        fallback: Float = TextSize.DEFAULT,
    ): Float {
        val stored = choices.entries.firstOrNull { it.key.name == key.name }?.value ?: legacy
        return when (stored) {
            is Float -> TextSize.step(stored)
            is Int -> TextSize.step(TextSize.LEGACY_STEPS[stored.coerceIn(0, 4)])
            else -> fallback
        }
    }

    /**
     * The page the reader reads on, read from whichever shape this install
     * stored. The theme was two grounds and a separate automatic switch; it
     * is now one of three values, System among them. An install that turned
     * the switch on lands on System, the value that does what the switch did;
     * one that left it off keeps the ground it chose, the old Paper as Light
     * and Night as Dark. The removed "sepia" and "black" pages land on the
     * ground that replaced them, as they always have.
     */
    private fun storedTheme(preferences: Preferences): AppTheme {
        val auto = preferences[AUTO_NIGHT] == true
        return when (preferences[THEME]) {
            // A fresh install has no page of its own yet, so it opens on
            // the Book's own warm page until the reader picks one (owner
            // decision, 22.2, superseding 13.5).
            null -> AppTheme.Light
            "system" -> AppTheme.System
            "light", "paper", "sepia" -> if (auto) AppTheme.System else AppTheme.Light
            "dark", "night", "black" -> if (auto) AppTheme.System else AppTheme.Dark
            else -> if (auto) AppTheme.System else AppTheme.Light
        }
    }

    /**
     * The reading's chosen answer, as the stored keys stand.
     *
     * A build before the exclusivity let a reader turn two of them
     * on, so the read settles that case the way [RepeatPlan.end] does: the
     * narrower promise is the one kept, because it is the one the reader can
     * still hear working. `continue_ayah` is absent from every install
     * before this one, and an unwritten key reads as on, which is the
     * behavior those installs already had.
     */
    private fun storedEnd(preferences: Preferences): EndOfAudio = RepeatPlan(
        continueAyah = preferences[CONTINUE_AYAH] ?: true,
        ayah = preferences[REPEAT_AYAH] ?: false,
        surah = preferences[REPEAT_SURAH] ?: false,
        next = preferences[CONTINUE_SURAH] ?: false,
    ).end

    /**
     * The translations the reader has on. It was one pack before a reader
     * could read two at once, so the old single value is read as a set of one
     * and cleared once it has been carried over.
     */
    private fun translationPacks(preferences: Preferences): Set<String> {
        preferences[TRANSLATION_PACKS]?.let { return it }
        val single = preferences[TRANSLATION_PACK]
        return if (single.isNullOrBlank()) emptySet() else setOf(single)
    }

    /**
     * The tafsirs the reader has on. It reads the retired master switch
     * first: a reader who had turned tafsir off lands on no tafsir chosen,
     * and the switch itself is written away in the same breath (see
     * [openSettings]).
     */
    private fun tafsirPacks(preferences: Preferences): Set<String> =
        if (preferences[LEGACY_SHOW_TAFSIR] == false) {
            emptySet()
        } else {
            preferences[TAFSIR_PACKS] ?: emptySet()
        }

    /**
     * The moment the reminder arrives, read from whichever key this install
     * has: the minute of the day the picker writes, or the hour a build
     * before 2.3 wrote (a reader who chose 5 in that build keeps 5:00).
     */
    private fun storedDailyMinute(preferences: Preferences): Int {
        preferences[DAILY_AYAH_MINUTE]?.let { return it.coerceIn(0, LAST_MINUTE_OF_DAY) }
        preferences[DAILY_AYAH_HOUR]?.let { return (it.coerceIn(0, 23)) * 60 }
        return DEFAULT_DAILY_MINUTE
    }

    private fun keyOf(role: TypeRole): Preferences.Key<Float> = when (role) {
        TypeRole.Arabic -> ARABIC_SIZE
        TypeRole.Translation -> TRANSLATION_SIZE
        TypeRole.Tafsir -> TAFSIR_SIZE
    }

    private companion object {
        /** The recitation pace the reader may choose, and its bounds. */
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 1.5f

        val AYAH = intPreferencesKey("ayah")
        val THEME = stringPreferencesKey("theme")
        /**
         * Whether this build's page default has been decided for this
         * install, so the one-time pin that keeps an existing reader on the
         * System they read under (owner decision, 22.2) can never fire on
         * the second open of a fresh install.
         */
        val PAGE_DEFAULT_DECIDED = booleanPreferencesKey("page_default_decided")
        /**
         * The automatic switch the third theme value replaced. Written by no
         * build since System became a value; read only to carry an install
         * that had it on across to System (owner decision, 6.0).
         */
        val AUTO_NIGHT = booleanPreferencesKey("auto_night")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val TEXT_SIZE = floatPreferencesKey("text_size")
        val ARABIC_SIZE = floatPreferencesKey("arabic_size")
        val TRANSLATION_SIZE = floatPreferencesKey("translation_size")
        val TAFSIR_SIZE = floatPreferencesKey("tafsir_size")
        /**
         * The word aid's own size, removed with its role (owner decision,
         * 16.2). Written by no build since the sheet took the Arabic and
         * translation sizes; read only to be removed at that one migration.
         */
        val LEGACY_WORDS_SIZE = floatPreferencesKey("words_size")
        val RECITATION = stringPreferencesKey("recitation")
        val FOLLOW_RECITER = booleanPreferencesKey("follow_reciter")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        /**
         * The keys one answer is stored as. `repeat_ayah` and
         * `continue_surah` were written before the answer was one value;
         * `repeat_surah` is the third key that made, added later; and
         * `continue_ayah` is the default's own key, added last. An install
         * that predates any of them reads the missing key as its own
         * default, which costs a reader nothing.
         */
        val CONTINUE_AYAH = booleanPreferencesKey("continue_ayah")
        val REPEAT_AYAH = booleanPreferencesKey("repeat_ayah")
        val REPEAT_SURAH = booleanPreferencesKey("repeat_surah")
        val CONTINUE_SURAH = booleanPreferencesKey("continue_surah")
        val TRANSLATION_PACK = stringPreferencesKey("translation_pack")
        val TRANSLATION_PACKS = stringSetPreferencesKey("translation_packs")
        val TAFSIR_PACKS = stringSetPreferencesKey("tafsir_packs")
        val PENDING_PACKS = stringSetPreferencesKey("pending_packs")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        /**
         * The tafsir's master switch, which the packs replaced. Written by
         * no build since the switch was removed; read only to carry an
         * install that had it off across to no tafsir chosen, and written
         * true at that one migration (owner decision, 12.5).
         */
        val LEGACY_SHOW_TAFSIR = booleanPreferencesKey("show_tafsir")
        val WORD_BY_WORD = booleanPreferencesKey("word_by_word")
        val TAJWEED = booleanPreferencesKey("tajweed")
        val DAILY_AYAH = booleanPreferencesKey("daily_ayah")
        /** Whether the one-time reminder offer has been answered. */
        val REMINDER_ANSWERED = booleanPreferencesKey("reminder_answered")
        val WORD_HOLD_TAUGHT = booleanPreferencesKey("word_hold_taught")
        val DOOR_TAUGHT = booleanPreferencesKey("door_taught")
        /** The surah whose end the reader answered with Not now, 0 for none. */
        val REMINDER_DISMISSED_SURAH = intPreferencesKey("reminder_dismissed_surah")

        /** Written by builds before the picker took minutes; read, never written. */
        val DAILY_AYAH_HOUR = intPreferencesKey("daily_ayah_hour")
        val DAILY_AYAH_MINUTE = intPreferencesKey("daily_ayah_minute")
    }
}

