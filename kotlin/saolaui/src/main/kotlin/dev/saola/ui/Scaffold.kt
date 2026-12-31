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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.safeDrawing

/** Rộng từ 900dp: rail + sidebar cố định, ẩn topBar/bottomBar. Hẹp hơn: topBar + bottomBar, sidebar là ngăn kéo (khớp CSS `.sui-scaffold`). */
@Composable
fun SUIScaffold(
    drawerOpen: Boolean = false,
    sidebarWidth: Double = 280.0,
    @Suppress("UNUSED_PARAMETER") skipLabel: String = "", // chỉ web (link bỏ qua tới nội dung); TalkBack nhảy theo vùng
    drawerOnly: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onDrawerClose: () -> Unit = {},
    rail: (@Composable () -> Unit)? = null,
    sidebar: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    // bấm một mục trong ngăn kéo chuyển route: đóng ngăn kéo như web đóng khi bấm link
    val route = dev.saola.saolanative.SaolaRouter.currentRoute
    androidx.compose.runtime.LaunchedEffect(route) { if (drawerOpen) onDrawerClose() }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.suiComponentLayout(layout).fillMaxSize().background(colors.surface)) {
        val wide = maxWidth >= 900.dp
        val drawerW = minOf(sidebarWidth.dp, maxWidth * 0.85f)
        androidx.compose.foundation.layout.Row(Modifier.fillMaxSize()) {
            if (wide) {
                // component của app giãn hết bề ngang cha (khối CSS): rail chỉ được rộng theo nội dung, không thì cột bên và trang còn 0
                if (rail != null) Box(Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Min)) { rail() }
                if (sidebar != null && !drawerOnly) {
                    androidx.compose.foundation.layout.Column(Modifier.width(sidebarWidth.dp).fillMaxHeight().suiEdgeBackground(colors.sidebar)) { sidebar() }
                    Box(Modifier.width(1.dp).fillMaxHeight().suiEdgeBackground(colors.outlineVariant))
                }
            }
            androidx.compose.foundation.layout.Column(Modifier.weight(1f).fillMaxHeight()) {
                if (wide) header?.invoke() else topBar?.invoke()
                // flex dọc như web: con có `fill` (ScrollView) giãn, Composer giữ cỡ
                CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
                    SUIFlexLayout(axis = SUIAxis.VERTICAL, align = SUIAlign.STRETCH, modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
                }
                if (!wide) bottomBar?.invoke()
            }
        }
        if (!wide && sidebar != null) {
            // ngăn kéo + lớp phủ tràn qua thanh trạng thái và thanh cử chỉ như ngăn kéo của hệ thống; nội dung vẫn trong vùng an toàn
            val density = androidx.compose.ui.platform.LocalDensity.current
            val insetTop = with(density) { androidx.compose.foundation.layout.WindowInsets.safeDrawing.getTop(this).toDp() }
            val insetBottom = with(density) { androidx.compose.foundation.layout.WindowInsets.safeDrawing.getBottom(this).toDp() }
            val scrimAlpha by androidx.compose.animation.core.animateFloatAsState(if (drawerOpen) 0.32f else 0f, label = "scrim")
            val offset by androidx.compose.animation.core.animateDpAsState(if (drawerOpen) 0.dp else -(drawerW + 24.dp), label = "drawer")
            if (drawerOpen || scrimAlpha > 0f) {
                Box(
                    Modifier.bleedVertical(insetTop, insetBottom).fillMaxWidth().background(colors.scrim.copy(alpha = scrimAlpha))
                        .clickable(interactionSource = null, indication = null, enabled = drawerOpen, onClick = onDrawerClose),
                )
            }
            androidx.compose.foundation.layout.Column(
                Modifier.offset(x = offset).width(drawerW).bleedVertical(insetTop, insetBottom)
                    .background(colors.sidebar)
                    .padding(top = insetTop, bottom = insetBottom),
            ) { sidebar() }
        }
    }
}

/** Nền của rail và cột bên phủ cả dưới thanh trạng thái, thanh cử chỉ như ngăn kéo. Chỉ vẽ tràn: nội dung vẫn trong vùng an toàn. `line`: vạch 1dp ở mép cuối. */
@Composable
internal fun Modifier.suiEdgeBackground(color: Color, line: Color? = null): Modifier {
    val insets = androidx.compose.foundation.layout.WindowInsets.safeDrawing
    return drawBehind {
        val top = insets.getTop(this).toFloat()
        val h = size.height + top + insets.getBottom(this)
        drawRect(color, Offset(0f, -top), Size(size.width, h))
        if (line != null) {
            val w = 1.dp.toPx()
            drawRect(line, Offset(if (layoutDirection == LayoutDirection.Ltr) size.width - w else 0f, -top), Size(w, h))
        }
    }
}

/** Cao bằng chỗ của cha cộng `top` + `bottom`, đặt lùi lên `top`: vẽ tràn qua phần đệm vùng an toàn của màn hình. */
private fun Modifier.bleedVertical(top: androidx.compose.ui.unit.Dp, bottom: androidx.compose.ui.unit.Dp): Modifier = this.then(
    androidx.compose.ui.Modifier.layout { measurable, constraints ->
        val t = top.roundToPx()
        val h = constraints.maxHeight + t + bottom.roundToPx()
        val placeable = measurable.measure(constraints.copy(minHeight = h, maxHeight = h))
        layout(placeable.width, constraints.maxHeight) { placeable.place(0, -t) }
    },
)
