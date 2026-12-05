package io.github.muntasimulhaque.quran

import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.io.File

/**
 * The three Latin faces ship as subsets, so a subset must draw every letter
 * the interface and the English content can ask for. The fixed list is the
 * measured repertoire of the English strings, the Saheeh translation and its
 * footnotes, the English Ibn Kathir, the English word meanings, the surah
 * introductions, the surah names, and the roots' Latin: every non-ASCII
 * Latin letter and punctuation mark they use. The strings of every module
 * are read again at test time, so a new letter in the interface fails here
 * before it ships. Arabic is not asked of these faces: Kitab and the Hafs
 * face draw it (owner decision, 2.0).
 */
class FontSubsetCoverageTest {

    @Test
    fun `the three latin subsets draw every letter the interface and the english content can ask for`() {
        val repository = File(System.getProperty("user.dir") ?: ".").parentFile
        assertTrue("the repository root was not found", repository != null && repository.isDirectory)
        val root = repository ?: return
        val fonts = listOf("inter_variable", "literata_variable", "literata_italic_variable").associateWith { name ->
            val file = File(root, "content-assets/src/main/res/font/$name.ttf")
            assertTrue("the subset $name is missing at ${file.path}", file.isFile)
            Font.createFont(Font.TRUETYPE_FONT, file)
        }
        val asked = (required + stringCodepoints(root)).distinct()
        val missing = mutableListOf<String>()
        for (codepoint in asked) {
            for ((name, font) in fonts) {
                if (!font.canDisplay(codepoint)) {
                    missing += "$name U+${Integer.toHexString(codepoint).uppercase()}"
                }
            }
        }
        assertTrue("a subset cannot draw: ${missing.take(24).joinToString(" ")}", missing.isEmpty())
    }

    /** Every codepoint above ASCII in the default-locale XML of every module. */
    private fun stringCodepoints(root: File): List<Int> {
        val tag = Regex("<[^>]*>")
        val out = sortedSetOf<Int>()
        val modules = root.listFiles() ?: emptyArray()
        for (module in modules) {
            if (!module.isDirectory) continue
            val values = File(module, "src/main/res/values")
            if (!values.isDirectory) continue
            val files = values.listFiles() ?: emptyArray()
            for (file in files) {
                if (!file.isFile || !file.name.endsWith(".xml")) continue
                val text = tag.replace(file.readText(), "")
                for (codepoint in text.codePoints()) {
                    if (codepoint <= 0x7E) continue
                    if (isArabic(codepoint)) continue
                    if (Character.getType(codepoint) == Character.FORMAT.toInt()) continue
                    out += codepoint
                }
            }
        }
        return out.toList()
    }

    private fun isArabic(codepoint: Int): Boolean =
        codepoint in 0x0600..0x06FF || codepoint in 0x0750..0x077F || codepoint in 0x08A0..0x08FF ||
            codepoint in 0xFB50..0xFDFF || codepoint in 0xFE70..0xFEFF

    /**
     * The non-ASCII Latin letters and marks the English content uses, by
     * codepoint: nbsp, guillemets, middle dot, a with acute and circumflex,
     * the macron and breve vowels, cedilla and comma-below s and t, the
     * modifiers ayn and hamza, the dot-below and dot-above letters of the
     * transliteration, the en dash, the curly quotes, and the ellipsis.
     */
    private val required = listOf(
        0x00A0, 0x00AB, 0x00B7, 0x00BB, 0x00E1, 0x00E2,
        0x0100, 0x0101, 0x0124, 0x0125, 0x012A, 0x012B, 0x015E, 0x015F, 0x0162, 0x0163, 0x016B,
        0x02BE, 0x02BF,
        0x1E0C, 0x1E0D, 0x1E24, 0x1E25, 0x1E62, 0x1E63, 0x1E6C, 0x1E6D, 0x1E92, 0x1E93,
        0x2013, 0x2018, 0x2019, 0x201C, 0x201D, 0x2026,
    )
}
