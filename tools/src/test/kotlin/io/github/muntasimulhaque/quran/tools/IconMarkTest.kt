package io.github.muntasimulhaque.quran.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * The app mark's launcher layers and store tile, held to the approved drawing.
 *
 * The generator is the one source of the mark, but nothing in the JVM suite
 * read its launcher output back. The foot's air moved six units along the
 * plank, and this class pins the two wedge starts so a later generator edit
 * cannot silently close the gap or move the foot tip. [FeatureGraphicTest]
 * proves the mark's colors and band; this one proves the geometry the store
 * icon and the launcher share.
 */
class IconMarkTest {

    private val root = repositoryRoot()

    @Test
    fun `the launcher layers carry the approved foot air`() {
        val foreground = paths(File(root, "app/src/main/res/drawable/ic_launcher_foreground.xml"))
        assertEquals("the launcher foreground changed its path count", 10, foreground.size)
        assertTrue(
            "the left wedge does not start at the approved point: ${foreground[2]}",
            foreground[2].startsWith("M38.5,61.346 "),
        )
        assertTrue(
            "the right wedge does not mirror the approved point: ${foreground[3]}",
            foreground[3].startsWith("M69.5,61.346 "),
        )

        val monochrome = paths(File(root, "app/src/main/res/drawable/ic_launcher_monochrome.xml"))
        assertEquals("the monochrome layer changed its path count", 4, monochrome.size)
        assertTrue(
            "the monochrome wedge does not start at the approved point: ${monochrome[2]}",
            monochrome[2].contains("M54,66.616 L38.5,61.346"),
        )
        assertTrue(
            "the mirrored monochrome wedge does not start at the approved point: ${monochrome[2]}",
            monochrome[2].contains("M54,66.616 L69.5,61.346"),
        )
    }

    @Test
    fun `the launcher's book is solid paper, not an outline`() {
        val text = File(root, "app/src/main/res/drawable/ic_launcher_foreground.xml").readText()
        val solid = Regex("android:fillColor=\"@color/icon_line\"\\s+android:strokeColor=\"@color/icon_line\"")
            .findAll(text).count()
        assertEquals("the two pages no longer fill with their own line", 2, solid)
        val outlined = Regex("android:fillColor=\"@color/icon_background\"\\s+android:strokeColor=\"@color/icon_line\"")
            .findAll(text).count()
        assertEquals("a page is drawn as an outline again", 0, outlined)
    }

    @Test
    fun `the store icon is the mark in the cover's three tones`() {
        val icon = ImageIO.read(File(root, "play-store/icon-512.png"))
        assertEquals(512, icon.width)
        assertEquals(512, icon.height)
        assertTrue("the store icon lost its solid paper book", count(icon, 0xFBF9F4) > 20_000)
        assertTrue("the store icon lost its old gold stand", count(icon, 0xDCB870) > 1000)
        assertTrue("the store icon lost its ultramarine field", count(icon, 0x1F3D76) > 100000)
    }

    private fun paths(file: File): List<String> {
        assertTrue("${file.path} is missing", file.isFile)
        return Regex("android:pathData=\"([^\"]+)\"")
            .findAll(file.readText())
            .map { it.groupValues[1] }
            .toList()
    }

    private fun count(image: BufferedImage, rgb: Int): Int {
        var total = 0
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                if (image.getRGB(x, y) and 0xFFFFFF == rgb) total++
            }
        }
        return total
    }
}
