package dev.saola.ui

import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** Trang web trong app: cookie và dữ liệu lưu của trang nằm trong WebView, không lẫn với app. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SUIWebView(
    url: String,
    title: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    onLoad: () -> Unit = {},
    onError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val loaded = remember { arrayOf("") }
    // chiều cao `fill`: trang web không có kích thước tự nhiên, nên phải chiếm hết chỗ còn lại; trong cột cuộn
    // (chiều cao vô hạn) thì lấy gần hết màn hình trừ thanh trên, thay vì co lại còn vài trăm px
    val screenHeight = LocalConfiguration.current.screenHeightDp
    val fill = layout.height is SUIDimension.Fill
    AndroidView(
        modifier = modifier.suiComponentLayout(layout)
            .then(if (fill) Modifier.fillMaxHeight().heightIn(min = (screenHeight - 140).dp) else Modifier)
            .semantics { contentDescription = title },
        factory = { context ->
            // app gỡ lỗi: soi được trang bằng chrome://inspect; bản phát hành không bật
            if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) WebView.setWebContentsDebuggingEnabled(true)
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) = onLoad()
                    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                        if (request.isForMainFrame) onError()
                    }
                }
            }
        },
        update = { view ->
            if (loaded[0] != url) {
                loaded[0] = url
                view.loadUrl(url)
            }
        },
    )
}
