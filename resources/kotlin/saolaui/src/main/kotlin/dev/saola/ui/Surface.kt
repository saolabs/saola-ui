package dev.saola.ui

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun Modifier.suiTwoLayerShadow(
    elevation: Int,
    cornerRadius: Dp,
    shadowColor: Color,
): Modifier {
    if (elevation <= 0) return this
    val (key, ambient) = SUIElevation.layers(elevation)
    return this.drawBehind {
        val radiusPx = cornerRadius.toPx()
        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        drawIntoCanvas { canvas ->
            if (ambient.alpha > 0f && ambient.blur > 0f) {
                paint.color = shadowColor.copy(alpha = ambient.alpha).toArgb()
                paint.maskFilter = BlurMaskFilter(ambient.blur.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                val sp = ambient.spread.dp.toPx()
                val dy = ambient.y.dp.toPx()
                canvas.nativeCanvas.drawRoundRect(
                    -sp, -sp + dy, size.width + sp, size.height + sp + dy,
                    radiusPx, radiusPx, paint,
                )
            }
            if (key.alpha > 0f && key.blur > 0f) {
                paint.color = shadowColor.copy(alpha = key.alpha).toArgb()
                paint.maskFilter = BlurMaskFilter(key.blur.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                val sp = key.spread.dp.toPx()
                val dy = key.y.dp.toPx()
                canvas.nativeCanvas.drawRoundRect(
                    -sp, -sp + dy, size.width + sp, size.height + sp + dy,
                    radiusPx, radiusPx, paint,
                )
            }
        }
    }
}

@Composable
fun SUISurface(
    material: String = "solid",
    elevation: String = "0",
    shape: String = "md",
    border: Boolean = false,
    tone: String = "surface",
    padding: String = "0",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val theme = LocalSUITheme.current
    val colors = theme.colors
    val elev = elevation.toIntOrNull() ?: 0
    val effElev = if (material == "glass" && elev == 0) 1 else elev
    val radius = SUIShape.radius(shape) * theme.radiusScale
    val rounded = RoundedCornerShape(radius)
    val baseColor = if (material == "tonal" && tone == "surface") {
        colors.surfaceContainerLow
    } else {
        colors.role(tone)
    }
    val bgColor = if (material == "glass") baseColor.copy(alpha = 0.78f) else baseColor
    val pad = SUIEdgeInsetsPx.parsePadding(padding)

    val borderMod = if (border || material == "glass") {
        Modifier.border(
            width = 1.dp,
            color = if (material == "glass") colors.outlineVariant.copy(alpha = 0.65f) else colors.outlineVariant,
            shape = rounded,
        )
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
        Column(
            modifier = modifier
                .suiComponentLayout(layout)
                .suiTwoLayerShadow(effElev, radius, colors.shadow)
                .clip(rounded)
                .background(bgColor, rounded)
                .then(borderMod),
        ) {
            if (header != null) {
                Box(modifier = Modifier.padding(horizontal = SUISpace.md, vertical = SUISpace.sm)) {
                    header()
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
            // như web (.sui-surface__body xếp dọc) và Swift (VStack): nhiều con không chồng lên nhau
            Column(
                modifier = Modifier.padding(
                    start = pad.start.dp,
                    top = pad.top.dp,
                    end = pad.end.dp,
                    bottom = pad.bottom.dp,
                )
            ) {
                // dấu «trong flex» chỉ dành cho con trực tiếp của Stack/Row, không lọt qua khung
                CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
            }
            if (footer != null) {
                HorizontalDivider(color = colors.outlineVariant)
                Box(modifier = Modifier.padding(horizontal = SUISpace.md, vertical = SUISpace.sm)) {
                    footer()
                }
            }
        }
    }
}
