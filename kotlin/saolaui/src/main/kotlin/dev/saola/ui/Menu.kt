package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup

@Composable
fun SUIMenu(
    icon: String = "more-vertical",
    label: String = "",
    caret: Boolean = false,
    collapse: Boolean = false,
    placement: String = "bottom",
    ariaLabel: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.suiComponentLayout(layout)) {
        val iconOnly = collapse && icon != "more-vertical" && LocalConfiguration.current.screenWidthDp <= 480
        if (label.isEmpty() || iconOnly) {
            // như web: nút chỉ có icon rộng 48; `collapse` bỏ nhãn thì icon giữ cỡ 18 của nút có nhãn
            SUIIconButton(
                icon = icon, label = ariaLabel.ifEmpty { label.ifEmpty { "Thêm" } }, size = if (label.isEmpty()) "md" else "sm",
                modifier = if (label.isEmpty()) Modifier.size(48.dp) else Modifier, onClick = { expanded = true },
            )
        } else {
            Row(
                Modifier.clickable { expanded = true }.padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != "more-vertical") CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = icon, size = 18.0, color = "inherit") }
                // một dòng như bản SwiftUI; weight để mũi tên không bị nhãn dài đẩy mất
                Text(label, modifier = Modifier.weight(1f, fill = false), style = suiTextStyle(14f, 20f, 600, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (caret) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-down", size = 15.0, color = "inherit") }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.surfaceContainerLow) {
            CompositionLocalProvider(LocalSUIMenuClose provides { expanded = false }, LocalSUIInFlexLayout provides false) { content() }
        }
    }
}
