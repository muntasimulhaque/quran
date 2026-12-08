import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// The upload keystore lives in the shared Google Play Signing Key folder in
// the owner's vault, outside every repository, so no credential can ever
// enter the tree. The folder has moved before, and each drive is tried
// against each layout it has worn rather than one path that a tidy-up turns
// into a silent unsigned build. When the file is absent (a fresh clone, CI),
// the release build degrades to unsigned instead of failing.
//
// A build can also point at a keystore properties file of its own with
// `-Pquran.keystore=<file>`. CI uses that to sign from repository secrets
// that exist only inside the runner, and the owner's machine uses the vault
// probe below when the folder is mounted.
val keystoreLayouts = listOf(
    "BSCPLC/DM (Development)/Personal Docs/Pers/My Apps/Google Play Signing Key/keystore.properties",
    "BSCPLC/DM (Development)/Personal Docs/Pers/Google Play Signing Key/keystore.properties",
)
val keystoreFile: java.io.File? = (project.findProperty("quran.keystore") as String?)
    ?.let { file(it) }
    ?.takeIf { it.isFile }
    ?: listOf("D:", "E:")
        .flatMap { drive -> keystoreLayouts.map { file("$drive/GDrive/$it") } }
        .firstOrNull { it.exists() }

val releaseKeystore = Properties()
if (keystoreFile != null) {
    releaseKeystore.load(keystoreFile.inputStream())
}

// The storeFile inside keystore.properties carries a drive letter that may not
// match this machine (the properties file and the keystore always sit together
// in the same folder). If the literal path does not exist, resolve the store
// file against the keystore.properties' own directory instead.
val keystoreStoreFile: java.io.File? = run {
    val kf = keystoreFile ?: return@run null
    val raw = releaseKeystore.getProperty("storeFile") ?: return@run null
    val literal = file(raw)
    if (literal.exists()) literal
    else {
        val name = raw.substringAfterLast('/').substringAfterLast('\\')
        file("${kf.parentFile.absolutePath}/$name")
    }
}
val canSignRelease = keystoreStoreFile != null &&
    releaseKeystore.containsKey("storePassword") &&
    releaseKeystore.containsKey("keyAlias") &&
    releaseKeystore.containsKey("keyPassword")

// The fonts are owned by :content-assets; this module generates the runtime
// assets (the text font, the core pack, the catalog, the recitation manifest,
// and the bundled Al-Fatiha audio) and wires them in.
//
// The packs a build carries are decided by its variant, not by a condition:
// the main assets hold the core pack, the shipped translations, the shipped
// reciter timings, and the catalog, and only the debug variant adds the rest,
// so a release bundle cannot contain them by accident.
val contentAssets = layout.buildDirectory.dir("generated/contentAssets")
val devPackAssets = layout.buildDirectory.dir("generated/devPackAssets")
val licenseAssets = layout.buildDirectory.dir("generated/licenseAssets")

// Captured at configuration time so the task's action never touches the
// project at execution time: the configuration cache forbids that.
val contentDir = rootProject.file("content")
val contentPacksDir = File(contentDir, "packs")
val contentBundledAudioDir = File(contentDir, "bundled/audio/recitation")
val contentBundledWordAudioDir = File(contentDir, "bundled/word-audio")
val contentWordAudioManifest = File(contentDir, "word-audio/manifest.json")
val contentFontsHafsDir = File(contentDir, "work/fonts-hafs")
val contentBuildReport = File(contentDir, "build-report.json")
val contentCatalogFile = File(contentDir, "catalog.json")
val contentRecitationManifest = File(contentDir, "recitation-manifest.json")

/**
 * Which development packs a build carries.
 *
 * A normal debug build carries every pack, so the whole app works with no
 * network while it is being developed. The screenshot CI build carries only
 * the packs its tests install: the app is 197 MB with every pack, and dexing
 * and installing that is most of the capture's runtime, while the tour opens
 * none of the rest. Set it with `-Pquran.devPacks=screenshot`.
 */
