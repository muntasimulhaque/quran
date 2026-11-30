package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * No regex in the app may name a Unicode script property.
 *
 * Android 7.0's regex engine refuses the Arabic script property with a
 * pattern error. The search excerpt built its quotation pattern while `Search`
 * initialized, so the error took the object's initialization down and search
 * threw on Android 7 the moment its sheet opened. The excerpt reads code
 * points through [RichText.isArabic] now (owner report, 24.6), and the rule is
 * read off the general category instead, so this gate keeps a script property
 * from returning.
 */
class NoScriptPropertyTest {

    @Test
    fun noPatternNamesAUnicodeScript() {
        val root = repositoryRoot()
        val offenders = mutableListOf<String>()
        root.walkTopDown()
            .onEnter { directory -> directory.name !in SKIPPED_DIRECTORIES }
            .filter { file -> file.isFile && file.extension.lowercase() in SOURCE_EXTENSIONS }
            .forEach { file ->
                val text = runCatching { file.readText() }.getOrNull() ?: return@forEach
                if (SCRIPT_PROPERTY.containsMatchIn(text)) {
                    offenders += file.relativeTo(root).path
                }
            }
        assertTrue(
            "a regex names a Unicode script property in: " + offenders.joinToString(", "),
            offenders.isEmpty(),
        )
    }

    /** The module this test runs in sits one level under the repository root. */
    private fun repositoryRoot(): File {
        val working = File(System.getProperty("user.dir") ?: ".")
        val root = if (working.name == "core") working.parentFile ?: working else working
        assertTrue("the repository root was not found from $working", root.isDirectory)
        return root
    }

    private companion object {
        /**
         * A script property as Java regexes spell it: a p or P class whose
         * name begins with "Is" and continues with a script's name, and the
         * negated form.
         */
        val SCRIPT_PROPERTY = Regex("""\\[pP]\{[Ii]s[A-Z][A-Za-z]*\}""")

        val SKIPPED_DIRECTORIES = setOf(
            ".git",
            ".gradle",
            ".kotlin",
            "build",
            "node_modules",
            "raw",
            "work",
            "packs",
            "screenshots",
        )

        val SOURCE_EXTENSIONS = setOf("kt", "kts", "java")
    }
}
