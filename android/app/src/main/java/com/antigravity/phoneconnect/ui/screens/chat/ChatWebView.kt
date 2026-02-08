package com.antigravity.phoneconnect.ui.screens.chat

import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun ChatWebView(
    html: String,
    modifier: Modifier = Modifier,
    onScrollChange: ((Int, Int) -> Unit)? = null,
    autoScrollToBottom: Boolean = false,
    onAutoScrollComplete: (() -> Unit)? = null
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true

                // Add bridge for scroll events
                if (onScrollChange != null) {
                    addJavascriptInterface(ChatScrollBridge(onScrollChange), "AndroidInterface")
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)

                        // Load and Inject Mobile CSS from assets
                        try {
                            val css = context.assets.open("mobile_overrides.css")
                                .bufferedReader().use { it.readText() }
                            val cssCoded = android.util.Base64.encodeToString(css.toByteArray(), android.util.Base64.NO_WRAP)
                            view?.evaluateJavascript(
                                """
                                (function() {
                                    var parent = document.getElementsByTagName('head').item(0);
                                    var style = document.createElement('style');
                                    style.type = 'text/css';
                                    style.innerHTML = window.atob('$cssCoded');
                                    parent.appendChild(style);
                                })();
                                """.trimIndent(), null
                            )
                        } catch (e: Exception) {
                            // Fallback or log if asset missing
                        }

                        // Inject JavaScript for scroll tracking
                        view?.evaluateJavascript(
                            """
                            window.addEventListener('scroll', function() {
                                if (window.AndroidInterface) {
                                    window.AndroidInterface.onScroll(
                                        window.scrollY,
                                        document.documentElement.scrollHeight
                                    );
                                }
                            });
                            """.trimIndent(), null
                        )

                        // If snapshot loaded and we should scroll, do it
                        if (autoScrollToBottom) {
                            view?.evaluateJavascript("window.scrollTo(0, document.body.scrollHeight);", null)
                            onAutoScrollComplete?.invoke()
                        }
                    }
                }
            }
        },
        update = { webView ->
            if (html.isNotEmpty()) {
                webView.loadDataWithBaseURL(
                    "https://antigravity.local",
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
            if (autoScrollToBottom) {
                webView.evaluateJavascript("window.scrollTo(0, document.body.scrollHeight);", null)
                onAutoScrollComplete?.invoke()
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

/**
 * JavaScript bridge for capturing scroll events from the WebView.
 */
class ChatScrollBridge(private val onScroll: (Int, Int) -> Unit) {
    @JavascriptInterface
    fun onScroll(scrollY: Int, contentHeight: Int) {
        onScroll(scrollY, contentHeight)
    }
}
