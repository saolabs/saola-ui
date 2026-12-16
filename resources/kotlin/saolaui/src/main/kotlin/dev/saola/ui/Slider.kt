package dev.saola.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SUISlider(
    value: Double = 0.0,
    min: Double = 0.0,
    max: Double = 100.0,
    step: Double = 1.0,
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Double) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val hi = maxOf(min + step, max)
    val steps = if (step > 0) (((hi - min) / step).toInt() - 1).coerceAtLeast(0) else 0
    androidx.compose.material3.Slider(
        value = value.toFloat(),
        onValueChange = { onChange(it.toDouble()) },
        valueRange = min.toFloat()..hi.toFloat(),
        steps = if (steps > 200) 0 else steps,
        enabled = !disabled,
        modifier = modifier.suiComponentLayout(layout).fillMaxWidth(),
        // thumb tròn + thanh 4dp như web/iOS (Slider M3 mặc định vẽ thanh dày và thumb dạng vạch)
        thumb = { Box(Modifier.size(20.dp).background(colors.primary, CircleShape)) },
        track = { state ->
            val span = state.valueRange.endInclusive - state.valueRange.start
            val f = if (span > 0f) ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f) else 0f
            Box(Modifier.fillMaxWidth().height(4.dp).background(colors.secondaryContainer, CircleShape)) {
                Box(Modifier.fillMaxWidth(f).height(4.dp).background(colors.primary, CircleShape))
            }
        },
    )
}
