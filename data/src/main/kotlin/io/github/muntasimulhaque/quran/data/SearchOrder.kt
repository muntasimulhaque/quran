package io.github.muntasimulhaque.quran.data

/**
 * The order a search result list is read in: the kinds run from the verse
 * outward, and each kind keeps the Book's own order inside itself.
 *
 * 1. A matched surah name (they named a surah).
 * 2. A typed reference (the reader named an exact place).
 * 3. Ayahs whose **Arabic text** matched.
 * 4. Ayahs whose **translation** matched.
 * 5. Ayahs whose **word meaning** matched.
 * 6. **Tafsir** passages, which are a comment about a verse rather than the
 *    verse.
 *
 * Before this, one Quran-order list mixed the kinds: a translation match for
 * 2:2 sat above an Arabic match for 2:255. The Book's own order is still kept,
 * it just no longer mixes what kind of thing a reader found (owner decision,
 * 28). A surah name leads a typed reference (owner decision): a bare number
 * is the only query that yields both, and the surah card is the better landing
 * there than an arbitrary first ayah.
 *
 * An ayah that matched in more than one source ranks by its strongest one and
 * still draws every source it matched, so a row never loses material.
 *
 * **A plan, then a page** (owner decision, 24.4). The order is built once,
 * over lightweight keys, and only the keys of the page the reader is holding
 * are hydrated. A query that matched five thousand ayahs builds five thousand
 * keys, a few hundred kilobytes, and reads the text of forty. The plan is also
 * the honest count: a row is one key, so an ayah three sources matched is one
 * row and is counted once.
 */
sealed interface SearchPlanKey {

    /** A surah the reader named, which leads the answer. */
    data class Surah(val number: Int) : SearchPlanKey

    /** A place the reader typed: an ayah, and the juz when one was named. */
    data class Reference(val ayah: Int, val juz: Int? = null) : SearchPlanKey

    /**
     * One ayah, ranked by the strongest source that matched it, with the other
     * sources that also found it. The flags are what a page needs to know
     * before it reads anything: whether a meaning and a note are evidence of
     * *this* row, rather than something a query would have to guess again.
     */
    data class Ayah(
        val number: Int,
        val kind: Int,
        val meaning: Boolean = false,
        val note: Boolean = false,
    ) : SearchPlanKey

    /** One tafsir passage, and the first ayah it opens on. */
    data class Tafsir(
        val pack: String,
        val surah: Int,
        val fromAyah: Int,
        val toAyah: Int,
        val ayah: Int,
    ) : SearchPlanKey
}

/**
 * The whole ordered answer as keys, and the rows each source contributes.
 *
 * [counts] is the number of rows, not the number of raw matches: one ayah that
 * matched the Arabic and a translation is one row, and the count gives it to
 * the group it sorts in.
 */
class SearchPlan(
    val keys: List<SearchPlanKey>,
    val counts: SearchCounts,
)

/**
 * One ayah a source matched, with the rank that source gives it and the
 * sources beyond the strongest one that also found it.
 *
 * A row draws every source it matched, so the key carries them: an ayah whose
 * translation matched and whose own meaning the reader's word list also
 * matched is one row ranked as a translation, and the row still says both
 * things (owner decision, 24.4).
 */
data class AyahKey(
    val number: Int,
    val kind: Int,
    val meaning: Boolean = false,
    val note: Boolean = false,
)

/** One tafsir passage a source matched, named by its own pack and verses. */
data class TafsirKey(val pack: String, val surah: Int, val fromAyah: Int, val toAyah: Int)

/**
 * Builds the ordered plan from the sources' own keys.
 *
 * [firstAyahOf] answers which running ayah number a passage opens on, because
 * a passage names its place as surah and ayah while the reading numbers its
 * ayahs from one to 6,236. A passage whose place cannot be resolved is
 * dropped rather than shown with no verse behind it.
 */
