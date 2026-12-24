package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun SUIPagination(
    page: Double = 1.0,
    pages: Double = 1.0,
    previousLabel: String = "Trang trước",
    nextLabel: String = "Trang sau",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Double) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        SUIPageButton("chevron-left", previousLabel, page > 1) { onChange(page - 1) }
        Text("${page.toInt()} / ${pages.toInt()}", style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant))
        SUIPageButton("chevron-right", nextLabel, page < pages) { onChange(page + 1) }
    }
}

@Composable
private fun SUIPageButton(icon: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = LocalSUITheme.current.colors
    Box(
        Modifier.size(44.dp).alpha(if (enabled) 1f else 0.38f).clip(CircleShape).border(1.dp, colors.outlineVariant, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) { SUIIcon(name = icon, size = 20.0, color = "inherit", label = label) }
    }
}
