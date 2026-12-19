package dev.saola.ui
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import dev.saola.saolanative.SaolaValue
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    variant: String = "plain",
    lines: Double = 1.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    val fg = if (selected) colors.onSecondaryContainer else colors.onSurface
    val outlined = variant == "outlined"
    val shape = if (outlined) androidx.compose.foundation.shape.RoundedCornerShape(SUIShape.radius("lg")) else CircleShape
    val max = lines.toInt().coerceAtLeast(1)
    Row(
        verticalAlignment = if (outlined) Alignment.Top else Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .suiComponentLayout(layout)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (selected) colors.secondaryContainer else if (outlined) colors.surfaceContainerLowest else Color.Transparent)
            .then(if (outlined) Modifier.border(1.dp, colors.outlineVariant, shape) else Modifier)
            .clickable(enabled = !disabled, onClick = onClick)
            .padding(horizontal = if (outlined) 12.dp else 16.dp, vertical = if (outlined) 14.dp else 8.dp)
            .alpha(if (disabled) 0.38f else 1f),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
            when {
                leading != null -> leading()
                icon.isNotEmpty() -> SUIIcon(name = icon, size = 20.0, color = "inherit")
            }
        }
        Column(Modifier.weight(1f)) {
            Text(headline, style = suiTextStyle(16f, 24f, 400, fg), maxLines = max.coerceAtMost(2), overflow = TextOverflow.Ellipsis)
            if (supporting.isNotEmpty()) {
                Text(supporting, style = suiTextStyle(12f, 16f, 400, colors.onSurfaceVariant), maxLines = max, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { trailing() }
        }
    }
}