fun searchPlan(
    leading: List<SearchPlanKey>,
    ayahs: List<AyahKey>,
    tafsir: List<TafsirKey>,
    firstAyahOf: (surah: Int, ayah: Int) -> Int?,
): SearchPlan {
    val keys = ArrayList<SearchPlanKey>(leading.size + ayahs.size + tafsir.size)
    keys += leading

    // One ayah, one row, ranked by its strongest source.
    val byAyah = LinkedHashMap<Int, Int>(ayahs.size * 2)
    for (key in ayahs) {
        val current = byAyah[key.number]
        byAyah[key.number] = if (current == null) key.kind else minOf(current, key.kind)
    }
    // The Book's own order inside each kind, which is the order a reader has
    // always read: a group is a run of the Book, not the order a source
    // happened to hand its rows back in (owner decision, 24.4).
    val flags = ayahs.associateBy { it.number }
    val byKind = byAyah.entries
        .sortedWith(compareBy({ it.value }, { it.key }))
    for (entry in byKind) {
        val key = flags[entry.key]
        keys += SearchPlanKey.Ayah(
            number = entry.key,
            kind = entry.value,
            meaning = key?.meaning == true,
            note = key?.note == true,
        )
    }

    val seen = HashSet<String>(tafsir.size * 2)
    val passages = ArrayList<SearchPlanKey.Tafsir>(tafsir.size)
    for (entry in tafsir) {
        val id = "${entry.pack}|${entry.surah}|${entry.fromAyah}|${entry.toAyah}"
        if (!seen.add(id)) continue
        val ayah = firstAyahOf(entry.surah, entry.fromAyah) ?: continue
        passages += SearchPlanKey.Tafsir(
            pack = entry.pack,
            surah = entry.surah,
            fromAyah = entry.fromAyah,
            toAyah = entry.toAyah,
            ayah = ayah,
        )
    }
    keys += passages.sortedWith(compareBy({ it.surah }, { it.fromAyah }, { it.pack }))

    // A row whose only evidence is the reader's own note is counted as a note,
    // and one that also matched a meaning is counted as a meaning: the counts
    // are rows, and a row belongs to the group it sorts in (owner decision,
    // 24.4).
    val noteRows = ayahs
        .filter { it.note && !it.meaning && it.kind == 2 }
        .map { it.number }
        .distinct()
        .size
    val counts = SearchCounts(
        arabic = byAyah.count { it.value == 0 },
        translation = byAyah.count { it.value == 1 },
        words = byAyah.count { it.value == 2 } - noteRows,
        tafsir = passages.size,
        surahs = leading.count { it is SearchPlanKey.Surah },
        notes = noteRows,
        reference = leading.count { it is SearchPlanKey.Reference },
    )
    return SearchPlan(keys, counts)
}

/**
 * The old shape of the order, kept for the tests that pin it and for a caller
 * that already holds whole rows.
 *
 * It maps rows back to keys, builds the same plan, and answers the requested
 * page. A row that matched several sources is hydrated once, in the group its
 * strongest source gives it, exactly as the plan says.
 */
fun orderSearchHits(
    leading: List<SearchHit>,
    ayahHits: List<SearchHit.AyahHit>,
    tafsirHits: List<SearchHit.TafsirHitResult>,
    limit: Int,
): Pair<List<SearchHit>, Boolean> {
    val leadingKeys = ArrayList<SearchPlanKey>(leading.size)
    val surahRows = HashMap<Int, SearchHit.SurahHit>(leading.size * 2)
    val referenceRows = HashMap<Int, SearchHit.ReferenceHit>(leading.size * 2)
    for (hit in leading) {
        when (hit) {
            is SearchHit.SurahHit -> {
                leadingKeys += SearchPlanKey.Surah(hit.surah.number)
                surahRows[hit.surah.number] = hit
            }
            is SearchHit.ReferenceHit -> {
                leadingKeys += SearchPlanKey.Reference(hit.ayah.number, hit.juz)
                referenceRows[hit.ayah.number] = hit
            }
            // An ayah or a tafsir row handed in as a leading row is not a
            // leading kind: the plan reads those from the sources that own
            // them, and a row that arrived here twice would be shown twice.
            is SearchHit.AyahHit, is SearchHit.TafsirHitResult -> Unit
        }
    }
    val ayahRows = LinkedHashMap<Int, SearchHit.AyahHit>(ayahHits.size * 2)
    for (hit in ayahHits) ayahRows.putIfAbsent(hit.ayah.number, hit)
    val tafsirRows = LinkedHashMap<String, SearchHit.TafsirHitResult>(tafsirHits.size * 2)
    for (hit in tafsirHits) {
        tafsirRows.putIfAbsent("${hit.pack}|${hit.surah}|${hit.fromAyah}|${hit.toAyah}", hit)
    }
    val plan = searchPlan(
        leading = leadingKeys,
        ayahs = ayahHits.map { AyahKey(it.ayah.number, searchKindOf(it)) },
        tafsir = tafsirHits.map { TafsirKey(it.pack, it.surah, it.fromAyah, it.toAyah) },
        firstAyahOf = { _, ayah -> ayah },
    )
    val page = plan.keys.take(limit)
    val hits = ArrayList<SearchHit>(page.size)
    for (key in page) {
        when (key) {
            is SearchPlanKey.Surah -> surahRows[key.number]?.let(hits::add)
            is SearchPlanKey.Reference -> referenceRows[key.ayah]?.let(hits::add)
            is SearchPlanKey.Ayah -> ayahRows[key.number]?.let(hits::add)
            is SearchPlanKey.Tafsir ->
                tafsirRows["${key.pack}|${key.surah}|${key.fromAyah}|${key.toAyah}"]?.let(hits::add)
        }
    }
    return hits to (plan.keys.size > limit)
}

/**
 * The Arabic text itself ranks first, the translation next, then the word
 * meanings. The number is the rank a plan orders by.
 */
internal fun searchKindOf(hit: SearchHit.AyahHit): Int = when {
    hit.arabicMatchedWords.isNotEmpty() -> 0
    hit.translation != null -> 1
    else -> 2
}
