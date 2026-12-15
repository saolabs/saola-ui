package dev.saola.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

object SUIFont {
    @Volatile
    private var cachedFamily: FontFamily? = null

    fun family(context: Context?): FontFamily {
        cachedFamily?.let { return it }
        if (context == null) return FontFamily.SansSerif
        return try {
            val assets = context.assets
            val loaded = FontFamily(
                Font("be_vietnam_pro_regular.ttf", assets, FontWeight.Normal, FontStyle.Normal),
                Font("be_vietnam_pro_italic.ttf", assets, FontWeight.Normal, FontStyle.Italic),
                Font("be_vietnam_pro_medium.ttf", assets, FontWeight.Medium, FontStyle.Normal),
                Font("be_vietnam_pro_medium_italic.ttf", assets, FontWeight.Medium, FontStyle.Italic),
                Font("be_vietnam_pro_semibold.ttf", assets, FontWeight.SemiBold, FontStyle.Normal),
                Font("be_vietnam_pro_semibold_italic.ttf", assets, FontWeight.SemiBold, FontStyle.Italic),
                Font("be_vietnam_pro_bold.ttf", assets, FontWeight.Bold, FontStyle.Normal),
                Font("be_vietnam_pro_bold_italic.ttf", assets, FontWeight.Bold, FontStyle.Italic),
            )
            cachedFamily = loaded
            loaded
        } catch (_: Throwable) {
            FontFamily.SansSerif
        }
    }

    @Composable
    fun rememberFamily(): FontFamily {
        val ctx = LocalContext.current
        return remember(ctx) { family(ctx) }
    }

    fun composeWeight(w: Int): FontWeight = when {
        w <= 449 -> FontWeight.Normal
        w <= 549 -> FontWeight.Medium
        w <= 649 -> FontWeight.SemiBold
        else -> FontWeight.Bold
    }

    fun weightFromName(name: String, fallback: Int): Int = when (name.lowercase()) {
        "regular", "400" -> 400
        "medium", "500" -> 500
        "semibold", "600" -> 600
        "bold", "700" -> 700
        else -> fallback
    }
}
