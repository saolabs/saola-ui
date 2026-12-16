package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio

@Composable
fun SUIListItem(
    headline: String,
    supporting: String = "",
    icon: String = "",
    selected: Boolean = false,
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    val fg = if (selected) colors.onSecondaryContainer else colors.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .suiComponentLayout(layout)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(CircleShape)
            .background(if (selected) colors.secondaryContainer else Color.Transparent)
            .clickable(enabled = !disabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .alpha(if (disabled) 0.38f else 1f),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
            when {
                leading != null -> leading()
                icon.isNotEmpty() -> SUIIcon(name = icon, size = 20.0, color = "inherit")
            }
        }
        Column(Modifier.weight(1f)) {
            Text(headline, style = suiTextStyle(16f, 24f, 400, fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (supporting.isNotEmpty()) {
                Text(supporting, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { trailing() }
        }
    }
}

@Composable
fun SUISectionHeader(
    title: String,
    subtitle: String = "",
    chevron: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().defaultMinSize(minHeight = 44.dp)
            .clickable(onClick = onClick)
            .semantics { heading() },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = suiTextStyle(22f, 28f, 700, colors.onSurface))
            if (chevron) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-right", size = 20.0, color = "inherit") }
        }
        if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant))
    }
}

@Composable
fun SUICover(
    title: String,
    subtitle: String = "",
    color: String = "#334155",
    src: String = "",
    ratio: Double = 0.68,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val fill = SUIOklch.fromHex(color)?.let { SUIOklch.color(it.l, it.c, it.h) } ?: Color.Gray
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
    androidx.compose.foundation.layout.Box(
        modifier.suiComponentLayout(layout).fillMaxWidth()
            .aspectRatio(ratio.toFloat())
            .shadow(3.dp, shape)
            .clip(shape)
            .background(fill)
            .clickable(onClick = onClick)
            .semantics { contentDescription = title },
    ) {
        if (src.isNotEmpty()) {
            SUIImage(src = src, fit = "cover")
        } else {
            // chữ và lề co theo bề ngang bìa (khớp web: 12.5% / 9% / lề 9% / khoảng 3%)
            androidx.compose.foundation.layout.BoxWithConstraints {
                // khung cha không giới hạn bề ngang (đo intrinsic, cuộn ngang) → coi như bìa 140dp, tránh lề vô hạn
                val w = if (constraints.hasBoundedWidth) maxWidth.value else 140f
                Column(Modifier.padding((w * 0.09f).dp), verticalArrangement = Arrangement.spacedBy((w * 0.03f).dp)) {
                    Text(title, style = suiTextStyle(w * 0.125f, w * 0.156f, 700, Color.White))
                    if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(w * 0.09f, w * 0.117f, 400, Color.White.copy(alpha = 0.85f)))
                }
            }
        }
    }
}

@Composable
fun SUIRating(
    value: String,
    count: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    val style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant)
    Row(modifier.suiComponentLayout(layout), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "star", size = 14.0, color = "inherit") }
        Text(value, style = style)
        if (count.isNotEmpty()) Text("($count)", style = style)
    }
}

@Composable
fun SUIBadge(
    label: String,
    tone: String = "primary",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    val (bg, fg) = when (tone) {
        "neutral" -> colors.surfaceContainerHighest to colors.onSurfaceVariant
        "error" -> colors.error to colors.onError
        else -> colors.primary to colors.onPrimary
    }
    Text(
        label,
        style = suiTextStyle(11f, 16f, 700, fg),
        maxLines = 1,
        modifier = modifier.suiComponentLayout(layout).height(18.dp).background(bg, CircleShape).padding(horizontal = 7.dp, vertical = 1.dp),
    )
}
