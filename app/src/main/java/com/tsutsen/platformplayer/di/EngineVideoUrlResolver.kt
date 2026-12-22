package com.tsutsen.platformplayer.di
import com.tsutsen.platformplayer.di.SettingsRepositoryImpl

import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.HttpMediaDrmCallback
import androidx.media3.exoplayer.drm.MediaDrmCallback
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.tsutsen.platformplayer.api.media.models.playback.IPlaybackTracker
import com.tsutsen.platformplayer.api.media.models.ratings.RatingLikeDislikes
import com.tsutsen.platformplayer.api.media.models.ratings.RatingLikes
import com.tsutsen.platformplayer.api.media.models.streams.sources.IDashManifestSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IDashManifestWidevineSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IHLSManifestSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioUrlSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioUrlWidevineSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IVideoSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IVideoUrlSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IVideoUrlWidevineSource
import com.tsutsen.platformplayer.api.media.models.streams.sources.IWidevineSource
import com.tsutsen.platformplayer.Settings
import com.tsutsen.platformplayer.api.media.models.contents.IPlatformContentDetails
import com.tsutsen.platformplayer.api.media.models.video.IPlatformVideoDetails
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSAudioUrlSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSAudioUrlWidevineSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSDashManifestRawAudioSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSDashManifestRawSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSDashManifestSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSDashManifestWidevineSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSHLSManifestAudioSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSHLSManifestSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSUMPSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSUnMuxVideoSourceDescriptor
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSVideoSourceDescriptor
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSVideoUrlSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSVideoUrlWidevineSource
import com.tsutsen.platformplayer.api.media.platforms.js.models.sources.JSSource
import com.tsutsen.platformplayer.core.data.datasource.ChunkedHttpDataSource
import com.tsutsen.platformplayer.core.data.datasource.ModifiedStreamRequest
import com.tsutsen.platformplayer.core.data.datasource.ModifierHttpDataSource
import com.tsutsen.platformplayer.core.data.datasource.StreamRequestModifier
import com.tsutsen.platformplayer.core.data.repository.ResolutionResult
import com.tsutsen.platformplayer.core.model.TrackSelectionValues
import com.tsutsen.platformplayer.core.data.repository.SubtitleSource
import com.tsutsen.platformplayer.core.data.repository.VideoAudioTrack
import com.tsutsen.platformplayer.core.data.repository.VideoDetails
import com.tsutsen.platformplayer.core.data.repository.VideoPlaybackTracker
import com.tsutsen.platformplayer.core.data.repository.VideoStreamOption
import com.tsutsen.platformplayer.core.data.repository.VideoUrlResolver
import com.caoccao.javet.values.reference.V8ValueObject
import com.tsutsen.platformplayer.downloads.VideoLocal
import com.tsutsen.platformplayer.getOrThrow
import com.tsutsen.platformplayer.getOrThrowList
import com.tsutsen.platformplayer.getOrDefault
import com.tsutsen.platformplayer.invokeV8
import com.tsutsen.platformplayer.sabr.media3.SabrMediaSource
import com.tsutsen.platformplayer.getSourcePlugin
import com.tsutsen.platformplayer.states.StateDownloads
import com.tsutsen.platformplayer.states.EnabledClientResolver
import com.tsutsen.platformplayer.states.*
import com.tsutsen.platformplayer.states.StatePlatform
import com.tsutsen.platformplayer.states.StatePlugins
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.await
import kotlinx.coroutines.withContext

/**
 * Engine-based video URL resolver.
 * Uses StatePlatform to resolve content URLs to MediaSources via engine plugins.
 * Handles all source types: UMP/Sabr, DASH, HLS, VideoUrl, AudioUrl.
 */
