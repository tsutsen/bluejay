package com.tsutsen.platformplayer.core.model

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0,
    val durationMs: Long = 0,
    val volume: Float = 1.0f,
    val brightness: Float = 1.0f,
    val playbackSpeed: Float = 1.0f,
    val isFullscreen: Boolean = false,
    val isMinimized: Boolean = false,
    val currentVideo: ContentItem? = null,
    val queue: List<ContentItem> = emptyList(),
    val selectedIndex: Int = 0,
    val error: String? = null,
    /** Plugin that produced [error] (when it's a plugin-side block), for a 'Go to plugin settings' action. */
    val errorPluginId: String? = null,
    val isLoading: Boolean = false,
    /**
     * True from the moment a new source starts loading until ExoPlayer renders
     * its first frame. Unlike [isLoading] (which also covers mid-play
     * rebuffering), this marks the "new video" window, during which the
     * surface still displays the previous video's last frame.
     */
    val isSourceLoading: Boolean = false,
    val isCompleted: Boolean = false,
    val comments: List<CommentItem> = emptyList(),
    /** Recommended videos for the current video, fetched by PlayerRepository.play(). */
    val recommendations: List<Card> = emptyList(),
    /** Chapter list for the current video, fetched by PlayerRepository.play(). */
    val chapters: List<VideoChapter> = emptyList(),
    /** Available video track heights in pixels, descending (e.g. [2160, 1080, 720]). */
    val videoQualities: List<Int> = emptyList(),
    /** Available subtitle track language codes, in manifest order. */
    val subtitleLanguages: List<String> = emptyList(),
    /** UI label of the selected quality ("Auto" or "NNNp"). */
    val selectedQuality: String = TrackSelectionValues.AUTO,
    /** UI label of the selected subtitle ("Auto", "Off" or a language code). */
    val selectedSubtitle: String = TrackSelectionValues.OFF,
    /** Audio tracks of the current media, in manifest order (empty when none). */
    val audioTracks: List<AudioTrackInfo> = emptyList(),
    /**
     * Label of the audio track the engine is currently playing (empty when
     * nothing is selected yet).
     */
    val selectedAudioTrack: String = "",
    /** Text of the currently active subtitle cues (empty when none). */
    val subtitleText: String = "",
)

/**
 * Canonical data values used for quality / subtitle selection state.
 *
 * These strings are persisted and compared as data (defaults, track
 * selection, toggle checks) — they are NOT display labels. UI code should
 * compare against these constants and derive the visible label from string
 * resources (e.g. [com.tsutsen.platformplayer.core.ui.R.string.settings_auto]).
 */
object TrackSelectionValues {
    /** "Auto" — let the player pick the best quality / default subtitle. */
    const val AUTO = "Auto"

    /** "Off" — disable subtitles. */
    const val OFF = "Off"

    /**
     * Highest video height "Auto" targets by default. Users can still pick a
     * specific resolution (up to 1080p) in Settings > Playback.
     */
    const val AUTO_MAX_HEIGHT = 720
}
