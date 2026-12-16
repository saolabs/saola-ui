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

/** Select: các SelectOption được dựng hai lần — một lần ẩn để báo nhãn đang chọn, một lần thành mục trong DropdownMenu. */
internal class SUISelectScope(val menu: Boolean, val pick: (String) -> Unit, val report: (String?, String) -> Unit)

internal val LocalSUISelect = androidx.compose.runtime.compositionLocalOf<SUISelectScope?> { null }

@Composable
fun SUISelect(
    label: String = "",
    placeholder: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    var expanded by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<String?>(null) }
    var fieldW by remember { mutableStateOf(0) }
    // report(nhãn mới, nhãn cũ): nhãn cũ chỉ xoá khi vẫn đang là nhãn hiện tại (mục khác đã báo trước thì giữ)
    val registry = remember { SUISelectScope(false, {}) { now, was -> if (now != null) current = now else if (current == was) current = null } }
    CompositionLocalProvider(LocalSUISelect provides registry) { content() }
    androidx.compose.foundation.layout.Column(modifier.suiComponentLayout(layout).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant))
        Box {
            androidx.compose.foundation.layout.Column(
                Modifier.fillMaxWidth()
                    .onSizeChanged { fieldW = it.width }
                    .background(colors.surfaceContainerHighest, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .clickable(enabled = !disabled) { expanded = true }
            ) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(current ?: placeholder, style = suiTextStyle(16f, 24f, 400, if (current == null) colors.onSurfaceVariant else colors.onSurface), maxLines = 1, modifier = Modifier.weight(1f))
                    CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-down", size = 20.0, color = "inherit") }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.onSurfaceVariant))
            }
            androidx.compose.material3.DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                // rộng bằng ô (Material mặc định co theo chữ dài nhất)
                modifier = Modifier.width(with(androidx.compose.ui.platform.LocalDensity.current) { fieldW.toDp() }),
                containerColor = colors.surfaceContainer,
            ) {
                val scope = SUISelectScope(true, { v -> expanded = false; onChange(v) }) { _, _ -> }
                CompositionLocalProvider(LocalSUISelect provides scope) { content() }
            }
        }
    }
}

@Composable
fun SUISelectOption(
    value: String,
    label: String,
    selected: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val scope = LocalSUISelect.current ?: return
    if (!scope.menu) {
        androidx.compose.runtime.DisposableEffect(selected, label) {
            if (selected) scope.report(label, label)
            onDispose { if (selected) scope.report(null, label) }
        }
        return
    }
    val colors = LocalSUITheme.current.colors
    androidx.compose.material3.DropdownMenuItem(
        text = { Text(label, style = suiTextStyle(14f, 20f, if (selected) 500 else 400, if (selected) colors.primary else colors.onSurface)) },
        onClick = { scope.pick(value) },
        modifier = modifier.suiComponentLayout(layout),
        trailingIcon = if (!selected) null else ({
            CompositionLocalProvider(LocalContentColor provides colors.primary) { SUIIcon(name = "check", size = 20.0, color = "inherit") }
        }),
    )
}

/** value: date = `yyyy-MM-dd`, time = `HH:mm` (như input gốc của web). Ô hiện giá trị, chạm mở hộp chọn của Material 3. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SUIDatePicker(
    value: String = "",
    mode: String = "date",
    label: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    var open by remember { mutableStateOf(false) }
    val time = mode == "time"
    val shown = if (time) value else runCatching { java.time.LocalDate.parse(value).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(value)
    androidx.compose.foundation.layout.Column(modifier.suiComponentLayout(layout).fillMaxWidth().alpha(if (disabled) 0.38f else 1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant))
        androidx.compose.foundation.layout.Column(
            Modifier.fillMaxWidth()
                .background(colors.surfaceContainerHighest, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                .clickable(enabled = !disabled) { open = true }
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 10.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // ô hẹp (hai ô chia đôi hàng ở 320dp): chữ co từ 16 xuống 11sp thay vì bị cắt
                androidx.compose.foundation.text.BasicText(
                    shown,
                    style = suiTextStyle(16f, 24f, 400, colors.onSurface),
                    maxLines = 1,
                    autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 16.sp),
                    modifier = Modifier.weight(1f),
                )
                CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = if (time) "clock" else "calendar", size = 20.0, color = "inherit") }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.onSurfaceVariant))
        }
    }
    if (!open) return
    // hộp thoại là cửa sổ riêng, tự đặt lại LocalContext/LocalConfiguration: ghi đè ngôn ngữ phải nằm trong từng ô của nó
    val ok: @Composable (() -> Unit) -> Unit = { act -> SUIAppLocale { androidx.compose.material3.TextButton(onClick = act) { Text(androidx.compose.ui.res.stringResource(android.R.string.ok), style = suiTextStyle(14f, 20f, 500, colors.primary)) } } }
    val dismiss: @Composable () -> Unit = { SUIAppLocale { androidx.compose.material3.TextButton(onClick = { open = false }) { Text(androidx.compose.ui.res.stringResource(android.R.string.cancel), style = suiTextStyle(14f, 20f, 500, colors.primary)) } } }
    if (time) {
        val t = runCatching { java.time.LocalTime.parse(value) }.getOrElse { java.time.LocalTime.now() }
        val st = androidx.compose.material3.rememberTimePickerState(t.hour, t.minute, true)
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { open = false },
            confirmButton = { ok { open = false; onChange("%02d:%02d".format(st.hour, st.minute)) } },
            dismissButton = dismiss,
            text = { SUIAppLocale { androidx.compose.material3.TimePicker(st) } },
        )
    } else {
        val d = runCatching { java.time.LocalDate.parse(value) }.getOrElse { java.time.LocalDate.now() }
        val st = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = d.toEpochDay() * 86_400_000L)
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { ok { open = false; st.selectedDateMillis?.let { onChange(java.time.LocalDate.ofEpochDay(it / 86_400_000L).toString()) } } },
            dismissButton = dismiss,
        ) { SUIAppLocale { androidx.compose.material3.DatePicker(st) } }
    }
}

/**
 * Chữ của bộ chọn hệ thống (tháng, thứ, «Select date», OK/Huỷ) theo ngôn ngữ app (`SaolaApp.i18n`) thay vì ngôn ngữ máy.
 * App chưa nạp cấu hình ngôn ngữ nào (localeRevision = 0) thì giữ ngôn ngữ máy.
 */
@Composable
private fun SUIAppLocale(content: @Composable () -> Unit) {
    val tag = if (dev.saola.kit.SaolaAppState.localeRevision > 0) dev.saola.kit.SaolaApp.i18n.locale else ""
    if (tag.isEmpty()) return content()
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val base = androidx.compose.ui.platform.LocalConfiguration.current
    val cfg = remember(tag, base) { android.content.res.Configuration(base).apply { setLocale(java.util.Locale.forLanguageTag(tag)) } }
    val local = remember(cfg, ctx) { ctx.createConfigurationContext(cfg) }
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalConfiguration provides cfg,
        androidx.compose.ui.platform.LocalContext provides local,
        content = content,
    )
}
