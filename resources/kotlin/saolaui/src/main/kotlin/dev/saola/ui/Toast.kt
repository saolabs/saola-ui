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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup

@Composable
fun SUIToast(
    open: Boolean = false,
    message: String = "",
    action: String = "",
    duration: Double = 3000.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    onAction: () -> Unit = {},
) {
    if (!open) return
    val colors = LocalSUITheme.current.colors
    if (duration > 0) LaunchedEffect(Unit) { kotlinx.coroutines.delay(duration.toLong()); onClose() }
    val lift = with(LocalDensity.current) { 24.dp.roundToPx() }
    // Popup chỉ chiếm chỗ của thanh báo: phía sau vẫn chạm được
    // ô neo 0×0 không chiếm gap của Stack cha (như web: lớp phủ không nằm trong luồng)
    Box(Modifier.suiComponentLayout(SUILayoutProps(hidden = true))) {
    // canh theo cửa sổ, không theo ô neo (ô neo nằm đâu đó giữa trang)
    val bottom = remember(lift) {
        object : androidx.compose.ui.window.PopupPositionProvider {
            override fun calculatePosition(anchorBounds: androidx.compose.ui.unit.IntRect, windowSize: androidx.compose.ui.unit.IntSize, layoutDirection: androidx.compose.ui.unit.LayoutDirection, popupContentSize: androidx.compose.ui.unit.IntSize) =
                IntOffset((windowSize.width - popupContentSize.width) / 2, windowSize.height - popupContentSize.height - lift)
        }
    }
    Popup(popupPositionProvider = bottom) {
        Row(
            modifier.suiComponentLayout(layout).padding(horizontal = 16.dp).fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(colors.inverseSurface, RoundedCornerShape(4.dp))
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(message, style = suiTextStyle(14f, 20f, 400, colors.inverseOnSurface), modifier = Modifier.weight(1f).padding(vertical = 10.dp))
            if (action.isNotEmpty()) {
                TextButton(onClick = onAction) { Text(action, style = suiTextStyle(14f, 20f, 500, colors.inversePrimary)) }
            }
        }
    }
    }
}
