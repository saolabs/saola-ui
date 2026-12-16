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
    // modifier của chính khung tính theo cha (cha có thể không phải flex, vd. Carousel), trước khi đánh dấu cho con
    val own = modifier.suiComponentLayout(layout)
    CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
        SUIFlexLayout(
            axis = SUIAxis.VERTICAL,
            gapDp = SUISpace.parsePx(gap),
            paddingDp = SUIEdgeInsetsPx.parsePadding(padding),
            align = parseAlign(align, SUIAlign.STRETCH),
            justify = parseJustify(justify, SUIJustify.START),
            modifier = own,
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
    // modifier của chính khung tính theo cha (cha có thể không phải flex, vd. Carousel), trước khi đánh dấu cho con
    val own = modifier.suiComponentLayout(layout)
    if (wrap) {
        // ponytail: hàng xuống dòng chưa theo justify (luôn dồn đầu hàng)
        val p = SUIEdgeInsetsPx.parsePadding(padding)
        val gapDp = SUISpace.parsePx(gap).dp
        dev.saola.kit.SaolaFlexRow(
            modifier = own.padding(start = p.start.dp, top = p.top.dp, end = p.end.dp, bottom = p.bottom.dp),
            gap = gapDp,
            verticalAlignment = when (align) { "start" -> Alignment.Top; "end" -> Alignment.Bottom; else -> Alignment.CenterVertically },
            wrap = true,
            rowGap = gapDp,
        ) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
        return
    }
    CompositionLocalProvider(LocalSUIInFlexLayout provides true) {
        SUIFlexLayout(
            axis = SUIAxis.HORIZONTAL,
            gapDp = SUISpace.parsePx(gap),
            paddingDp = SUIEdgeInsetsPx.parsePadding(padding),
            align = parseAlign(align, SUIAlign.CENTER),
            justify = parseJustify(justify, SUIJustify.START),
            modifier = own,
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
    refreshing: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null,
    onEnd: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val state = androidx.compose.foundation.rememberScrollState()
    val bottom = anchor == "bottom"
    // anchor="bottom": bám đáy khi nội dung dài thêm (như column-reverse của web)
    if (bottom) {
        androidx.compose.runtime.LaunchedEffect(state.maxValue) { state.scrollTo(state.maxValue) }
    }
    // cuộn vô tận: cách đáy dưới 200dp thì phát end, ra xa (nội dung dài thêm) thì mở lại
    if (onEnd != null && !bottom) {
        val near = with(androidx.compose.ui.platform.LocalDensity.current) { 200.dp.toPx() }
        val latest = androidx.compose.runtime.rememberUpdatedState(onEnd)
        androidx.compose.runtime.LaunchedEffect(state) {
            var armed = true
            androidx.compose.runtime.snapshotFlow { state.maxValue - state.value < near }.collect { close ->
                if (close && armed) { armed = false; latest.value() } else if (!close) armed = true
            }
        }
    }
    val body: @Composable () -> Unit = {
        // Column thường, không qua SUIFlexLayout: bộ giải flex đo một con hai lần khi trục dọc không giới hạn (trong verticalScroll) → Compose ném lỗi
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val viewport = maxHeight
            val pad = SUIEdgeInsetsPx.parsePadding(padding)
            androidx.compose.foundation.layout.Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(state)
                    .heightIn(min = if (bottom && viewport != androidx.compose.ui.unit.Dp.Infinity) viewport else 0.dp)
                    .padding(start = pad.start.dp, top = pad.top.dp, end = pad.end.dp, bottom = pad.bottom.dp),
                verticalArrangement = Arrangement.spacedBy(SUISpace.parsePx(gap).dp, if (bottom) Alignment.Bottom else Alignment.Top),
            ) {
                if (refreshing && onRefresh == null) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) { SUISpinner(size = 24.0) }
                }
                CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
            }
        }
    }
    if (onRefresh != null) {
        SUIPullToRefresh(refreshing, onRefresh, modifier.suiComponentLayout(layout).fillMaxWidth(), body)
    } else {
        androidx.compose.foundation.layout.Box(modifier.suiComponentLayout(layout).fillMaxWidth()) { body() }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SUIPullToRefresh(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier, content: @Composable () -> Unit) {
    androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh, modifier = modifier) { content() }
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

/** Kệ ngang: cuộn ngang, `padding` là lề hai bên, `snap` bám mép từng phần tử. */
@Composable
fun SUICarousel(
    gap: String = "md",
    padding: String = "md",
    snap: Boolean = true,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val pad = SUISpace.parsePx(padding).dp
    // ponytail: cuộn tự do (snap chưa làm trên Compose), thêm SnapFlingBehavior nếu cần bám mép
    androidx.compose.foundation.layout.Row(
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            // chừa chỗ cho bóng của con (khớp web)
            .padding(start = pad, end = pad, top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(SUISpace.parsePx(gap).dp),
        verticalAlignment = Alignment.Top,
    ) { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }
}

/** Lưới tự chia cột: mỗi cột rộng ít nhất `minItemWidth`, phần dư chia đều (như `repeat(auto-fill, minmax(…, 1fr))`). */
@Composable
fun SUIGrid(
    minItemWidth: Double = 140.0,
    gap: String = "md",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val gapDp = SUISpace.parsePx(gap).dp
    androidx.compose.ui.layout.Layout(content = { CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() } }, modifier = modifier.suiComponentLayout(layout).fillMaxWidth()) { measurables, constraints ->
        val g = gapDp.roundToPx()
        val minW = minItemWidth.dp.roundToPx()
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else minW
        val cols = maxOf(1, (width + g) / (minW + g))
        val cell = (width - g * (cols - 1)) / cols
        val placeables = measurables.map { it.measure(androidx.compose.ui.unit.Constraints(minWidth = cell, maxWidth = cell)) }
        val rows = placeables.chunked(cols)
        val heights = rows.map { r -> r.maxOf { it.height } }
        val height = heights.sum() + g * maxOf(0, rows.size - 1)
        layout(width, height) {
            var y = 0
            rows.forEachIndexed { ri, r ->
                r.forEachIndexed { ci, p -> p.placeRelative(ci * (cell + g), y) }
                y += heights[ri] + g
            }
        }
    }
}

@Composable
fun SUICard(
    title: String = "",
    subtitle: String = "",
    variant: String = "elevated",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val bg = when (variant) {
        "filled" -> colors.surfaceContainerHighest
        "outlined" -> colors.surface
        else -> colors.surfaceContainerLow
    }
    var mod = modifier.suiComponentLayout(layout).fillMaxWidth()
    if (variant == "elevated") mod = mod.shadow(1.dp, shape)
    mod = mod.background(bg, shape)
    if (variant == "outlined") mod = mod.border(1.dp, colors.outlineVariant, shape)
    androidx.compose.foundation.layout.Column(mod.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (title.isNotEmpty()) {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                androidx.compose.material3.Text(title, style = suiTextStyle(18f, 24f, 600, colors.onSurface))
                if (subtitle.isNotEmpty()) androidx.compose.material3.Text(subtitle, style = suiTextStyle(14f, 20f, 400, colors.onSurfaceVariant))
            }
        }
        CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
    }
}

@Composable
fun SUIAccordion(
    title: String,
    open: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onToggle: (Boolean) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val colors = LocalSUITheme.current.colors
    var expanded by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(open) }
    androidx.compose.foundation.layout.Column(modifier.suiComponentLayout(layout).fillMaxWidth()) {
        androidx.compose.foundation.layout.Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clickable { expanded = !expanded; onToggle(expanded) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.material3.Text(title, style = suiTextStyle(16f, 24f, 500, colors.onSurface), modifier = Modifier.weight(1f))
            androidx.compose.foundation.layout.Box(Modifier.rotate(if (expanded) 180f else 0f)) {
                CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides colors.onSurfaceVariant) { SUIIcon(name = "chevron-down", size = 20.0, color = "inherit") }
            }
        }
        if (expanded) {
            androidx.compose.foundation.layout.Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CompositionLocalProvider(LocalSUIInFlexLayout provides false) { content() }
            }
        }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant))
    }
}
