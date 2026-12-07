package com.tsutsen.platformplayer.feature.player.impl

import android.view.View
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * The SurfaceView of the currently composed player surface. The PiP branch
 * swap (MainActivity renders the video-only PlayerView instead of the app
 * tree while in PiP) means exactly one video surface exists at a time.
 *
 * Feeds the Jetpack PiP delegate's `setPlayerView`, which tracks the view's
 * bounds as the sourceRectHint for the enter/exit animations.
 */
object PipSurface {
    val surfaceView = MutableStateFlow<View?>(null)

    /** Set by the host activity to enter system PiP (PiP entry is owned by the app). */
    var enterPip: (() -> Unit)? = null

    /** Set by the host activity: close the PiP window from inside it. */
    var closePip: (() -> Unit)? = null
}
