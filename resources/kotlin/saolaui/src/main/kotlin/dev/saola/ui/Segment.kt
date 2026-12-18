package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable

@Composable
fun SUISegment(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    // con chia đều bề ngang như flex: 1 của web
    androidx.compose.ui.layout.Layout(
        content = { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } },
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth().height(40.dp).background(colors.surfaceContainerHigh, CircleShape).padding(4.dp),
    ) { measurables, constraints ->
        val gap = 4.dp.roundToPx()
        val n = measurables.size.coerceAtLeast(1)
        // đo nội tại (cha dùng IntrinsicSize, hàng cuộn ngang) không giới hạn bề ngang: lấy con rộng nhất
        val w = if (constraints.hasBoundedWidth) ((constraints.maxWidth - gap * (n - 1)) / n).coerceAtLeast(0)
            else measurables.maxOfOrNull { it.maxIntrinsicWidth(40.dp.roundToPx()) } ?: 0
        val total = if (constraints.hasBoundedWidth) constraints.maxWidth else w * n + gap * (n - 1)
        val placeables = measurables.map { it.measure(androidx.compose.ui.unit.Constraints.fixed(w, if (constraints.hasBoundedHeight) constraints.maxHeight else 32.dp.roundToPx())) }
        layout(total, constraints.constrainHeight(if (constraints.hasBoundedHeight) constraints.maxHeight else 32.dp.roundToPx())) {
            placeables.forEachIndexed { i, p -> p.placeRelative(i * (w + gap), 0) }
        }
    }
}
