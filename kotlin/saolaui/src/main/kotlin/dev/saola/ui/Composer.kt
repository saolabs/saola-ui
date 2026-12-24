package dev.saola.ui
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun SUIComposer(
    placeholder: String = "",
    disabled: Boolean = false,
    maxRows: Double = 6.0,
    sendIcon: String = "send",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    var text by rememberSaveable { mutableStateOf("") }
    val send = {
        val t = text.trim()
        if (t.isNotEmpty() && !disabled) {
            onSend(t)
            text = ""
        }
    }
    var focused by remember { mutableStateOf(false) }
    val style = suiTextStyle(16f, 24f, 400, colors.onSurface)
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            // không co khi vùng cuộn bên trên chiếm hết chỗ (web: min-height auto của flex item), nếu không chữ bị cắt
            .suiComponentLayout(layout.copy(shrink = 0f))
            .fillMaxWidth()
            .background(colors.surfaceContainerLowest, RoundedCornerShape(SUIShape.radius("xl")))
            .border(if (focused) 2.dp else 1.dp, if (focused) colors.primary else colors.outlineVariant, RoundedCornerShape(SUIShape.radius("xl")))
            .padding(start = if (leading != null) 8.dp else 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
    ) {
        if (leading != null) leading()
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            enabled = !disabled,
            textStyle = style,
            maxLines = maxRows.toInt().coerceAtLeast(1),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused }.defaultMinSize(minHeight = 40.dp).padding(vertical = 8.dp),
            decorationBox = { inner ->
                if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                inner()
            },
        )
        if (trailing != null) trailing()
        SUIIconButton(icon = sendIcon, label = "Gửi", variant = "filled", disabled = disabled || text.isBlank(), onClick = send)
    }
}
