package dev.saola.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeTest {
    private val typography = Typography().let { it.copy(bodyLarge = it.bodyLarge.copy(fontFamily = FontFamily.Serif)) }

    /** `.sui-theme` của web không đụng tới cỡ chữ, dãn dòng, giãn chữ: «Quên mật khẩu?» từng bị giãn 0,5sp theo `bodyLarge`. */
    @Test
    fun bareTextKeepsThePageStyleAndTakesTheThemeFont() {
        val page = TextStyle(fontSize = 15.sp, lineHeight = 24.sp, letterSpacing = 0.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Cursive, color = Color.Red)
        assertEquals(
            // màu là của Theme (`LocalContentColor`), như `color` của `.sui-theme`
            page.copy(fontFamily = FontFamily.Serif, color = Color.Unspecified),
            suiBareTextStyle(page, typography),
        )
    }

    /** App không có CSS riêng: `SaolaShell` đặt `bodyLarge` mặc định của Material, chữ trong Theme giữ y như trước. */
    @Test
    fun bareTextWithoutProjectCssStaysMaterial() {
        assertEquals(typography.bodyLarge, suiBareTextStyle(Typography().bodyLarge, typography))
    }

    /** Dùng ngoài `SaolaShell`: chưa ai đặt cỡ chữ thì dùng kiểu của theme, không rơi về 14sp của Compose. */
    @Test
    fun bareTextFallsBackToTheThemeStyle() {
        assertEquals(typography.bodyLarge, suiBareTextStyle(TextStyle.Default, typography))
    }
}
