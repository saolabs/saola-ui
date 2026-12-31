package dev.saola.ui
import dev.saola.saolanative.SaolaRouter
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
fun SUIMenuItem(
    label: String,
    icon: String = "",
    destructive: Boolean = false,
    disabled: Boolean = false,
    href: String = "",
    selected: Boolean = false,
    subtitle: String = "",
    divider: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val close = LocalSUIMenuClose.current
    val tint = if (destructive) colors.error else colors.onSurface
    if (divider) {
        androidx.compose.material3.HorizontalDivider(color = colors.outlineVariant)
    }
    DropdownMenuItem(
        text = {
            androidx.compose.foundation.layout.Column {
                Text(label, style = suiTextStyle(14f, 20f, if (selected) 600 else 400, tint))
                if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant))
            }
        },
        onClick = { close(); onClick(); if (href.isNotEmpty()) SaolaRouter.open(href) },
        enabled = !disabled,
        modifier = modifier.suiComponentLayout(layout),
        leadingIcon = if (icon.isEmpty()) null else ({
            CompositionLocalProvider(LocalContentColor provides if (destructive) colors.error else colors.onSurfaceVariant) { SUIIcon(name = icon, size = 20.0, color = "inherit") }
        }),
        trailingIcon = if (!selected) null else ({ SUIIcon(name = "check", size = 20.0, color = "inherit") }),
        colors = MenuDefaults.itemColors(),
    )
}
