package com.tsutsen.platformplayer.subscription

import com.tsutsen.platformplayer.api.media.models.contents.IPlatformContent
import com.tsutsen.platformplayer.api.media.models.video.IPlatformVideo
import com.tsutsen.platformplayer.api.media.models.video.SerializedPlatformVideo

/**
 * Fills in the type flags RSS peeks cannot provide.
 *
 * The Atom feed carries no live/short markers, so the peek parser returns
 * every entry as a plain video (`isLive = false`, no short flag). Such a row
 * then leaks through the Subs "Videos" chip even when "Live" or "Shorts" is
 * off. The channel's own cached rows (full channel fetches, the Shorts tab)
 * know the real type for the same video id - often under a different URL,
 * e.g. `/shorts/<id>` - so match by id and copy the flags before caching.
 */
internal object PeekFlagCorrection {
    fun correct(
        items: List<IPlatformContent>,
        channelCache: List<IPlatformContent>,
    ): List<IPlatformContent> {
        val knownById =
            channelCache
                .filterIsInstance<IPlatformVideo>()
                .associateBy { it.id.value ?: it.url }
        if (knownById.isEmpty()) return items
        return items.map { item ->
            val video = item as? IPlatformVideo ?: return@map item
            val known = knownById[video.id.value ?: video.url] ?: return@map item
            val isLive = video.isLive || known.isLive
            // The plugin does not set isShort; the Shorts tab marks them by
            // URL instead.
            val isShort = video.isShort || known.isShort || known.url.contains("/shorts/")
            if (isLive == video.isLive && isShort == video.isShort) {
                item
            } else {
                SerializedPlatformVideo.fromVideo(video).withFlags(isLive = isLive, isShort = isShort)
            }
        }
    }
}
