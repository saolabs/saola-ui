package dev.saola.ui
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.saola.saolanative.SaolaRouter
import dev.saola.saolanative.SaolaValue

@Composable
fun SUIChip(
    label: String,
    icon: String = "",
    selected: Boolean = false,
    disabled: Boolean = false,
    closable: Boolean = false,
    closeLabel: String = "Gỡ",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onClose: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    val lead = if (selected && !closable) "check" else icon
    val fg = if (selected) colors.onSecondaryContainer else colors.onSurface
    var mod = modifier.suiComponentLayout(layout).height(32.dp).clip(shape)
        .background(if (selected) colors.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent, shape)
    if (!selected) mod = mod.border(1.dp, colors.outlineVariant, shape)
    androidx.compose.foundation.layout.Row(
        mod.clickable(enabled = !disabled, onClick = onClick)
            .padding(start = if (lead.isEmpty()) 16.dp else 8.dp, end = if (closable) 0.dp else 16.dp)
            .alpha(if (disabled) 0.38f else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (lead.isNotEmpty()) CompositionLocalProvider(LocalContentColor provides fg) { SUIIcon(name = lead, size = 18.0, color = "inherit") }
        Text(label, style = suiTextStyle(14f, 20f, 500, fg), maxLines = 1)
        if (closable) androidx.compose.foundation.layout.Box(
            Modifier.size(32.dp).clickable(enabled = !disabled, onClick = onClose).semantics { contentDescription = "$closeLabel $label" },
            contentAlignment = Alignment.Center,
        ) { CompositionLocalProvider(LocalContentColor provides fg) { SUIIcon(name = "close", size = 16.0, color = "inherit") } }
    }
}