val leanDevPacks = (project.findProperty("quran.devPacks") as String?) == "screenshot"
val screenshotPacks = setOf(
    "translation-saheeh-en.db",
    "words-en.db",
    "tafsir-ibn-kathir-en.db",
    "tafsir-ibn-kathir-bn.db",
    "translation-al-bayan-bn.db",
    "words-bn.db",
    "word-root.db",
)

// The two translations every install carries. The first page is the Quran
// in the reader's language, offline, with no download and no language screen;
// the tafsir and the word lists stay downloads (owner decision, 15.5).
//
// The two reciter timing packs ride with them, so every voice is ready to
// be chosen offline; Al-Fatiha's audio rides in the default voice alone, so
// the first Play on 1:1 needs neither an offer nor a network in Husary's,
// and a reader who has chosen another voice meets the offer every other
// surah already makes (owner decision, 22.2, closing 20.0's extension of
// 15.8 to the voices after it).
val shippedPacks = setOf(
    "translation-saheeh-en.db",
    "translation-al-bayan-bn.db",
    "reciter-minshawi.db",
    "reciter-husary.db",
)

/**
 * The asset copy as a real task class rather than a script closure: the
 * configuration cache cannot serialize a closure owned by the build script,
 * and a cacheable task lets a cold CI runner restore the output (the core
 * pack) from the build cache instead of copying it again, which was about forty seconds of every capture leg.
 */
@CacheableTask
abstract class PrepareContentAssets : DefaultTask() {

    /** Whether only the screenshot tour's packs are carried. */
    @get:Input
    abstract val leanScreenshot: Property<Boolean>

    /** The packs a lean build carries. */
    @get:Input
    abstract val packNames: SetProperty<String>

    /** The translations and reciter timings every install carries. */
    @get:Input
    abstract val shippedPackNames: SetProperty<String>

    /** The Fatiha audio every reciter carries, copied to `recitation/`. */
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val bundledAudioDir: DirectoryProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val bundledWordAudioDir: DirectoryProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val wordAudioManifestFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val buildReportFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val catalogFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val recitationManifestFile: RegularFileProperty

    /**
     * The first and last voiced millisecond of every shipped file, written by
     * the content pipeline from the audio itself. The build fails without it:
     * a wash with no edges is the defect the table exists to remove.
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val audioEdgesFile: RegularFileProperty

    /**
     * The word starts the audio proved, written by `tools audio snaps`. The
     * file is optional: without it every ayah reads exactly as the pack cut
     * it, which is the old reading and never a broken one.
     */
    @get:Optional
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val wordSnapsFile: RegularFileProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val packsDir: DirectoryProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val fontsHafsDir: DirectoryProperty

    @get:OutputDirectory
    abstract val contentAssetsOut: DirectoryProperty

    @get:OutputDirectory
    abstract val devPackAssetsOut: DirectoryProperty

