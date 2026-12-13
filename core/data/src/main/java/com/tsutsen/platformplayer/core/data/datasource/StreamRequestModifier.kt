package com.tsutsen.platformplayer.core.data.datasource

/**
 * Per-request URL/header rewrite supplied by a plugin source.
 *
 * Some platforms sign or bind a media URL to the client that requested it:
 * YouTube's VisionOS sources, for example, require the VisionOS User-Agent
 * and a rotating `rn` query parameter on every `videoplayback` request. The
 * plugin exposes that logic as a `RequestModifier`; the player must run it
 * on every HTTP request or the CDN answers 403.
 *
 * Implementations are expected to be callable from the player's IO threads
 * (the plugin serializes access internally).
 */
fun interface StreamRequestModifier {
    fun modify(
        url: String,
        headers: Map<String, String>,
    ): ModifiedStreamRequest
}

/** Result of [StreamRequestModifier.modify]. */
data class ModifiedStreamRequest(
    val url: String,
    val headers: Map<String, String>,
)
