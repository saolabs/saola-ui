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
