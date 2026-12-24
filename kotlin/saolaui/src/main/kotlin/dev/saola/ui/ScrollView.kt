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
