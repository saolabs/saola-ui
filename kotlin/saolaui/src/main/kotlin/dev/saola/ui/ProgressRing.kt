package dev.saola.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun SUIProgressRing(
    value: Double = 0.0,
    size: Double = 64.0,
    thickness: Double = 7.0,
    tone: String = "primary",
    label: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null,
) {
    val colors = LocalSUITheme.current.colors
    val clamped = value.toFloat().coerceIn(0f, 1f)
    val dim = size.coerceAtLeast(16.0).dp
    val strokeDp = thickness.coerceAtLeast(2.0).dp
    val track = colors.surfaceContainerHighest
    val active = when (tone) {
        "secondary" -> colors.secondary
        "success" -> colors.success
        "warning" -> colors.warning
        "error" -> colors.error
        else -> colors.primary
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.suiComponentLayout(layout).size(dim).semantics {
            contentDescription = label.ifEmpty { "${(clamped * 100).toInt()}%" }
        },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = strokeDp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (clamped > 0f) {
                drawArc(
                    color = active,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        if (content != null) {
            content()
        } else if (label.isNotEmpty()) {
            Text(label, style = suiTextStyle((size * 0.21).coerceAtLeast(10.0).toFloat(), (size * 0.26).coerceAtLeast(14.0).toFloat(), 700, colors.onSurface))
        }
    }
}
