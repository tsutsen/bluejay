package com.tsutsen.platformplayer.feature.player.impl

import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.Parcel
import android.os.SystemClock
import android.util.Log
import kotlin.math.roundToInt

/**
 * Per-display brightness on dual-panel AYN devices.
 *
 * Android 13 only exposes the secondary display's brightness through the
 * hidden `DisplayManager.setBrightness(displayId, value)` API (signature
 * permission), so a normal app cannot call it directly. AYN's system
 * Settings app publishes a small binder service
 * (`SettingsController`, interface `com.ro.settings.IExternalControlManager`)
 * that applies brightness to the external panel on our behalf.
 *
 * The service is vendor-specific and optional: [isAvailable] resolves it
 * once, and every call is a no-op if it is missing (or if the hidden
 * `ServiceManager` lookup is blocked on a future Android release).
 */
internal object VendorDisplayBrightness {
    private const val TAG = "VendorDisplayBrightness"
    private const val SERVICE_NAME = "SettingsController"
    private const val INTERFACE = "com.ro.settings.IExternalControlManager"

    /** Transaction 0x4003: int brightness (0..65535), boolean async (0). */
    private const val TRANSACTION_SET_BRIGHTNESS = 16387
    // The vendor provider converts 0..255 to 0..1 (same scale as
    // Settings.System.SCREEN_BRIGHTNESS), not the 0..65535 used by AYN's
    // own 0..100 slider widgets.
    private const val MAX_RAW_BRIGHTNESS = 255f

    /** Coalesce gesture frames; the panel does not need 60 binder calls/s. */
    private const val MIN_INTERVAL_MS = 40L

    private val handler = Handler(Looper.getMainLooper())
    private val workerThread =
        HandlerThread("VendorDisplayBrightness").apply { start() }
    private val worker = Handler(workerThread.looper)

    @Volatile
    private var resolved = false

    @Volatile
    private var binder: IBinder? = null

    private var lastSentAt = 0L
    private var pending: Float? = null

    private val flushPending =
        Runnable {
            val value = pending ?: return@Runnable
            pending = null
            lastSentAt = SystemClock.uptimeMillis()
            worker.post { send(value) }
        }

    fun isAvailable(): Boolean = resolve() != null

    /**
     * Requests a brightness (0..1) for the external panel. Returns true when
     * the service accepted the request (the actual write is asynchronous on
     * the Settings side).
     */
    fun request(value: Float): Boolean {
        if (!isAvailable()) return false
        val v = value.coerceIn(0f, 1f)
        val now = SystemClock.uptimeMillis()
        if (now - lastSentAt >= MIN_INTERVAL_MS) {
            pending = null
            handler.removeCallbacks(flushPending)
            lastSentAt = now
            worker.post { send(v) }
            return true
        }
        pending = v
        handler.removeCallbacks(flushPending)
        handler.postDelayed(flushPending, MIN_INTERVAL_MS)
        return true
    }

    private fun send(value: Float): Boolean {
        val service = resolve() ?: return false
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInt((value * MAX_RAW_BRIGHTNESS).roundToInt())
            // false = persistent setBrightness (not the temporary override)
            data.writeInt(0)
            service.transact(TRANSACTION_SET_BRIGHTNESS, data, reply, 0)
            // The provider writes an exception into the reply on failure.
            reply.readException()
            true
        } catch (t: Throwable) {
            Log.w(TAG, "Could not set external brightness", t)
            false
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    private fun resolve(): IBinder? {
        if (resolved) return binder
        synchronized(this) {
            if (resolved) return binder
            resolved = true
            binder =
                runCatching {
                    val serviceManager = Class.forName("android.os.ServiceManager")
                    val getService = serviceManager.getMethod("getService", String::class.java)
                    val candidate = getService.invoke(null, SERVICE_NAME) as? IBinder
                    if (candidate == null) {
                        null
                    } else if (candidate.interfaceDescriptor != INTERFACE) {
                        Log.w(
                            TAG,
                            "SettingsController exists but is not the AYN brightness service",
                        )
                        null
                    } else {
                        Log.i(TAG, "AYN external brightness bridge available")
                        candidate
                    }
                }.getOrElse {
                    Log.i(
                        TAG,
                        "No external brightness bridge: ${it.javaClass.simpleName}",
                    )
                    null
                }
        }
        return binder
    }
}
