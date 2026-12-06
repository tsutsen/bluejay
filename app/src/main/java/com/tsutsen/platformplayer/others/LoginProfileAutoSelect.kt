package com.tsutsen.platformplayer.others

import android.webkit.WebView
import java.net.URI

/**
 * Picks the profile on YouTube's channel switcher automatically.
 *
 * Some plugin logins (YouTube) finish on a profile chooser
 * (`youtube.com/channel_switcher`, which YouTube redirects to
 * `youtube.com/account` inside the sign-in flow) listing every channel on the
 * signed-in Google account. The flow waits for an explicit tap before the
 * sign-in continues. With a single profile there is nothing to choose, so the
 * extra step is pure friction.
 *
 * A watcher is injected into the login WebView instead of matching the page
 * URL once: YouTube reaches the switcher through client-side navigation as
 * well, and the final URL is not a reliable signal. The watcher:
 *
 * - looks for the switcher's own renderer element in the DOM;
 * - clicks the only profile when exactly one is offered;
 * - leaves the page untouched when the account has several profiles, so the
 *   user still picks (the choice genuinely matters there).
 *
 * The row is a Polymer `tp-yt-paper-icon-item`, not a link, so it is clicked
 * programmatically.
 */
internal object LoginProfileAutoSelect {
    /**
     * Injects the watcher. Safe to call for every finished page load: the
     * script only arms itself on YouTube hosts and only acts on the switcher.
     */
    fun install(webView: WebView, url: String?) {
        if (!shouldInstall(url)) return
        // The screen can be dismissed between the page callback and this call.
        runCatching { webView.evaluateJavascript(SCRIPT, null) }
    }

    /**
     * The watcher is armed on the whole YouTube login flow, not only on the
     * switcher URL, because the switcher can be reached through client-side
     * navigation (no new `onPageFinished`) and its URL also changes.
     *
     * Guards against `youtube.com.example.org` style lookalikes.
     */
    internal fun shouldInstall(url: String?): Boolean {
        val host = hostOf(url) ?: return false
        return host == "youtube.com" || host.endsWith(".youtube.com")
    }

    private fun hostOf(url: String?): String? =
        url?.let { runCatching { URI(it).host }.getOrNull() }?.lowercase()

    private val SCRIPT =
        """
        (function () {
          if (window.__bluejayProfileAutoSelect) return;
          var state = { clicked: false };
          window.__bluejayProfileAutoSelect = state;

          function visible(el) {
            if (!el || !el.getBoundingClientRect) return false;
            var rect = el.getBoundingClientRect();
            return rect.width > 0 && rect.height > 0;
          }

          // The switcher page itself is the only place with this renderer.
          // The path check covers the mobile layout, where YouTube may render
          // the switcher without the desktop element.
          function switcherScope() {
            var scope = document.querySelector(
                'ytd-channel-switcher-page-renderer, ytm-channel-switcher-page,' +
                ' ytm-channel-switcher-page-renderer');
            if (scope) return scope;
            if (location.pathname.indexOf('/channel_switcher') >= 0) return document;
            return null;
          }

          function profiles(scope) {
            var nodes = scope.querySelectorAll(
                'ytd-account-item-renderer, ytm-account-item-renderer');
            var items = [];
            for (var i = 0; i < nodes.length; i++) {
              if (visible(nodes[i])) items.push(nodes[i]);
            }
            return items;
          }

          // The row's clickable part is the paper item / option element.
          function tapTarget(item) {
            return item.querySelector(
                'tp-yt-paper-icon-item, tp-yt-paper-item, [role="option"], a[href]') || item;
          }

          function press(item) {
            if (state.clicked) return;
            state.clicked = true;
            console.log('[Bluejay] selecting the YouTube profile automatically');
            var target = tapTarget(item);
            try { target.click(); } catch (e) {}
            // Polymer rows can ignore a bare click; replay the pointer
            // sequence if the page is still showing the switcher.
            setTimeout(function () {
              if (!document.contains(target)) return;
              try {
                ['mousedown', 'mouseup', 'click'].forEach(function (type) {
                  target.dispatchEvent(new MouseEvent(type, {
                    bubbles: true, cancelable: true, view: window
                  }));
                });
              } catch (e) {}
            }, 600);
          }

          var attempts = 0;
          function tick() {
            if (state.clicked) return;
            var scope = switcherScope();
            var items = scope ? profiles(scope) : [];
            if (items.length === 1) {
              press(items[0]);
              return;
            }
            if (items.length > 1) {
              // A real choice: keep the chooser so the user decides.
              console.log('[Bluejay] ' + items.length +
                  ' YouTube profiles; leaving the choice manual');
              return;
            }
            // ~10 minutes: the login sheet is long gone by then.
            if (++attempts < 1500) setTimeout(tick, 400);
            else console.log('[Bluejay] YouTube profile chooser did not render in time');
          }
          tick();
        })();
        """.trimIndent()
}
