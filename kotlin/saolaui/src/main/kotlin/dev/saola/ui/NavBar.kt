package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Mục con chia đều bề ngang: NavItem đặt trong `weight(1f)` nhờ [LocalSUINavBarRow]. */
@Composable
fun SUINavBar(
    variant: String = "standard",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    if (variant == "floating") {
        // viên thuốc nổi trên nội dung (như web/iOS)
        Box(modifier.suiComponentLayout(layout).fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
            Row(
                // NavItem Compose cao ~60dp (chỉ báo 32 + nhãn): viên thuốc 64dp, chỉ chừa lề ngang
                Modifier.fillMaxWidth().height(64.dp)
                    .shadow(8.dp, androidx.compose.foundation.shape.CircleShape)
                    .background(colors.surfaceContainerLow, androidx.compose.foundation.shape.CircleShape)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
        return
    }
    val line = colors.outlineVariant
    Box(
        modifier.suiComponentLayout(layout).fillMaxWidth().background(colors.surfaceContainerLow)
            .drawBehind { drawRect(line, size = Size(size.width, 1.dp.toPx())) }
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // như `flex: 1` + `gap: 8px` + lề 8px của web: các ô chia đều bề ngang, nền active phủ cả ô
        androidx.compose.ui.layout.Layout(content, Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp)) { items, c ->
            val gap = 8.dp.roundToPx()
            val n = items.size.coerceAtLeast(1)
            // bề ngang không giới hạn (đo intrinsic của hàng cha): mỗi ô rộng bằng ô rộng nhất
            val w = if (c.hasBoundedWidth) ((c.maxWidth - gap * (n - 1)) / n).coerceAtLeast(0)
                else items.maxOfOrNull { it.maxIntrinsicWidth(c.maxHeight) } ?: 0
            val total = if (c.hasBoundedWidth) c.maxWidth else w * n + gap * (n - 1)
            val placed = items.map { it.measure(c.copy(minWidth = w, maxWidth = w, minHeight = 0)) }
            layout(total, c.maxHeight) {
                placed.forEachIndexed { i, p -> p.place(i * (w + gap), (c.maxHeight - p.height) / 2) }
            }
        }
    }
}
