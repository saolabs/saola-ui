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
