package dev.saola.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.isSpecified
import dev.saola.saolanative.SaolaValue

@Immutable
data class SUIThemeState(
    val mode: SUIMode = SUIMode.SYSTEM,
    val density: SUIDensity = SUIDensity.COMFORTABLE,
    val style: SUIStyle = SUIStyle.SAOLA,
    val fontScale: Float = 1.0f,
    val radiusScale: Float = 1.0f,
    val motion: String = "normal",
    val press: String = "ripple",
    val dark: Boolean = false,
    val colors: SUIColorScheme = SUIColorScheme.light,
    /** Seed của bảng màu (`null` = bảng sinh sẵn); Theme lồng không đặt `seed` thì kế thừa. */
    val seed: String? = null,
    /** `neutral`: vai trung tính không ám màu seed (nền trắng/xám); Theme lồng không đặt thì kế thừa. */
    val surface: String = "tinted",
    /** Dải màu 135° cho nút đặc (`""`: dùng màu primary); Theme lồng không đặt thì kế thừa. */
    val gradient: String = "",
    /** Nền riêng của dự án (`surface`, `sidebar`, `rail`, và `dark` cho nền tối); Theme lồng không đặt thì kế thừa. */
    val overrides: SaolaValue = SaolaValue.Null,
) {
    /** Nền dải màu của nút đặc, `null` khi không đặt. */
    val fill: androidx.compose.ui.graphics.Brush? get() {
        val parts = gradient.split(',').map { it.trim().split(' ') }
        val stops = parts.mapIndexedNotNull { i, p ->
            val hex = p[0].removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16) ?: return@mapIndexedNotNull null
            val at = p.getOrNull(1)?.removeSuffix("%")?.toFloatOrNull()?.div(100f)
            (at ?: (i.toFloat() / maxOf(parts.size - 1, 1))) to Color(0xFF000000 or hex)
        }
        return if (stops.size < 2) null else androidx.compose.ui.graphics.Brush.linearGradient(*stops.toTypedArray())
    }

    val densityDeltaDp: Float get() = if (density == SUIDensity.COMPACT) -4f else 0f

    fun resolveColor(role: String, fallback: Color = colors.onSurface): Color {
        if (role == "inherit") return fallback
        if (role.startsWith("#")) return parseHexColor(role) ?: fallback
        return colors.role(role)
    }
}

val LocalSUITheme = compositionLocalOf { SUIThemeState() }

internal fun parseHexColor(raw: String): Color? {
    val s = raw.trim()
    if (!s.startsWith("#")) return null
    val hex = s.drop(1).let { if (it.length == 3) it.map { c -> "$c$c" }.joinToString("") else it }
    return try {
        when (hex.length) {
            6 -> {
                val rgb = hex.toLong(16).toInt()
                Color(
                    red = ((rgb shr 16) and 0xff) / 255f,
                    green = ((rgb shr 8) and 0xff) / 255f,
                    blue = (rgb and 0xff) / 255f,
                    alpha = 1f,
                )
            }
            8 -> {
                val rgba = hex.toLong(16)
                Color(
                    red = ((rgba shr 24) and 0xff).toInt() / 255f,
                    green = ((rgba shr 16) and 0xff).toInt() / 255f,
                    blue = ((rgba shr 8) and 0xff).toInt() / 255f,
                    alpha = (rgba and 0xff).toInt() / 255f,
                )
            }
            else -> null
        }
    } catch (_: Throwable) {
        null
    }
}

internal fun parseMode(name: String?): SUIMode? = when (name?.lowercase()) {
    "system" -> SUIMode.SYSTEM
    "light" -> SUIMode.LIGHT
    "dark" -> SUIMode.DARK
    "contrast" -> SUIMode.CONTRAST
    else -> null
}

internal fun parseDensity(name: String?): SUIDensity? = when (name?.lowercase()) {
    "comfortable" -> SUIDensity.COMFORTABLE
    "compact" -> SUIDensity.COMPACT
    else -> null
}

internal fun parseStyle(name: String?): SUIStyle? = when (name?.lowercase()) {
    "saola" -> SUIStyle.SAOLA
    "glass" -> SUIStyle.GLASS
    "cupertino" -> SUIStyle.CUPERTINO
    else -> null
}

