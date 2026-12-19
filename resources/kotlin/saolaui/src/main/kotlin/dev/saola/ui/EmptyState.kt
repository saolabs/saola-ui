package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun SUIEmptyState(
    title: String,
    message: String = "",
    icon: String = "archive",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().padding(horizontal = 16.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon.isNotEmpty()) Box(Modifier.size(64.dp).background(colors.surfaceContainerHigh, CircleShape), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 32.0, color = "inherit") }
        }
        Text(title, style = suiTextStyle(16f, 24f, 600, colors.onSurface), textAlign = TextAlign.Center)
        if (message.isNotEmpty()) Text(message, Modifier.widthIn(max = 360.dp), style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant), textAlign = TextAlign.Center)
        content()
    }
}
