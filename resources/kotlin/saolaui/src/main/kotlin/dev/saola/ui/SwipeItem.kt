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
fun SUISwipeItem(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val offset = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    var actionsW by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var rowH by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val settle: (Boolean) -> Unit = { open -> scope.launch { offset.animateTo(if (open) -actionsW.toFloat() else 0f) } }
    androidx.compose.foundation.layout.Box(
        modifier.suiComponentLayout(layout).fillMaxWidth().clipToBounds()
            .draggable(
                rememberDraggableState { d -> scope.launch { offset.snapTo((offset.value + d).coerceIn(-actionsW.toFloat(), 0f)) } },
                Orientation.Horizontal,
                onDragStopped = { v -> offset.animateTo(if (offset.value + v * 0.1f < -actionsW / 2f) -actionsW.toFloat() else 0f) },
            )
    ) {
        // không dùng IntrinsicSize (cấm với SubcomposeLayout): đo chiều cao hàng rồi cho cột nút cao bằng
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().onSizeChanged { rowH = it.height }.offset { IntOffset(offset.value.roundToInt(), 0) }) {
            CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
        }
        Row(
            Modifier.align(Alignment.CenterEnd).height(with(density) { rowH.toDp() })
                .onSizeChanged { actionsW = it.width }
                .offset { IntOffset(actionsW + offset.value.roundToInt(), 0) }
        ) {
            CompositionLocalProvider(LocalSUISwipeClose provides { settle(false) }) { actions() }
        }
    }
}
