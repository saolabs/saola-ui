package dev.saola.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class IconsTest {
    @Test
    fun catalogHasSpecIcons() {
        assertTrue(SUIIconCatalog.paths.containsKey("home") && SUIIconCatalog.paths.containsKey("book"))
    }

    @Test
    fun allIconsParseSvgCommands() {
        for ((name, list) in SUIIconCatalog.paths) {
            assertTrue("Icon $name empty", list.isNotEmpty())
            for (d in list) {
                val ops = SUISvgPathParser.parseToSegments(d) { _, _ -> }
                assertTrue("Icon $name failed to parse $d", ops > 0)
            }
        }
    }
}
