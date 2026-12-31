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
fun SUISectionHeader(
    title: String,
    subtitle: String = "",
    chevron: Boolean = false,
    actionLabel: String = "",
    collapsible: Boolean = false,
    open: Boolean = true,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onAction: () -> Unit = {},
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    if (actionLabel.isNotEmpty() || trailing != null) {
        Row(modifier.suiComponentLayout(layout).fillMaxWidth().defaultMinSize(minHeight = 32.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, style = suiTextStyle(14f, 20f, 700, colors.onSurfaceVariant), modifier = Modifier.semantics { heading() })
                if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(13f, 18f, 400, colors.onSurfaceVariant))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                trailing?.invoke()
                if (actionLabel.isNotEmpty()) Text("$actionLabel →", style = suiTextStyle(13f, 20f, 600, colors.primary), modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
            }
        }
        return
    }
    Column(
        modifier.suiComponentLayout(layout).fillMaxWidth().defaultMinSize(minHeight = 44.dp)
            .clickable(onClick = onClick)
            .semantics { heading() },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = suiTextStyle(22f, 28f, 700, colors.onSurface))
                if (chevron && !collapsible) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-right", size = 20.0, color = "inherit") }
            }
            if (collapsible) CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                SUIIcon(name = if (open) "chevron-down" else "chevron-right", size = 18.0, color = "inherit")
            }
        }
        if (subtitle.isNotEmpty()) Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant))
    }
}
