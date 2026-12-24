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
fun SUIButton(
    variant: String = "filled",
    size: String = "md",
    disabled: Boolean = false,
    loading: Boolean = false,
    icon: String = "",
    trailingIcon: String = "",
    fullWidth: Boolean = false,
    type: String = "button",
    press: String = "inherit",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val theme = LocalSUITheme.current
    val colors = theme.colors
    val baseH = when (size) {
        "sm" -> 32f
        "lg" -> 48f
        else -> 40f
    }
    val hDp = maxOf(28f, baseH + theme.densityDeltaDp).dp
    val hPad = when (size) {
        "sm" -> 12.dp
        "lg" -> 20.dp
        else -> 16.dp
    }
    // spec `shape.radius.full` như web: viên thuốc ở mọi cỡ và mọi style
    val shape = RoundedCornerShape(percent = 50)
    val enabled = !disabled && !loading
    val contentPad = PaddingValues(horizontal = hPad, vertical = 0.dp)
    val btnMod = modifier
        // nút không co trong hàng, như web (`flex-shrink: 0; white-space: nowrap`)
        .suiComponentLayout(layout.copy(shrink = 0f))
        .let { if (fullWidth) it.fillMaxWidth() else it }
        .minimumInteractiveComponentSize()
        .height(hDp)

    val muted = LocalSUITheme.current.colors.onSurface.copy(alpha = 0.38f)
    val labelRow: @Composable (Color) -> Unit = { tint ->
        // nút bị khoá phải trông bị khoá: chữ/biểu tượng tô mờ, không giữ màu nhấn của biến thể
        val fg = if (enabled) tint else muted
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides fg
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (icon.isNotEmpty()) {
                    SUIIcon(name = icon, size = 18.0, color = "inherit")
                }
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = fg,
                    )
                } else {
                    content()
                }
                if (trailingIcon.isNotEmpty()) {
                    SUIIcon(name = trailingIcon, size = 18.0, color = "inherit")
                }
            }
        }
    }

    when (variant) {
        "tonal" -> FilledTonalButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ),
            modifier = btnMod,
        ) { labelRow(colors.onSecondaryContainer) }

        "outlined" -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            border = BorderStroke(1.dp, colors.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
            modifier = btnMod,
        ) { labelRow(colors.primary) }

        "text" -> TextButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.primary),
            modifier = btnMod,
        ) { labelRow(colors.primary) }

        "elevated" -> ElevatedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = colors.surfaceContainerLow,
                contentColor = colors.primary,
            ),
            modifier = btnMod,
        ) { labelRow(colors.primary) }

        "glass" -> {
            val interaction = remember { MutableInteractionSource() }
            Surface(
                shape = shape,
                color = colors.surface.copy(alpha = 0.78f),
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                shadowElevation = 2.dp,
                modifier = btnMod
                    .alpha(if (enabled) 1f else 0.52f)
                    .clickable(
                        enabled = enabled,
                        interactionSource = interaction,
                        indication = ripple(),
                        onClick = onClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.defaultMinSize(minHeight = hDp),
                ) {
                    labelRow(colors.onSurface)
                }
            }
        }

        else -> {
        val fill = LocalSUITheme.current.fill?.takeIf { enabled }
        androidx.compose.material3.Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (fill != null) androidx.compose.ui.graphics.Color.Transparent else colors.primary,
                contentColor = colors.onPrimary,
            ),
            modifier = if (fill != null) btnMod.background(fill, shape) else btnMod,
        ) { labelRow(colors.onPrimary) }
        }
    }
}
