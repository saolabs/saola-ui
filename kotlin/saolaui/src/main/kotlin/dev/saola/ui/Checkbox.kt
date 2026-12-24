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

@Composable
fun SUICheckbox(
    checked: Boolean = false,
    label: String = "",
    disabled: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit = {},
) {
    val colors = LocalSUITheme.current.colors
    val shape = RoundedCornerShape(3.dp)
    SUIToggleRow(label, disabled, androidx.compose.ui.semantics.Role.Checkbox, checked, layout, modifier, { onChange(!checked) }) {
        Box(
            Modifier.size(18.dp)
                .background(if (checked) colors.primary else androidx.compose.ui.graphics.Color.Transparent, shape)
                .border(2.dp, if (checked) colors.primary else colors.onSurfaceVariant, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) CompositionLocalProvider(LocalContentColor provides colors.onPrimary) { SUIIcon(name = "check", size = 14.0, color = "inherit", weight = 3.0) }
        }
    }
}
