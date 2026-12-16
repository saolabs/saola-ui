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
import dev.saola.kit.SaolaValue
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

// MARK: - SwipeItem / SwipeAction (U9): vuốt hàng sang trái để lộ nút hành động

val LocalSUISwipeClose = androidx.compose.runtime.compositionLocalOf<() -> Unit> { {} }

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

@Composable
fun SUISwipeAction(
    label: String,
    icon: String = "",
    tone: String = "primary",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val close = LocalSUISwipeClose.current
    val (bg, fg) = when (tone) {
        "danger" -> colors.error to colors.onError
        "neutral" -> colors.secondary to colors.onSecondary
        else -> colors.primary to colors.onPrimary
    }
    Column(
        modifier.suiComponentLayout(layout).fillMaxHeight().widthIn(min = 72.dp).background(bg)
            .clickable { onClick(); close() }.padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        if (icon.isNotEmpty()) CompositionLocalProvider(LocalContentColor provides fg) { SUIIcon(name = icon, size = 20.0, color = "inherit") }
        Text(label, style = suiTextStyle(12f, 16f, 500, fg), maxLines = 1)
    }
}

// MARK: - ReorderList / ReorderItem (U9): kéo tay nắm để đổi chỗ, thả thì báo thứ tự mới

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

@Composable
fun SUIReorderList(
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onReorder: (SaolaValue) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val st = androidx.compose.runtime.remember { SUIReorderState() }
    st.onReorder = onReorder
    Column(modifier.suiComponentLayout(layout).fillMaxWidth()) {
        CompositionLocalProvider(LocalSUIReorder provides st, LocalSUIInFlexLayout provides false) { content() }
    }
}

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
