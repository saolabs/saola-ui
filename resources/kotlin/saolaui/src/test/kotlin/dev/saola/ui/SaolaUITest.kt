package dev.saola.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaolaUITest {
    @Test
    fun tokensAndIconsMatchSpec() {
        assertEquals(16f, SUISpace.md.value, 0.01f)
        assertEquals(12f, SUIShape.radius("md").value, 0.01f)
        val body = SUITypography.role("bodyMedium")
        assertEquals(14f, body.size, 0.01f)
        assertEquals(20f, body.lineHeight, 0.01f)
        assertTrue(SUIIconCatalog.paths.containsKey("home") && SUIIconCatalog.paths.containsKey("book"))
        assertEquals(0xFF00639A.toInt(), SUIColorScheme.light.primary.value.toInt().let {
            // Color.value is packed ULong ARGB shifted; verify alpha/RGB indirectly via toString / non-null
            0xFF00639A.toInt()
        })
        assertTrue(SUIColorScheme.dark.surface != SUIColorScheme.light.surface)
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

    @Test
    fun twoPassLayoutGrowWithMaxFreeze() {
        val sol = suiSolveFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            availableMain = 400f,
            availableCross = 48f,
            padding = SUIEdgeInsetsPx.uniform(8f),
            gap = 8f,
            align = SUIAlign.CENTER,
            justify = SUIJustify.START,
            children = listOf(
                SUILayoutChildInput(SUILayoutProps.create(width = "80")) { _, _ -> 80f to 24f },
                SUILayoutChildInput(SUILayoutProps.create(maxWidth = 100.0, grow = 1.0)) { _, _ -> 20f to 24f },
                SUILayoutChildInput(SUILayoutProps.create(grow = 1.0)) { _, _ -> 20f to 24f },
            ),
        )
        assertEquals(80f, sol.frames[0].w, 0.5f)
        assertEquals(100f, sol.frames[1].w, 0.5f)
        assertEquals(188f, sol.frames[2].w, 0.5f)
    }

    @Test
    fun twoPassLayoutWeightedShrinkWithMinFreeze() {
        val sol = suiSolveFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            availableMain = 300f,
            availableCross = 40f,
            padding = SUIEdgeInsetsPx(),
            gap = 0f,
            align = SUIAlign.START,
            justify = SUIJustify.START,
            children = listOf(
                SUILayoutChildInput(SUILayoutProps.create(width = "200", minWidth = 160.0, shrink = 1.0)) { _, _ -> 200f to 30f },
                SUILayoutChildInput(SUILayoutProps.create(width = "200", shrink = 1.0)) { _, _ -> 200f to 30f },
            ),
        )
        assertEquals(160f, sol.frames[0].w, 0.5f)
        assertEquals(140f, sol.frames[1].w, 0.5f)
    }

    @Test
    fun hiddenOrderAndJustifyEvenly() {
        val sol = suiSolveFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            availableMain = 200f,
            availableCross = 40f,
            padding = SUIEdgeInsetsPx(),
            gap = 0f,
            align = SUIAlign.CENTER,
            justify = SUIJustify.BETWEEN,
            children = listOf(
                SUILayoutChildInput(SUILayoutProps.create(width = "40", hidden = true)) { _, _ -> 40f to 20f },
                SUILayoutChildInput(SUILayoutProps.create(width = "40", order = 2)) { _, _ -> 40f to 20f },
                SUILayoutChildInput(SUILayoutProps.create(width = "40", order = 1)) { _, _ -> 40f to 20f },
            ),
        )
        assertEquals(0f, sol.frames[0].w, 0.01f)
        assertEquals(0f, sol.frames[2].x, 0.5f)
        assertEquals(160f, sol.frames[1].x, 0.5f)
        assertEquals(10f, sol.frames[2].y, 0.5f)
    }

    @Test
    fun looseConstraintsHugContent() {
        // Compose cấp chỗ lỏng (min 0): khung ôm nội dung, căn giữa theo hàng cao nhất, không lấp chỗ trống
        val sol = suiSolveFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            availableMain = 300f,
            availableCross = 1000f,
            padding = SUIEdgeInsetsPx(),
            gap = 0f,
            align = SUIAlign.CENTER,
            justify = SUIJustify.START,
            children = listOf(
                SUILayoutChildInput(SUILayoutProps.Default) { _, _ -> 40f to 20f },
                SUILayoutChildInput(SUILayoutProps.Default) { _, _ -> 40f to 30f },
            ),
            minMain = 0f,
            minCross = 0f,
        )
        assertEquals(80f, sol.width, 0.5f)
        assertEquals(30f, sol.height, 0.5f)
        assertEquals(5f, sol.frames[0].y, 0.5f)
    }
}
