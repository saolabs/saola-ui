package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
fun SUISearchField(
    placeholder: String = "Tìm kiếm",
    disabled: Boolean = false,
    shape: String = "pill",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    var text by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    val style = suiTextStyle(16f, 24f, 400, colors.onSurface)
    val boxShape = if (shape == "rounded") androidx.compose.foundation.shape.RoundedCornerShape(12.dp) else CircleShape
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth().height(44.dp)
            .background(colors.surfaceContainerLowest, boxShape)
            .border(if (focused) 2.dp else 1.dp, if (focused) colors.primary else colors.outlineVariant, boxShape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "search", size = 20.0, color = "inherit") }
        BasicTextField(
            value = text,
            onValueChange = { text = it; onInput(it) },
            enabled = !disabled,
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit(text.trim()) }),
            modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant))
                    inner()
                }
            },
        )
        if (trailing != null) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { trailing() }
        }
    }
}
