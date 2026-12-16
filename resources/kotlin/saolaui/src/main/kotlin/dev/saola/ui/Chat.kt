package dev.saola.ui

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
fun SUIMessage(
    role: String = "assistant",
    name: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp, if (role == "user") Alignment.End else Alignment.Start),
        verticalAlignment = Alignment.Top,
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth(),
    ) {
        if (role == "user") {
            Spacer(Modifier.widthIn(min = 64.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.background(colors.primaryContainer, RoundedCornerShape(SUIShape.radius("lg"))).padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.onPrimaryContainer) { content() }
            }
        } else {
            if (name.isNotEmpty()) SUIAvatar(name = name, size = 32.0)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).padding(top = 4.dp)) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
        }
    }
}

@Composable
fun SUIComposer(
    placeholder: String = "",
    disabled: Boolean = false,
    maxRows: Double = 6.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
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
    val style = suiTextStyle(16f, 24f, 400, colors.onSurface)
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .suiComponentLayout(layout)
            .fillMaxWidth()
            .background(colors.surfaceContainerHigh, RoundedCornerShape(SUIShape.radius("xl")))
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
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp).padding(vertical = 8.dp),
            decorationBox = { inner ->
                if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant))
                inner()
            },
        )
        SUIIconButton(icon = "send", label = "Gửi", variant = "filled", disabled = disabled || text.isBlank(), onClick = send)
    }
}
