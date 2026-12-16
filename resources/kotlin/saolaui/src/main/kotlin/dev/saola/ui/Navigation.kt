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
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .suiComponentLayout(layout)
            .defaultMinSize(minWidth = 56.dp)
            // nền active và hiệu ứng chạm phủ cả icon lẫn chữ
            .clip(CircleShape)
            .background(if (active) colors.secondaryContainer else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(56.dp, 24.dp),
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
        Text(label, style = suiTextStyle(12f, 16f, if (active) 700 else 500, if (active) colors.onSecondaryContainer else colors.onSurfaceVariant), maxLines = 1)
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
                    .background(colors.surfaceContainer, androidx.compose.foundation.shape.CircleShape)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
        return
    }
    Box(modifier.suiComponentLayout(layout).fillMaxWidth().background(colors.surfaceContainer).windowInsetsPadding(WindowInsets.navigationBars)) {
        // ponytail: Arrangement.SpaceEvenly thay cho flex: 1 của web; dùng Layout riêng nếu cần ô bấm phủ kín bề ngang
        Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

@Composable
fun SUITopAppBar(
    title: String = "",
    size: String = "small",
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
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth().heightIn(min = 64.dp).background(colors.surface).padding(start = 4.dp, end = 4.dp, top = if (size == "large") 8.dp else 0.dp),
    ) {
        // màn được đẩy lên trên màn khác: mũi tên quay lại như thanh trên của Material (nút back hệ thống vẫn chạy)
        val canGoBack = dev.saola.kit.SaolaRouter.path.isNotEmpty()
        if (canGoBack || leading != null) Row(verticalAlignment = Alignment.CenterVertically) {
            if (canGoBack) SUIIconButton(icon = "arrow-left", label = "Quay lại", onClick = { dev.saola.kit.SaolaRouter.back() })
            leading?.invoke()
        }
        Row(Modifier.weight(1f).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title.isNotEmpty()) Text(title, style = if (size == "large") suiTextStyle(32f, 40f, 700, colors.onSurface) else suiTextStyle(22f, 28f, 500, colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
            CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        }
        if (trailing != null) Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

@Composable
fun SUIBreadcrumbs(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    dev.saola.kit.SaolaFlexRow(
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth(),
        gap = 4.dp,
        verticalAlignment = Alignment.CenterVertically,
        wrap = true,
        rowGap = 4.dp,
    ) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
}

@Composable
fun SUIBreadcrumb(
    label: String,
    current: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Row(modifier.suiComponentLayout(layout), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            label,
            style = suiTextStyle(14f, 20f, if (current) 600 else 400, if (current) colors.onSurface else colors.primary),
            modifier = Modifier.clickable(enabled = !current, onClick = onClick).padding(vertical = 4.dp),
        )
        if (!current) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-right", size = 16.0, color = "inherit") }
    }
}
