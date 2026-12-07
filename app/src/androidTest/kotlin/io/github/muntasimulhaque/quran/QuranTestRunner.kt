package io.github.muntasimulhaque.quran

import android.os.Bundle
import androidx.test.runner.AndroidJUnitRunner
import io.github.muntasimulhaque.quran.data.SettingsStore
import kotlinx.coroutines.runBlocking

/**
 * The instrumented run's own setup: every test starts with the ayah's door
 * taught, so no class has to know that the reading carries a teaching
 * sentence. The one test that teaches the door writes the flag itself
 * (owner decision, 2.2).
 *
 * The write lands before any test opens the app, and it is the store's own
 * word, so a run that starts on an AVD a last session left untaught still
 * photographs the settled reading.
 */
class QuranTestRunner : AndroidJUnitRunner() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        runBlocking { SettingsStore(targetContext).setDoorTaught(true) }
    }
}
