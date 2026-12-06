package com.tsutsen.platformplayer.others

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The profile watcher must only inject into real YouTube pages: the login
 * WebView is shared by every plugin, and a lookalike host must not receive
 * the script.
 */
class LoginProfileAutoSelectTest {
    @Test
    fun `arms on the youtube login flow`() {
        assertTrue(
            LoginProfileAutoSelect.shouldInstall("https://www.youtube.com/channel_switcher"),
        )
        assertTrue(
            LoginProfileAutoSelect.shouldInstall(
                "https://www.youtube.com/signin?action_handle_signin=true&app=desktop",
            ),
        )
        assertTrue(
            LoginProfileAutoSelect.shouldInstall("https://m.youtube.com/channel_switcher"),
        )
        assertTrue(LoginProfileAutoSelect.shouldInstall("https://youtube.com/channel_switcher"))
    }

    @Test
    fun `ignores other hosts and lookalikes`() {
        assertFalse(LoginProfileAutoSelect.shouldInstall(null))
        assertFalse(LoginProfileAutoSelect.shouldInstall(""))
        assertFalse(LoginProfileAutoSelect.shouldInstall("not a url"))
        assertFalse(
            LoginProfileAutoSelect.shouldInstall(
                "https://accounts.google.com/ServiceLogin?service=youtube",
            ),
        )
        assertFalse(
            LoginProfileAutoSelect.shouldInstall(
                "https://youtube.com.example.org/channel_switcher",
            ),
        )
        assertFalse(
            LoginProfileAutoSelect.shouldInstall("https://notyoutube.com/channel_switcher"),
        )
        assertFalse(
            LoginProfileAutoSelect.shouldInstall("https://evil-youtube.com/channel_switcher"),
        )
    }
}
