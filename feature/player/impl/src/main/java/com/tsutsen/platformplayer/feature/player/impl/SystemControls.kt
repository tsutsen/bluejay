package com.tsutsen.platformplayer.feature.player.impl

import android.content.Context
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import android.view.Window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * System volume + brightness in one place, shared by the player's gestures
 * and the companion screen's sliders so both move the same knobs.
 *
 * Brightness is complicated on dual-panel devices: Android 13 only lets the
 * default display follow [Settings.System.SCREEN_BRIGHTNESS]; the external
 * panel needs a per-display call. On AYN hardware the vendor Settings app
 * exposes that through [VendorDisplayBrightness]. Elsewhere we fall back to
 * each window's [Window.attributes]
 * [android.view.WindowManager.LayoutParams.screenBrightness].
 * [applyBrightness] records the value in [brightness] so every observing
 * window follows a change made from either screen.
 */
object SystemControls {

    /**
     * Application context registered once at process start. Lets commands
     * that have no Context at hand (controller/gamepad shortcuts) write the
     * same system knobs as the gestures.
     */
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /**
     * Last brightness the user set (either screen). `null` until the first
     * change. Windows collect this and apply it to their own display.
     */
    private val _brightness = MutableStateFlow<Float?>(null)
    val brightness: StateFlow<Float?> = _brightness

    /**
     * Last volume the player changed, 0..1. Mirrors [brightness] so the
     * companion slider follows a volume gesture made on the main screen
     * instead of only sampling the stream level when its tab is composed.
     */
    private val _volume = MutableStateFlow<Float?>(null)
    val volume: StateFlow<Float?> = _volume

    /** Current brightness for relative steps (no Context needed). */
    fun currentBrightness(): Float =
        _brightness.value ?: appContext?.let { readBrightness(it) } ?: 1f

    /** Current music-stream volume for relative steps (no Context needed). */
    fun currentVolume(): Float =
        _volume.value ?: appContext?.let { getVolume(it) } ?: 0f

    /** Apply brightness to every screen (vendor bridge / device setting). */
    fun applyBrightness(value: Float) {
        val context = appContext ?: return
        applyBrightness(context, value, null)
    }

    /** Apply music-stream volume (same knob the gesture uses). */
    fun applyVolume(value: Float) {
        val context = appContext ?: return
        setVolume(context, value)
    }

    /**
     * Current brightness 0..1: the shared value when set, else the
     * device-wide setting (permission needed to read it reliably), else 1.
     */
    fun readBrightness(context: Context): Float =
        _brightness.value
            ?: if (canSetDeviceBrightness(context)) getDeviceBrightness(context) ?: 1f
            else 1f

    /**
     * Set brightness on ALL screens: the default display through the
     * device-wide setting (WRITE_SETTINGS) or its window, and the external
     * panel through the vendor bridge when one exists.
     */
    fun applyBrightness(context: Context, value: Float, window: Window? = null) {
        val v = value.coerceIn(0f, 1f)
        _brightness.value = v
        val hasExternal = hasExternalDisplay(context)
        if (hasExternal) VendorDisplayBrightness.request(v)
        if (!setDeviceBrightness(context, v)) {
            window?.let { applyToWindow(it, v) }
        }
    }

    /**
     * Mirrors a brightness value onto one window's display. On dual-panel
     * AYN hardware the external panel is owned by the vendor bridge, so do
     * not also set a window override there (the ROM may apply it to the
     * wrong panel). The default display still follows its window.
     */
    fun applyToWindow(window: Window, value: Float) {
        val v = value.coerceIn(0f, 1f)
        val displayId = windowDisplayId(window)
        val external = hasExternalDisplay(window.context)
        if (
            external &&
            displayId != null &&
            displayId != Display.DEFAULT_DISPLAY &&
            VendorDisplayBrightness.isAvailable()
        ) {
            // Vendor bridge handles this panel; setting a window override
            // here is what made gestures change the *other* screen.
            return
        }
        setWindowBrightness(window, v)
    }

    /** True when a powered external display is attached (dual-screen). */
    fun hasExternalDisplay(context: Context): Boolean =
        runCatching {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
                ?: return@runCatching false
            dm.displays.any { it.displayId != Display.DEFAULT_DISPLAY && it.state == Display.STATE_ON }
        }.getOrDefault(false)

    /** Display id a window is attached to, when the platform can tell us. */
    private fun windowDisplayId(window: Window): Int? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.context.display?.displayId
            } else {
                @Suppress("DEPRECATION")
                window.windowManager.defaultDisplay.displayId
            }
        }.getOrNull()

    /** Music stream volume, 0..1. */
    fun getVolume(context: Context): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return if (max > 0) am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max else 0f
    }

    fun setVolume(context: Context, value: Float) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val v = value.coerceIn(0f, 1f)
        am.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            (v * max).toInt().coerceIn(0, max),
            0,
        )
        _volume.value = v
    }

    /** True when device-wide brightness writes are permitted (WRITE_SETTINGS). */
    fun canSetDeviceBrightness(context: Context): Boolean =
        runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

    /** Device-wide brightness, 0..1 (null when unavailable). */
    fun getDeviceBrightness(context: Context): Float? =
        runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
                .takeIf { it in 0..255 }
                ?.let { it / 255f }
        }.getOrNull()

    /** Set device-wide brightness. True on success (permission granted). */
    fun setDeviceBrightness(context: Context, value: Float): Boolean =
        runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                (value.coerceIn(0f, 1f) * 255).toInt(),
            )
        }.getOrDefault(false)

    fun getWindowBrightness(window: Window): Float {
        val b = window.attributes.screenBrightness
        return if (b < 0f) 1f else b // < 0 = follow system (auto)
    }

    fun setWindowBrightness(window: Window, value: Float) {
        window.attributes = window.attributes.apply { screenBrightness = value.coerceIn(0f, 1f) }
    }

    }
