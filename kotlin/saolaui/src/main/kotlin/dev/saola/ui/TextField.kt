package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable

@Composable
fun SUITextField(
    value: String = "",
    label: String = "",
    placeholder: String = "",
    type: String = "text",
    multiline: Boolean = false,
    rows: Double = 3.0,
    error: String = "",
    name: String = "",
    autocomplete: String = "", // ponytail: chưa nối Android Autofill
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    var text by remember { mutableStateOf(value) }
    // chỉ nhận `value` khi nó đổi, ngay trong lượt vẽ: hiệu ứng chạy trễ ghi giá trị cũ đè chữ vừa gõ (con trỏ nhảy)
    var seen by remember { mutableStateOf(value) }
    if (value != seen) {
        seen = value
        text = value
    }
    var focused by remember { mutableStateOf(false) }
    val accent = when {
        error.isNotEmpty() -> colors.error
        focused -> colors.primary
        else -> colors.outlineVariant
    }
    val keyboard = when (type) {
        "email" -> androidx.compose.ui.text.input.KeyboardType.Email
        "number" -> androidx.compose.ui.text.input.KeyboardType.Decimal
        "tel" -> androidx.compose.ui.text.input.KeyboardType.Phone
        "url" -> androidx.compose.ui.text.input.KeyboardType.Uri
        "password" -> androidx.compose.ui.text.input.KeyboardType.Password
        else -> if (autocomplete == "username") androidx.compose.ui.text.input.KeyboardType.Email else androidx.compose.ui.text.input.KeyboardType.Text
    }
    androidx.compose.foundation.layout.Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().alpha(if (disabled) 0.38f else 1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(12f, 16f, 400, if (error.isEmpty()) colors.onSurfaceVariant else colors.error))
        BasicTextField(
            value = text,
            onValueChange = { text = it; onInput(it) },
            enabled = !disabled,
            singleLine = !multiline,
            minLines = if (multiline) rows.toInt().coerceAtLeast(1) else 1,
            textStyle = suiTextStyle(16f, 24f, 400, colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            visualTransformation = if (type == "password") androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = if (multiline) ImeAction.Default else ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit(text) }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            decorationBox = { inner ->
                androidx.compose.foundation.layout.Column(
                    Modifier.fillMaxWidth()
                        .background(colors.surfaceContainerLowest, RoundedCornerShape(8.dp))
                        .border(if (focused) 2.dp else 1.dp, accent, RoundedCornerShape(8.dp))
                ) {
                    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant))
                        inner()
                    }
                }
            },
        )
        if (error.isNotEmpty()) Text(error, style = suiTextStyle(12f, 16f, 400, colors.error))
    }
}
