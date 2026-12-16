package dev.saola.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun SUIProgressBar(
    value: Double = 0.0,
    indeterminate: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    BoxWithConstraints(modifier.suiComponentLayout(layout).fillMaxWidth().height(4.dp).clip(CircleShape).background(colors.secondaryContainer)) {
        if (indeterminate) {
            val t by rememberInfiniteTransition(label = "progress").animateFloat(-0.4f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Restart), label = "x")
            Box(Modifier.offset(x = maxWidth * t).fillMaxWidth(0.4f).height(4.dp).background(colors.primary, CircleShape))
        } else {
            Box(Modifier.fillMaxWidth(value.toFloat().coerceIn(0f, 1f)).height(4.dp).background(colors.primary, CircleShape))
        }
    }
}

@Composable
fun SUISpinner(
    size: Double = 24.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    val angle by rememberInfiniteTransition(label = "spin").animateFloat(0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "a")
    Canvas(modifier.suiComponentLayout(layout).size(size.dp).semantics { contentDescription = "Đang tải" }) {
        val w = 3.dp.toPx()
        val box = Size(this.size.width - w, this.size.height - w)
        val o = Offset(w / 2, w / 2)
        drawArc(colors.secondaryContainer, 0f, 360f, false, o, box, style = Stroke(w))
        drawArc(colors.primary, angle - 90f, 90f, false, o, box, style = Stroke(w, cap = StrokeCap.Round))
    }
}

@Composable
fun SUISkeleton(
    shape: String = "text",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    val a by rememberInfiniteTransition(label = "pulse").animateFloat(1f, 0.5f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "a")
    val base = modifier.suiComponentLayout(layout).alpha(a)
    when (shape) {
        "circle" -> Box(base.size(40.dp).background(colors.surfaceContainerHighest, CircleShape))
        "rect" -> Box(base.fillMaxWidth().heightIn(min = 48.dp).background(colors.surfaceContainerHighest, RoundedCornerShape(8.dp)))
        else -> Box(base.fillMaxWidth().height(16.dp).background(colors.surfaceContainerHighest, RoundedCornerShape(4.dp)))
    }
}
