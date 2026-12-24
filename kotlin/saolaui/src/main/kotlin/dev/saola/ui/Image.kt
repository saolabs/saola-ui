package dev.saola.ui

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import dev.saola.saolanative.SaolaRoutes
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SUIImage(
    src: String,
    alt: String = "",
    fit: String = "cover",
    ratio: Double = 0.0,
    placeholder: String = "",
    lazy: Boolean = true,
    shape: String = "none",
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val radius = SUIShape.radius(shape)
    val bg = if (placeholder.isNotEmpty()) (parseHexColor(placeholder) ?: Color.Transparent) else Color.Transparent
    var bitmap by remember(src) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(src) {
        if (src.isEmpty()) {
            bitmap = null
            return@LaunchedEffect
        }
        val loaded = withContext(Dispatchers.IO) {
            try {
                val localFile = File(src)
                if (localFile.exists()) {
                    BitmapFactory.decodeFile(localFile.path)?.asImageBitmap()
                } else {
                    val resolvedUrl = when {
                        src.startsWith("http://") || src.startsWith("https://") -> src
                        src.startsWith("/") && SaolaRoutes.apiURL.isNotEmpty() ->
                            SaolaRoutes.apiURL.trimEnd('/') + src
                        else -> null
                    }
                    if (resolvedUrl != null) {
                        val conn = URL(resolvedUrl).openConnection() as HttpURLConnection
                        conn.connectTimeout = 10_000
                        conn.readTimeout = 10_000
                        conn.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                    } else {
                        runCatching {
                            context.assets.open(src.trimStart('/')).use {
                                BitmapFactory.decodeStream(it)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                }
            } catch (_: Throwable) {
                null
            }
        }
        bitmap = loaded
        if (loaded != null) onLoad?.invoke() else onError?.invoke()
    }

    val scale = when (fit) {
        "contain" -> ContentScale.Fit
        "fill" -> ContentScale.FillBounds
        "none" -> ContentScale.None
        else -> ContentScale.Crop
    }

    var boxMod = modifier
        .suiComponentLayout(layout)
    // cha có thể là Row/Column thường do compiler sinh (không đọc parent data của flex): cỡ cố định phải áp tại chỗ
    (layout.width as? SUIDimension.Px)?.let { boxMod = boxMod.width(it.value.dp) }
    (layout.height as? SUIDimension.Px)?.let { boxMod = boxMod.height(it.value.dp) }
    boxMod = boxMod
        .clip(RoundedCornerShape(radius))
        .background(bg)
    if (ratio > 0.0) {
        boxMod = boxMod.aspectRatio(ratio.toFloat())
    }

    Box(modifier = boxMod) {
        val img = bitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = alt.ifEmpty { null },
                contentScale = scale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
