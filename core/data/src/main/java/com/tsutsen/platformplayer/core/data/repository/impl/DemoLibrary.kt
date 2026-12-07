package com.tsutsen.platformplayer.core.data.repository.impl

import android.content.Context
import android.net.Uri
import com.tsutsen.platformplayer.core.data.repository.LibraryRepository
import com.tsutsen.platformplayer.core.model.Card
import com.tsutsen.platformplayer.core.model.LibrarySection
import com.tsutsen.platformplayer.core.model.PlaylistCard
import com.tsutsen.platformplayer.core.model.PlaylistInfo
import com.tsutsen.platformplayer.core.model.PlaylistOption
import com.tsutsen.platformplayer.core.model.PlaylistStats
import com.tsutsen.platformplayer.core.model.VideoCard

/**
 * Demo-mode library stand-in: saved videos, playlists and playlist contents
 * built from the same deterministic [DemoPlayback] mapping as the feed, so a
 * demo card played from the library shows the same title/artwork it had.
 *
 * Lives in core/data so the Room-backed [LibraryRepositoryImpl] can swap its
 * real data for this when the Settings > About demo toggle is on; no user
 * rows are read or written in demo mode.
 */
object DemoLibrary {
    /** Playlist ids are negative so they can never collide with Room ids. */
    private const val PLAYLIST_ID_BASE = -100L

    private data class SectionDef(
        val id: String,
        val title: String,
        val page: Int,
        val count: Int,
    )

    private val SECTIONS =
        listOf(
            SectionDef(LibraryRepository.WATCH_LATER_ID, "Watch Later", 40, 8),
            SectionDef(LibraryRepository.LIKED_ID, "Liked", 41, 6),
            SectionDef(LibraryRepository.FAVOURITE_ID, "Favourites", 42, 4),
            SectionDef(LibraryRepository.DISLIKED_ID, "Disliked", 43, 2),
            SectionDef(LibraryRepository.HISTORY_ID, "History", 44, 10),
            SectionDef(LibraryRepository.DOWNLOADS_ID, "Downloads", 45, 3),
        )

    private val PLAYLISTS =
        listOf(
            Triple(-101L, "Museum highlights", 46),
            Triple(-102L, "Sunday inspiration", 47),
            Triple(-103L, "Watch Later — demo", 48),
        )

    fun isDemoPlaylistId(playlistId: Long): Boolean = playlistId <= PLAYLIST_ID_BASE

    fun sections(context: Context): List<LibrarySection> =
        SECTIONS.map { def ->
            val items = items(context, def.id)
            LibrarySection(
                id = def.id,
                title = def.title,
                items = items.take(LibraryRepository.SECTION_ITEM_LIMIT),
                totalCount = items.size,
            )
        } + playlistSection(context)

    fun items(context: Context, sectionId: String): List<Card> {
        if (sectionId == LibraryRepository.PLAYLISTS_ID) {
            return playlistCards(context)
        }
        val def = SECTIONS.firstOrNull { it.id == sectionId } ?: return emptyList()
        return (0 until def.count).map { index ->
            videoCard(context, page = def.page, index = index, addedHoursAgo = index * 5)
        }
    }

    fun playlists(): List<PlaylistOption> =
        PLAYLISTS.map { (id, name, page) ->
            PlaylistOption(
                id = id,
                name = name,
                // Stable "last modified" timestamps for the picker ordering.
                lastAddedAt = System.currentTimeMillis() - (page - 40) * 24L * 60 * 60 * 1000,
            )
        }

    fun playlist(context: Context, playlistId: Long): Pair<PlaylistInfo, List<Card>>? {
        val def = PLAYLISTS.firstOrNull { it.first == playlistId } ?: return null
        val cards = (0 until 6).map { index -> videoCard(context, page = def.third, index = index) }
        val info =
            PlaylistInfo(
                url = "playlist:$playlistId",
                name = def.second,
                thumbnail = cards.firstOrNull()?.thumbnailUrl,
                videoCount = cards.size,
            )
        return info to cards
    }

    fun playlistStats(context: Context, playlistId: Long): PlaylistStats {
        val cards = playlist(context, playlistId)?.second.orEmpty()
        return PlaylistStats(
            videoCount = cards.size,
            totalDurationMs = cards.sumOf { (it as? VideoCard)?.durationMs ?: 0L },
        )
    }

    fun firstVideoUrl(context: Context, playlistId: Long): String? =
        playlist(context, playlistId)?.second?.firstOrNull()?.let { (it as? VideoCard)?.url }

    private fun playlistSection(context: Context): LibrarySection {
        val cards = playlistCards(context)
        return LibrarySection(
            id = LibraryRepository.PLAYLISTS_ID,
            title = "Playlists",
            items = cards,
            totalCount = cards.size,
        )
    }

    private fun playlistCards(context: Context): List<PlaylistCard> =
        PLAYLISTS.map { (id, name, page) ->
            val first = videoCard(context, page = page, index = 0)
            PlaylistCard(
                id = "playlist:$id",
                title = name,
                thumbnailUrl = first.thumbnailUrl,
                videoCount = 6,
                url = "playlist:$id",
            )
        }

    private fun videoCard(
        context: Context,
        page: Int,
        index: Int,
        addedHoursAgo: Int = index,
    ): VideoCard {
        val seed = DemoPlayback.seedFor(page, index)
        val url = DemoPlayback.URL_PREFIX + page + "/" + index
        return VideoCard(
            id = "demo-$page-$index",
            title = DemoPlayback.title(seed),
            thumbnailUrl = resourceUri(context, DemoPlayback.thumbnailResName(seed)),
            author = DemoPlayback.channel(seed),
            authorUrl = DemoPlayback.channelUrl(seed),
            authorThumbnailUrl = resourceUri(context, DemoPlayback.avatarResName(seed)),
            durationMs = DemoPlayback.durationMs(seed),
            viewCount = DemoPlayback.viewCount(seed),
            publishedAt = DemoPlayback.publishedAt(seed),
            addedAt = System.currentTimeMillis() - addedHoursAgo * 60L * 60 * 1000,
            url = url,
            sourceId = DemoPlayback.SOURCE_ID,
        )
    }

    private fun resourceUri(context: Context, resName: String): String? {
        val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
        if (resId == 0) return null
        return Uri.parse("android.resource://${context.packageName}/$resId").toString()
    }
}
