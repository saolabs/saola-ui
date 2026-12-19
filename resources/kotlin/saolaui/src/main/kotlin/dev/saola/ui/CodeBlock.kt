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
fun SUICodeBlock(
    code: String,
    language: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onCopy: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = RoundedCornerShape(12.dp)
    val clipboard = LocalClipboardManager.current
    Column(modifier.suiComponentLayout(layout).fillMaxWidth().clip(shape).background(colors.surfaceContainerLow).border(1.dp, colors.outlineVariant, shape)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(language, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant), modifier = Modifier.weight(1f))
            SUIIconButton(icon = "copy", label = "Sao chép", size = "sm", onClick = { clipboard.setText(AnnotatedString(code)); onCopy() })
        }
        SelectionContainer {
            Text(
                code,
                style = suiTextStyle(13f, 20f, 400, colors.onSurface).copy(fontFamily = FontFamily.Monospace),
                softWrap = false,
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            )
        }
    }
}