@Singleton
class EngineVideoUrlResolver
    @Inject
    constructor() : VideoUrlResolver {
        private val TAG = "EngineVideoUrlResolver"

        /**
     * Clears the plugins' in-memory attestation (po-token) caches so the next
     * [resolve] mints a fresh token. The YouTube plugin's BotGuard cache never
     * expires in-process ("//TODO: check expiry?"), so after a token is
     * rejected every plain re-resolve returns the same dead token — the
     * source-recovery path calls this first.
     */
    override suspend fun invalidateSourceCache(contentUrl: String) {
        // The platform layer caches content details for 5 minutes — a cached
        // player response re-serves the same (server-rejected) ustreamer
        // config, so drop it for this video before the plugins re-resolve.
        runCatching { StatePlatform.instance.clearContentDetailCache(contentUrl) }
        for (client in StatePlatform.instance.getAvailableClients()) {
            val jsClient = client as? com.tsutsen.platformplayer.api.media.platforms.js.JSClient ?: continue
            try {
                val result = jsClient.getUnderlyingPlugin().executeString(
                    "(function(){" +
                        "try{" +
                        "if (typeof getExistingBotguard !== 'function') return 'no-fn';" +
                        "var bg = getExistingBotguard();" +
                        "if (bg && bg.generatedTokens) { var n = Object.keys(bg.generatedTokens).length; bg.generatedTokens = {}; return 'cleared:' + n; }" +
                        "return 'no-cache';" +
                        "}catch(ex){ return 'err:' + ex; }" +
                        "})()",
                )
                Log.i(TAG, "invalidateSourceCache [$contentUrl] ${client.id}: $result")
            } catch (e: Exception) {
                Log.w(TAG, "invalidateSourceCache failed for ${client.id}", e)
            }
        }
    }

    /**
     * Source-level playback tracker fallback (used when the resolved details
     * carry none). The engine recommends tracking only while logged in; the
     * plugin itself returns null when the user left the activity setting off.
     */
    override suspend fun getPlaybackTracker(contentUrl: String): VideoPlaybackTracker? =
        withContext(Dispatchers.IO) {
            // Incognito mode must never report playback to the platform.
            if (StateApp.instance.privateMode) return@withContext null
            runCatching {
                StatePlatform.instance.getPlaybackTracker(contentUrl)?.let { EnginePlaybackTracker(it) }
            }.onFailure {
                Log.w(TAG, "Failed to create playback tracker for $contentUrl", it)
            }.getOrNull()
        }

    override suspend fun resolve(contentUrl: String, resumePositionMs: Long): ResolutionResult {
            // Downloaded videos play from local files — no network, no engine.
            val local = StateDownloads.instance.getDownloadedVideos().find { it.url == contentUrl }
            if (local != null) {
                Log.i(TAG, "Serving downloaded video from local files: ${local.name}")
                return resolveLocal(local, contentUrl)
            }
            return try {
                Log.i(TAG, "========================================")
                Log.i(TAG, "Resolving content URL via engine: $contentUrl")
                Log.i(TAG, "========================================")
                Log.i(TAG, "StatePlatform.instance is null: ${StatePlatform.instance == null}")

                val details = fetchContentDetailsWithRetry(contentUrl)

                if (details == null) {
                    Log.w(TAG, "Engine returned null details for URL: $contentUrl")
                    Log.i(TAG, "========================================")
                    return ResolutionResult(null, null)
                }

                val videoDetails = details as? IPlatformVideoDetails
                if (videoDetails == null) {
                    Log.w(TAG, "Details is not IPlatformVideoDetails: ${details.javaClass.simpleName}")
                    Log.i(TAG, "========================================")
                    return ResolutionResult(null, null)
                }

                Log.i(
                    TAG,
                    "Video details found: title=${videoDetails.name}, author=${videoDetails.author?.name}, description length=${videoDetails.description.length}",
                )

                // Map IPlatformVideoDetails to lightweight VideoDetails for the data layer
                val mappedDetails = mapToVideoDetails(videoDetails, contentUrl)

                // Playback tracking ("Provide Youtube Activity"): the details
                // object can carry a tracker factory with the player data
                // already attached, so grab it while the object is alive.
                // Null when tracking is off/not logged in; the player then
                // asks the source layer instead.
                val playbackTracker =
                    runCatching { videoDetails.getPlaybackTracker() }
                        .onFailure { Log.w(TAG, "Failed to create playback tracker from details", it) }
                        .getOrNull()
                        ?.let { EnginePlaybackTracker(it) }

                // Storyboard scrub previews, when the plugin exposes a
                // provider on the details object (YouTube v367+); falls back
                // to a direct innertube storyboard fetch for plugins that
                // predate the provider (signed v366). The fallback is pure
                // HTTP: run it concurrently with source resolution so the
                // preview never delays playback start. The plugin-provided
                // path stays on this thread (V8 calls are not concurrent).
                val seekThumbnailsFromPlugin = extractSeekThumbnails(details)
                val storyboardScope =
                    kotlinx.coroutines.CoroutineScope(
                        kotlinx.coroutines.SupervisorJob() + Dispatchers.IO,
                    )
                val storyboardDeferred =
                    if (seekThumbnailsFromPlugin == null) {
                        storyboardScope.async { YouTubeStoryboardProvider.fetch(contentUrl) }
                    } else {
                        null
                    }
                Log.i(
                    TAG,
                    "Mapped details: title=${mappedDetails.title}, authorName=${mappedDetails.authorName}, thumbnail=${mappedDetails.thumbnailUrl}",
                )

                Log.i(TAG, "Engine details type: ${details.javaClass.simpleName}")

                // Create HTTP data source factory
                val httpDataSourceFactory =
                    DefaultHttpDataSource
                        .Factory()
                        .setUserAgent("Bluejay/1.0")
                        .setAllowCrossProtocolRedirects(true)

                // Try to resolve video source
                val videoMediaSource = resolveVideoSource(videoDetails, httpDataSourceFactory, contentUrl)

                // Only awaited after the source is ready: the two ran in parallel.
                val seekThumbnails = seekThumbnailsFromPlugin ?: storyboardDeferred?.await()

                if (videoMediaSource != null) {
                    Log.i(TAG, "Resolved video MediaSource: ${videoMediaSource.javaClass.simpleName}")
                    Log.i(TAG, "========================================")
                    return ResolutionResult(videoMediaSource, mappedDetails, seekThumbnails, playbackTracker)
                }

                // Fallback: no MediaSource but we still have the video details
                Log.w(TAG, "No video MediaSource found, returning details only")
                Log.i(TAG, "========================================")
                ResolutionResult(null, mappedDetails, seekThumbnails, playbackTracker)
            } catch (e: com.tsutsen.platformplayer.engine.exceptions.PluginException) {
                // Plugin-side block (e.g. content gate): surface it so the player
                // can show the warning with a "Go to plugin settings" action.
                throw com.tsutsen.platformplayer.core.model.PluginScriptException((e.config as? com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig)?.id ?: e.config.name, e.message ?: "Plugin error")
            } catch (e: Exception) {
                Log.e(TAG, "========================================")
                Log.e(TAG, "Failed to resolve URL via engine: $contentUrl", e)
                Log.e(TAG, "========================================")
                ResolutionResult(null, null)
            }
        }

        /**
         * Content details with one retry for transient plugin failures.
         *
         * YouTube intermittently answers the player request with 403 (the
         * plugin surfaces it as "Could not retrieve playerdata"); the same
         * request succeeds on the next attempt. Retry once with the cached
         * attestation (po-token) state cleared so the plugin mints fresh
         * tokens, mirroring what a manual retry does.
         */
        private suspend fun fetchContentDetailsWithRetry(contentUrl: String): IPlatformContentDetails {
            try {
                return StatePlatform.instance.getContentDetails(contentUrl).await()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientPluginFailure(e)) throw e
                Log.w(TAG, "Transient failure resolving $contentUrl, retrying once", e)
                invalidateSourceCache(contentUrl)
                kotlinx.coroutines.delay(750)
                return StatePlatform.instance.getContentDetails(contentUrl, forceRefetch = true).await()
            }
        }

        /**
         * True for failures that a retry can plausibly fix: YouTube's
         * intermittent 403 on player/next requests, rate limits, and network
         * timeouts. Permanent errors (login required, unavailable video,
         * content gates) are left alone.
         */
        private fun isTransientPluginFailure(e: Throwable): Boolean {
            var current: Throwable? = e
            while (current != null) {
                val message = current.message?.lowercase() ?: ""
                if (message.contains("could not retrieve playerdata") ||
                    message.contains("failed to next") ||
                    message.contains(" 403") ||
                    message.contains("[403]") ||
                    message.contains("429") ||
                    message.contains("timeout") ||
                    message.contains("timed out") ||
                    message.contains("connection reset")
                ) {
                    return true
                }
                current = current.cause
            }
            return false
        }

        /**
         * Build a local MediaSource (+ details) for a downloaded [local] video.
         * Downloads store video and audio as separate files; merge them when
         * both exist, else play whichever is present.
         */
        private fun resolveLocal(
            local: VideoLocal,
            contentUrl: String,
        ): ResolutionResult {
            val factory = FileDataSource.Factory()
            val videoFile = local.videoSource.firstOrNull()?.filePath
            val audioFile = local.audioSource.firstOrNull()?.filePath
            val videoSource =
                videoFile?.let {
                    ProgressiveMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(Uri.fromFile(File(it))))
                }
            val audioSource =
                audioFile?.let {
                    ProgressiveMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(Uri.fromFile(File(it))))
                }
            val mediaSource =
                when {
                    videoSource != null && audioSource != null -> MergingMediaSource(true, videoSource, audioSource)
                    else -> videoSource ?: audioSource
                }
            val author = local.author
            val details =
                VideoDetails(
                    id = local.id.value ?: contentUrl,
                    url = local.url.ifEmpty { contentUrl },
                    title = local.name,
                    authorName = author?.name,
                    authorUrl = author?.url?.takeIf { it.isNotEmpty() },
                    authorThumbnailUrl = author?.thumbnail,
                    authorSubscriberCount = author?.subscribers,
                    thumbnailUrl = local.thumbnails?.getHQThumbnail(),
                    description = local.description,
                    durationMs = if (local.duration > 0) local.duration else null,
                    viewCount = if (local.viewCount > 0) local.viewCount else null,
                    publishedAtMs = local.datetime?.toInstant()?.toEpochMilli(),
                    likeCount = null,
                    dislikeCount = null,
                )
            return if (mediaSource != null) {
                ResolutionResult(mediaSource, details)
            } else {
                Log.w(TAG, "Downloaded video has no local files: ${local.name}")
                ResolutionResult(null, details)
            }
        }

        /**
         * Map IPlatformVideoDetails to lightweight VideoDetails for the data layer.
         */
        private fun mapToVideoDetails(
            details: IPlatformVideoDetails,
            fallbackUrl: String,
        ): VideoDetails {
            val author = details.author
            // Extract likes/dislikes from rating
            val (likeCount, dislikeCount) = extractLikesDislikes(details.rating)
            Log.i(TAG, "Rating: likes=$likeCount, dislikes=$dislikeCount, type=${details.rating?.type}")
            return VideoDetails(
                id = details.id.value ?: details.id.platform,
                url = details.url.ifEmpty { fallbackUrl },
                title = details.name,
                authorName = author?.name,
                authorUrl = author?.url?.takeIf { it.isNotEmpty() },
                authorThumbnailUrl = author?.thumbnail,
                authorSubscriberCount = author?.subscribers,
                thumbnailUrl = details.thumbnails?.getHQThumbnail(),
                description = details.description,
                durationMs = if (details.duration > 0) details.duration else null,
                viewCount = if (details.viewCount > 0) details.viewCount else null,
                publishedAtMs = details.datetime?.toInstant()?.toEpochMilli(),
                likeCount = likeCount,
                dislikeCount = dislikeCount,
                isLive = details.isLive || details.live != null,
                sourceIconUrl = resolveSourceIcon(details.id.pluginId),
                audioTracks = unmuxedAudioTracks(details),
                activeAudioTrack = unmuxedAudioTracks(details).firstOrNull()?.label,
                videoStreamUrl = (details.video as? JSUnMuxVideoSourceDescriptor)
                    ?.let { pickUnmuxedVideoSource(it)?.getVideoUrl() },
                videoStreams = unmuxedVideoStreams(details),
                videoRequestModifier =
                    (details.video as? JSUnMuxVideoSourceDescriptor)
                        ?.let { pickUnmuxedVideoSource(it) }
                        ?.let { source -> modifierOf(source, source.getVideoUrl()) }
                        ?: (details.video as? JSVideoSourceDescriptor)
                            ?.videoSources
                            ?.filterIsInstance<IVideoUrlSource>()
                            ?.firstOrNull()
                            ?.let { source -> modifierOf(source, source.getVideoUrl()) },
                subtitles =
                    details.subtitles.map { source ->
                        SubtitleSource(
                            name = source.name,
                            format = source.format,
                            contentUri = { source.getSubtitlesURI() },
                            // Subtitles are fetched in one request; the URL is
                            // resolved lazily, so it cannot be snapshotted here.
                            requestModifier = null,
                        )
                    },
            )
        }

        /**
         * Audio track list for unmuxed (separate video + audio) streams —
         * the only way these videos get audio selection: ExoPlayer sees a
         * single merged track, so the options come from the descriptor's
         * audio sources. One entry per (language, original) group, keeping
         * the group's highest-bitrate source; original first.
         */
        private fun unmuxedAudioTracks(details: IPlatformVideoDetails): List<VideoAudioTrack> {
            val descriptor = details.video as? JSUnMuxVideoSourceDescriptor ?: return emptyList()
            val sources = orderedUnmuxedAudioSources(descriptor.audioSources)
            return sources
                .groupBy { Pair(it.language, it.original) }
                .values
                .mapNotNull { group -> group.maxByOrNull { it.bitrate } }
                .mapIndexed { index, source ->
                    VideoAudioTrack(
                        id = "unmuxed-$index",
                        label = unmuxedAudioLabel(source),
                        language = source.language.takeIf {
                            it.isNotBlank() &&
                                !it.equals("Unknown", true) &&
                                !it.equals("und", true)
                        },
                        url = source.getAudioUrl(),
                        original = source.original,
                        requestModifier = modifierOf(source, source.getAudioUrl()),
                    )
                }
        }

        /**
         * The video source [resolveUnmuxedVideoSource] actually loads: the
         * one closest to the configured default resolution. "Auto" targets
         * [TrackSelectionValues.AUTO_MAX_HEIGHT] (720p) rather than the
         * plugin's first/best source: unmuxed streams have no ABR to correct
         * a bad initial pick, and a 4K/VP9 source on a mobile link rebuffers
         * forever. An explicit resolution in Settings overrides it.
         * Distance ties go to the lower height (never silently exceed the
         * default), then original dubs, then bitrate.
         */
        private fun pickUnmuxedVideoSource(video: JSUnMuxVideoSourceDescriptor): IVideoUrlSource? {
            val sources =
                video.videoSources
                    .filterIsInstance<IVideoUrlSource>()
                    .filter { it.height > 0 && it.getVideoUrl().isNotBlank() }
            if (sources.isEmpty()) return null
            val defaultHeight =
                SettingsRepositoryImpl.instance.preferences.value.defaultVideoResolution.removeSuffix("p").toIntOrNull()
            val targetHeight = defaultHeight ?: TrackSelectionValues.AUTO_MAX_HEIGHT
            return sources.minWith(
                compareBy<IVideoUrlSource> { kotlin.math.abs(it.height - targetHeight) }
                    .thenBy { it.height }
                    .thenByDescending { it.original }
                    .thenByDescending { it.bitrate },
            )
        }

        /**
         * Resolutions for an unmuxed stream: one entry per distinct height
         * (original sources first, then highest bitrate), highest first.
         */
        private fun unmuxedVideoStreams(details: IPlatformVideoDetails): List<VideoStreamOption> {
            val descriptor = details.video as? JSUnMuxVideoSourceDescriptor ?: return emptyList()
            return descriptor.videoSources
                .filterIsInstance<IVideoUrlSource>()
                .filter { it.height > 0 && it.getVideoUrl().isNotBlank() }
                .groupBy { it.height }
                .values
                .mapNotNull { sources ->
                    sources
                        .sortedWith(
                            compareByDescending<IVideoSource> { it.original }
                                .thenByDescending { it.bitrate },
                        )
                        .first()
                        .let {
                            VideoStreamOption(
                                it.height,
                                it.width,
                                it.getVideoUrl(),
                                requestModifier = modifierOf(it, it.getVideoUrl()),
                            )
                        }
                }
                .sortedByDescending { it.height }
        }

        private fun orderedUnmuxedAudioSources(
            sources: Array<IAudioSource>,
        ): List<IAudioUrlSource> =
            sources
                .filterIsInstance<IAudioUrlSource>()
                .sortedWith(
                    compareByDescending<IAudioSource> { it.original }
                        .thenByDescending { it.bitrate },
                )

        private fun unmuxedAudioLabel(source: IAudioSource): String =
            source.name.replace(" [Normalized]", "").ifBlank {
                source.language.ifBlank { "Audio" }
            }

        /**
         * Source badge for the channel row: the plugin's stored icon, only
         * when more than one source is enabled (single-source makes the
         * badge pointless).
         */
        /**
         * Storyboard scrub previews: the plugin (YouTube v367+) attaches a
         * getSeekThumbnailProvider() to the details object returning
         * { resolutionMs, getThumbnail(timeMs) -> { url, frames: [{time,x,y,w,h}] } }
         * — sprite sheets on i.ytimg.com signed with a sigh parameter. Wrapped
         * here as a [SeekThumbnailProvider]: each call re-invokes the V8
         * function inside the plugin's busy lock (pure math over the parsed
         * spec — no network on that path; sheets are fetched by the UI layer).
         */
        private fun extractSeekThumbnails(details: com.tsutsen.platformplayer.api.media.models.contents.IPlatformContent): com.tsutsen.platformplayer.core.data.repository.SeekThumbnailProvider? =
            runCatching {
                val jsDetails = details as? com.tsutsen.platformplayer.api.media.platforms.js.models.JSVideoDetails
                    ?: return@runCatching null
                val content = jsDetails.getUnderlyingObject() ?: return@runCatching null
                val config = jsDetails.sourceConfig
                val plugin = content.getSourcePlugin() ?: return@runCatching null
                plugin.busy {
                    if (!content.has("getSeekThumbnailProvider")) return@busy null
                    val providerObj =
                        content.invokeV8<com.caoccao.javet.values.reference.V8ValueObject>("getSeekThumbnailProvider")
                            ?: return@busy null
                    val resolutionMs =
                        providerObj.getOrDefault<Long>(config, "resolutionMs", "SeekThumbnailProvider", 0L) ?: 0L
                    if (resolutionMs <= 0) return@busy null

                    object : com.tsutsen.platformplayer.core.data.repository.SeekThumbnailProvider {
                        override val intervalMs: Long = resolutionMs

                        override suspend fun thumbnailFor(timeMs: Long): com.tsutsen.platformplayer.core.data.repository.SeekThumbnailFrame? =
                            runCatching {
                                plugin.busy {
                                    val thumb =
                                        providerObj.invokeV8<com.caoccao.javet.values.reference.V8ValueObject>(
                                            "getThumbnail",
                                            timeMs,
                                        ) ?: return@busy null
                                    val url = thumb.getOrThrow<String>(config, "url", "SeekThumbnailProvider")
                                    val frames =
                                        thumb.getOrThrowList<com.caoccao.javet.values.reference.V8ValueObject>(
                                            config,
                                            "frames",
                                            "SeekThumbnailProvider",
                                        )
                                    // The last frame whose time is not past the
                                    // requested position (frames are ordered).
                                    val frame =
                                        frames.lastOrNull { f ->
                                            (f.getOrDefault<Long>(config, "time", "SeekThumbnailProvider", -1L)
                                                ?: -1L) <= timeMs
                                        } ?: frames.firstOrNull()
                                        ?: return@busy null
                                    com.tsutsen.platformplayer.core.data.repository.SeekThumbnailFrame(
                                        sheetUrl = url,
                                        x = frame.getOrThrow<Int>(config, "x", "SeekThumbnailProvider"),
                                        y = frame.getOrThrow<Int>(config, "y", "SeekThumbnailProvider"),
                                        width = frame.getOrThrow<Int>(config, "w", "SeekThumbnailProvider"),
                                        height = frame.getOrThrow<Int>(config, "h", "SeekThumbnailProvider"),
                                        timeMs = timeMs,
                                    )
                                }
                            }.getOrNull()
                    }
                }
            }.onFailure { Log.w(TAG, "Failed to extract seek thumbnails", it) }.getOrNull()

        private fun resolveSourceIcon(pluginId: String?): String? {
            if (pluginId.isNullOrEmpty()) return null
            if (!EnabledClientResolver.isMultiSourceEnabled()) return null
            return StatePlugins.instance.getPluginIconUriOrNull(pluginId)
        }

        /**
         * Extract likes and dislikes from IRating.
         */
        private fun extractLikesDislikes(rating: com.tsutsen.platformplayer.api.media.models.ratings.IRating?): Pair<Long?, Long?> {
            if (rating == null) return Pair(null, null)
            return when (rating) {
                is RatingLikes -> Pair(rating.likes, null)
                is RatingLikeDislikes -> Pair(rating.likes, rating.dislikes)
                else -> Pair(null, null)
            }
        }

        private fun resolveVideoSource(
            videoDetails: IPlatformVideoDetails,
            httpDataSourceFactory: DefaultHttpDataSource.Factory,
            contentUrl: String,
        ): MediaSource? {
            // Priority 1: Live stream
            val live = videoDetails.live
            if (live != null) {
                Log.i(TAG, "Using live stream source")
                return createMediaSourceFromSource(live, httpDataSourceFactory, contentUrl)
            }

            // Priority 2: DASH manifest
            val dash = videoDetails.dash
            if (dash != null) {
                Log.i(TAG, "Using DASH manifest source")
                return createMediaSourceFromSource(dash, httpDataSourceFactory, contentUrl)
            }

            // Priority 3: HLS manifest
            val hls = videoDetails.hls
            if (hls != null) {
                Log.i(TAG, "Using HLS manifest source")
                return createMediaSourceFromSource(hls, httpDataSourceFactory, contentUrl)
            }

            // Priority 4: Muxed video source descriptor
            val video = videoDetails.video
            if (video is JSVideoSourceDescriptor) {
                Log.i(TAG, "Using muxed video source descriptor")
                return resolveMuxedVideoSource(video, httpDataSourceFactory, contentUrl)
            }

            // Priority 5: Unmuxed video source descriptor (separate video + audio)
            if (video is JSUnMuxVideoSourceDescriptor) {
                Log.i(TAG, "Using unmuxed video source descriptor")
                return resolveUnmuxedVideoSource(video, httpDataSourceFactory, contentUrl)
            }

            Log.w(TAG, "No suitable video source found")
            return null
        }

        private fun resolveMuxedVideoSource(
            video: JSVideoSourceDescriptor,
            httpDataSourceFactory: DefaultHttpDataSource.Factory,
            contentUrl: String,
        ): MediaSource? {
            val sources = video.videoSources
            if (sources.isEmpty()) {
                Log.w(TAG, "No video sources in muxed descriptor")
                return null
            }

            // Try each source until we find one that works
            for (source in sources) {
                Log.i(TAG, "Trying source: ${source.javaClass.simpleName}")
                val mediaSource = createMediaSourceFromSource(source, httpDataSourceFactory, contentUrl)
                if (mediaSource != null) {
                    Log.i(TAG, "Successfully created MediaSource from: ${source.javaClass.simpleName}")
                    return mediaSource
                }
            }

            Log.w(TAG, "Failed to create MediaSource from any muxed source")
            return null
        }

        private fun resolveUnmuxedVideoSource(
            video: JSUnMuxVideoSourceDescriptor,
            httpDataSourceFactory: DefaultHttpDataSource.Factory,
            contentUrl: String,
        ): MediaSource? {
            val videoSources = video.videoSources
            val audioSources = video.audioSources

            Log.i(TAG, "Unmuxed: ${videoSources.size} video sources, ${audioSources.size} audio sources")

            // Load the source closest to the configured default resolution —
            // for unmuxed streams the loaded file IS the quality (no ABR to
            // correct the initial pick later), so this must honor the setting.
            val defaultResolution = SettingsRepositoryImpl.instance.preferences.value.defaultVideoResolution
            val videoMediaSource =
                pickUnmuxedVideoSource(video)?.let { chosen ->
                    Log.i(TAG, "Unmuxed: loading ${chosen.height}p source (default: $defaultResolution)")
                    createMediaSourceFromSource(chosen, httpDataSourceFactory, contentUrl)
                } ?: run {
                    // Fallback: any source that builds.
                    videoSources.firstNotNullOfOrNull { videoSource ->
                        Log.i(TAG, "Trying video source: ${videoSource.javaClass.simpleName}")
                        createMediaSourceFromSource(videoSource, httpDataSourceFactory, contentUrl)
                    }
                }

            if (videoMediaSource == null) {
                Log.w(TAG, "Failed to create MediaSource from any unmuxed video source")
                return null
            }

            // Try to merge video + audio, but fall back to video-only if audio
            // fails. Original (non-dubbed) audio first, then bitrate: mirrors
            // the resolver's initial pick so the UI highlights the right chip.
            val audioMediaSource =
                orderedUnmuxedAudioSources(audioSources).firstNotNullOfOrNull { audioSource ->
                    Log.i(TAG, "Trying audio source: ${audioSource.javaClass.simpleName}")
                    try {
                        val source = createMediaSourceFromSource(audioSource, httpDataSourceFactory)
                        if (source != null) {
                            Log.i(TAG, "Successfully created audio MediaSource: ${audioSource.javaClass.simpleName}")
                            source
                        } else {
                            Log.w(TAG, "Failed to create audio MediaSource from: ${audioSource.javaClass.simpleName}")
                            null
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error creating audio MediaSource", e)
                        null
                    }
                }

            if (audioMediaSource != null) {
                Log.i(TAG, "Merging video + audio MediaSources for unmuxed playback")
                // Use adjustPeriodTimeOffsets to handle timing mismatches between video and audio
                return MergingMediaSource(
                    true, // adjustPeriodTimeOffsets
                    videoMediaSource,
                    audioMediaSource,
                )
            }

            Log.w(TAG, "No audio source resolved, falling back to video-only playback (silent)")
            return videoMediaSource
        }

        /**
         * DataSource factory for one plugin source: wraps the base HTTP
         * factory with the source's request modifier when it has one.
         * Without this, YouTube's VisionOS streams were fetched with a
         * generic User-Agent and without the rotating `rn` parameter the
         * plugin's modifier adds — the CDN answered 403 while the plugin's
         * own playback verification (which does use the modifier) passed.
         */
        private fun httpDataSourceFactoryFor(
            source: Any?,
            base: DefaultHttpDataSource.Factory,
        ): DataSource.Factory {
            // Only progressive video/audio sources: their requests all use
            // the same URL, so one snapshot applies to every chunk. DASH/HLS
            // would need a per-request rewrite of every segment URL.
            val url = sourceUrl(source) ?: return base
            if (source !is IVideoUrlSource && source !is IAudioUrlSource) return base
            val modifier = modifierOf(source, url) ?: return base
            return ModifierHttpDataSource.Factory(base, modifier)
        }

        /** URL of a source that a request modifier can be sampled with. */
        private fun sourceUrl(source: Any?): String? =
            when (source) {
                is IVideoUrlSource -> source.getVideoUrl()
                is IAudioUrlSource -> source.getAudioUrl()
                is IDashManifestSource -> source.url
                is IHLSManifestSource -> source.url
                is JSDashManifestRawSource -> source.url
                is JSHLSManifestSource -> source.url
                else -> null
            }

        /**
         * Adapts a plugin [JSSource.getRequestModifier] to the core type.
         *
         * The plugin's modifier is evaluated **once here**, on the resolve
         * coroutine — never from ExoPlayer's loader threads. Calling V8 from
         * a media thread while the plugin is busy wedged the busy lock
         * (plugin `setTimeout` callbacks waiting for the same lock) and
         * crashed the process after the 65 s watchdog. The YouTube VisionOS
         * modifier only adds a query parameter / User-Agent, so a snapshot
         * is valid for the whole playback session.
         */
        private fun modifierOf(
            source: Any?,
            url: String,
        ): StreamRequestModifier? {
            val jsSource = source as? JSSource ?: return null
            if (!jsSource.hasRequestModifier) return null
            val modifier = runCatching { jsSource.getRequestModifier() }.getOrNull() ?: return null
            val request =
                runCatching { modifier.modifyRequest(url, emptyMap()) }.getOrNull()
                    ?: return null
            val snapshot = ModifiedStreamRequest(request.url ?: url, request.headers)
            return StreamRequestModifier { _, _ -> snapshot }
        }

        private fun createMediaSourceFromSource(
            source: com.tsutsen.platformplayer.api.media.models.streams.sources.IVideoSource,
            httpDataSourceFactory: DefaultHttpDataSource.Factory,
            contentUrl: String,
        ): MediaSource? =
            when (source) {
                // Widevine DASH (must precede the plain DASH/URL branches: the
                // Widevine variants also implement IDashManifestSource/IVideoUrlSource)
                is JSDashManifestWidevineSource,
                is IDashManifestWidevineSource,
                -> {
                    Log.i(TAG, "Creating DASH MediaSource (Widevine DRM) for URL: ${source.url}")
                    val drmCallback = buildDrmCallback(source, httpDataSourceFactoryFor(source, httpDataSourceFactory))
                    DashMediaSource
                        .Factory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                        .setDrmSessionManagerProvider { DefaultDrmSessionManager.Builder().setMultiSession(true).build(drmCallback) }
                        .createMediaSource(MediaItem.fromUri(Uri.parse(source.url)))
                }

                // Widevine progressive
                is JSVideoUrlWidevineSource,
                is IVideoUrlWidevineSource,
                -> {
                    val videoUrl = source.getVideoUrl()
                    Log.i(TAG, "Creating Progressive MediaSource (Widevine DRM) for URL: $videoUrl")
                    val drmCallback = buildDrmCallback(source, httpDataSourceFactoryFor(source, httpDataSourceFactory))
                    progressiveMediaSourceFactory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                        .setDrmSessionManagerProvider { DefaultDrmSessionManager.Builder().setMultiSession(true).build(drmCallback) }
                        .createMediaSource(MediaItem.fromUri(Uri.parse(videoUrl)))
                }

                // UMP/Sabr protocol
                is JSUMPSource -> {
                    Log.i(TAG, "Creating SabrMediaSource for UMP source")
                    try {
                        val streamSpec =
                            source.toStreamSpec(
                                httpClientFactory = {
                                    com.tsutsen.platformplayer.api.http
                                        .ManagedHttpClient.shared
                                },
                                ownsClient = false,
                            )

                        val mediaItem = MediaItem.fromUri(contentUrl)
                        val sabrMediaSource =
                            SabrMediaSource
                                .Factory(streamSpec)
                                .setViewport(source.width, source.height)
                                .createMediaSource(mediaItem)

                        Log.i(TAG, "Created SabrMediaSource successfully")
                        sabrMediaSource
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to create SabrMediaSource", e)
                        null
                    }
                }

                // DASH manifest
                is JSDashManifestSource,
                is JSDashManifestRawSource,
                is IDashManifestSource,
                -> {
                    val dashUrl =
                        when (source) {
                            is JSDashManifestSource -> source.url
                            is JSDashManifestRawSource -> source.url
                            is IDashManifestSource -> source.url
                            else -> null
                        }

                    if (dashUrl != null) {
                        Log.i(TAG, "Creating DASH MediaSource for URL: $dashUrl")
                        DashMediaSource
                            .Factory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                            .createMediaSource(MediaItem.fromUri(Uri.parse(dashUrl)))
                    } else {
                        Log.w(TAG, "DASH source has no URL")
                        null
                    }
                }

                // HLS manifest
                is JSHLSManifestSource,
                is IHLSManifestSource,
                -> {
                    val hlsUrl =
                        when (source) {
                            is JSHLSManifestSource -> source.url
                            is IHLSManifestSource -> source.url
                            else -> null
                        }

                    if (hlsUrl != null) {
                        Log.i(TAG, "Creating HLS MediaSource for URL: $hlsUrl")
                        HlsMediaSource
                            .Factory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                            .createMediaSource(MediaItem.fromUri(Uri.parse(hlsUrl)))
                    } else {
                        Log.w(TAG, "HLS source has no URL")
                        null
                    }
                }

                // Direct video URL
                is JSVideoUrlSource,
                is IVideoUrlSource,
                -> {
                    val videoUrl =
                        when (source) {
                            is JSVideoUrlSource -> source.getVideoUrl()
                            is IVideoUrlSource -> source.getVideoUrl()
                            else -> null
                        }

                    if (videoUrl != null) {
                        Log.i(TAG, "Creating Progressive MediaSource for video URL: $videoUrl")
                        progressiveMediaSourceFactory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                            .createMediaSource(MediaItem.fromUri(Uri.parse(videoUrl)))
                    } else {
                        Log.w(TAG, "VideoUrl source has no URL")
                        null
                    }
                }

                else -> {
                    Log.w(TAG, "Unsupported source type: ${source.javaClass.simpleName}")
                    null
                }
            }

        /**
         * Progressive (single-file) streams go through [ChunkedHttpDataSource]:
         * YouTube throttles one long-lived response after a few megabytes,
         * while a fresh connection — even to the same signed URL — runs at
         * full speed. Rotating the connection every 2 MB avoids the stall.
         * DASH/HLS manifests are left alone (they are short or segmented).
         */
        private fun progressiveMediaSourceFactory(
            httpDataSourceFactory: DataSource.Factory,
        ): ProgressiveMediaSource.Factory =
            ProgressiveMediaSource.Factory(ChunkedHttpDataSource.Factory(httpDataSourceFactory))

        private fun buildDrmCallback(
            source: IWidevineSource,
            httpDataSourceFactory: DataSource.Factory,
        ): MediaDrmCallback {
            val base = HttpMediaDrmCallback(source.licenseUri, httpDataSourceFactory)
            return if (source.hasLicenseRequestExecutor) {
                PluginMediaDrmCallback(base, source.getLicenseRequestExecutor()!!, source.licenseUri)
            } else {
                base
            }
        }

        private fun createMediaSourceFromSource(
            source: com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioSource,
            httpDataSourceFactory: DefaultHttpDataSource.Factory,
        ): MediaSource? =
            when (source) {
                // Widevine audio (must precede the plain audio branches)
                is JSAudioUrlWidevineSource,
                is IAudioUrlWidevineSource,
                -> {
                    val audioUrl = source.getAudioUrl()
                    Log.i(TAG, "Creating Progressive MediaSource (Widevine DRM) for audio URL: $audioUrl")
                    val drmCallback = buildDrmCallback(source, httpDataSourceFactoryFor(source, httpDataSourceFactory))
                    progressiveMediaSourceFactory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                        .setDrmSessionManagerProvider { DefaultDrmSessionManager.Builder().setMultiSession(true).build(drmCallback) }
                        .createMediaSource(MediaItem.fromUri(Uri.parse(audioUrl)))
                }

                // Audio URL source
                is JSAudioUrlSource,
                is com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioUrlSource,
                -> {
                    val audioUrl =
                        when (source) {
                            is JSAudioUrlSource -> source.getAudioUrl()
                            is com.tsutsen.platformplayer.api.media.models.streams.sources.IAudioUrlSource -> source.getAudioUrl()
                            else -> null
                        }

                    if (audioUrl != null) {
                        Log.i(TAG, "Creating Progressive MediaSource for audio URL: $audioUrl")
                        progressiveMediaSourceFactory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                            .createMediaSource(MediaItem.fromUri(Uri.parse(audioUrl)))
                    } else {
                        Log.w(TAG, "AudioUrl source has no URL")
                        null
                    }
                }

                // HLS audio
                is JSHLSManifestAudioSource,
                is com.tsutsen.platformplayer.api.media.models.streams.sources.IHLSManifestAudioSource,
                -> {
                    val hlsUrl =
                        when (source) {
                            is JSHLSManifestAudioSource -> source.url
                            is com.tsutsen.platformplayer.api.media.models.streams.sources.IHLSManifestAudioSource -> source.url
                            else -> null
                        }

                    if (hlsUrl != null) {
                        Log.i(TAG, "Creating HLS MediaSource for audio URL: $hlsUrl")
                        HlsMediaSource
                            .Factory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                            .createMediaSource(MediaItem.fromUri(Uri.parse(hlsUrl)))
                    } else {
                        Log.w(TAG, "HLS audio source has no URL")
                        null
                    }
                }

                // DASH audio
                is JSDashManifestRawAudioSource -> {
                    Log.i(TAG, "Creating DASH MediaSource for audio: ${source.url}")
                    DashMediaSource
                        .Factory(httpDataSourceFactoryFor(source, httpDataSourceFactory))
                        .createMediaSource(MediaItem.fromUri(Uri.parse(source.url)))
                }

                else -> {
                    Log.w(TAG, "Unsupported audio source type: ${source.javaClass.simpleName}")
                    null
                }
            }

        /** Adapts the engine's blocking playback tracker to the data-layer port. */
        private class EnginePlaybackTracker(
            private val tracker: IPlaybackTracker,
        ) : VideoPlaybackTracker {
            override val nextRequestMs: Int get() = tracker.nextRequest

            override fun shouldUpdate(): Boolean = tracker.shouldUpdate()

            override fun onInit(seconds: Double) = tracker.onInit(seconds)

            override fun onProgress(seconds: Double, isPlaying: Boolean) = tracker.onProgress(seconds, isPlaying)

            override fun onConcluded() = tracker.onConcluded()
        }

        private companion object
    }
