package dev.saola.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LayoutPropsTest {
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

    /** Hàng ngày / tháng / năm: ô `Select` không co, không cho bề rộng, phải ôm nội dung thì tháng mới có chỗ và năm không tràn. */
    @Test
    fun selectThatHugsLeavesRoomForItsSiblings() {
        fun row(day: Float) = suiSolveFlexLayout(
            axis = SUIAxis.HORIZONTAL, availableMain = 330f, availableCross = null, padding = SUIEdgeInsetsPx(), gap = 4f,
            align = SUIAlign.CENTER, justify = SUIJustify.START,
            children = listOf(
                SUILayoutChildInput(SUILayoutProps.create(shrink = 0.0)) { _, _ -> day to 68f },
                SUILayoutChildInput(SUILayoutProps.create(grow = 1.0)) { _, _ -> 70f to 68f },
                SUILayoutChildInput(SUILayoutProps.create(width = "78", grow = 1.0, shrink = 0.0)) { _, _ -> 78f to 68f },
            ),
        ).frames
        val hugged = row(72f)
        assertEquals(72f, hugged[0].w, 0.5f)
        assertEquals(330f, hugged[2].x + hugged[2].w, 0.5f)
        assertEquals("giãn hết hàng thì ô tháng mất chỗ", 0f, row(330f)[1].w, 0.5f)
        // dấu này không được lọt vào so sánh với Default: thành phần ngoài hàng ngang vẫn giãn như cũ
        assertEquals(true, SUILayoutProps.Default.copy(hugsInRow = true).scaled(2f).hugsInRow)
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
