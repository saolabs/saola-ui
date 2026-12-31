package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun SUIListGroup(
    title: String = "",
    subtitle: String = "",
    collapsible: Boolean = false,
    open: Boolean = true,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit = {},
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = RoundedCornerShape(16.dp)
    Column(modifier.suiComponentLayout(layout).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title.isNotEmpty() || trailing != null) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val headMod = if (collapsible) Modifier.weight(1f).clickable(onClick = onToggle).padding(vertical = 4.dp) else Modifier.weight(1f)
                Row(headMod, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        if (title.isNotEmpty()) {
                            Text(title, style = suiTextStyle(13f, 18f, 700, colors.onSurfaceVariant), modifier = Modifier.semantics { heading() })
                        }
                        if (subtitle.isNotEmpty()) {
                            Text(subtitle, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant.copy(alpha = 0.85f)))
                        }
                    }
                    if (collapsible) {
                        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                            SUIIcon(name = if (open) "chevron-down" else "chevron-right", size = 18.0, color = "inherit")
                        }
                    }
                }
                if (trailing != null) trailing()
            }
        }
        if (!collapsible || open) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(shape)
                    .background(colors.surfaceContainerLowest, shape)
                    .border(1.dp, colors.outlineVariant, shape),
            ) {
                CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
            }
        }
    }
}
