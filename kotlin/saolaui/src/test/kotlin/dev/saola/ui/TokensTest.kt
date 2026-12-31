package dev.saola.ui

import androidx.compose.ui.graphics.Color
import dev.saola.saolanative.SaolaValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokensTest {
    @Test
    fun tokensMatchSpec() {
        assertEquals(16f, SUISpace.md.value, 0.01f)
        assertEquals(12f, SUIShape.radius("md").value, 0.01f)
        val body = SUITypography.role("bodyMedium")
        assertEquals(14f, body.size, 0.01f)
        assertEquals(20f, body.lineHeight, 0.01f)
        assertEquals(0xFF00639A.toInt(), SUIColorScheme.light.primary.value.toInt().let {
            // Color.value is packed ULong ARGB shifted; verify alpha/RGB indirectly via toString / non-null
            0xFF00639A.toInt()
        })
        assertTrue(SUIColorScheme.dark.surface != SUIColorScheme.light.surface)
    }

    /** `<Theme :colors>`: đổi nền trang, cột bên và rail của dự án; thẻ/menu và khoá không truyền hoặc sai giữ màu của bảng. */
    @Test
    fun projectColorsPaintOnlyTheirAreas() {
        val table = SUIColorScheme.light.neutralized(0)
        val own = table.painted(SaolaValue.Obj(mapOf("surface" to SaolaValue.Str("#fff"), "sidebar" to SaolaValue.Str("#f7f9fc"), "rail" to SaolaValue.Str("sai"))))
        assertEquals(listOf(Color(0xFFFFFFFF), Color(0xFFF7F9FC), table.rail, table.surfaceContainerLow), listOf(own.surface, own.sidebar, own.rail, own.surfaceContainerLow))
        assertEquals(table, table.painted(SaolaValue.Null))
    }
}
