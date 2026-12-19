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
fun SUIBanner(
    title: String = "",
    message: String = "",
    tone: String = "info",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val (back, ink, icon) = when (tone) {
        "success" -> Triple(colors.successContainer, colors.onSuccessContainer, "check-circle")
        "warning" -> Triple(colors.warningContainer, colors.onWarningContainer, "warning")
        "error" -> Triple(colors.errorContainer, colors.onErrorContainer, "error")
        else -> Triple(colors.infoContainer, colors.onInfoContainer, "info")
    }
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth().background(back, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            SUIIcon(name = icon, size = 20.0, color = "inherit")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (title.isNotEmpty()) Text(title, style = suiTextStyle(14f, 20f, 600, ink))
                if (message.isNotEmpty()) Text(message, style = suiTextStyle(14f, 20f, 400, ink))
                content()
            }
        }
    }
}
