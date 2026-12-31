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
fun SUIIconButton(
    icon: String,
    label: String,
    variant: String = "standard",
    size: String = "md",
    selected: Boolean = false,
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val d = when (size) { "sm" -> 32.dp; "lg" -> 48.dp; else -> 40.dp }
    val fill = if (variant == "filled") LocalSUITheme.current.fill else null
    val (bg, fg) = when (variant) {
        "filled" -> colors.primary to colors.onPrimary
        "tonal" -> colors.secondaryContainer to colors.onSecondaryContainer
        "glass" -> colors.surfaceContainerLow.copy(alpha = 0.78f) to (if (selected) colors.primary else colors.onSurface)
        else -> Color.Transparent to (if (selected) colors.primary else colors.onSurfaceVariant)
    }
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .suiComponentLayout(layout)
            .size(d)
            .alpha(if (disabled) 0.38f else 1f)
            .let { if (variant == "glass") it.shadow(3.dp, androidx.compose.foundation.shape.CircleShape) else it }
            .clip(androidx.compose.foundation.shape.CircleShape)
            .then(if (fill != null) Modifier.background(fill) else Modifier.background(bg))
            .let {
                when (variant) {
                    "outlined" -> it.border(1.dp, colors.outline, androidx.compose.foundation.shape.CircleShape)
                    "glass" -> it.border(1.dp, colors.outlineVariant.copy(alpha = 0.65f), androidx.compose.foundation.shape.CircleShape)
                    else -> it
                }
            }
            .clickable(enabled = !disabled, role = androidx.compose.ui.semantics.Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides fg) {
            SUIIcon(name = icon, size = if (size == "sm") 18.0 else 24.0, color = "inherit")
        }
    }
}