    private val officialHafsSha256 =
        "aa68bffce289b4c0ebac68e90502eb69e42356abcd1603cb2b8e99c2c723f145"

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    @TaskAction
    fun copyAssets() {
        val out = contentAssetsOut.get().asFile
        out.deleteRecursively()
        // The app ships the Quran text, the two translations, and the two
        // reciter timing packs, and nothing else: the core pack, the shipped
        // packs, and the catalog of what can be downloaded. The first page
        // needs no network, and the first Play on Al-Fatiha needs none either
        // in the default voice (owner decision, 15.8).
        val content = File(out, "content").apply { mkdirs() }
        File(packsDir.get().asFile, "core.db").copyTo(File(content, "core.db"), overwrite = true)
        catalogFile.get().asFile.copyTo(File(content, "catalog.json"), overwrite = true)
        val shippedOut = File(out, "packs").apply { mkdirs() }
        val shipped = shippedPackNames.get()
        for (name in shipped) {
            val source = File(packsDir.get().asFile, name)
            if (!source.isFile) {
                throw GradleException("the shipped pack $name is missing; run ./gradlew :tools:run --args=\"packs build\"")
            }
            source.copyTo(File(shippedOut, name), overwrite = true)
        }
        // The seven Al-Fatiha files of the default voice are read from the
        // app's own assets, under the one prefix RecitationStore already
        // searches. They are checked as a set here so a half-copied source
        // cannot ship a surah that only plays some of its ayahs.
        val bundledAudio = bundledAudioDir.get().asFile
        if (!bundledAudio.isDirectory) {
            throw GradleException("the bundled Al-Fatiha audio is missing; run ./gradlew :tools:run --args=\"audio bundle\"")
        }
        val bundledFiles = bundledAudio.walkTopDown().filter { it.isFile && it.extension == "mp3" }.toList()
        if (bundledFiles.size != 7) {
            throw GradleException("the bundled Al-Fatiha audio has ${bundledFiles.size} mp3 file(s), expected 7")
        }
        bundledAudio.copyRecursively(File(out, "recitation"), overwrite = true)
        // The word pronunciation pack: the manifest names one ZIP per surah,
        // and Al-Fatiha's own 29 files ride in the assets so the first page's
        // sheet has its speaker before any download.
        val wordAudioManifest = wordAudioManifestFile.get().asFile
        if (!wordAudioManifest.isFile) {
            throw GradleException(
                "the word pronunciation manifest is missing; run ./gradlew :tools:run --args=\"word-audio build\"",
            )
        }
        val bundledWordAudio = bundledWordAudioDir.get().asFile
        if (!bundledWordAudio.isDirectory) {
            throw GradleException(
                "the bundled Al-Fatiha words are missing; run ./gradlew :tools:run --args=\"word-audio build\"",
            )
        }
        val bundledWordFiles = bundledWordAudio.walkTopDown()
            .filter { it.isFile && it.extension == "opus" }
            .toList()
        if (bundledWordFiles.size != 29) {
            throw GradleException(
                "the bundled Al-Fatiha words have ${bundledWordFiles.size} opus file(s), expected 29",
            )
        }
        val wordAudioOut = File(out, "word-audio").apply { mkdirs() }
        wordAudioManifest.copyTo(File(wordAudioOut, "manifest.json"), overwrite = true)
        bundledWordAudio.copyRecursively(wordAudioOut, overwrite = true)
        // Development builds carry every pack, so the whole app works with no
        // network at all while it is being built and tested. They are written
        // to the debug variant's own asset directory, never to the main one.
        val devPacks = devPackAssetsOut.get().asFile
        devPacks.deleteRecursively()
        File(devPacks, "packs").mkdirs()
        val lean = leanScreenshot.get()
        val names = packNames.get()
        packsDir.get().asFile.listFiles { file -> file.name.endsWith(".db") }
            ?.filter { !lean || it.name in names }
            ?.filter { it.name !in shipped }
            ?.forEach { pack ->
                pack.copyTo(File(File(devPacks, "packs"), pack.name), overwrite = true)
            }
        // The one Arabic face: it sets the reading, so the words are one letterform.
        val textFont = fontsHafsDir.get().asFile.walkTopDown()
            .firstOrNull { it.isFile && it.name.endsWith(".ttf") }
            ?: throw GradleException("the text font is missing; run ./gradlew :tools:run --args=fetch")
        // The Complex permits the version used, not a modified one. The
        // manifest records the official 2.2 hash; this gate keeps the
        // shipped file identical to it (owner decision, 1.6).
        val textFontHash = sha256(textFont)
        if (textFontHash != officialHafsSha256) {
            throw GradleException(
                "the text font is not the official KFGQPC 2.2 file: SHA-256 $textFontHash, expected $officialHafsSha256; run ./gradlew :tools:run --args=fetch",
            )
        }
        val fonts = File(out, "fonts").apply { mkdirs() }
        textFont.copyTo(File(fonts, textFont.name), overwrite = true)
        val manifest = recitationManifestFile.get().asFile
        if (manifest.exists()) {
            val recitations = File(out, "recitations").apply { mkdirs() }
            manifest.copyTo(File(recitations, "manifest.json"), overwrite = true)
        }
        // The voice edges travel beside the text: two numbers per ayah, read
        // by the wash so it holds its tongue before the first sound and after
        // the last. The file is tiny and the reading never queries it.
        val edges = audioEdgesFile.get().asFile
        if (edges.isFile) {
            edges.copyTo(File(content, "audio-edges.txt"), overwrite = true)
        }
        // The word starts measured from the audio, beside the voice edges:
        // the same measured table, the same reading, and a pack that is
        // never republished for a correction (owner decision, 24.2).
        val snaps = wordSnapsFile.get().asFile
        if (snaps.isFile) {
            snaps.copyTo(File(content, "word-snaps.txt"), overwrite = true)
        }
    }
}

