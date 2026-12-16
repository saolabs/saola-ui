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

@Composable
fun SUISearchField(
    placeholder: String = "Tìm kiếm",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    var text by remember { mutableStateOf("") }
    val style = suiTextStyle(16f, 24f, 400, colors.onSurface)
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth().height(44.dp)
            .background(colors.surfaceContainerHigh, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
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
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant))
                    inner()
                }
            },
        )
    }
}

/** Checkbox / Switch / Radio dùng chung: vẽ theo prop (controlled), bấm thì báo giá trị mới. */
@Composable
private fun SUIToggleRow(
    label: String,
    disabled: Boolean,
    role: androidx.compose.ui.semantics.Role,
    selected: Boolean,
    layout: SUILayoutProps,
    modifier: Modifier,
    action: () -> Unit,
    mark: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    Row(
        modifier.suiComponentLayout(layout)
            .heightIn(min = 48.dp)
            .selectable(selected = selected, enabled = !disabled, role = role, onClick = action)
            .alpha(if (disabled) 0.38f else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        mark()
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(16f, 24f, 400, colors.onSurface))
    }
}

@Composable
fun SUICheckbox(
    checked: Boolean = false,
    label: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = RoundedCornerShape(3.dp)
    SUIToggleRow(label, disabled, androidx.compose.ui.semantics.Role.Checkbox, checked, layout, modifier, { onChange(!checked) }) {
        Box(
            Modifier.size(18.dp)
                .background(if (checked) colors.primary else androidx.compose.ui.graphics.Color.Transparent, shape)
                .border(2.dp, if (checked) colors.primary else colors.onSurfaceVariant, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) CompositionLocalProvider(LocalContentColor provides colors.onPrimary) { SUIIcon(name = "check", size = 14.0, color = "inherit", weight = 3.0) }
        }
    }
}

@Composable
fun SUISwitch(
    checked: Boolean = false,
    label: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    SUIToggleRow(label, disabled, androidx.compose.ui.semantics.Role.Switch, checked, layout, modifier, { onChange(!checked) }) {
        Box(
            Modifier.size(52.dp, 32.dp)
                .background(if (checked) colors.primary else colors.surfaceContainerHighest, CircleShape)
                .border(2.dp, if (checked) colors.primary else colors.outline, CircleShape)
                .padding(horizontal = if (checked) 4.dp else 6.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(if (checked) 24.dp else 16.dp).background(if (checked) colors.onPrimary else colors.outline, CircleShape))
        }
    }
}

@Composable
fun SUIRadio(
    checked: Boolean = false,
    label: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    SUIToggleRow(label, disabled, androidx.compose.ui.semantics.Role.RadioButton, checked, layout, modifier, { if (!checked) onSelect() }) {
        Box(Modifier.size(20.dp).border(2.dp, if (checked) colors.primary else colors.onSurfaceVariant, CircleShape), contentAlignment = Alignment.Center) {
            if (checked) Box(Modifier.size(10.dp).background(colors.primary, CircleShape))
        }
    }
}

@Composable
fun SUITextField(
    value: String = "",
    label: String = "",
    placeholder: String = "",
    type: String = "text",
    multiline: Boolean = false,
    rows: Double = 3.0,
    error: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onInput: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    var text by remember { mutableStateOf(value) }
    androidx.compose.runtime.LaunchedEffect(value) { if (value != text) text = value }
    var focused by remember { mutableStateOf(false) }
    val accent = when {
        error.isNotEmpty() -> colors.error
        focused -> colors.primary
        else -> colors.onSurfaceVariant
    }
    val keyboard = when (type) {
        "email" -> androidx.compose.ui.text.input.KeyboardType.Email
        "number" -> androidx.compose.ui.text.input.KeyboardType.Decimal
        "tel" -> androidx.compose.ui.text.input.KeyboardType.Phone
        "url" -> androidx.compose.ui.text.input.KeyboardType.Uri
        "password" -> androidx.compose.ui.text.input.KeyboardType.Password
        else -> androidx.compose.ui.text.input.KeyboardType.Text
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
                        .background(colors.surfaceContainerHighest, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                ) {
                    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) Text(placeholder, style = suiTextStyle(16f, 24f, 400, colors.onSurfaceVariant))
                        inner()
                    }
                    Box(Modifier.fillMaxWidth().height(if (focused) 2.dp else 1.dp).background(accent))
                }
            },
        )
        if (error.isNotEmpty()) Text(error, style = suiTextStyle(12f, 16f, 400, colors.error))
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SUISlider(
    value: Double = 0.0,
    min: Double = 0.0,
    max: Double = 100.0,
    step: Double = 1.0,
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Double) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val hi = maxOf(min + step, max)
    val steps = if (step > 0) (((hi - min) / step).toInt() - 1).coerceAtLeast(0) else 0
    androidx.compose.material3.Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.toDouble()) },
        valueRange = min.toFloat()..hi.toFloat(),
        steps = if (steps > 200) 0 else steps,
        enabled = !disabled,
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth(),
        // thumb tròn + thanh 4dp như web/iOS (Slider M3 mặc định vẽ thanh dày và thumb dạng vạch)
        thumb = { Box(Modifier.size(20.dp).background(colors.primary, CircleShape)) },
        track = { state ->
            val span = state.valueRange.endInclusive - state.valueRange.start
            val f = if (span > 0f) ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f) else 0f
            Box(Modifier.fillMaxWidth().height(4.dp).background(colors.secondaryContainer, CircleShape)) {
                Box(Modifier.fillMaxWidth(f).height(4.dp).background(colors.primary, CircleShape))
            }
        },
    )
}

@Composable
fun SUISegment(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    // con chia đều bề ngang như flex: 1 của web
    androidx.compose.ui.layout.Layout(
        content = { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } },
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth().height(40.dp).background(colors.surfaceContainerHigh, CircleShape).padding(4.dp),
    ) { measurables, constraints ->
        val gap = 4.dp.roundToPx()
        val n = measurables.size.coerceAtLeast(1)
        val w = ((constraints.maxWidth - gap * (n - 1)) / n).coerceAtLeast(0)
        val placeables = measurables.map { it.measure(androidx.compose.ui.unit.Constraints.fixed(w, constraints.maxHeight)) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEachIndexed { i, p -> p.placeRelative(i * (w + gap), 0) }
        }
    }
}

@Composable
fun SUISegmentItem(
    label: String,
    icon: String = "",
    selected: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val fg = if (selected) colors.onSurface else colors.onSurfaceVariant
    var mod = modifier.suiComponentLayout(layout)
    if (selected) mod = mod.shadow(1.dp, CircleShape).background(colors.surface, CircleShape)
    Row(
        mod.clip(CircleShape).selectable(selected = selected, role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (icon.isNotEmpty()) CompositionLocalProvider(LocalContentColor provides fg) { SUIIcon(name = icon, size = 18.0, color = "inherit") }
        Text(label, style = suiTextStyle(14f, 20f, 500, fg), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}
