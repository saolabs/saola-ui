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
    variant: String = "vertical",
    eyebrow: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    footer: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    val circle = shape == "circle"
    if (variant == "hero") {
        val cardShape = RoundedCornerShape(16.dp)
        Column(
            modifier.suiComponentLayout(layout).fillMaxWidth().clip(cardShape).background(colors.surfaceContainerLow, cardShape)
                .border(1.dp, colors.outlineVariant, cardShape),
        ) {
            Column(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
                Box(Modifier.fillMaxWidth().aspectRatio(1.6f).background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                    if (src.isNotEmpty()) SUIImage(src = src, fit = "cover")
                    else CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 32.0, color = "inherit") }
                }
                Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (footer != null) 8.dp else 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (eyebrow.isNotEmpty()) Text(eyebrow, style = suiTextStyle(12f, 16f, 700, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(title, style = suiTextStyle(18f, 24f, 700, colors.onSurface), maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (footer != null) Box(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) { footer() }
        }
        return
    }
    if (variant == "horizontal") {
        val cardShape = RoundedCornerShape(14.dp)
        Column(
            modifier.suiComponentLayout(layout).fillMaxWidth().background(colors.surfaceContainerLow, cardShape)
                .border(1.dp, colors.outlineVariant, cardShape).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onClick), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (eyebrow.isNotEmpty()) Text(eyebrow, style = suiTextStyle(12f, 16f, 700, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(title, style = suiTextStyle(15f, 21f, 700, colors.onSurface), maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(13f, 18f, 400, colors.onSurfaceVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Box(Modifier.size(88.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                    if (src.isNotEmpty()) SUIImage(src = src, fit = "cover")
                    else CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 28.0, color = "inherit") }
                }
            }
            footer?.invoke()
        }
        return
    }
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = if (circle) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Column(
            Modifier.fillMaxWidth().clickable(onClick = onClick).semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = if (circle) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).clip(if (circle) CircleShape else RoundedCornerShape(10.dp)).background(colors.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                if (src.isNotEmpty()) SUIImage(src = src, fit = "cover")
                else CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 32.0, color = "inherit") }
            }
            if (eyebrow.isNotEmpty()) Text(eyebrow, style = suiTextStyle(12f, 16f, 700, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, style = suiTextStyle(14f, 20f, 600, colors.onSurface), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(13f, 18f, 400, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        footer?.invoke()
    }
}
