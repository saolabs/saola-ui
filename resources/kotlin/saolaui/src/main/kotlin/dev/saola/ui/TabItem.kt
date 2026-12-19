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
fun SUITabItem(
    label: String,
    icon: String = "",
    selected: Boolean = false,
    count: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val tint = if (selected) colors.primary else colors.onSurfaceVariant
    Row(
        modifier.suiComponentLayout(layout).defaultMinSize(minHeight = 48.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .drawBehind { if (selected) drawRect(colors.primary, Offset(0f, size.height - 2.dp.toPx()), Size(size.width, 2.dp.toPx())) }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (icon.isNotEmpty()) CompositionLocalProvider(LocalContentColor provides tint) { SUIIcon(name = icon, size = 18.0, color = "inherit") }
        Text(label, style = suiTextStyle(14f, 20f, 600, tint), maxLines = 1)
        if (count.isNotEmpty()) Text(count, Modifier.background(colors.surfaceContainerHighest, CircleShape).padding(horizontal = 6.dp), style = suiTextStyle(11f, 18f, 600, colors.onSurfaceVariant))
    }
}
