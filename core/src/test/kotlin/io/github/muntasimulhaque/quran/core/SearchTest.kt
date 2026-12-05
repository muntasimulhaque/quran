package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {

    @Test
    fun `blank queries are refused`() {
        assertNull(Search.parse(""))
        assertNull(Search.parse("   "))
        assertNull(Search.parse("!!!"))
    }

    /**
     * Arabic has real one-letter words and Latin does not (owner decision,
     * 24.4). ق opens Surah Qaf and ن opens Al-Qalam; asking either as a prefix
     * would answer with most of the Book, so the field keeps the letter and the
     * expression asks for it exactly.
     */
    @Test
    fun `a one letter arabic query is a word and a one letter latin query is not`() {
        assertNull(Search.parse("a"))
        assertNull(Search.parse("q"))

        val qaf = Search.parse("ق")
        assertNotNull(qaf)
        assertEquals(listOf("ق"), qaf!!.terms)
        assertEquals("ق", Search.matchExpression(qaf.terms, legacy = true))
        assertEquals("ق", Search.matchExpression(qaf.terms, legacy = false))

        // A one-letter Latin term beside a longer one stays refused, and the
        // longer term still searches.
        assertEquals(listOf("mercy"), Search.parse("a mercy")!!.terms)
    }

    /**
     * The two tokenizer shapes the app speaks (owner decision, 24.4). A legacy
     * pack breaks on ASCII punctuation; a schema 2 pack breaks on Unicode
     * punctuation, and a Bangla danda is the case that made the difference
     * visible.
     */
    @Test
    fun `a schema two index breaks on unicode punctuation and a legacy one does not`() {
        val bangla = "রহমান। করুণাময়, কর্তা"
        assertEquals(listOf("রহমান।", "করুণাময়", "কর্তা"), Search.indexTokens(bangla, legacy = true))
        assertEquals(
            listOf("রহমান", "করুণাময়", "কর্তা"),
            Search.indexTokens(bangla, legacy = false),
        )
        // A combining mark stays inside its word in both shapes: it is not
        // punctuation, and splitting on it made a Bengali word unreachable
        // (owner report, 8.5).
        assertTrue(Search.indexTokens("সৃষ্টিকুল", legacy = false).single().startsWith("সৃষ্টি"))
    }

    @Test
    fun `a punctuated term is the same phrase in both tokenizer shapes`() {
        assertEquals(
            "\"god s\"",
            Search.matchExpression(listOf("god's"), legacy = false),
        )
        assertEquals(
            "\"god s\"",
            Search.matchExpression(listOf("god's"), legacy = true),
        )
    }

    @Test
    fun `arabic queries fold letter forms and drop marks`() {
        val query = Search.parse("الرَّحْمَٰنِ")!!
        assertTrue(query.arabic)
        assertEquals(listOf("الرحمن"), query.terms)
    }

    @Test
    fun `english queries fold diacritics and transliteration marks`() {
        assertEquals("allah", Search.normalizeEnglish("All\u0101h"))
        assertEquals("isa", Search.normalizeEnglish("\u02BF\u012As\u0101"))
        assertEquals("god's", Search.normalizeEnglish("God\u2019s"))
        assertEquals("musa", Search.normalizeEnglish("M\u016Bs\u0101"))
        assertEquals("a-b", Search.normalizeEnglish("a\u2013b"))
    }

    @Test
    fun `english queries lowercase and keep inner punctuation`() {
        val query = Search.parse("God's Mercy.")!!
        assertFalse(query.arabic)
        assertEquals(listOf("god's", "mercy"), query.terms)
    }

    @Test
    fun `multiple terms are kept in order and bounded`() {
        val query = Search.parse("one two three four five six seven eight")!!
        assertEquals(listOf("one", "two", "three", "four", "five", "six"), query.terms)
    }

    @Test
    fun `duplicate terms collapse`() {
        assertEquals(listOf("mercy"), Search.parse("mercy mercy")!!.terms)
    }

    @Test
    fun `a query with any arabic letter is arabic`() {
        assertTrue(Search.parse("Allah الرحمن")!!.arabic)
    }

    /**
     * The one fact the app spends work on: a query that is not Arabic carries
     * no Arabic letter, so it cannot match a row of a column that holds only
     * Arabic. The other half of that is the `search` gate in `tools`, which
     * audits the Quran's own indexed column for a Latin letter or a digit, and
     * this test is the half that lives in the query (owner report, 3.4).
     */
    @Test
    fun `a query that is not arabic carries no arabic letter`() {
        for (input in listOf("mercy", "hypocrites", "2:255", "God's Mercy.", "36")) {
            val query = Search.parse(input)!!
            assertFalse(
                "$input must not be read as arabic",
                query.arabic,
            )
            assertTrue(
                "$input must carry no arabic letter in its terms",
                query.terms.none { term -> term.codePoints().anyMatch(RichText::isArabic) },
            )
        }
    }

    @Test
    fun `wildcards in a term are escaped`() {
        assertEquals("%100\\%%", Search.pattern("100%"))
        assertEquals("%a\\_b%", Search.pattern("a_b"))
        assertEquals("%a\\\\b%", Search.pattern("a\\b"))
    }

    @Test
    fun `terms become the index's own token prefixes`() {
        assertEquals("mercy*", Search.matchExpression(listOf("mercy")))
        assertEquals(
            "mercy* AND lord*",
            Search.matchExpression(listOf("mercy", "lord")),
        )
        // A term with punctuation is the phrase of its own fragments, because
        // the index tokenizes on letters and digits and a quote would split
        // it: God's indexes as god and s, in that order.
        assertEquals("\"god s\"", Search.matchExpression(listOf("god's")))
        assertEquals("\"al kahf\"", Search.matchExpression(listOf("al-kahf")))
        assertNull(Search.matchExpression(emptyList()))
    }

    /**
     * A Bengali vowel sign is a combining mark, not a letter, and the index
     * keeps it inside its token. The query must meet it there: splitting on
     * the mark turned "প্রতিফল" into the phrase "পরত ফল", which could never
     * match the single token the index holds (owner report, 8.5). A
     * mark at a word's end must survive the edge trim too, or "কি" would be
     * cut to one letter and refused by [Search.MIN_TERM_LENGTH].
     */
    @Test
    fun `a combining mark stays inside its word`() {
        assertEquals(listOf("পরতিফল"), Search.parse("প্রতিফল")!!.terms)
        assertEquals("পরতিফল*", Search.matchExpression(listOf("পরতিফল")))
        assertEquals(listOf("কি"), Search.parse("কি")!!.terms)
    }

    @Test
    fun `references are read from every form a reader types`() {
        assertEquals(Search.Reference(2, 255), Search.reference("2:255"))
        assertEquals(Search.Reference(2, 255), Search.reference("2.255"))
        assertEquals(Search.Reference(2, 255), Search.reference("2 255"))
        assertEquals(Search.Reference(2, 255), Search.reference("surah 2:255"))
        assertEquals(Search.Reference(2, 255), Search.reference("Sura 2 255"))
        assertEquals(Search.Reference(36, null), Search.reference("36"))
        assertEquals(Search.Reference(36, null), Search.reference("surah 36"))
        assertEquals(Search.Reference(1, 1), Search.reference("\u0661:\u0661"))
        assertEquals(Search.Reference(2, 7), Search.reference("২:৭"))
        assertEquals(Search.Reference(2, 7), Search.reference("সূরা ২:৭"))
        assertNull(Search.reference("115"))
        assertNull(Search.reference("mercy"))
        assertNull(Search.reference("255"))
        assertNull(Search.reference("2:"))
    }

    @Test
    fun `a surah named in words is read with its ayah`() {
        assertEquals(Search.NameReference("baqara", 255), Search.nameReference("baqara 255"))
        assertEquals(Search.NameReference("al kahf", 10), Search.nameReference("al kahf 10"))
        assertEquals(Search.NameReference("yasin", 5), Search.nameReference("surah yasin 5"))
        assertEquals(
            Search.NameReference("\u0627\u0644\u0646\u0648\u0631", 24),
            Search.nameReference("\u0627\u0644\u0646\u0648\u0631 \u0662\u0664"),
        )
        // The Bangla name and its own digits, and an Arabic short name.
        assertEquals(Search.NameReference("বাকারা", 7), Search.nameReference("বাকারা ৭"))
        assertEquals(Search.NameReference("বাকারা", 7), Search.nameReference("বাকারা 7"))
        assertEquals(Search.NameReference("بقرة", 7), Search.nameReference("بقرة 7"))
        assertNull(Search.nameReference("2 255"))
        assertNull(Search.nameReference("255"))
        assertNull(Search.nameReference("kahf"))
        assertNull(Search.nameReference("kahf 0"))
        // The words before the number are only text here; the content decides
        // whether they name a surah.
        assertEquals(Search.NameReference("mercy", 2), Search.nameReference("mercy 2"))
    }

    @Test
    fun `a surah name matches through its articles and punctuation`() {
        assertEquals("albaqarah", Search.nameKey("Al-Baqarah"))
        assertEquals("annas", Search.nameKey("An Nas"))
        assertTrue(Search.surahNameForms("Al-Baqarah").containsAll(listOf("albaqarah", "baqarah")))
        assertTrue(Search.surahNameForms("An-Nas").contains("nas"))
        assertTrue(Search.surahNameForms("Ar-Rahman").contains("rahman"))
        assertTrue(Search.surahNameForms("Ya-Sin").contains("yasin"))
        assertTrue(Search.surahNameForms("Al-'Alaq").contains("alaq"))
        // The Bengali vowel signs stay in the key: they are what tells
        // আন-নিসা from আন-নাস and আল-ফাতিহা from আল-ফাতহ.
        assertTrue(Search.surahNameForms("আল-বাকারা").contains("বাকারা"))
        assertNotEquals(Search.nameKey("আন-নিসা"), Search.nameKey("আন-নাস"))
        assertNotEquals(Search.nameKey("আল-ফাতিহা"), Search.nameKey("আল-ফাতহ"))
    }

    @Test
    fun `a query also searches the older folded hamza seat`() {
        assertTrue(Search.expandedTerms(listOf("شيا")).contains("شييا"))
        assertTrue(Search.expandedTerms(listOf("مسولا")).contains("مسوولا"))
        assertTrue(Search.expandedTerms(listOf("انبوني")).contains("انبيوني"))
        assertTrue(Search.expandedTerms(listOf("صلي")).contains("ﷺ"))
        val expression = requireNotNull(Search.matchExpression(listOf("شيا")))
        assertTrue(expression.contains("شيا*"))
        assertTrue(expression.contains("شييا*"))
    }

    @Test
    fun `arabic matches ignore diacritics and letter forms`() {
        val text = "\u0671\u0644\u0631\u0651\u064e\u062d\u0652\u0645\u064e\u0670\u0646\u0650 \u0671\u0644\u0631\u0651\u064e\u062d\u0650\u064a\u0645\u0650"
        val ranges = Search.matchRanges(text, listOf("\u0627\u0644\u0631\u062d\u0645\u0646"), arabic = true)
        assertEquals(1, ranges.size)
        assertEquals(0, ranges.first().first)
    }

    @Test
    fun `the index shape drops the page's signs`() {
        assertEquals("قل", Search.normalizeForIndex("\u06DEقُلۡ"))
        assertEquals("يسجدون", Search.normalizeForIndex("يَسۡجُدُونَ ۩"))
    }

    @Test
    fun `an arabic match steps over the page's signs`() {
        // The rub el hizb is glued to the word, so the highlight must begin
        // on the word's own alef and not on the sign.
        val text = "\u06DEقُلۡ أَعُوذُ"
        val ranges = Search.matchRanges(text, listOf("قل"), arabic = true)
        assertEquals(1, ranges.size)
        assertEquals(1, ranges.first().first)
        assertEquals("قُلۡ", text.substring(ranges.first().first, ranges.first().last + 1))
    }

    @Test
    fun `english matches ignore transliteration marks`() {
        val text = "In the name of All\u0101h, the Entirely Merciful"
        val ranges = Search.matchRanges(text, listOf("allah"), arabic = false)
        assertEquals(1, ranges.size)
        assertEquals("All\u0101h", text.substring(ranges.first().first, ranges.first().last + 1))
    }

    @Test
    fun `match ranges cover whole visible words and merge`() {
        val text = "mercy, mercy and mercy"
        val ranges = Search.matchRanges(text, listOf("mercy"), arabic = false)
        assertEquals(3, ranges.size)
        assertEquals("mercy", text.substring(ranges[1].first, ranges[1].last + 1))
    }

    @Test
    fun `an excerpt centers the match and rebases the ranges`() {
        val text = "a ".repeat(400) + "needle" + " b".repeat(400)
        val (excerpt, ranges) = Search.excerpt(text, listOf("needle"), arabic = false, window = 60)
        assertTrue(excerpt.contains("needle"))
        assertEquals(1, ranges.size)
        assertEquals("needle", excerpt.substring(ranges.first().first, ranges.first().last + 1))
        assertTrue(excerpt.length < 200)
    }

    @Test
    fun `a latin excerpt stops at a quotation`() {
        // Vocalized, as the sources carry it: the harakat must not break the run.
        val quote = "بِسْمِ اللَّهِ"
        val text = "a ".repeat(30) + " needle " + quote + " " + "b ".repeat(300)
        val (excerpt, ranges) = Search.excerpt(text, listOf("needle"), arabic = false, window = 60)
        assertTrue(excerpt.contains("needle"))
        assertTrue(ranges.isNotEmpty())
        assertTrue(
            "no quotation in a latin excerpt: $excerpt",
            excerpt.codePoints().toArray().none { RichText.isArabic(it) },
        )
    }
    @Test
    fun `a latin excerpt stops at a quotation between two matches`() {
        val quote = "الكتاب"
        val text = "needle " + "a ".repeat(80) + quote + " " + "b ".repeat(300) + " needle"
        val (excerpt, _) = Search.excerpt(text, listOf("needle"), arabic = false, window = 60)
        assertTrue(excerpt.contains("needle"))
        assertTrue(
            "no quotation in a latin excerpt: $excerpt",
            excerpt.codePoints().toArray().none { RichText.isArabic(it) },
        )
    }
    @Test
    fun `the index shape answers both scripts`() {
        assertEquals("\u0628\u0633\u0645 \u0627\u0644\u0644\u0647", Search.normalizeForIndex("\u0628\u0650\u0633\u0652\u0645\u0650 \u0671\u0644\u0644\u0651\u064e\u0647\u0650"))
        assertEquals("allah", Search.normalizeForIndex("All\u0101h"))
        assertEquals("allah", Search.normalizeForIndex("Allah"))
    }

    @Test
    fun `an excerpt never starts or ends inside a word`() {
        val text = (1..80).joinToString(" ") { "before$it" } +
            " needle " +
            (1..80).joinToString(" ") { "after$it" }
        val (excerpt, ranges) = Search.excerpt(text, listOf("needle"), arabic = false, window = 20)
        assertTrue("the window must be a window", excerpt.length < text.length)
        assertEquals(1, ranges.size)
        assertEquals("needle", excerpt.substring(ranges.first().first, ranges.first().last + 1))
        val body = excerpt.removePrefix("… ").removeSuffix(" …")
        val firstWord = body.substringBefore(' ')
        val lastWord = body.substringAfterLast(' ')
        assertTrue("the window starts mid-word: $firstWord", firstWord.matches(Regex("before\\d+")))
        assertTrue("the window ends mid-word: $lastWord", lastWord.matches(Regex("after\\d+")))
    }

    /**
     * A tafsir is stored as a small HTML subset for its own panels to parse,
     * and a search result has no parser behind it. The excerpt therefore comes
     * from the readable form, or the reader is shown `</p><h2>` inside a
     * sentence. The highlight is computed on that same form, so it still lands
     * on the words the reader can see.
     */
    @Test
    fun `a tafsir excerpt is readable prose and its highlight still lands`() {
        val passage = "<h2>The Meaning of Al-Fatihah</h2>" +
            "<p>This Surah is called Al-Fatihah because of its subject matter, and " +
            "the <strong>mercy</strong> of Allah is mentioned in it more than once.</p>"
        val (excerpt, ranges) = Search.excerpt(passage, listOf("mercy"), arabic = false, window = 20)
        assertFalse("the excerpt must carry no markup: $excerpt", excerpt.contains('<'))
        assertTrue("the excerpt must carry the match: $excerpt", excerpt.contains("mercy"))
        assertEquals(1, ranges.size)
        assertEquals("mercy", excerpt.substring(ranges.first().first, ranges.first().last + 1))
        assertTrue(
            "a removed tag must not weld two words together: $excerpt",
            !excerpt.contains("subject matter,and"),
        )
    }

    @Test
    fun `a translation excerpt drops footnote markers instead of showing them`() {
        val (excerpt, ranges) = Search.excerpt(
            "In the name of Allah,[2] the Entirely Merciful, the Especially Merciful.[3]",
            listOf("merciful"),
            arabic = false,
            window = 5,
        )
        assertFalse("a marker must not reach the reader: $excerpt", excerpt.contains("[2]"))
        assertEquals("Merciful", excerpt.substring(ranges.first().first, ranges.first().last + 1))
    }

    @Test
    fun `the recall shape removes the long vowels and the hamza seat`() {
        assertEquals("لصله", Search.skeletonForIndex("الصلاة"))
        assertEquals("لقرن", Search.skeletonForIndex("القرآن"))
        assertEquals("لشطن", Search.skeletonForIndex("الشيطان"))
        assertEquals("برهم", Search.skeletonForIndex("إبراهيم"))
    }

    @Test
    fun `the recall expression is one prefix per term and refuses a one-letter shape`() {
        assertEquals("لصله*", Search.skeletonExpression(listOf("الصلاه")))
        assertEquals("لصله* AND لقرن*", Search.skeletonExpression(listOf("الصلاه", "القران")))
        assertNull(Search.skeletonExpression(listOf("في")))
    }

    @Test
    fun `an older QUL name still finds the surah it named`() {
        assertTrue("anbya" in Search.surahNameAliases(21))
        assertTrue("mujadila" in Search.surahNameAliases(58))
        assertTrue("saf" in Search.surahNameAliases(61))
        assertTrue(Search.surahNameAliases(1).isEmpty())
    }

    @Test
    fun `a quoted span keeps its words together`() {
        val query = Search.parse("\"night of decree\"")!!
        assertEquals(listOf("night", "of", "decree"), query.terms)
        assertEquals(listOf(listOf("night", "of", "decree")), query.phrases)
        assertEquals(
            "\"night of decree\"",
            Search.matchExpression(query.terms, query.phrases),
        )
    }

    @Test
    fun `curly quotes read as straight ones`() {
        val query = Search.parse("\u201Cnight of decree\u201D")!!
        assertEquals(listOf(listOf("night", "of", "decree")), query.phrases)
        assertEquals(listOf("night", "of", "decree"), query.terms)
    }

    @Test
    fun `an unclosed quote is not a phrase`() {
        val query = Search.parse("\"night of decree")!!
        assertTrue(query.phrases.isEmpty())
        assertEquals(listOf("night", "of", "decree"), query.terms)
    }

    @Test
    fun `one quoted word is the search it always was`() {
        val query = Search.parse("\"mercy\"")!!
        assertTrue(query.phrases.isEmpty())
        assertEquals(listOf("mercy"), query.terms)
    }

    @Test
    fun `a phrase is one adjacent expression with no prefixes`() {
        assertEquals(
            "\"night of decree\"",
            Search.matchExpression(emptyList(), listOf(listOf("night", "of", "decree"))),
        )
        // The words a phrase already requires are not asked a second time as
        // prefixes beside it; the terms outside it still are.
        assertEquals(
            "\"night of decree\" AND power*",
            Search.matchExpression(
                listOf("night", "of", "decree", "power"),
                listOf(listOf("night", "of", "decree")),
            ),
        )
    }

    @Test
    fun `juz is read in every form a reader types`() {
        assertEquals(30, Search.juzReference("juz 30"))
        assertEquals(30, Search.juzReference("Juz 30"))
        assertEquals(1, Search.juzReference("para 1"))
        assertEquals(30, Search.juzReference("\u09AA\u09BE\u09B0\u09BE \u09E9\u09E6"))
        assertEquals(1, Search.juzReference("\u062C\u0632\u0621 1"))
        assertEquals(1, Search.juzReference("\u0627\u0644\u062C\u0632\u0621 1"))
        // A bare number is a surah, and it stays one.
        assertNull(Search.juzReference("30"))
        assertNull(Search.juzReference("surah 30"))
        assertNull(Search.juzReference("juz"))
        assertNull(Search.juzReference("juz thirty"))
    }

    @Test
    fun `a juz past thirty is not one`() {
        assertNull(Search.juzReference("juz 31"))
        assertNull(Search.juzReference("juz 0"))
    }

    @Test
    fun `a surah past the book is named`() {
        assertEquals(115, Search.referenceBeyondBook("115"))
        assertEquals(999, Search.referenceBeyondBook("999:1"))
        assertEquals(999, Search.referenceBeyondBook("surah 999"))
        assertNull(Search.referenceBeyondBook("2:255"))
        assertNull(Search.referenceBeyondBook("mercy"))
    }

    @Test
    fun `a valid reference is not a problem`() {
        assertNull(Search.referenceBeyondBook("1"))
        assertNull(Search.referenceBeyondBook("114:6"))
        assertNull(Search.referenceBeyondBook(" kahf 10"))
    }

    /**
     * The reference grammar reads the raw input, so a reader who quoted a place
     * asked for its words and not for the place. That is what makes the rule
     * safe: no quoted query can land the reading on an ayah the reader did not
     * ask to see.
     */
    @Test
    fun `a quoted reference is not a place`() {
        assertNull(Search.reference("\"2:255\""))
        assertNull(Search.reference("\u201C2:255\u201D"))
        assertNull(Search.juzReference("\"juz 30\""))
    }

    @Test
    fun `a punctuated term is a phrase of its own and not one token`() {
        assertFalse(Search.isSingleToken("god's"))
        assertFalse(Search.isSingleToken("al-kahf"))
        assertTrue(Search.isSingleToken("mercy"))
        assertTrue(Search.isSingleToken("\u09AA\u09B0\u09A4\u09BF\u09AB\u09B2"))
    }

    @Test
    fun `the index's own tokens carry no punctuation`() {
        assertEquals(listOf("Muhammad", "mercy"), Search.indexTokens("[Muhammad], mercy."))
        // A tokenizer is not a normalizer: the caller hands it an already
        // folded column, so the case it was given is the case it keeps.
        assertEquals(listOf("God", "s"), Search.indexTokens("God's"))
        assertEquals(listOf("al", "baqarah"), Search.indexTokens("al-baqarah"))
        // A Bengali vowel sign is not an ASCII break and stays inside its word.
        assertEquals(listOf("\u0995\u09BF"), Search.indexTokens("\u0995\u09BF"))
        assertTrue(Search.indexTokens("  ").isEmpty())
    }

    @Test
    fun `qualifier words never name a surah`() {
        assertTrue(Search.isNameQualifier("surah"))
        assertTrue(Search.isNameQualifier("sura"))
        assertTrue(Search.isNameQualifier("surat"))
        assertTrue(Search.isNameQualifier("\u09B8\u09C2\u09B0\u09BE"))
        assertTrue(Search.isNameQualifier("\u0633\u0648\u0631\u0629"))
        assertFalse(Search.isNameQualifier("baqarah"))
        assertFalse(Search.isNameQualifier("kahf"))
    }

    @Test
    fun `a word matches a term by its folded text and by its recall shape`() {
        val word = "\u0643\u0650\u062A\u064E\u0627\u0628\u064C"
        assertTrue(Search.wordMatches(word, listOf("\u0643\u062A\u0627\u0628"), skeleton = false))
        assertTrue(Search.wordMatches(word, listOf(Search.normalizeForIndex(word)), skeleton = false))
        assertFalse(Search.wordMatches(word, listOf("\u0639\u0644\u0645"), skeleton = false))
        // The recall shape a page folds words in is built from the parsed
        // query's own terms, exactly as `hydrate` builds it.
        val query = Search.parse("\u0627\u0644\u0635\u0644\u0627\u0629") ?: error("the sample query did not parse")
        val recall = Search.skeletonTerms(query.terms)
        assertTrue(Search.wordMatches("\u0627\u0644\u0635\u064E\u0651\u0644\u064E\u0627\u0629\u064E", recall, skeleton = true))
    }
}
