package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

@Composable
fun SUICard(
    title: String = "",
    subtitle: String = "",
    variant: String = "elevated",
    tone: String = "neutral",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val bg = when (tone) {
        "primary" -> colors.primaryContainer.copy(alpha = 0.65f)
        "secondary" -> colors.secondaryContainer.copy(alpha = 0.70f)
        "success" -> colors.successContainer.copy(alpha = 0.65f)
        "warning" -> colors.warningContainer.copy(alpha = 0.65f)
        "error" -> colors.errorContainer.copy(alpha = 0.65f)
        else -> when (variant) {
            "filled" -> colors.surfaceContainerHighest
            "outlined" -> colors.surfaceContainerLowest
            else -> colors.surfaceContainerLow
        }
    }
    var mod = modifier.suiComponentLayout(layout).fillMaxWidth()
    if (variant == "elevated") mod = mod.shadow(1.dp, shape)
    mod = mod.background(bg, shape)
    if (variant == "outlined") mod = mod.border(1.dp, colors.outlineVariant, shape)
    androidx.compose.foundation.layout.Column(mod.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        header?.invoke()
        if (title.isNotEmpty()) {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                androidx.compose.material3.Text(title, style = suiTextStyle(18f, 24f, 600, colors.onSurface))
                if (subtitle.isNotEmpty()) androidx.compose.material3.Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant))
            }
        }
        CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        footer?.invoke()
    }
}
