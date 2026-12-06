package io.github.muntasimulhaque.quran.tools

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Manifest(
    val contentVersion: String,
    val datasets: List<Dataset>,
)

@Serializable
data class Dataset(
    val id: String,
    val name: String,
    val source: String,
    val url: String,
    val format: String,
    val license: String,
    /**
     * The license in Bangla, for the About page a Bangla reader reads. Null
     * when the dataset has no Bangla line, and the app then shows the English
     * one, so a pack can never lose its license by not being translated
     * (owner decision, 8.8).
     */
    val licenseBn: String? = null,
    val credit: String,
    @SerialName("usedFor") val usedFor: String,
    /**
     * The one presentation transform this build applies to the source's
     * words, when it applies one: the introductions expand `v.` and `vv.` to
     * `verse` and `verses` and drop a reference the reading cannot open. Null
     * when a dataset is drawn as the source wrote it. It lives here so the
     * manifest and the build tell one story about a dataset's provenance
     * (owner decision, 23.5).
     */
    val presentation: String? = null,
    val path: String,
    val bytes: Long,
    val sha256: String,
    /**
     * The fingerprint of the file this one was cut from, when the dataset is a
     * derivation the build does not repeat: the three Latin faces are subsets,
     * and this is the SHA-256 of the untrimmed file they replaced, so a later
     * reader can prove which file was cut and re-derive the subset from it
     * (owner decision, 2.0). Null for a dataset that is shipped as it arrived.
     */
    @SerialName("upstreamSha256") val upstreamSha256: String? = null,
    val assetUrl: String? = null,
    /** Listed so the reader knows what to download; not required by the build yet. */
    val pending: Boolean = false,
)

private val json = Json { ignoreUnknownKeys = true }

fun loadManifest(root: File): Manifest =
    json.decodeFromString(File(root, "content/manifest.json").readText())