val prepareContentAssets = tasks.register<PrepareContentAssets>("prepareContentAssets") {
    group = "content"
    description = "Copies the core pack, the shipped packs, the catalog, the text font, " +
        "the recitation manifest, the bundled Al-Fatiha audio, and the word pronunciation manifest and words."
    dependsOn(":tools:fetchAssets")
    leanScreenshot.set(leanDevPacks)
    packNames.set(screenshotPacks)
    shippedPackNames.set(shippedPacks)
    buildReportFile.fileValue(contentBuildReport)
    catalogFile.fileValue(contentCatalogFile)
    recitationManifestFile.fileValue(contentRecitationManifest)
    audioEdgesFile.fileValue(rootProject.file("content/audio-edges.txt"))
    wordSnapsFile.fileValue(rootProject.file("content/word-snaps.txt"))
    packsDir.fileValue(contentPacksDir)
    bundledAudioDir.fileValue(contentBundledAudioDir)
    bundledWordAudioDir.fileValue(contentBundledWordAudioDir)
    wordAudioManifestFile.fileValue(contentWordAudioManifest)
    fontsHafsDir.fileValue(contentFontsHafsDir)
    contentAssetsOut.set(contentAssets)
    devPackAssetsOut.set(devPackAssets)
}

val copyAudioDevAssets = tasks.register<Sync>("copyAudioDevAssets") {
    val audioDev = rootProject.file("content/work/audio-dev")
    if (audioDev.isDirectory) from(audioDev)
    into(layout.buildDirectory.dir("generated/audioDevAssets/audio-dev"))
}

