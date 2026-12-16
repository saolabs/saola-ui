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

/** Rộng từ 900dp: rail + sidebar cố định, ẩn topBar/bottomBar. Hẹp hơn: topBar + bottomBar, sidebar là ngăn kéo (khớp CSS `.sui-scaffold`). */
@Composable
fun SUIScaffold(
    drawerOpen: Boolean = false,
    sidebarWidth: Double = 280.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onDrawerClose: () -> Unit = {},
    rail: (@Composable () -> Unit)? = null,
    sidebar: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.suiComponentLayout(layout).fillMaxSize().background(colors.surface)) {
        val wide = maxWidth >= 900.dp
        val drawerW = minOf(sidebarWidth.dp, maxWidth * 0.85f)
        androidx.compose.foundation.layout.Row(Modifier.fillMaxSize()) {
            if (wide) {
                rail?.invoke()
                if (sidebar != null) {
                    androidx.compose.foundation.layout.Column(Modifier.width(sidebarWidth.dp).fillMaxHeight().background(colors.surfaceContainerLow)) { sidebar() }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(colors.outlineVariant))
                }
            }
            androidx.compose.foundation.layout.Column(Modifier.weight(1f).fillMaxHeight()) {
                if (!wide) topBar?.invoke()
                // flex dọc như web: con có `fill` (ScrollView) giãn, Composer giữ cỡ
                CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
                    SUIFlexLayout(axis = SUIAxis.VERTICAL, align = SUIAlign.STRETCH, modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
                }
                if (!wide) bottomBar?.invoke()
            }
        }
        if (!wide && sidebar != null) {
            val scrimAlpha by androidx.compose.animation.core.animateFloatAsState(if (drawerOpen) 0.32f else 0f, label = "scrim")
            val offset by androidx.compose.animation.core.animateDpAsState(if (drawerOpen) 0.dp else -(drawerW + 24.dp), label = "drawer")
            if (drawerOpen || scrimAlpha > 0f) {
                Box(
                    Modifier.fillMaxSize().background(colors.scrim.copy(alpha = scrimAlpha))
                        .clickable(interactionSource = null, indication = null, enabled = drawerOpen, onClick = onDrawerClose),
                )
            }
            androidx.compose.foundation.layout.Column(
                Modifier.offset(x = offset).width(drawerW).fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(colors.surfaceContainerLow),
            ) { sidebar() }
        }
    }
}
