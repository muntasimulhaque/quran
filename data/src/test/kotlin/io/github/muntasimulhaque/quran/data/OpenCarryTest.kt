package io.github.muntasimulhaque.quran.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the library's open writes, from the shape the stored file has.
 *
 * The launch used to read the settings file twice and write it twice before
 * the Book was open, because the retired keys were carried by an effect on
 * the choices' flow and each branch of the carry was an unconditional edit.
 * A settled file now costs one read and no write, and these are the shapes
 * that say so (owner decision, 24.6).
 */
class OpenCarryTest {

    @Test
    fun `a settled file is read and never written`() {
        val carry = openCarry(
            pageDecided = true,
            theme = "light",
            language = "en",
            legacyTafsirSwitch = true,
            hasRetiredWordSize = false,
        )
        assertFalse("a settled file asked for a write", carry.writes)
    }

    @Test
    fun `a file with no language still decides its page and writes once`() {
        val carry = openCarry(
            pageDecided = false,
            theme = null,
            language = null,
            legacyTafsirSwitch = null,
            hasRetiredWordSize = false,
        )
        assertTrue("a file with no decision was not decided", carry.decidePage)
        assertTrue("the page default was not decided", carry.writes)
        assertFalse("a fresh install was pinned to System", carry.pinSystem)
    }

    @Test
    fun `an install with a language and no page keeps the System it read under`() {
        val carry = openCarry(
            pageDecided = false,
            theme = null,
            language = "bn",
            legacyTafsirSwitch = null,
            hasRetiredWordSize = false,
        )
        assertTrue("the page a reader never chose was not pinned to System", carry.pinSystem)
    }

    @Test
    fun `an install that chose a page is not pinned`() {
        val carry = openCarry(
            pageDecided = false,
            theme = "dark",
            language = "en",
            legacyTafsirSwitch = null,
            hasRetiredWordSize = false,
        )
        assertFalse("a chosen page was pinned to System", carry.pinSystem)
    }

    @Test
    fun `a retired tafsir switch off is carried`() {
        val carry = openCarry(
            pageDecided = true,
            theme = "light",
            language = "en",
            legacyTafsirSwitch = false,
            hasRetiredWordSize = false,
        )
        assertTrue("the retired switch was not carried", carry.carryTafsirSwitch)
        assertTrue("the carry of the switch cost no write", carry.writes)
    }

    @Test
    fun `a retired tafsir switch already true is not carried again`() {
        val carry = openCarry(
            pageDecided = true,
            theme = "light",
            language = "en",
            legacyTafsirSwitch = true,
            hasRetiredWordSize = false,
        )
        assertFalse("a carried switch was carried a second time", carry.carryTafsirSwitch)
    }

    @Test
    fun `a retired word-aid size is removed once`() {
        val carry = openCarry(
            pageDecided = true,
            theme = "light",
            language = "en",
            legacyTafsirSwitch = true,
            hasRetiredWordSize = true,
        )
        assertTrue("the retired word-aid size was left in the file", carry.carryWordSize)
        assertTrue("the removal cost no write", carry.writes)
    }
}
