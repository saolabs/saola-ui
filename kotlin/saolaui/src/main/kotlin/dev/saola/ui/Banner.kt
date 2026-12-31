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
    compact: Boolean = false,
    closable: Boolean = false,
    closeLabel: String = "Đóng",
    icon: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val (back, ink, defaultIcon) = when (tone) {
        "success" -> Triple(colors.successContainer, colors.onSuccessContainer, "check-circle")
        "warning" -> Triple(colors.warningContainer, colors.onWarningContainer, "warning")
        "error" -> Triple(colors.errorContainer, colors.onErrorContainer, "error")
        else -> Triple(colors.infoContainer, colors.onInfoContainer, "info")
    }
    val iconName = icon.ifEmpty { defaultIcon }
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth().background(back, RoundedCornerShape(12.dp)).padding(start = if (compact) 12.dp else 16.dp, end = if (compact) 4.dp else 16.dp, top = if (compact) 4.dp else 12.dp, bottom = if (compact) 4.dp else 12.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 12.dp),
        verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top,
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            if (!compact) SUIIcon(name = iconName, size = 20.0, color = "inherit")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (title.isNotEmpty()) Text(title, style = suiTextStyle(14f, 20f, 600, ink))
                if (message.isNotEmpty()) Text(message, style = suiTextStyle(14f, 20f, 400, ink))
                content()
            }
            if (closable) SUIIconButton(icon = "close", label = closeLabel, onClick = onClose)
        }
    }
}
