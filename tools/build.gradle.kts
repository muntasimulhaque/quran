import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

// The same rule as :core: bytecode for Java 17, compiled by the JDK that runs
// Gradle, with no toolchain pin to satisfy (owner decision, 3.4).
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

application {
    mainClass.set("io.github.muntasimulhaque.quran.tools.MainKt")
    applicationDefaultJvmArgs = listOf("-Djava.awt.headless=true", "-Djava.net.preferIPv4Stack=true")
}

tasks.named<JavaExec>("run") {
    // The pipeline always runs from the repository root.
    workingDir = rootProject.projectDir
}

// The store card tests raster text and images, so the test JVM runs headless
// exactly as the command does (owner decision, 22.4).
tasks.withType<Test>().configureEach {
    jvmArgs("-Djava.awt.headless=true")
}

// The graphic tests read the fetched Hafs font and the built database from
// the repository root. Without this edge a clean tree runs the suite against
// files the fetch is still writing, which reads as a red gate while the app
// is fine.
tasks.named<Test>("test") {
    dependsOn("fetchAssets")
}

tasks.register<JavaExec>("fetchAssets") {
    group = "content"
    description = "Downloads and verifies large raw content assets such as the page fonts."
    mainClass.set("io.github.muntasimulhaque.quran.tools.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
    args = listOf("fetch")
    workingDir = rootProject.projectDir
    jvmArgs = listOf("-Djava.awt.headless=true", "-Djava.net.preferIPv4Stack=true")
}

dependencies {
    implementation(project(":core"))
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.sqlite.jdbc)
    testImplementation(libs.junit)
}
