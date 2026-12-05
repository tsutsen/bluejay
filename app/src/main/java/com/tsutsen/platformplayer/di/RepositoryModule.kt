package com.tsutsen.platformplayer.di

import android.content.Context
import com.tsutsen.platformplayer.core.data.repository.ChannelRepository
import com.tsutsen.platformplayer.core.data.repository.CommentRepository
import com.tsutsen.platformplayer.core.data.repository.ContentExtrasRepository
import com.tsutsen.platformplayer.core.data.repository.LiveChatRepository
import com.tsutsen.platformplayer.core.data.repository.DownloadsRepository
import com.tsutsen.platformplayer.core.data.repository.HomeRepository
import com.tsutsen.platformplayer.core.data.repository.LibraryRepository
import com.tsutsen.platformplayer.core.data.repository.PlaybackQueueRepository
import com.tsutsen.platformplayer.core.data.repository.PlayerRepository
import com.tsutsen.platformplayer.core.data.repository.PlaylistRepository
import com.tsutsen.platformplayer.core.data.repository.SearchRepository
import com.tsutsen.platformplayer.core.data.repository.SettingsRepository
import com.tsutsen.platformplayer.core.data.repository.SubscriptionRepository
import com.tsutsen.platformplayer.core.data.repository.UpdateRepository
import com.tsutsen.platformplayer.core.data.repository.VideoUrlResolver
import com.tsutsen.platformplayer.core.data.di.ApplicationScope
import com.tsutsen.platformplayer.core.data.repository.impl.LibraryRepositoryImpl
import com.tsutsen.platformplayer.core.data.repository.impl.PlaybackQueueRepositoryImpl
import com.tsutsen.platformplayer.core.data.repository.impl.PlayerRepositoryImpl
import com.tsutsen.platformplayer.di.EngineSubscriptionsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindVideoUrlResolver(impl: EngineVideoUrlResolver): VideoUrlResolver

    @Binds
    @Singleton
    abstract fun bindChannelRepository(impl: EngineChannelRepositoryImpl): ChannelRepository

    @Binds
    @Singleton
    abstract fun bindLiveChatRepository(impl: LiveChatRepositoryImpl): LiveChatRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(impl: EnginePlaylistRepositoryImpl): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(impl: EngineCommentRepository): CommentRepository

    @Binds
    @Singleton
    abstract fun bindContentExtrasRepository(impl: EngineContentExtrasRepository): ContentExtrasRepository

    @Binds
    @Singleton
    abstract fun bindDownloadsRepository(impl: EngineDownloadsRepository): DownloadsRepository

    // HomeRepository is now bound by HomeEngineModule (EngineHomeRepositoryImpl)

    @Binds
    @Singleton
    abstract fun bindSearchRepository(impl: EngineSearchRepositoryImpl): SearchRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(impl: LibraryRepositoryImpl): LibraryRepository

    @Binds
    @Singleton
    abstract fun bindPlaybackQueueRepository(
        impl: PlaybackQueueRepositoryImpl
    ): PlaybackQueueRepository

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(impl: EngineSubscriptionsRepositoryImpl): SubscriptionRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(impl: EngineUpdateRepositoryImpl): UpdateRepository
}

@Module
@InstallIn(SingletonComponent::class)
object PlayerRepositoryModule {
    /**
     * Shared app-lifetime scope for repositories: one supervisor for all
     * long-lived (fire-and-forget) repository work. Never cancelled — it
     * lives for the process.
     */
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun provideBackupProvider(
        savedVideoDao: com.tsutsen.platformplayer.core.database.dao.SavedVideoDao,
        historyDao: com.tsutsen.platformplayer.core.database.dao.HistoryDao,
    ): com.tsutsen.platformplayer.feature.settings.impl.BackupProvider =
        com.tsutsen.platformplayer.backup.AppBackupProvider(savedVideoDao, historyDao)

    @Provides
    @Singleton
    fun providePlayerRepository(
        @ApplicationContext context: Context,
        @ApplicationScope appScope: CoroutineScope,
        urlResolver: VideoUrlResolver,
        commentRepository: CommentRepository,
        contentExtrasRepository: ContentExtrasRepository,
        settingsRepository: SettingsRepository,
        historyDao: com.tsutsen.platformplayer.core.database.dao.HistoryDao,
    ): PlayerRepository {
        val impl = PlayerRepositoryImpl(context, appScope)
        impl.setUrlResolver(urlResolver)
        impl.setExtrasRepositories(commentRepository, contentExtrasRepository, settingsRepository)
        impl.setHistoryDao(historyDao)
        return impl
    }
}

@dagger.hilt.EntryPoint
@InstallIn(SingletonComponent::class)
interface SettingsRepositoryEntryPoint {
    fun settingsRepository(): SettingsRepository
}

@dagger.hilt.EntryPoint
@InstallIn(SingletonComponent::class)
interface LibraryRepositoryEntryPoint {
    fun libraryRepository(): LibraryRepository
}
