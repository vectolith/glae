package com.vectolith.uiux

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** Hosts an Android WebView for a URL with loading state. */
@Composable
fun VLWebViewFrame(
    url: String,
    modifier: Modifier = Modifier,
    onStateChange: (Boolean) -> Unit = {},
) {
    val theme = LocalVLTheme.current
    var loading by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Box(
        modifier
            .heightIn(min = 180.dp)
            .clip(shape)
            .border(1.dp, theme.line, shape)
            .semantics { contentDescription = "Web page" },
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            loading = true
                            onStateChange(true)
                        }
                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                            onStateChange(false)
                        }
                    }
                    loadUrl(url)
                }
            },
        )
        if (loading) {
            CircularProgressIndicator(
                color = theme.ink,
                strokeWidth = 2.dp,
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp),
            )
        }
    }
}