@Composable
fun SUITheme(
    seed: String? = null,
    mode: String? = null,
    density: String? = null,
    style: String? = null,
    fontScale: Double? = null,
    radiusScale: Double? = null,
    motion: String? = null,
    press: String? = null,
    surface: String? = null,
    gradient: String? = null,
    colors: SaolaValue = SaolaValue.Null,
    content: @Composable () -> Unit,
) {
    val parent = LocalSUITheme.current
    val nextMode = parseMode(mode) ?: parent.mode
    val sysDark = isSystemInDarkTheme()
    val (base, isDark) = when (nextMode) {
        SUIMode.LIGHT -> SUIColorScheme.light to false
        SUIMode.DARK -> SUIColorScheme.dark to true
        SUIMode.CONTRAST -> SUIColorScheme.contrast to false
        SUIMode.SYSTEM -> if (sysDark) SUIColorScheme.dark to true else SUIColorScheme.light to false
    }
    // seed khác seed mặc định: bảng suy từ seed (cùng công thức với web); seed hỏng thì giữ bảng sinh sẵn
    val nextSeed = seed ?: parent.seed
    val modeIndex = when {
        nextMode == SUIMode.CONTRAST -> 2
        isDark -> 1
        else -> 0
    }
    val nextSurface = surface ?: parent.surface
    val tinted = nextSeed
        ?.takeIf { !it.equals(SUI_DEFAULT_SEED, ignoreCase = true) }
        ?.let { remember(it, modeIndex) { SUIColorScheme.seeded(it, modeIndex) } }
        ?: base
    val overrides = if (colors == SaolaValue.Null) parent.overrides else colors
    val scheme = remember(tinted, modeIndex, nextSurface, overrides) {
        val table = if (nextSurface == "neutral") tinted.neutralized(modeIndex) else tinted
        when (modeIndex) {
            0 -> table.painted(overrides)
            1 -> table.painted(overrides["dark"])
            else -> table
        }
    }
    val next = SUIThemeState(
        mode = nextMode,
        density = parseDensity(density) ?: parent.density,
        style = parseStyle(style) ?: parent.style,
        fontScale = fontScale?.toFloat() ?: parent.fontScale,
        radiusScale = radiusScale?.toFloat() ?: parent.radiusScale,
        motion = motion ?: parent.motion,
        press = press ?: parent.press,
        dark = isDark,
        colors = scheme,
        seed = nextSeed,
        surface = nextSurface,
        gradient = gradient ?: parent.gradient,
        overrides = overrides,
    )
    val material = remember(scheme, isDark) { scheme.toMaterial(isDark) }
    val family = SUIFont.rememberFamily()
    val typography = remember(family, next.fontScale) { suiMaterialTypography(family, next.fontScale) }
    val page = LocalTextStyle.current
    // thành phần Material3 dùng thẳng (nút, bộ chọn ngày/giờ, DropdownMenu, AlertDialog) theo màu và bảng chữ của theme
    androidx.compose.material3.MaterialTheme(colorScheme = material, typography = typography) {
        CompositionLocalProvider(
            LocalSUITheme provides next,
            LocalContentColor provides scheme.onSurface,
            LocalTextStyle provides suiBareTextStyle(page, typography),
        ) {
            // khối như <div> của web: các con xếp dọc (Box sẽ chồng chúng lên nhau)
            androidx.compose.foundation.layout.Column(modifier = Modifier.background(scheme.surface)) {
                content()
            }
        }
    }
}

/** Bảng màu với nền riêng của dự án; khoá không truyền hoặc không phải mã hex thì giữ màu của bảng. */
internal fun SUIColorScheme.painted(colors: SaolaValue): SUIColorScheme {
    fun hex(key: String) = (colors[key] as? SaolaValue.Str)?.let { parseHexColor(it.v) }
    return copy(surface = hex("surface") ?: surface, sidebar = hex("sidebar") ?: sidebar, rail = hex("rail") ?: rail)
}

/**
 * Chữ trần trong Theme: như `.sui-theme` của web, chỉ đổi họ phông và màu; cỡ, dãn dòng, giãn chữ là của trang.
 * `MaterialTheme` thì đặt lại tất cả thành `bodyLarge`, nên chỉ dùng kiểu đó khi bên ngoài chưa ai đặt cỡ chữ.
 */
internal fun suiBareTextStyle(page: TextStyle, typography: Typography): TextStyle =
    if (page.fontSize.isSpecified) page.copy(fontFamily = typography.bodyLarge.fontFamily, color = Color.Unspecified) else typography.bodyLarge

/** Bảng chữ Material3 với font của thư viện; thiếu nó thì chữ rơi về font hệ thống. */
private fun suiMaterialTypography(family: androidx.compose.ui.text.font.FontFamily, scale: Float): androidx.compose.material3.Typography {
    fun androidx.compose.ui.text.TextStyle.sui() = copy(fontFamily = family, fontSize = fontSize * scale, lineHeight = lineHeight * scale)
    val t = androidx.compose.material3.Typography()
    return androidx.compose.material3.Typography(
        displayLarge = t.displayLarge.sui(), displayMedium = t.displayMedium.sui(), displaySmall = t.displaySmall.sui(),
        headlineLarge = t.headlineLarge.sui(), headlineMedium = t.headlineMedium.sui(), headlineSmall = t.headlineSmall.sui(),
        titleLarge = t.titleLarge.sui(), titleMedium = t.titleMedium.sui(), titleSmall = t.titleSmall.sui(),
        bodyLarge = t.bodyLarge.sui(), bodyMedium = t.bodyMedium.sui(), bodySmall = t.bodySmall.sui(),
        labelLarge = t.labelLarge.sui(), labelMedium = t.labelMedium.sui(), labelSmall = t.labelSmall.sui(),
    )
}

private fun SUIColorScheme.toMaterial(dark: Boolean) = (if (dark) androidx.compose.material3.darkColorScheme() else androidx.compose.material3.lightColorScheme()).copy(
    primary = primary, onPrimary = onPrimary, primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
    inversePrimary = inversePrimary,
    secondary = secondary, onSecondary = onSecondary, secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary, onTertiary = onTertiary, tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
    background = surface, onBackground = onSurface,
    surface = surface, onSurface = onSurface, surfaceVariant = surfaceContainerHighest, onSurfaceVariant = onSurfaceVariant,
    surfaceTint = primary, inverseSurface = inverseSurface, inverseOnSurface = inverseOnSurface,
    error = error, onError = onError, errorContainer = errorContainer, onErrorContainer = onErrorContainer,
    outline = outline, outlineVariant = outlineVariant, scrim = scrim,
    surfaceBright = surfaceBright, surfaceDim = surfaceDim,
    surfaceContainer = surfaceContainer, surfaceContainerHigh = surfaceContainerHigh, surfaceContainerHighest = surfaceContainerHighest,
    surfaceContainerLow = surfaceContainerLow, surfaceContainerLowest = surfaceContainerLowest,
)
