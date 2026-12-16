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
fun SUIReorderItem(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val st = LocalSUIReorder.current
    val colors = LocalSUITheme.current.colors
    val id = androidx.compose.runtime.remember { Any() }
    val dragging = st != null && st.dragging === id
    // dạt chỗ có hiệu ứng khi đang kéo; lúc thả về 0 ngay (danh sách đã xếp lại đúng chỗ đang đứng)
    val shift by androidx.compose.animation.core.animateFloatAsState(
        st?.shift(id) ?: 0f,
        if (st?.dragging != null) androidx.compose.animation.core.spring() else androidx.compose.animation.core.snap(),
        label = "reorderShift",
    )
    androidx.compose.runtime.DisposableEffect(st) { onDispose { st?.frames?.remove(id) } }
    Row(
        modifier.suiComponentLayout(layout).fillMaxWidth()
            // modifier ngoài: vị trí chưa cộng phần dịch của graphicsLayer
            .onGloballyPositioned { c -> if (st != null && st.dragging == null) c.boundsInRoot().let { st.frames[id] = it.top to it.height } }
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = if (dragging) st!!.dy else shift }
            .then(if (dragging) Modifier.shadow(8.dp, RoundedCornerShape(12.dp)).background(colors.surfaceContainerHigh, RoundedCornerShape(12.dp)) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
            CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        }
        androidx.compose.foundation.layout.Box(
            Modifier.size(48.dp).semantics { contentDescription = "Kéo để sắp xếp" }.pointerInput(st) {
                detectDragGestures(
                    onDragStart = { st?.dragging = id; st?.dy = 0f },
                    onDragEnd = { st?.drop(id) },
                    onDragCancel = { st?.drop(id) },
                ) { change, drag -> change.consume(); st?.let { it.dy += drag.y } }
            },
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "grip", size = 20.0, color = "inherit") }
        }
    }
}
