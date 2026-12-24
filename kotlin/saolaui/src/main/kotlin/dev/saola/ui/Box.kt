package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

@Composable
fun SUIBox(
    padding: String = "0",
    background: String = "",
    shape: String = "none",
    border: Boolean = false,
    elevation: String = "0",
    material: String = "solid",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = LocalSUITheme.current
    val colors = theme.colors
    val elev = elevation.toIntOrNull() ?: 0
    val radius = SUIShape.radius(shape) * theme.radiusScale
    val rounded = RoundedCornerShape(radius)
    val baseBg = if (background.isEmpty()) Color.Transparent else theme.resolveColor(background, Color.Transparent)
    val bg = if (material == "glass") {
        (if (background.isEmpty()) colors.surface else baseBg).copy(alpha = 0.78f)
    } else {
        baseBg
    }
    val pad = SUIEdgeInsetsPx.parsePadding(padding)

    val borderMod = if (border) {
        Modifier.border(1.dp, colors.outlineVariant, rounded)
    } else Modifier

    // .sui-box là flex cột: nhiều con xếp dọc
    Column(
        modifier = modifier
            .suiComponentLayout(layout)
            .suiTwoLayerShadow(elev, radius, colors.shadow)
            .clip(rounded)
            .background(bg, rounded)
            .then(borderMod)
            .padding(
                start = pad.start.dp,
                top = pad.top.dp,
                end = pad.end.dp,
                bottom = pad.bottom.dp,
            )
    ) {
        CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
    }
}
