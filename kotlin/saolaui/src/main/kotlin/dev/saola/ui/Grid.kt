package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

/** Lưới tự chia cột: mỗi cột rộng ít nhất `minItemWidth`, phần dư chia đều (như `repeat(auto-fill, minmax(…, 1fr))`). */
@Composable
fun SUIGrid(
    minItemWidth: Double = 140.0,
    gap: String = "md",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val gapDp = SUISpace.parsePx(gap).dp
    androidx.compose.ui.layout.Layout(content = { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }, modifier = modifier.suiComponentLayout(layout).fillMaxWidth()) { measurables, constraints ->
        val g = gapDp.roundToPx()
        val minW = minItemWidth.dp.roundToPx()
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else minW
        val cols = maxOf(1, (width + g) / (minW + g))
        val cell = (width - g * (cols - 1)) / cols
        val placeables = measurables.map { it.measure(androidx.compose.ui.unit.Constraints(minWidth = cell, maxWidth = cell)) }
        val rows = placeables.chunked(cols)
        val heights = rows.map { r -> r.maxOf { it.height } }
        val height = heights.sum() + g * maxOf(0, rows.size - 1)
        layout(width, height) {
            var y = 0
            rows.forEachIndexed { ri, r ->
                r.forEachIndexed { ci, p -> p.placeRelative(ci * (cell + g), y) }
                y += heights[ri] + g
            }
        }
    }
}
