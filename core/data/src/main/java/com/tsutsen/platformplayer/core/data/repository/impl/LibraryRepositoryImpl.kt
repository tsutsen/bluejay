package com.tsutsen.platformplayer.core.data.repository.impl

import android.content.Context
import com.tsutsen.platformplayer.core.data.repository.DownloadsRepository
import com.tsutsen.platformplayer.core.data.repository.LibraryRepository
import com.tsutsen.platformplayer.core.data.repository.SettingsRepository
import com.tsutsen.platformplayer.core.database.dao.HistoryDao
import com.tsutsen.platformplayer.core.database.dao.PlaylistDao
import com.tsutsen.platformplayer.core.database.dao.PlaylistStatsEntity
import com.tsutsen.platformplayer.core.database.dao.SavedVideoDao
import com.tsutsen.platformplayer.core.database.entity.HistoryEntity
import com.tsutsen.platformplayer.core.database.entity.PlaylistEntity
import com.tsutsen.platformplayer.core.database.entity.PlaylistVideoEntity
import com.tsutsen.platformplayer.core.database.entity.SavedVideoEntity
import com.tsutsen.platformplayer.core.model.Card
import com.tsutsen.platformplayer.core.model.DownloadInfo
import com.tsutsen.platformplayer.core.model.LibrarySection
import com.tsutsen.platformplayer.core.model.PlaylistCard
import com.tsutsen.platformplayer.core.model.PlaylistInfo
import com.tsutsen.platformplayer.core.model.PlaylistOption
import com.tsutsen.platformplayer.core.model.PlaylistStats
import com.tsutsen.platformplayer.core.model.SavedVideoType
import com.tsutsen.platformplayer.core.model.VideoCard
import com.tsutsen.platformplayer.core.model.WatchState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LibraryRepository implementation.
 * Sections are live views over SavedVideoDao + PlaylistDao (reactive, no loads).
 */
private data class SavedLists(
    val watchLater: List<SavedVideoEntity>,
    val liked: List<SavedVideoEntity>,
    val disliked: List<SavedVideoEntity>,
    val favourite: List<SavedVideoEntity>,
)

