package com.tsutsen.platformplayer.core.data.repository

/**
 * Engine-neutral handle on a source plugin's playback tracker — the feature
 * behind settings like YouTube's "Provide Youtube Activity".
 *
 * The plugin receives the playhead while the video plays and reports it to
 * the platform (watch history/analytics). Implementations are blocking (they
 * may do network I/O), so callers must drive them off the main thread.
 */
interface VideoPlaybackTracker {
    /** Minimum delay (ms) requested by the plugin between progress calls. */
    val nextRequestMs: Int

    /** True when enough time has passed to send another progress update. */
    fun shouldUpdate(): Boolean

    /** Sent once, before the first progress update. */
    fun onInit(seconds: Double)

    /** Current playhead position and whether playback is running. */
    fun onProgress(seconds: Double, isPlaying: Boolean)

    /** Playback ended / the video was closed or switched. */
    fun onConcluded()
}
