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
fun SUITopAppBar(
    title: String = "",
    size: String = "small",
    backButton: Boolean = false,
    subtitle: String = "",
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
        val canGoBack = backButton && dev.saola.saolanative.SaolaRouter.path.isNotEmpty()
        // leading/trailing rộng theo nội dung như web (con `display: flex` của slot không được nuốt cả thanh)
        if (canGoBack || leading != null) Row(Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max), verticalAlignment = Alignment.CenterVertically) {
            if (canGoBack) SUIIconButton(icon = "arrow-left", label = "Quay lại", onClick = { dev.saola.saolanative.SaolaRouter.back() })
            leading?.invoke()
        }
        Row(Modifier.weight(1f).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title.isNotEmpty()) Column {
                Text(title, style = if (size == "large") suiTextStyle(32f, 40f, 700, colors.onSurface) else suiTextStyle(22f, 28f, 500, colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotEmpty()) Text(subtitle, style = if (size == "large") suiTextStyle(20f, 26f, 700, colors.onSurfaceVariant) else suiTextStyle(13f, 18f, 600, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        }
        if (trailing != null) Row(Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max), verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}
