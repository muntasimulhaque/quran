package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The startup window's colors are the theme's colors.
 *
 * `app/src/main/res/values/colors.xml` is read by the platform before any
 * Kotlin runs, so it cannot read the Compose palette and mirrors five of its
 * tones by hand: the page, the night page, the accent, the night gold, and
 * the ink. A mirror nobody checks is a flash of the wrong color at launch
 * waiting to happen, so this reads each hex out of `Color.kt` and holds the
 * two files together (owner decision, 1.9).
 */
class ColorsMirrorTest {

    @Test
    fun `the startup window wears the theme's own tones`() {
        val root = repositoryRoot()
        val colorKt = root.resolve("ui-kit/src/main/kotlin/io/github/muntasimulhaque/quran/ui/theme/Color.kt").readText()
        val colorsXml = root.resolve("app/src/main/res/values/colors.xml").readText()
        val mirrors = mapOf(
            "paper" to "PaperBackground",
            "night" to "NightBackground",
            "lapis" to "Lapis",
            "night_gold" to "NightGold",
            "icon_ink" to "PaperInk",
        )
        val drift = mutableListOf<String>()
        for ((xmlName, kotlinName) in mirrors) {
            val xml = Regex("""<color name="$xmlName">#([0-9A-Fa-f]{6,8})</color>""")
                .find(colorsXml)?.groupValues?.get(1)?.uppercase()
            val kotlin = Regex("""val $kotlinName = Color\(0x([0-9A-Fa-f]{6,8})\)""")
                .find(colorKt)?.groupValues?.get(1)?.uppercase()
            if (xml == null || kotlin == null || !kotlin.endsWith(xml)) {
                drift += "$xmlName=#$xml against $kotlinName=0x$kotlin"
            }
        }
        assertTrue("the startup window and the theme disagree: " + drift.joinToString(", "), drift.isEmpty())
    }

    /** The module this test runs in sits one level under the repository root. */
    private fun repositoryRoot(): File {
        val working = File(System.getProperty("user.dir") ?: ".")
        val root = if (working.name == "core") working.parentFile ?: working else working
        assertTrue("the repository root was not found from $working", root.isDirectory)
        return root
    }
}
