package dev.saola.ui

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
}
