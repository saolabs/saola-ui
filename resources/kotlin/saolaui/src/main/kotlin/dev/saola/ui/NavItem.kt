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
