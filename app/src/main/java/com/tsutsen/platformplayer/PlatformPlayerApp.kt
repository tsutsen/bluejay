package com.tsutsen.platformplayer

import com.tsutsen.platformplayer.di.SettingsRepositoryEntryPoint
import com.tsutsen.platformplayer.di.SettingsRepositoryImpl
import com.tsutsen.platformplayer.di.WatchLaterCleanupWatcher

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.core.content.edit
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.google.android.material.color.DynamicColors
import com.tsutsen.platformplayer.core.data.repository.PlayerRepository
import com.tsutsen.platformplayer.core.database.dao.NotificationDao
import com.tsutsen.platformplayer.states.StateApp
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import javax.inject.Inject

private const val TAG = "BluejayTheme"

/**
 * Hilt-enabled Application class for Bluejay.
 * Initializes DynamicColors for Material You support on Android 13+.
 * Applies theme mode (light/dark/auto) from user preferences.
 */
@HiltAndroidApp
class PlatformPlayerApp : Application(), ImageLoaderFactory {
    // Coil 2.x: implementing ImageLoaderFactory makes context.imageLoader()
    // return this — cap the caches up front (largeHeap=true makes the
    // defaults huge): 48MB memory / 128MB disk bounds image memory usage.
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .memoryCache { MemoryCache.Builder(this).maxSizeBytes(48 * 1024 * 1024).build() }
            .diskCache { DiskCache.Builder().directory(File(cacheDir, "image_cache")).maxSizeBytes(128 * 1024 * 1024).build() }
            .build()
    init {
        // The Hilt-generated subclass injects the @Inject fields (the
        // PlayerRepository graph, which includes SettingsRepository) BEFORE
        // the onCreate() body runs. Settings persistence needs the context at
        // that moment, so establish it as early as possible. (An Application
        // IS its own application context; `applicationContext` is still null
        // during construction, so store `this` directly.)
        context = this
    }

    @Inject
    lateinit var playerRepository: PlayerRepository

    /** Eagerly starts the Watch Later auto-cleanup collector (Settings > Content > Library). */
    @Inject
    lateinit var watchLaterCleanupWatcher: WatchLaterCleanupWatcher

    @Inject
    lateinit var notificationDao: NotificationDao

    /** Accessor for components that cannot use Hilt (e.g. plain broadcast receivers). */
    fun playerRepository(): PlayerRepository = playerRepository

    /** Accessor for non-Hilt components (e.g. WorkManager workers). */
    fun notificationDao(): NotificationDao = notificationDao

    companion object {
        /** Process-wide context, set in [onCreate]; used by [Settings] persistence. */
        var context: Context? = null
            private set

        /** Apply theme mode from the single config ([Settings] singleton). */
        fun applyThemeMode() {
            val nightMode =
                when (SettingsRepositoryImpl.instance.preferences.value.appearance.themeMode.name) {
                    "LIGHT" -> AppCompatDelegate.MODE_NIGHT_NO
                    "DARK" -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }

    override fun onCreate() {
        Log.d(TAG, "PlatformPlayerApp.onCreate() starting")

        // Hilt injects the singleton graph inside super.onCreate() — before
        // any Activity onCreate runs. Some singletons (the casting
        // repository) can reach FragmentedStorage during construction, so
        // file storage must exist BEFORE the injection, not after.
        // MainActivity's mainAppStarting() force-initializes it later
        // exactly as before.
        StateApp.instance.setGlobalContext(applicationContext)
        StateApp.instance.initializeFiles()
        // Gives the shared brightness/volume layer a Context, so controller
        // shortcuts (which have no Activity at hand) write real system levels.
        com.tsutsen.platformplayer.feature.player.impl.SystemControls.init(applicationContext)

        super.onCreate()

        SettingsRepositoryImpl.bind(
            dagger.hilt.EntryPoints.get(this, SettingsRepositoryEntryPoint::class.java)
                .settingsRepository() as SettingsRepositoryImpl,
        )

        applyThemeMode()

        if (SettingsRepositoryImpl.instance.preferences.value.appearance.dynamicColor) {
            Log.d(TAG, "DynamicColors.applyToActivitiesIfAvailable(this)")
            DynamicColors.applyToActivitiesIfAvailable(this)
        }

        Log.d(TAG, "PlatformPlayerApp.onCreate() complete")
    }
}
