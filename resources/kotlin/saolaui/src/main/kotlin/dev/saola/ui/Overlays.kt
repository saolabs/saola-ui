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

// Lớp phủ dùng cửa sổ của Compose (Dialog, ModalBottomSheet, Popup, DropdownMenu): component nằm đâu trong cây cũng phủ cả màn,
// không cần tầng phủ riêng. Tất cả controlled: view giữ `open`, nghe sự kiện đóng.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SUIModal(
    open: Boolean = false,
    title: String = "",
    variant: String = "sheet",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    if (!open) return
    val colors = LocalSUITheme.current.colors
    val panel: @Composable () -> Unit = {
        Column(modifier.suiComponentLayout(layout).fillMaxWidth()) {
            if (title.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = suiTextStyle(22f, 28f, 400, colors.onSurface), modifier = Modifier.weight(1f))
                    SUIIconButton(icon = "close", label = "Đóng", onClick = onClose)
                }
            }
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
        }
    }
    if (variant == "dialog") {
        // như web: min(560px, 100% - 48px)
        Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.padding(horizontal = 24.dp).widthIn(max = 560.dp).background(colors.surfaceContainerHigh, RoundedCornerShape(28.dp))) { panel() }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onClose,
            sheetState = rememberModalBottomSheetState(),
            containerColor = colors.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) { panel() }
    }
}

@Composable
fun SUIAlert(
    open: Boolean = false,
    title: String = "",
    message: String = "",
    confirm: String = "OK",
    cancel: String = "",
    destructive: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onConfirm: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    if (!open) return
    val colors = LocalSUITheme.current.colors
    AlertDialog(
        onDismissRequest = onCancel,
        modifier = modifier.suiComponentLayout(layout),
        containerColor = colors.surfaceContainerHigh,
        title = if (title.isEmpty()) null else ({ Text(title, style = suiTextStyle(24f, 32f, 400, colors.onSurface)) }),
        text = if (message.isEmpty()) null else ({ Text(message, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant)) }),
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirm, style = suiTextStyle(14f, 20f, 500, if (destructive) colors.error else colors.primary)) }
        },
        dismissButton = if (cancel.isEmpty()) null else ({
            TextButton(onClick = onCancel) { Text(cancel, style = suiTextStyle(14f, 20f, 500, colors.primary)) }
        }),
    )
}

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

@Composable
fun SUILoading(
    open: Boolean = false,
    message: String = "",
    duration: Double = 0.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
) {
    if (!open) return
    val colors = LocalSUITheme.current.colors
    if (duration > 0) LaunchedEffect(Unit) { kotlinx.coroutines.delay(duration.toLong()); onClose() }
    Dialog(onDismissRequest = {}, properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Row(
            modifier.suiComponentLayout(layout).background(colors.surfaceContainerHigh, RoundedCornerShape(16.dp)).padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SUISpinner(size = 32.0)
            if (message.isNotEmpty()) Text(message, style = suiTextStyle(16f, 24f, 400, colors.onSurface))
        }
    }
}

/** Mục menu gọi để đóng menu chứa nó. */
internal val LocalSUIMenuClose = compositionLocalOf<() -> Unit> { {} }

@Composable
fun SUIMenu(
    icon: String = "more-vertical",
    label: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.suiComponentLayout(layout)) {
        if (label.isEmpty()) {
            SUIIconButton(icon = icon, label = "Thêm", onClick = { expanded = true })
        } else {
            TextButton(onClick = { expanded = true }) { Text(label, style = suiTextStyle(14f, 20f, 500, colors.primary)) }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.surfaceContainer) {
            CompositionLocalProvider(LocalSUIMenuClose provides { expanded = false }, LocalSUIInFlexLayout provides false) { content() }
        }
    }
}

@Composable
fun SUIMenuItem(
    label: String,
    icon: String = "",
    destructive: Boolean = false,
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val close = LocalSUIMenuClose.current
    val tint = if (destructive) colors.error else colors.onSurface
    DropdownMenuItem(
        text = { Text(label, style = suiTextStyle(14f, 20f, 400, tint)) },
        onClick = { close(); onClick() },
        enabled = !disabled,
        modifier = modifier.suiComponentLayout(layout),
        leadingIcon = if (icon.isEmpty()) null else ({
            CompositionLocalProvider(LocalContentColor provides if (destructive) colors.error else colors.onSurfaceVariant) { SUIIcon(name = icon, size = 20.0, color = "inherit") }
        }),
        colors = MenuDefaults.itemColors(),
    )
}
