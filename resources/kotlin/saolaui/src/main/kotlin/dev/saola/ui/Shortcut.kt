package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** `muted` vẽ viền liền: Compose chưa có viền nét đứt sẵn. */
@Composable
fun SUIShortcut(
    icon: String,
    label: String,
    tone: String = "default",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val fill = when (tone) {
        "accent" -> colors.primaryContainer
        "plain" -> androidx.compose.ui.graphics.Color.Transparent
        "muted" -> colors.surfaceContainer
        else -> colors.surfaceContainerLowest
    }
    Column(
        modifier.suiComponentLayout(layout).width(80.dp).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(44.dp, if (tone == "plain") 28.dp else 44.dp).clip(CircleShape).background(fill).border(1.dp, if (tone == "plain") fill else colors.outlineVariant, CircleShape), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides if (tone == "accent") colors.primary else if (tone == "plain") colors.onSurfaceVariant else colors.onSurface) {
                SUIIcon(name = icon, size = 20.0, color = "inherit")
            }
        }
        Text(label, style = suiTextStyle(12f, 16f, 500, colors.onSurfaceVariant), maxLines = 1)
    }
}
