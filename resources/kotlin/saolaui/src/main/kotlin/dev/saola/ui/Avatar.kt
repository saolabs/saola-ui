package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** `src` chưa vẽ ảnh trên Android (cần thư viện tải ảnh); luôn hiện chữ cái đầu. */
@Composable
fun SUIAvatar(
    name: String,
    src: String = "",
    size: Double = 40.0,
    shape: String = "circle",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSUITheme.current.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .suiComponentLayout(layout)
            .size(size.dp)
            .clip(if (shape == "rounded") androidx.compose.foundation.shape.RoundedCornerShape(SUIShape.radius("md")) else CircleShape)
            .background(colors.primaryContainer)
            .semantics { contentDescription = name },
    ) {
        Text(
            name.trim().take(1).uppercase(),
            style = TextStyle(color = colors.onPrimaryContainer, fontSize = (size * 0.4).sp, fontWeight = FontWeight.Medium, fontFamily = SUIFont.rememberFamily()),
        )
    }
}