@Singleton
class LibraryRepositoryImpl
    @Inject
    constructor(
        private val savedVideoDao: SavedVideoDao,
        private val playlistDao: PlaylistDao,
        private val historyDao: HistoryDao,
        private val downloadsRepository: DownloadsRepository,
        @ApplicationContext private val context: Context,
        private val settingsRepository: SettingsRepository,
    ) : LibraryRepository {
        private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /** Live demo-mode flag: sections and playlists swap without a reload. */
        private val demoMode =
            settingsRepository.preferences
                .map { it.other.demoMode }
                .distinctUntilChanged()

        /** Writes in demo mode must never touch the real account's rows. */
        private fun isDemoMode(): Boolean = settingsRepository.preferences.value.other.demoMode

        private val _sections = MutableStateFlow<List<LibrarySection>>(emptyList())
        override val sections: StateFlow<List<LibrarySection>> = _sections.asStateFlow()

        private val _playlists = MutableStateFlow<List<PlaylistOption>>(emptyList())
        override val playlists: StateFlow<List<PlaylistOption>> = _playlists.asStateFlow()

        init {
            // combine() tops out at 5 flows — nest two 4-way combines.
            val savedFlow =
                combine(
                    savedVideoDao.observeByType(SavedVideoType.WATCH_LATER),
                    savedVideoDao.observeByType(SavedVideoType.LIKED),
                    savedVideoDao.observeByType(SavedVideoType.DISLIKED),
                    savedVideoDao.observeByType(SavedVideoType.FAVOURITE),
                ) { watchLater, liked, disliked, favourite ->
                    SavedLists(watchLater, liked, disliked, favourite)
                }
            val restFlow =
                combine(
                    historyDao.observeAll(),
                    downloadsRepository.downloads,
                    playlistDao.observeAllWithCounts(),
                ) { history, downloads, playlists ->
                    Triple(history, downloads, playlists)
                }
            val combinedFlow =
                combine(savedFlow, restFlow) { saved, rest ->
                    val (watchLater, liked, disliked, favourite) = saved
                    val (history, downloads, playlists) = rest
                    listOf(
                        buildSection(LibraryRepository.WATCH_LATER_ID, "Watch Later", watchLater.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.LIKED_ID, "Liked", liked.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.DISLIKED_ID, "Disliked", disliked.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.FAVOURITE_ID, "Favourites", favourite.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.HISTORY_ID, "History", history.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.DOWNLOADS_ID, "Downloads", downloads.map { it.toVideoCard() }),
                        buildSection(LibraryRepository.PLAYLISTS_ID, "Playlists", playlists.map { it.toPlaylistCard() }),
                    )
                }
            repositoryScope.launch {
                combine(combinedFlow, demoMode) { real, demo ->
                    if (demo) DemoLibrary.sections(context) else real
                }.collect { _sections.value = it }
            }
            // observeAllWithCounts() is already ORDER BY updatedAt DESC, so
            // the picker's recency sort comes for free.
            repositoryScope.launch {
                combine(playlistDao.observeAllWithCounts(), demoMode) { list, demo ->
                    if (demo) {
                        DemoLibrary.playlists()
                    } else {
                        list.map {
                            PlaylistOption(
                                id = it.id,
                                name = it.name,
                                lastAddedAt = it.updatedAt,
                            )
                        }
                    }
                }.collect { _playlists.value = it }
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun observeSavedTypes(url: String): Flow<Set<SavedVideoType>> =
            demoMode.flatMapLatest { demo ->
                if (demo) {
                    // Demo mode never reflects the real account's saves.
                    flowOf(emptySet())
                } else {
                    savedVideoDao.observeTypes(url).map { types -> types.toSet() }
                }
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun observePlaylistsContaining(url: String): Flow<Set<Long>> =
            demoMode.flatMapLatest { demo ->
                if (demo) {
                    flowOf(emptySet())
                } else {
                    playlistDao.observePlaylistIdsForVideo(url).map { ids -> ids.toSet() }
                }
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun observeSectionItems(sectionId: String): Flow<List<Card>> =
            demoMode.flatMapLatest { demo ->
                if (demo) {
                    flowOf(DemoLibrary.items(context, sectionId))
                } else {
                    when (sectionId) {
                        LibraryRepository.WATCH_LATER_ID -> savedVideoDao.observeByType(SavedVideoType.WATCH_LATER).map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.LIKED_ID -> savedVideoDao.observeByType(SavedVideoType.LIKED).map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.DISLIKED_ID -> savedVideoDao.observeByType(SavedVideoType.DISLIKED).map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.FAVOURITE_ID -> savedVideoDao.observeByType(SavedVideoType.FAVOURITE).map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.HISTORY_ID -> historyDao.observeAll().map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.DOWNLOADS_ID -> downloadsRepository.downloads.map { list -> list.map { it.toVideoCard() } }
                        LibraryRepository.PLAYLISTS_ID -> playlistDao.observeAllWithCounts().map { list -> list.map { it.toPlaylistCard() } }
                        else -> flowOf(emptyList())
                    }
                }
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun observeLocalPlaylist(playlistId: Long): Flow<Pair<PlaylistInfo, List<Card>>?> =
            demoMode.flatMapLatest { demo ->
                if (demo) {
                    flowOf(DemoLibrary.playlist(context, playlistId))
                } else {
                    combine(
                        playlistDao.observeById(playlistId),
                        playlistDao.observeVideos(playlistId),
                    ) { entity, videos ->
                        val cards: List<Card> = videos.map { it.toVideoCard() }
                        entity?.let {
                            PlaylistInfo(
                                url = "playlist:$playlistId",
                                name = it.name,
                                thumbnail = it.thumbnailUrl,
                                // Real row count — the stored counter drifted on the
                                // old videoOrder-collision path.
                                videoCount = cards.size,
                            ) to cards
                        }
                    }
                }
            }

        private fun PlaylistVideoEntity.toVideoCard(): VideoCard =
            VideoCard(
                id = contentUrl,
                title = title,
                thumbnailUrl = thumbnailUrl,
                author = author,
                authorUrl = authorUrl,
                durationMs = durationMs.takeIf { it > 0 },
                viewCount = viewCount.takeIf { it > 0 },
                publishedAt = postedAt.takeIf { it > 0 },
                addedAt = addedAt,
                url = contentUrl,
            )

        override suspend fun saveVideo(
            type: SavedVideoType,
            video: VideoCard,
        ) {
            if (isDemoMode()) return
            savedVideoDao.upsert(
                SavedVideoEntity(
                    contentUrl = video.url,
                    type = type,
                    title = video.title,
                    author = video.author,
                    authorUrl = video.authorUrl,
                    thumbnailUrl = video.thumbnailUrl,
                    durationMs = video.durationMs ?: 0L,
                    viewCount = video.viewCount ?: 0L,
                    postedAt = video.publishedAt ?: 0L,
                ),
            )
        }

        override suspend fun backfillDuration(
            contentUrl: String,
            durationMs: Long,
        ) {
            if (isDemoMode()) return
            savedVideoDao.backfillDuration(contentUrl, durationMs)
            playlistDao.backfillDuration(contentUrl, durationMs)
        }

        override suspend fun removeWatched(
            type: SavedVideoType,
        ): Int {
            if (isDemoMode()) return 0
            return withContext(Dispatchers.IO) {
                val saved = savedVideoDao.observeByType(type).first()
                val historyByContentUrl = historyDao.observeAll().first().associateBy { it.contentUrl }
                saved
                    .filter { s ->
                        historyByContentUrl[s.contentUrl]
                            ?.let { h ->
                                WatchState.finished(h.lastPositionMs, h.totalDurationMs)
                            }
                            ?: false
                    }
                    .onEach { savedVideoDao.deleteByType(it.contentUrl, type) }
                    .size
            }
        }

        override suspend fun removeSavedVideo(
            type: SavedVideoType,
            url: String,
        ) {
            if (isDemoMode()) return
            savedVideoDao.deleteByType(url, type)
        }

        override suspend fun deleteFromHistory(url: String) {
            if (isDemoMode()) return
            historyDao.deleteByUrl(url)
        }

        override suspend fun createPlaylist(
            name: String,
            description: String?,
        ): Long {
            if (isDemoMode()) return -1
            val entity =
                PlaylistEntity(
                    name = name,
                    description = description,
                    videoCount = 0,
                )
            return playlistDao.insert(entity)
        }

        override suspend fun importPlaylist(
            name: String,
            videos: List<VideoCard>,
            thumbnailUrl: String?,
        ): Long {
            if (isDemoMode()) return -1
            return withContext(Dispatchers.IO) {
                val existing = playlistDao.getByName(name)
                val playlistId =
                    existing?.id
                        ?: playlistDao.insert(
                            PlaylistEntity(
                                name = name,
                                thumbnailUrl = thumbnailUrl,
                                videoCount = 0,
                            ),
                        )
                if (existing == null || (thumbnailUrl != null && existing.thumbnailUrl == null)) {
                    playlistDao.getById(playlistId)?.let {
                        playlistDao.update(
                            it.copy(thumbnailUrl = it.thumbnailUrl ?: thumbnailUrl),
                        )
                    }
                }

                val existingUrls = playlistDao.getVideos(playlistId).mapTo(HashSet()) { it.contentUrl }
                val toAdd = videos.distinctBy { it.url }.filter { it.url !in existingUrls }
                if (toAdd.isNotEmpty()) {
                    val startOrder = playlistDao.nextVideoOrder(playlistId)
                    playlistDao.insertVideos(
                        toAdd.mapIndexed { index, video ->
                            PlaylistVideoEntity(
                                playlistId = playlistId,
                                videoOrder = startOrder + index,
                                contentUrl = video.url,
                                title = video.title,
                                author = video.author,
                                authorUrl = video.authorUrl,
                                thumbnailUrl = video.thumbnailUrl,
                                durationMs = video.durationMs ?: 0L,
                                viewCount = video.viewCount ?: 0L,
                                postedAt = video.publishedAt ?: 0L,
                            )
                        },
                    )
                }

                playlistDao.getById(playlistId)?.let {
                    playlistDao.update(
                        it.copy(
                            videoCount = playlistDao.countVideos(playlistId),
                            updatedAt = System.currentTimeMillis(),
                        ),
                    )
                }
                playlistId
            }
        }

        override suspend fun addVideoToPlaylist(
            playlistId: Long,
            video: VideoCard,
        ) {
            if (isDemoMode()) return
            // Already in the playlist: no-op. Duplicate rows used to crash
            // the playlist grid (duplicate lazy keys); the unique index +
            // IGNORE conflict strategy are the backstop for this guard.
            if (playlistDao.getVideoInPlaylist(playlistId, video.url) != null) return
            playlistDao.insertVideo(
                PlaylistVideoEntity(
                    playlistId = playlistId,
                    videoOrder = playlistDao.nextVideoOrder(playlistId),
                    contentUrl = video.url,
                    title = video.title,
                    author = video.author,
                    authorUrl = video.authorUrl,
                    thumbnailUrl = video.thumbnailUrl,
                    durationMs = video.durationMs ?: 0L,
                    viewCount = video.viewCount ?: 0L,
                    postedAt = video.publishedAt ?: 0L,
                ),
            )
            val playlist = playlistDao.getById(playlistId)
            if (playlist != null) {
                playlistDao.update(
                    playlist.copy(
                        videoCount = playlist.videoCount + 1,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun observePlaylistStats(playlistId: Long): Flow<PlaylistStats> =
            demoMode.flatMapLatest { demo ->
                if (demo) {
                    flowOf(DemoLibrary.playlistStats(context, playlistId))
                } else {
                    playlistDao.observePlaylistStats(playlistId).map { it.toStats() }
                }
            }

        override suspend fun getFirstVideoUrl(playlistId: Long): String? {
            if (isDemoMode()) return DemoLibrary.firstVideoUrl(context, playlistId)
            return withContext(Dispatchers.IO) {
                playlistDao.firstVideoUrl(playlistId)
            }
        }

        override suspend fun deletePlaylist(playlistId: Long) {
            if (isDemoMode()) return
            withContext(Dispatchers.IO) {
                playlistDao.deleteById(playlistId)
            }
        }

        private fun PlaylistStatsEntity.toStats() =
            PlaylistStats(
                videoCount = videoCount,
                totalDurationMs = totalDurationMs,
            )

        override suspend fun removeVideoFromPlaylist(
            playlistId: Long,
            url: String,
        ) {
            if (isDemoMode()) return
            val video = playlistDao.getVideoInPlaylist(playlistId, url)
            if (video != null) {
                playlistDao.deleteVideo(video)
                val playlist = playlistDao.getById(playlistId)
                if (playlist != null) {
                    playlistDao.update(playlist.copy(videoCount = (playlist.videoCount - 1).coerceAtLeast(0)))
                }
            }
        }

        private fun buildSection(
            id: String,
            title: String,
            items: List<Card>,
        ): LibrarySection =
            LibrarySection(
                id = id,
                title = title,
                items = items.take(LibraryRepository.SECTION_ITEM_LIMIT),
                totalCount = items.size,
                hasMore = items.size > LibraryRepository.SECTION_ITEM_LIMIT,
            )

        private fun SavedVideoEntity.toVideoCard(): VideoCard =
            VideoCard(
                id = contentUrl,
                title = title,
                thumbnailUrl = thumbnailUrl,
                author = author,
                authorUrl = authorUrl,
                durationMs = durationMs.takeIf { it > 0 },
                viewCount = viewCount.takeIf { it > 0 },
                publishedAt = postedAt.takeIf { it > 0 },
                addedAt = addedAt,
                url = contentUrl,
            )

        private fun HistoryEntity.toVideoCard(): VideoCard =
            VideoCard(
                id = contentUrl,
                title = title,
                thumbnailUrl = thumbnailUrl,
                author = author,
                authorUrl = authorUrl,
                durationMs = totalDurationMs.takeIf { it > 0 },
                viewCount = viewCount.takeIf { it > 0 },
                publishedAt = postedAt.takeIf { it > 0 },
                addedAt = watchedAt,
                url = contentUrl,
            )

        private fun DownloadInfo.toVideoCard(): VideoCard =
            VideoCard(
                id = url,
                title = title,
                thumbnailUrl = thumbnailUrl,
                author = author,
                authorUrl = authorUrl,
                durationMs = durationMs,
                viewCount = null,
                publishedAt = null,
                url = url,
                // In-progress downloads show a live progress bar on the card.
                downloadProgress = if (done) null else progress,
            )

        private fun PlaylistEntity.toPlaylistCard(): PlaylistCard =
            PlaylistCard(
                id = id.toString(),
                title = name,
                thumbnailUrl = thumbnailUrl,
                videoCount = videoCount,
                author = null,
                url = "playlist:$id",
            )
    }
