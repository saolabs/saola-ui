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
    androidx.compose.foundation.layout.Column(modifier.suiComponentLayout(layout.copy(hugsInRow = true)).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label.isNotEmpty()) Text(label, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant))
        Box {
            androidx.compose.foundation.layout.Column(
                Modifier.fillMaxWidth()
                    .onSizeChanged { fieldW = it.width }
                    .background(colors.surfaceContainerLowest, RoundedCornerShape(8.dp))
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !disabled) { expanded = true }
            ) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(current ?: placeholder, style = suiTextStyle(16f, 24f, 400, if (current == null) colors.onSurfaceVariant else colors.onSurface), maxLines = 1, modifier = Modifier.weight(1f))
                    CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-down", size = 20.0, color = "inherit") }
                }
            }
            androidx.compose.material3.DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                // rộng bằng ô (Material mặc định co theo chữ dài nhất)
                modifier = Modifier.width(with(androidx.compose.ui.platform.LocalDensity.current) { fieldW.toDp() }),
                containerColor = colors.surfaceContainerLow,
            ) {
                val scope = SUISelectScope(true, { v -> expanded = false; onChange(v) }) { _, _ -> }
                CompositionLocalProvider(LocalSUISelect provides scope) { content() }
            }
        }
    }
}
