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
fun SUIHero(
    title: String,
    subtitle: String = "",
    eyebrow: String = "",
    align: String = "center",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val start = align == "start"
    val textAlign = if (start) TextAlign.Start else TextAlign.Center
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = if (start) Alignment.Start else Alignment.CenterHorizontally,
    ) {
        if (eyebrow.isNotEmpty()) Text(eyebrow, style = suiTextStyle(14f, 20f, 600, colors.primary), textAlign = textAlign)
        Text(title, style = suiTextStyle(32f, 40f, 700, colors.onSurface), textAlign = textAlign, modifier = Modifier.semantics { heading() })
        if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(17f, 26f, 400, colors.onSurfaceVariant), textAlign = textAlign)
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        }
    }
}
