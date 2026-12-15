/*
 * Login Screen (Compose)
 *
 * A Compose-based login screen that opens a WebView for plugin authentication.
 * Monitors network requests for auth cookies/headers and returns SourceAuth when complete.
 */

package com.tsutsen.platformplayer.auth

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.tsutsen.platformplayer.core.designsystem.component.LoadingState
import com.tsutsen.platformplayer.core.designsystem.layout.AppHeader
import com.tsutsen.platformplayer.api.media.platforms.js.SourceAuth
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig
import com.tsutsen.platformplayer.logging.Logger
import com.tsutsen.platformplayer.others.LoginWebViewClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "LoginScreen"

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    config: SourcePluginConfig,
    onLogin: (SourceAuth?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val webViewClient = remember { LoginWebViewClient(config) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(webViewClient) {
        webViewClient.onLogin.subscribe { auth ->
            Logger.i(TAG, "Login successful for ${config.name}")
            // Close the WebView when login is complete (must be on main thread)
            val webView = webViewRef.value
            if (webView != null) {
                Handler(Looper.getMainLooper()).post {
                    webView.stopLoading()
                }
            }
            onLogin(auth)
            // Navigate back immediately
            onBack()
        }
    }

    // Load the login URL once the WebView is ready
    LaunchedEffect(webViewRef.value) {
        val webView = webViewRef.value ?: return@LaunchedEffect
        try {
            val loginUrl = config.authentication?.loginUrl ?: config.sourceUrl
                ?: throw IllegalStateException("No login URL configured for ${config.name}")
            
            Logger.i(TAG, "Loading login URL: $loginUrl UA=${webView.settings.userAgentString}")
            webView.loadUrl(loginUrl)
            isLoading = false
            delay(6000)
            webView.evaluateJavascript(
                "JSON.stringify({title:document.title,ready:document.readyState," +
                    "href:location.href,text:(document.body?document.body.innerText:'').slice(0,200)," +
                    "html:(document.documentElement?document.documentElement.outerHTML.length:0)})"
            ) { value -> Logger.i(TAG, "Page state after 6s: $value") }
        } catch (e: Exception) {
            errorMessage = e.message
            isLoading = false
            Logger.e(TAG, "Failed to load login URL", e)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(
            title = {
                Column {
                    Text("Login to ${config.name}", style = MaterialTheme.typography.titleLarge)
                    config.authentication?.loginWarning?.let { warning ->
                        Text(
                            text = warning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            leading = {
                IconButton(onClick = {
                    Logger.i(TAG, "Login cancelled by user")
                    onLogin(null)
                    onBack()
                }) {
                    Text("✕")
                }
            },
        )
        // Box, not Column: the loading indicator and error text are overlays
        // on the WebView. In a Column the fillMaxSize WebView consumed all
        // remaining height and the spinner/error got zero space.
        Box(modifier = Modifier.fillMaxSize()) {
                // WebView for login
                AndroidView(
                    factory = { ctx ->
                        val webView = WebView(ctx)
                        webView.settings.javaScriptEnabled = true
                        webView.settings.domStorageEnabled = true
                        CookieManager.getInstance().setAcceptCookie(true)
                        webView.webViewClient = webViewClient
                        webView.webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(m: ConsoleMessage): Boolean {
                                Logger.w(TAG, "console[${m.messageLevel()}] ${m.message()} (${m.sourceId()}:${m.lineNumber()})")
                                return true
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                Logger.i(TAG, "page title: $title")
                            }
                        }
                        webView.settings.useWideViewPort = true
                        webView.settings.loadWithOverviewMode = true

                        // Set custom user agent if configured
                        config.authentication?.userAgent?.let { ua ->
                            webView.settings.userAgentString = ua
                        }

                        // Store reference for URL loading
                        webViewRef.value = webView
                        webView
                    },
                    modifier = Modifier.fillMaxSize(),
                    onRelease = { webView ->
                        webView.destroy()
                    }
                )

                // Loading indicator
                if (isLoading) {
                    LoadingState()
                }

                // Error message
                errorMessage?.let { error ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Error: $error",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
}
