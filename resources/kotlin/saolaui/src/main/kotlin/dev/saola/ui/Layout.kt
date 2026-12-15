package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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

    Box(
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
        content()
    }
}

@Composable
fun SUIStack(
    gap: String = "0",
    align: String = "stretch",
    justify: String = "start",
    padding: String = "0",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
        SUIFlexLayout(
            axis = SUIAxis.VERTICAL,
            gapDp = SUISpace.parsePx(gap),
            paddingDp = SUIEdgeInsetsPx.parsePadding(padding),
            align = parseAlign(align, SUIAlign.STRETCH),
            justify = parseJustify(justify, SUIJustify.START),
            modifier = modifier.suiComponentLayout(layout),
            content = content,
        )
    }
}

@Composable
fun SUIRow(
    gap: String = "0",
    align: String = "center",
    justify: String = "start",
    padding: String = "0",
    wrap: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
        SUIFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            gapDp = SUISpace.parsePx(gap),
            paddingDp = SUIEdgeInsetsPx.parsePadding(padding),
            align = parseAlign(align, SUIAlign.CENTER),
            justify = parseJustify(justify, SUIJustify.START),
            modifier = modifier.suiComponentLayout(layout),
            content = content,
        )
    }
}

@Composable
fun SUIDivider(
    inset: String = "0",
    vertical: Boolean = false,
    thickness: Double = 1.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val theme = LocalSUITheme.current
    val insetDp = SUISpace.parsePx(inset).dp
    val tDp = thickness.dp
    val base = modifier.suiComponentLayout(layout)
    val shaped = if (vertical) {
        base.padding(vertical = insetDp).width(tDp).fillMaxHeight()
    } else {
        base.padding(horizontal = insetDp).fillMaxWidth().height(tDp)
    }
    Box(modifier = shaped.background(theme.colors.outlineVariant))
}

@Composable
fun SUISpacer(
    size: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val effectiveLayout = if (size.isEmpty() && layout.grow == 0f) layout.copy(grow = 1f) else layout
    val s = if (size.isEmpty()) null else SUISpace.parsePx(size).dp
    Spacer(
        modifier = modifier
            .suiComponentLayout(effectiveLayout)
            .let { if (s != null) it.size(s) else it }
    )
}

@Composable
fun SUIScrollView(
    anchor: String = "top",
    padding: String = "0",
    gap: String = "0",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = androidx.compose.foundation.rememberScrollState()
    val bottom = anchor == "bottom"
    // anchor="bottom": bám đáy khi nội dung dài thêm (như column-reverse của web)
    if (bottom) {
        androidx.compose.runtime.LaunchedEffect(state.maxValue) { state.scrollTo(state.maxValue) }
    }
    // Column thường, không qua SUIFlexLayout: bộ giải flex đo một con hai lần khi trục dọc không giới hạn (trong verticalScroll) → Compose ném lỗi
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.suiComponentLayout(layout).fillMaxWidth()) {
        val viewport = maxHeight
        val pad = SUIEdgeInsetsPx.parsePadding(padding)
        androidx.compose.foundation.layout.Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(state)
                .heightIn(min = if (bottom && viewport != androidx.compose.ui.unit.Dp.Infinity) viewport else 0.dp)
                .padding(start = pad.start.dp, top = pad.top.dp, end = pad.end.dp, bottom = pad.bottom.dp),
            verticalArrangement = Arrangement.spacedBy(SUISpace.parsePx(gap).dp, if (bottom) Alignment.Bottom else Alignment.Top),
        ) { content() }
    }
}

/** Rộng từ 900dp: rail + sidebar cố định, ẩn topBar/bottomBar. Hẹp hơn: topBar + bottomBar, sidebar là ngăn kéo (khớp CSS `.sui-scaffold`). */
@Composable
fun SUIScaffold(
    drawerOpen: Boolean = false,
    sidebarWidth: Double = 280.0,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onDrawerClose: () -> Unit = {},
    rail: (@Composable () -> Unit)? = null,
    sidebar: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.suiComponentLayout(layout).fillMaxSize().background(colors.surface)) {
        val wide = maxWidth >= 900.dp
        val drawerW = minOf(sidebarWidth.dp, maxWidth * 0.85f)
        androidx.compose.foundation.layout.Row(Modifier.fillMaxSize()) {
            if (wide) {
                rail?.invoke()
                if (sidebar != null) {
                    androidx.compose.foundation.layout.Column(Modifier.width(sidebarWidth.dp).fillMaxHeight().background(colors.surfaceContainerLow)) { sidebar() }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(colors.outlineVariant))
                }
            }
            androidx.compose.foundation.layout.Column(Modifier.weight(1f).fillMaxHeight()) {
                if (!wide) topBar?.invoke()
                // flex dọc như web: con có `fill` (ScrollView) giãn, Composer giữ cỡ
                CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
                    SUIFlexLayout(axis = SUIAxis.VERTICAL, align = SUIAlign.STRETCH, modifier = Modifier.weight(1f).fillMaxWidth(), content = content)
                }
                if (!wide) bottomBar?.invoke()
            }
        }
        if (!wide && sidebar != null) {
            val scrimAlpha by androidx.compose.animation.core.animateFloatAsState(if (drawerOpen) 0.32f else 0f, label = "scrim")
            val offset by androidx.compose.animation.core.animateDpAsState(if (drawerOpen) 0.dp else -(drawerW + 24.dp), label = "drawer")
            if (drawerOpen || scrimAlpha > 0f) {
                Box(
                    Modifier.fillMaxSize().background(colors.scrim.copy(alpha = scrimAlpha))
                        .clickable(interactionSource = null, indication = null, enabled = drawerOpen, onClick = onDrawerClose),
                )
            }
            androidx.compose.foundation.layout.Column(
                Modifier.offset(x = offset).width(drawerW).fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(colors.surfaceContainerLow),
            ) { sidebar() }
        }
    }
}
