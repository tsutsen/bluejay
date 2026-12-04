package com.tsutsen.platformplayer.core.data.repository.impl

import android.util.Log
import com.tsutsen.platformplayer.core.data.repository.VideoPlaybackTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Drives the source plugin's playback tracker (settings such as YouTube's
 * "Provide Youtube Activity"): the player hands it the playhead, it forwards
 * throttled progress updates to the plugin off the main thread.
 *
 * Trackers are owned per video: starting another video (or closing the
 * player) concludes the previous tracker. A tracker obtained during content
 * resolution ([adopt]) is preferred; otherwise one is fetched from the
 * source layer in the background ([beginFallback]).
 */
internal class PlaybackActivityTracker(
    private val scope: CoroutineScope,
    private val logTag: String,
    private val fallbackProvider: suspend (String) -> VideoPlaybackTracker?,
    private val isPlayingProvider: () -> Boolean,
) {
    private val lock = Any()
    private var tracker: VideoPlaybackTracker? = null
    private var generation = 0
    private var progressInFlight = false
    private var progressToken = 0

    /** Install the tracker resolved alongside the content (details path). */
    fun adopt(tracker: VideoPlaybackTracker?) {
        val previous: VideoPlaybackTracker?
        synchronized(lock) {
            previous = this.tracker
            this.tracker = tracker
            generation++
            progressToken++
            progressInFlight = false
        }
        concludeAsync(previous)
        if (tracker != null) Log.i(logTag, "Playback activity tracker attached")
    }

    /**
     * Fetch a source-level tracker for [contentUrl] in the background and
     * install it unless another video started in the meantime.
     */
    fun beginFallback(contentUrl: String) {
        val myGeneration: Int
        synchronized(lock) {
            generation++
            myGeneration = generation
        }
        scope.launch(Dispatchers.IO) {
            val fetched =
                runCatching { fallbackProvider(contentUrl) }
                    .onFailure { Log.w(logTag, "Playback tracker fetch failed for $contentUrl", it) }
                    .getOrNull()
            val accepted =
                synchronized(lock) {
                    if (generation == myGeneration) {
                        tracker = fetched
                        progressInFlight = false
                        true
                    } else {
                        false
                    }
                }
            if (!accepted) {
                // A newer video took over while this fetch was in flight.
                concludeAsync(fetched)
            } else if (fetched != null) {
                Log.i(logTag, "Playback activity tracker attached (source fallback)")
            }
        }
    }

    /**
     * Called from the player's position ticker. Cheap when nothing is due:
     * the blocking plugin call only runs when the tracker asks for it.
     */
    fun onPosition(positionMs: Long) {
        val active: VideoPlaybackTracker
        val token: Int
        synchronized(lock) {
            active = tracker ?: return
            if (progressInFlight) return
            if (!runCatching { active.shouldUpdate() }.getOrDefault(false)) return
            progressInFlight = true
            token = ++progressToken
        }
        val isPlaying = isPlayingProvider()
        scope.launch(Dispatchers.IO) {
            try {
                active.onProgress(positionMs / 1000.0, isPlaying)
            } catch (t: Throwable) {
                Log.w(logTag, "Playback tracker progress failed", t)
            } finally {
                synchronized(lock) {
                    if (progressToken == token) progressInFlight = false
                }
            }
        }
    }

    /** Stop tracking: playback closed or a different video is starting. */
    fun conclude() {
        val previous: VideoPlaybackTracker?
        synchronized(lock) {
            previous = tracker
            tracker = null
            generation++
            progressToken++
            progressInFlight = false
        }
        concludeAsync(previous)
    }

    private fun concludeAsync(active: VideoPlaybackTracker?) {
        if (active == null) return
        scope.launch(Dispatchers.IO) {
            runCatching { active.onConcluded() }
                .onFailure { Log.w(logTag, "Playback tracker conclude failed", it) }
        }
    }
}
