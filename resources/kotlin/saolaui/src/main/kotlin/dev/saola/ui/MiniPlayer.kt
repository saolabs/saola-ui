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
fun SUIMiniPlayer(
    title: String,
    subtitle: String = "",
    src: String = "",
    playing: Boolean = false,
    progress: Double = 0.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit = {},
    onNext: () -> Unit = {},
    onOpen: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = RoundedCornerShape(16.dp)
    val primary = colors.primary
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth().clip(shape).background(colors.surfaceContainerHigh).border(1.dp, colors.outlineVariant, shape)
            .drawBehind { drawRect(primary, Offset(0f, size.height - 2.dp.toPx()), Size(size.width * (progress.coerceIn(0.0, 100.0) / 100).toFloat(), 2.dp.toPx())) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.weight(1f).clickable(onClick = onOpen), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(colors.surfaceContainerHighest)) {
                if (src.isNotEmpty()) SUIImage(src = src, fit = "cover")
            }
            Column {
                Text(title, style = suiTextStyle(14f, 20f, 400, colors.onSurface), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        SUIIconButton(icon = if (playing) "pause" else "play", label = if (playing) "Tạm dừng" else "Phát", onClick = onToggle)
        SUIIconButton(icon = "skip-next", label = "Bài kế", onClick = onNext)
    }
}
