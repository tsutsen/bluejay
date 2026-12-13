package com.tsutsen.platformplayer.core.data.repository

import com.tsutsen.platformplayer.core.model.SubscriptionFeed
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository interface for subscriptions data.
 * Abstracts away engine-specific types so the feature module stays engine-agnostic.
 */
interface SubscriptionRepository {
    /**
     * Observable subscription feed with filter state.
     */
    val feed: StateFlow<SubscriptionFeed>

    /**
     * Load the list of subscribed creators.
     */
    suspend fun loadCreators()

    /**
     * Load the subscription feed from all subscribed channels.
     */
    suspend fun loadFeed()

    /**
     * Refresh the feed by reloading from the beginning.
     */
    suspend fun refresh()

    /**
     * True when the persisted feed cache is old enough that entering the
     * tab should silently re-fetch instead of only showing the in-memory
     * pager (which otherwise never sees newly published videos).
     */
    suspend fun isFeedCacheStale(): Boolean

    /**
     * Like [refresh], but keeps the current items on screen (no spinner)
     * and swaps them when the fresh page lands. Used on tab entry when the
     * cache has aged out.
     */
    suspend fun refreshInBackground()

    /**
     * Load more items (pagination).
     */
    suspend fun loadMore()

    /**
     * Select a creator to filter by. null = show all.
     */
    suspend fun selectCreator(creatorId: String?)

    /**
     * Toggle "Started" filter. The chips are independent, both ON by
     * default (no filtering). "Started" shows started-but-not-finished
     * videos (0 < playbackTime < 95% of duration); off hides them.
     * Fresh (never played) videos are always shown.
     */
    suspend fun toggleStarted()

    /**
     * Toggle "Watched" filter. "Watched" shows fully watched videos
     * (playbackTime >= 95% of duration); off hides them.
     */
    suspend fun toggleWatched()

    /**
     * Toggle "Videos" filter: only regular (non-live) videos.
     */
    suspend fun toggleVideo()

    /**
     * Toggle "Live" filter: only live streams.
     */
    suspend fun toggleStreams()

    /**
     * Toggle "Shorts" filter: when on, only short videos (isShort) are shown.
     */
    suspend fun toggleShorts()
}
