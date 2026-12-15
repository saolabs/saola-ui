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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun suiTextStyle(size: Float, line: Float, weight: Int, color: Color): TextStyle {
    val theme = LocalSUITheme.current
    return TextStyle(
        color = color,
        fontSize = (size * theme.fontScale).sp,
        lineHeight = (line * theme.fontScale).sp,
        fontWeight = SUIFont.composeWeight(weight),
        fontFamily = SUIFont.rememberFamily(),
    )
}

@Composable
fun SUINavItem(
    icon: String,
    label: String,
    active: Boolean = false,
    badge: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .suiComponentLayout(layout)
            .defaultMinSize(minWidth = 56.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(56.dp, 32.dp).clip(CircleShape).background(if (active) colors.secondaryContainer else Color.Transparent),
        ) {
            CompositionLocalProvider(LocalContentColor provides if (active) colors.onSecondaryContainer else colors.onSurfaceVariant) {
                SUIIcon(name = icon, size = 24.0, color = "inherit")
            }
            if (badge.isNotEmpty()) {
                Text(
                    badge,
                    style = suiTextStyle(11f, 16f, 500, colors.onError),
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-10).dp).clip(CircleShape).background(colors.error).padding(horizontal = 4.dp),
                )
            }
        }
        Text(label, style = suiTextStyle(12f, 16f, if (active) 700 else 500, if (active) colors.onSurface else colors.onSurfaceVariant), maxLines = 1)
    }
}

@Composable
fun SUINavRail(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.suiComponentLayout(layout).width(80.dp).fillMaxHeight().background(colors.surfaceContainer).padding(vertical = 12.dp),
    ) {
        if (header != null) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) { header() }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
        Spacer(Modifier.weight(1f))
        if (footer != null) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) { footer() }
    }
}

/** Mục con chia đều bề ngang: NavItem đặt trong `weight(1f)` nhờ [LocalSUINavBarRow]. */
@Composable
fun SUINavBar(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    Box(modifier.suiComponentLayout(layout).fillMaxWidth().background(colors.surfaceContainer).windowInsetsPadding(WindowInsets.navigationBars)) {
        // ponytail: Arrangement.SpaceEvenly thay cho flex: 1 của web; dùng Layout riêng nếu cần ô bấm phủ kín bề ngang
        Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

@Composable
fun SUITopAppBar(
    title: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth().height(64.dp).background(colors.surface).padding(horizontal = 4.dp),
    ) {
        // màn được đẩy lên trên màn khác: mũi tên quay lại như thanh trên của Material (nút back hệ thống vẫn chạy)
        val canGoBack = dev.saola.kit.SaolaRouter.path.isNotEmpty()
        if (canGoBack || leading != null) Row(verticalAlignment = Alignment.CenterVertically) {
            if (canGoBack) SUIIconButton(icon = "arrow-left", label = "Quay lại", onClick = { dev.saola.kit.SaolaRouter.back() })
            leading?.invoke()
        }
        Row(Modifier.weight(1f).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title.isNotEmpty()) Text(title, style = suiTextStyle(22f, 28f, 500, colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
            content()
        }
        if (trailing != null) Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}
