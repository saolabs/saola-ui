package dev.saola.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun SUIMediaCard(
    title: String,
    subtitle: String = "",
    src: String = "",
    shape: String = "rounded",
    icon: String = "image",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val circle = shape == "circle"
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().clickable(onClick = onClick).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = if (circle) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(if (circle) CircleShape else RoundedCornerShape(8.dp)).background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (src.isNotEmpty()) SUIImage(src = src, fit = "cover")
            else CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 32.0, color = "inherit") }
        }
        Text(title, style = suiTextStyle(14f, 20f, 400, colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
