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
        // như `width: 100%` của web: bộ giải flex cấp cả bề ngang (cả trong Row), đo có giới hạn để chữ co theo bìa
        modifier.suiComponentLayout(if (layout.width == null && !layout.fill) layout.copy(width = SUIDimension.Fill) else layout).fillMaxWidth()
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
