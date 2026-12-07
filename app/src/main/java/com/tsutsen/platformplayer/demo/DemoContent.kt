package com.tsutsen.platformplayer.demo

import android.net.Uri
import com.tsutsen.platformplayer.core.data.repository.impl.DemoPlayback
import com.tsutsen.platformplayer.core.database.entity.HistoryEntity
import com.tsutsen.platformplayer.core.database.entity.NotificationEntity
import com.tsutsen.platformplayer.core.datastore.model.AppPreferences
import com.tsutsen.platformplayer.core.model.ContentItem
import com.tsutsen.platformplayer.core.model.VideoCard
import com.tsutsen.platformplayer.di.SettingsRepositoryImpl
import com.tsutsen.platformplayer.states.StateApp
import com.tsutsen.platformplayer.stats.WatchStats
import com.tsutsen.platformplayer.stats.WatchStatsBuilder

/**
 * Demo mode (Settings > About) content generator: simulated local video
 * cards backed by the bundled demo images (core/ui drawable-nodpi
 * demo_1.jpg .. demo_6.jpg), never fetched from the network.
 *
 * All per-card fields derive deterministically from the seed
 * (see [DemoPlayback]) so pages are stable across reloads and paging, and a
 * card's title/thumbnail during playback matches what the feed showed.
 */
object DemoContent {
    /** Whether demo mode is ON (read per-call; takes effect on next load/refresh). */
    fun demoModeEnabled(prefs: AppPreferences? = null): Boolean =
        prefs?.other?.demoMode
            ?: SettingsRepositoryImpl.instance.preferences.value.other.demoMode

    /** Deterministic page of demo cards (24 per page). */
    fun cards(page: Int, count: Int = 24): List<VideoCard> =
        (0 until count).map { index ->
            card(page, index)
        }

    private fun card(page: Int, index: Int): VideoCard {
        val seed = DemoPlayback.seedFor(page, index)
        return VideoCard(
            id = "demo-$page-$index",
            title = DemoPlayback.title(seed),
            thumbnailUrl = thumbnailUri(seed),
            author = DemoPlayback.channel(seed),
            authorUrl = DemoPlayback.channelUrl(seed),
            authorThumbnailUrl = avatarUri(seed),
            durationMs = DemoPlayback.durationMs(seed),
            viewCount = DemoPlayback.viewCount(seed),
            publishedAt = DemoPlayback.publishedAt(seed),
            url = DemoPlayback.URL_PREFIX + page + "/" + index,
            sourceId = DemoPlayback.SOURCE_ID,
        )
    }

    /**
     * The [ContentItem] for a `demo://video/...` url (title/thumbnail from
     * the same mapping the cards use) — null when the url isn't a demo one.
     */
    fun contentItemFor(url: String): ContentItem? {
        val (page, index) = DemoPlayback.parseUrl(url) ?: return null
        val seed = DemoPlayback.seedFor(page, index)
        return ContentItem(
            id = "demo-$page-$index",
            url = url,
            title = DemoPlayback.title(seed),
            author =
                com.tsutsen.platformplayer.core.model.Author(
                    id = DemoPlayback.channelUrl(seed),
                    name = DemoPlayback.channel(seed),
                    url = DemoPlayback.channelUrl(seed),
                    thumbnailUrl = avatarUri(seed),
                ),
            thumbnailUrl = thumbnailUri(seed),
            contentType = com.tsutsen.platformplayer.core.model.ContentType.VIDEO,
            publishedAt = DemoPlayback.publishedAt(seed),
            durationMs = DemoPlayback.durationMs(seed),
            viewCount = DemoPlayback.viewCount(seed),
            description = "Demo mode content — no network fetch",
        )
    }

    /**
     * Synthetic watch history for the Dash stats / top creators and the
     * companion continue widget. Deterministic, in memory only — never
     * written to Room.
     */
    fun demoHistory(count: Int = 42): List<HistoryEntity> {
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        return (0 until count).map { i ->
            val page = 100 + i / 24
            val index = i % 24
            val card = card(page, index)
            val seed = DemoPlayback.seedFor(page, index)
            val duration = card.durationMs ?: DemoPlayback.durationMs(seed)
            val watched =
                (duration * (0.12 + (i % 8) * 0.09)).toLong().coerceIn(1L, duration)
            val watchedAt = now - (i % 30) * day - (i % 11) * 37L * 60 * 1000
            HistoryEntity(
                contentUrl = card.url,
                title = card.title,
                author = card.author,
                thumbnailUrl = card.thumbnailUrl,
                lastPositionMs = watched,
                totalDurationMs = duration,
                watchedMs = watched,
                watchedAt = watchedAt,
                viewedAt = watchedAt,
                authorUrl = card.authorUrl,
                viewCount = card.viewCount ?: 0,
                postedAt = card.publishedAt ?: 0,
            )
        }
    }

    /** Demo stats built from [demoHistory], with sample channel avatars. */
    fun watchStats(): WatchStats {
        val avatars =
            (1..4).associate { n ->
                "demo://channel/$n" to resourceUri("demo_$n")
            }
        return WatchStatsBuilder.build(demoHistory(), channelAvatars = avatars)
    }

    /** Placeholder notifications for the Dash tab (in memory only). */
    fun notifications(count: Int = 8): List<NotificationEntity> {
        val now = System.currentTimeMillis()
        return (0 until count).map { i ->
            val page = 70 + i / 4
            val card = card(page, i % 4)
            NotificationEntity(
                id = -(i + 1L),
                subscriptionUrl = card.authorUrl.orEmpty(),
                subscriptionName = card.author.orEmpty(),
                contentUrl = card.url,
                title = card.title,
                thumbnailUrl = card.thumbnailUrl,
                timestamp = now - (i + 1) * 3_700_000L,
                isRead = i >= 4,
            )
        }
    }

    /** Bundled demo images as playable `android.resource://` uris. */
    fun imageUris(): List<String> {
        val context = StateApp.instance.contextOrNull ?: return emptyList()
        return (1..DemoPlayback.IMAGE_COUNT).mapNotNull { n ->
            val resId = context.resources.getIdentifier("demo_$n", "drawable", context.packageName)
            if (resId == 0) null else Uri.parse("android.resource://${context.packageName}/$resId").toString()
        }
    }

    /** Search filter over the demo catalog: case-insensitive title contains. */
    fun search(query: String, page: Int, count: Int = 24): List<VideoCard> {
        val q = query.trim().lowercase()
        return cards(page, count).filter { q.isEmpty() || it.title.lowercase().contains(q) }
    }

    private fun thumbnailUri(seed: Long): String = resourceUri(DemoPlayback.thumbnailResName(seed))

    private fun avatarUri(seed: Long): String = resourceUri(DemoPlayback.avatarResName(seed))

    private fun resourceUri(resName: String): String {
        val context = StateApp.instance.contextOrNull
        val resId =
            if (context != null) {
                context.resources.getIdentifier(resName, "drawable", context.packageName)
            } else {
                0
            }
        if (context == null || resId == 0) return ""
        return Uri.parse("android.resource://${context.packageName}/$resId").toString()
    }

}
