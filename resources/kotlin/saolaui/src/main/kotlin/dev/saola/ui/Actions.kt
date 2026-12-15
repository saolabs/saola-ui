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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.saola.kit.SaolaRouter
import dev.saola.kit.SaolaValue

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
    val shape = RoundedCornerShape(SUIShape.radius("md") * theme.radiusScale)
    val enabled = !disabled && !loading
    val contentPad = PaddingValues(horizontal = hPad, vertical = 0.dp)
    val btnMod = modifier
        .suiComponentLayout(layout)
        .let { if (fullWidth) it.fillMaxWidth() else it }
        .minimumInteractiveComponentSize()
        .height(hDp)

    val labelRow: @Composable (Color) -> Unit = { fg ->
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

        else -> androidx.compose.material3.Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            contentPadding = contentPad,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            ),
            modifier = btnMod,
        ) { labelRow(colors.onPrimary) }
    }
}

@Composable
fun SUILink(
    text: String? = null,
    to: String,
    params: SaolaValue = SaolaValue.Null,
    external: Boolean = false,
    underline: String = "hover",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val theme = LocalSUITheme.current
    val uriHandler = LocalUriHandler.current
    val color = if (disabled) theme.colors.onSurface.copy(alpha = 0.45f) else theme.colors.primary

    val mod = modifier
        .suiComponentLayout(layout)
        .clickable(enabled = !disabled) {
            onClick?.invoke()
            if (external) {
                runCatching { uriHandler.openUri(to) }
            } else {
                SaolaRouter.go(to, params)
            }
        }

    CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides color) {
        if (content != null) {
            androidx.compose.foundation.layout.Box(modifier = mod) { content() }
        } else {
            Text(
                text = text ?: "",
                color = color,
                fontSize = (14f * theme.fontScale).sp,
                fontWeight = FontWeight.Medium,
                fontFamily = SUIFont.rememberFamily(),
                textDecoration = if (underline == "always") TextDecoration.Underline else TextDecoration.None,
                modifier = mod,
            )
        }
    }
}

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
    val (bg, fg) = when (variant) {
        "filled" -> colors.primary to colors.onPrimary
        "tonal" -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> Color.Transparent to (if (selected) colors.primary else colors.onSurfaceVariant)
    }
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .suiComponentLayout(layout)
            .size(d)
            .alpha(if (disabled) 0.38f else 1f)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(bg)
            .let { if (variant == "outlined") it.border(1.dp, colors.outline, androidx.compose.foundation.shape.CircleShape) else it }
            .clickable(enabled = !disabled, role = androidx.compose.ui.semantics.Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides fg) {
            SUIIcon(name = icon, size = if (size == "sm") 18.0 else 24.0, color = "inherit")
        }
    }
}
