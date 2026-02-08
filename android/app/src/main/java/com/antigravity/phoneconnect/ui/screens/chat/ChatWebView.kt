package com.antigravity.phoneconnect.ui.screens.chat

import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Mobile CSS overrides to optimize the Antigravity desktop UI for phone screens.
 */
private const val MOBILE_CSS = """
    /* Hide desktop-only elements */
    header, footer, .sidebar, .desktop-only, #sidebar-container {
        display: none !important;
    }
    
    /* Make chat container fill the screen */
    body, html, #root, .app-container {
        margin: 0 !important;
        padding: 0 !important;
        width: 100vw !important;
        height: 100vh !important;
        overflow-x: hidden !important;
    }
    
    /* Adjust chat messages for mobile readability */
    .message-bubble {
        max-width: 90% !important;
        font-size: 16px !important;
    }
    
    /* Ensure scrollbar doesn't interfere */
    ::-webkit-scrollbar {
        display: none;
    }
"""

/**
 * Bridge class for JavaScript to Kotlin communication.
 */
class ChatScrollBridge(private val onScroll: (Int, Int) -> Unit) {
    @JavascriptInterface
    fun onScroll(y: Int, height: Int) {
        onScroll(y, height)
    }
}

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

                        // Inject Mobile CSS
                        val cssCoded = android.util.Base64.encodeToString(MOBILE_CSS.toByteArray(), android.util.Base64.NO_WRAP)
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
