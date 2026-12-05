package io.github.muntasimulhaque.quran.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The house rule that a settled decision is dated by its version, so a
 * later reader can find it in `git log`.
 *
 * A tag is a parenthesized owner decision or owner report, and it must
 * carry the version it was settled in: `owner decision, 19.6`, or
 * `owner report, 22.1: the keyline audit`. A tag with no number names the
 * session that wrote it, and "this build" or "the consistency audit" names
 * nothing once that session has ended. The scan reads a tag across the
 * comment lines it wraps onto, because a tag that wraps must still be
 * dated (owner decision, 1.9).
 */
class DecisionTagTest {

    @Test
    fun `every owner decision and report names its version`() {
        val root = repositoryRoot()
        val undated = mutableListOf<String>()
        root.walkTopDown()
            .onEnter { directory -> directory.name !in SKIPPED_DIRECTORIES }
            .filter { file -> file.isFile && file.extension.lowercase() in TEXT_EXTENSIONS }
            .forEach { file ->
                val text = runCatching { file.readText() }.getOrNull() ?: return@forEach
                for (match in tag.findAll(text)) {
                    if (version.containsMatchIn(match.value)) continue
                    val line = text.substring(0, match.range.first).count { it == '\n' } + 1
                    val where = file.relativeTo(root).path.replace('\\', '/') + ":" + line
                    undated += where + " " + match.value.replace(Regex("\\s+"), " ")
                }
            }
        assertTrue(
            "an owner decision or report with no version: " + undated.joinToString("; "),
            undated.isEmpty(),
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

        val TEXT_EXTENSIONS = setOf(
            "kt", "kts", "md", "xml", "json", "yml", "yaml", "html", "css", "js", "toml",
            "py", "sh",
            "properties", "txt", "prof", "pro", "gradle", "gitignore", "gitattributes",
        )

        val tag = Regex("""\(\s*owner[\s*/#]+(?:decision|report)s?\b[^()]*?\)""")
        /**
         * The number right after the kind and its comma: `owner decision, 19.6`.
         * A version mentioned later in the prose does not date the tag, since
         * a decision can name the version it supersedes.
         */
        val version = Regex("""owner[\s*/#]+(?:decision|report)s?\s*,[\s*/#]+\d+\.\d+""")
    }
}
