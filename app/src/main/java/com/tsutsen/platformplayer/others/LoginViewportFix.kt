package com.tsutsen.platformplayer.others

import android.webkit.WebView
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * Works around a WebView bug where viewport height resolves to zero.
 *
 * On some Android System WebView builds the CSS viewport height is 0: `100vh`
 * probes to 0 and the root `html, body { height: 100% }` rule computes to 0,
 * even though `window.innerHeight` reports the real height. Pages that fill
 * the viewport with a percentage-height layout (for example Twitch's login
 * page) then render into a 0px-tall, clipped container and appear as a blank
 * white screen.
 *
 * The workaround detects the broken probe and pins `html` and `body` to
 * `window.innerHeight` in pixels, updating on resize. It does nothing on
 * WebViews where viewport units work normally.
 */
internal object LoginViewportFix {
    val SCRIPT: String =
        """
        (function () {
          if (window.top !== window.self) return;
          if (window.__bluejayLoginViewportFix) {
            window.__bluejayLoginViewportFix();
            return;
          }
          function viewportHeightBroken() {
            try {
              if (!(window.innerHeight > 0)) return false;
              var root = document.documentElement || document.body;
              if (!root) return false;
              var probe = document.createElement('div');
              probe.style.cssText =
                'position:fixed;left:-9999px;top:0;height:100vh;width:1px;' +
                'visibility:hidden;pointer-events:none;';
              root.appendChild(probe);
              var height = probe.getBoundingClientRect().height;
              probe.remove();
              return height === 0;
            } catch (e) {
              return false;
            }
          }
          function apply() {
            if (!viewportHeightBroken()) return;
            var height = window.innerHeight + 'px';
            if (document.documentElement) {
              document.documentElement.style.setProperty('height', height, 'important');
            }
            if (document.body) {
              document.body.style.setProperty('height', height, 'important');
            }
          }
          window.__bluejayLoginViewportFix = apply;
          if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', apply, { once: true });
          } else {
            apply();
          }
          window.addEventListener('resize', apply);
          setTimeout(apply, 300);
          setTimeout(apply, 1000);
        })();
        """.trimIndent()

    /**
     * Registers [SCRIPT] to run before page scripts on every document loaded
     * by [webView]. Returns a handler that must be removed when the WebView is
     * released; returns null when the WebView does not support it.
     */
    @Suppress("RequiresFeature")
    fun attach(webView: WebView): ScriptHandler? {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            return null
        }
        return runCatching {
            WebViewCompat.addDocumentStartJavaScript(webView, SCRIPT, setOf("*"))
        }.getOrNull()
    }

    /** Fallback for WebViews without document-start script support. */
    fun install(webView: WebView) {
        runCatching { webView.evaluateJavascript(SCRIPT, null) }
    }
}