android {
    namespace = "io.github.muntasimulhaque.quran"
    // The compile platform is 37.1, the toolkit the BOM's Compose 1.13.0
    // requires: the newest BOM carries material3 1.5.0 stable, whose sheet
    // physics the app pinned by hand while the platform was 37.0. The pin
    // waited for this session and is gone. targetSdk stays 37 below, for
    // the reason its own note gives (owner decision, 21.4).
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "io.github.muntasimulhaque.quran"
        // targetSdk 37 is the behavior this app is tested against, and it
        // stays 37. minSdk 24 is the reach: the reading works on Android 7
        // and later, and an old phone's unpatched platform is a risk of the
        // phone, not a reason to keep the Book from it. Raising minSdk would
        // not make targetSdk stronger; it would only leave older readers out
        // (owner decision, 11.7).
        minSdk = 24
        targetSdk = 37
        // The name is the reader's number and it starts here: 1.0 is the
        // first public release, and the line goes 1.1, 1.2, 1.3, and on, up
        // one tenth within the major line. The code is Play's number, and Play
        // never lowers it: 250 was already uploaded for review, so 251 is
        // the floor the first public release stands on (owner decision, 1.0).
        versionCode = 269
        versionName = "2.8"
        testInstrumentationRunner = "io.github.muntasimulhaque.quran.QuranTestRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        if (canSignRelease) {
            create("release") {
                storeFile = keystoreStoreFile
                storePassword = releaseKeystore.getProperty("storePassword")
                keyAlias = releaseKeystore.getProperty("keyAlias")
                keyPassword = releaseKeystore.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = if (canSignRelease) signingConfigs.getByName("release") else null
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Both interface languages ship inside every install. The reader can
    // change the app's language from Settings, and a bundle split by locale
    // would hand a phone only the language it asked for at install time, so
    // the Bangla strings would be missing exactly when they are chosen.
    bundle {
        language {
            enableSplit = false
        }
    }
    // The resource table carried the libraries' own labels in about eighty
    // four locales this app never speaks. The window is English or Bangla
    // before its first frame, chosen in attachBaseContext, and the system's
    // per-app language screen offers the same two, so the other locales are
    // dropped at build time and resources.arsc, which is stored uncompressed
    // in the package, carries only the two (owner decision, 2.0).
    androidResources {
        localeFilters.addAll(listOf("en", "bn"))
    }
    sourceSets.getByName("main").assets.directories.add(contentAssets.get().asFile.absolutePath)
    // The one license the package must carry: the SIL Open Font License
    // text that accompanies the six open faces. It is copied from the
    // repository's own file, so the text a reviewer reads in the tree and
    // the one the app ships are one file. The correspondence and the rights
    // register stay in `licenses/` and never enter the package; a license
    // screen is not part of reading the Quran (owner decision, 12.5; 1.6).
    sourceSets.getByName("main").assets.directories.add(licenseAssets.get().asFile.absolutePath)
    // The packs that exist only for development, on the debug variant alone.
    sourceSets.getByName("debug").assets.directories.add(devPackAssets.get().asFile.absolutePath)
    // The development audio sample ships in debug builds only, so the player
    // can be exercised without bundling gigabytes into anything shipped.
    sourceSets.getByName("debug").assets.directories.add(
        layout.buildDirectory.dir("generated/audioDevAssets").get().asFile.absolutePath,
    )
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

val prepareLicenseAssets = tasks.register<Sync>("prepareLicenseAssets") {
    from(rootProject.file("licenses/OFL-1.1.txt"))
    into(licenseAssets)
}

tasks.named("preBuild") {
    dependsOn(prepareContentAssets, copyAudioDevAssets, prepareLicenseAssets)
}

// The startup profile, when there is one in the tree.
//
// A profile is a compressed list of the code paths the reader walks on every
// launch, so the runtime can compile them ahead of time instead of on first
// use. Android Gradle Plugin 9 merges it automatically from
// app/src/main/baseline-prof.txt, so there is no block to switch on here and
// this comment is the whole of the wiring. It is generated by `:benchmark`
// through `./gradlew :benchmark:connectedBenchmarkAndroidTest`, which needs a
// connected device, and the result is committed: a profile that is not in the
// tree is a profile nobody ships. With the file absent the release simply has
// no profile, which is the state this was added in.

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    // Installs the startup profile the benchmark module generates. The
    // library itself is a few kilobytes; the profile it installs is a
    // compressed list of the code paths the reader walks on every launch, and
    // it is the one change here with a measured effect on cold start.
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(project(":data"))
    implementation(project(":content-assets"))
    implementation(project(":ui-kit"))
    implementation(project(":feature-reading"))
    implementation(project(":feature-search"))
    implementation(project(":feature-browse"))
    implementation(project(":feature-playback"))
    implementation(project(":feature-settings"))
    // The manifest permission pin runs as a JVM test: the law names
    // the exact set, and only a test catches a dependency that merges
    // a new permission in.
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.accessibility.test.framework)
    debugImplementation(libs.androidx.ui.test.manifest)
}

composeCompiler {
    // The model classes come from modules without the Compose compiler, so
    // they are declared stable here: a row, an ayah, or a settings value
    // is immutable, and without this every visible ayah re-measured its
    // Arabic whenever the reader's place moved.
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("stability-config.txt"))
}
