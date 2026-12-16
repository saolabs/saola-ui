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

@Composable
fun SUIRow(
    gap: String = "0",
    align: String = "center",
    justify: String = "start",
    padding: String = "0",
    wrap: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // modifier của chính khung tính theo cha (cha có thể không phải flex, vd. Carousel), trước khi đánh dấu cho con
    val own = modifier.suiComponentLayout(layout)
    if (wrap) {
        // ponytail: hàng xuống dòng chưa theo justify (luôn dồn đầu hàng)
        val p = SUIEdgeInsetsPx.parsePadding(padding)
        val gapDp = SUISpace.parsePx(gap).dp
        dev.saola.saolanative.SaolaFlexRow(
            modifier = own.padding(start = p.start.dp, top = p.top.dp, end = p.end.dp, bottom = p.bottom.dp),
            gap = gapDp,
            verticalAlignment = when (align) { "start" -> Alignment.Top; "end" -> Alignment.Bottom; else -> Alignment.CenterVertically },
            wrap = true,
            rowGap = gapDp,
        ) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
        return
    }
    CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
        SUIFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            gapDp = SUISpace.parsePx(gap),
            paddingDp = SUIEdgeInsetsPx.parsePadding(padding),
            align = parseAlign(align, SUIAlign.CENTER),
            justify = parseJustify(justify, SUIJustify.START),
            modifier = own,
            content = content,
        )
    }
}
