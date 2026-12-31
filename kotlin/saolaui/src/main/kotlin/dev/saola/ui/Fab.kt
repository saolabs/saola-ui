package dev.saola.ui
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.saola.saolanative.SaolaRouter
import dev.saola.saolanative.SaolaValue

@Composable
fun SUIFab(
    icon: String,
    label: String = "",
    size: String = "md",
    variant: String = "filled",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val side = when (size) { "sm" -> 40.dp; "lg" -> 96.dp; else -> 56.dp }
    val isGlass = variant == "glass"
    val shape = if (isGlass) androidx.compose.foundation.shape.CircleShape else androidx.compose.foundation.shape.RoundedCornerShape(when (size) { "sm" -> 12.dp; "lg" -> 28.dp; else -> 16.dp })
    val bg = if (isGlass) colors.surfaceContainerLow.copy(alpha = 0.82f) else colors.primaryContainer
    val fg = if (isGlass) colors.onSurface else colors.onPrimaryContainer
    androidx.compose.foundation.layout.Row(
        modifier.suiComponentLayout(layout)
            .defaultMinSize(minWidth = side, minHeight = side)
            .shadow(if (isGlass) 4.dp else 6.dp, shape)
            .background(bg, shape)
            .let { if (isGlass) it.border(1.dp, colors.outlineVariant.copy(alpha = 0.65f), shape) else it }
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(start = if (label.isEmpty()) 0.dp else 16.dp, end = if (label.isEmpty()) 0.dp else 20.dp)
            .semantics { contentDescription = label.ifEmpty { icon } },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) { SUIIcon(name = icon, size = 24.0, color = "inherit") }
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(16f, 24f, 500, fg))
    }
}
