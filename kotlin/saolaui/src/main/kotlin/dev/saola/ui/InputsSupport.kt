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

/** Checkbox / Switch / Radio dùng chung: vẽ theo prop (controlled), bấm thì báo giá trị mới. */
@Composable
internal fun SUIToggleRow(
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

/** Select: các SelectOption được dựng hai lần — một lần ẩn để báo nhãn đang chọn, một lần thành mục trong DropdownMenu. */
internal class SUISelectScope(val menu: Boolean, val pick: (String) -> Unit, val report: (String?, String) -> Unit)

internal val LocalSUISelect = androidx.compose.runtime.compositionLocalOf<SUISelectScope?> { null }
