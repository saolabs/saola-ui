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
