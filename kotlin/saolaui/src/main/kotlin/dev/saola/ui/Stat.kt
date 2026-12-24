package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
fun SUIStat(
    label: String,
    value: String,
    hint: String = "",
    icon: String = "",
    tone: String = "neutral",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    val hintColor = when (tone) { "success" -> colors.success; "error" -> colors.error; else -> colors.onSurfaceVariant }
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().suiStatBorder(colors.outlineVariant).padding(16.dp).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (icon.isNotEmpty()) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 16.0, color = "inherit") }
            Text(label, style = suiTextStyle(13f, 18f, 400, colors.onSurfaceVariant))
        }
        Text(value, style = suiTextStyle(24f, 32f, 700, colors.onSurface).copy(fontFeatureSettings = "tnum"))
        if (hint.isNotEmpty()) Text(hint, style = suiTextStyle(12f, 16f, 400, hintColor))
    }
}

private fun Modifier.suiStatBorder(color: Color): Modifier = border(1.dp, color, RoundedCornerShape(12.dp))
