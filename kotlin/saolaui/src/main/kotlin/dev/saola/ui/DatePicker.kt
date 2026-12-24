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
                .background(colors.surfaceContainerLowest, RoundedCornerShape(8.dp))
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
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
    val tag = if (dev.saola.saolanative.SaolaAppState.localeRevision > 0) dev.saola.saolanative.SaolaApp.i18n.locale else ""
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
