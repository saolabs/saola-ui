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

val LocalSUISwipeClose = androidx.compose.runtime.compositionLocalOf<() -> Unit> { {} }

class SUIReorderState {
    val frames = androidx.compose.runtime.mutableStateMapOf<Any, Pair<Float, Float>>()
    var dragging by androidx.compose.runtime.mutableStateOf<Any?>(null)
    var dy by androidx.compose.runtime.mutableFloatStateOf(0f)
    var onReorder: (SaolaValue) -> Unit = {}

    private fun ordered() = frames.entries.sortedBy { it.value.first }.map { it.key }

    /** (chỉ số cũ, chỉ số đích) của mục đang kéo, theo tâm các mục lúc chưa kéo */
    private fun move(id: Any): Pair<Int, Int>? {
        val f = frames[id] ?: return null
        val ids = ordered()
        val from = ids.indexOf(id)
        if (from < 0) return null
        val y = f.first + f.second / 2 + dy
        return from to ids.count { it !== id && frames[it]!!.let { r -> r.first + r.second / 2 } < y }
    }

    /** mục khác dạt đi một chiều cao của mục đang kéo khi nằm giữa chỗ cũ và chỗ đích */
    fun shift(id: Any): Float {
        val d = dragging ?: return 0f
        if (d === id) return 0f
        val h = frames[d]?.second ?: return 0f
        val (from, to) = move(d) ?: return 0f
        val i = ordered().indexOf(id)
        return when {
            from < to && i > from && i <= to -> -h
            to < from && i >= to && i < from -> h
            else -> 0f
        }
    }

    fun drop(id: Any) {
        val m = move(id)
        val count = frames.size
        dragging = null
        dy = 0f
        if (m == null || m.first == m.second) return
        val (from, to) = m
        val order = (0 until count).filter { it != from }.toMutableList()
        order.add(to, from)
        onReorder(SaolaValue.Arr(order.map { SaolaValue.Num(it.toDouble()) }))
    }
}

val LocalSUIReorder = androidx.compose.runtime.compositionLocalOf<SUIReorderState?> { null }
