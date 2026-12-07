package com.tsutsen.platformplayer.feature.player.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tsutsen.platformplayer.core.ui.AsyncImage
import com.tsutsen.platformplayer.core.data.repository.impl.DemoPlayback
import com.tsutsen.platformplayer.core.ui.AsyncImage
import com.tsutsen.platformplayer.core.ui.R
import com.tsutsen.platformplayer.core.data.repository.impl.DemoPlayback
import com.tsutsen.platformplayer.core.data.repository.PlaybackEngine
import com.tsutsen.platformplayer.core.designsystem.theme.SurfaceKeys
import com.tsutsen.platformplayer.core.designsystem.theme.surfaceColor
import com.tsutsen.platformplayer.core.designsystem.theme.surfaceTexture
import com.tsutsen.platformplayer.core.model.VideoCard
import com.tsutsen.platformplayer.feature.player.impl.gesture.GestureConfigs
import com.tsutsen.platformplayer.feature.player.impl.gesture.GesturePipeline
import com.tsutsen.platformplayer.feature.player.impl.gesture.PlayerGestureSystem
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

/**
 * Unified player content composable. Delegates to GestureLayer, ControlsLayer, and
 * DetailsPanel.
 *
 * The [PlayerVideoSurface] never leaves composition across mode changes — it is positioned
 * and sized via frame-level `offset/width/height` lambdas that read
 * [PlayerSurface.videoLayout] (see the recomposition contract on [PlayerSurface]).
 *
 * **This composable body must only read surface state that flips rarely** (via
 * `derivedStateOf` booleans or layout-level measurements like [PlayerSurface.containerSize]).
 * Per-frame values (video rect, alphas) flow through modifier lambdas, so the heavy
 * subtrees (details list, comments, live chat) never recompose on animation frames.
 */
@Composable
fun PlayerContent(
    playbackEngine: PlaybackEngine,
    state: PlayerUiState.Loaded,
    positionMs: StateFlow<Long>,
    seekThumbnails: kotlinx.coroutines.flow.StateFlow<com.tsutsen.platformplayer.core.data.repository.SeekThumbnailProvider?>? = null,
    surface: PlayerSurface,
    isLandscape: Boolean,
    controlsVisible: Boolean,
    scrollState: LazyListState,
    nestedScrollConnection: NestedScrollConnection,
    gestureConfigs: com.tsutsen.platformplayer.feature.player.impl.gesture.GestureConfigs,
    gesturePipeline: GesturePipeline,
    isScrubbing: Boolean,
    onMiniOffsetChanged: (x: Float, y: Float) -> Unit,
    onTap: () -> Unit,
    onOptions: () -> Unit,
    onChapters: () -> Unit,
    expandedDescription: Boolean,
    onToggleDescription: () -> Unit,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onRecommendedClick: (VideoCard) -> Unit,
    gridColumns: Int,
    onLoadMoreComments: () -> Unit,
    onLoadMoreRecommendations: () -> Unit = {},
    onChannelClick: (String) -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onMore: () -> Unit,
    isSubscribedChannel: Boolean = false,
    onSubscribe: () -> Unit = {},
    onTimestampClick: (Long) -> Unit = {},
    onLinkClick: (String) -> Unit = {},
    isLoading: Boolean,
    badgeState: com.tsutsen.platformplayer.feature.player.impl.GestureBadgeState,
    onBadgeSessionEnded: () -> Unit = {},
    scrubPositionMs: Long,
    seekPreviewMs: Long? = null,
    subtitlesOn: Boolean,
    onSubtitleToggle: () -> Unit,
    onMinimize: () -> Unit,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onClose: () -> Unit,
    isLive: Boolean = false,
    liveChat: com.tsutsen.platformplayer.core.model.LiveChatUiState? = null,
    loopMode: Int,
    onLoopMode: () -> Unit,
    onWatchLater: () -> Unit,
    isWatchLater: Boolean = false,
    onQueue: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onScrubFinished: () -> Unit = {},
    onFullscreenToggle: () -> Unit,
    onDetailsOverdragStart: () -> Unit = {},
    onDetailsOverdrag: (overdragPx: Float) -> Unit = {},
    onDetailsOverdragEnd: (overdragPx: Float, velocityPxPerMs: Float) -> Unit = { _, _ -> },
) {
    val density = LocalDensity.current

    // ==================== Shared video modifier ====================
    // Per-frame values are read INSIDE the lambdas: the framework re-runs them
    // when the underlying surface state changes, without recomposing anything.
    // (computeVideoLayout is a small pure function; calling it once per lambda
    // per frame is negligible.)
    val videoModifier =
        remember(surface, isLandscape, density) {
            Modifier
                .offset {
                    val layout = surface.videoLayout(isLandscape, density)
                    IntOffset(
                        x = layout.offsetX.toInt(),
                        y = layout.offsetY.toInt(),
                    )
                }.layout { measurable, constraints ->
                    // Frame-safe sizing: snapshot reads here trigger re-LAYOUT,
                    // never recomposition.
                    val layout = surface.videoLayout(isLandscape, density)
                    val placeable =
                        measurable.measure(
                            Constraints(layout.widthPx.roundToInt(), layout.widthPx.roundToInt(), layout.heightPx.roundToInt(), layout.heightPx.roundToInt()),
                        )
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }.graphicsLayer {
                    shape =
                        androidx.compose.foundation.shape
                            .RoundedCornerShape(surface.videoLayout(isLandscape, density).cornerRadius)
                    clip = true
                }
        }

    // Rarely-flipping composition gates: derivedStateOf re-computes when its
    // inputs change but only recomposes when the derived boolean flips — never
    // per animation frame.
    val showSubtitles by remember(surface) {
        derivedStateOf { surface.morphProgress.value < MINI_SETTLED_THRESHOLD }
    }
    // Shared with PlayerControls, which measures the live bottom bar height
    // (the bar unmounts when hidden, but the last measured height stays).
    val bottomBarHeightPx = remember { mutableIntStateOf(0) }
    // Pinch-to-zoom scale (default gesture, non-configurable) and pan offset
    // in screen px (0f = centered). Reset on mode change below.
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var zoomPanX by remember { mutableFloatStateOf(0f) }
    var zoomPanY by remember { mutableFloatStateOf(0f) }
    // Keep the pan inside the zoomed content: the scaled video extends
    // (zoomScale - 1) * size / 2 past the fitted rect on each side.
    fun clampZoomPan() {
        val layout = surface.videoLayout(isLandscape, density)
        val maxX = (zoomScale - 1f) * layout.widthPx / 2f
        val maxY = (zoomScale - 1f) * layout.heightPx / 2f
        zoomPanX = zoomPanX.coerceIn(-maxX, maxX)
        zoomPanY = zoomPanY.coerceIn(-maxY, maxY)
    }
    // Subtitles respect the controls: when the bottom bar pops up, the
    // captions slide up above it (and back down with it) on the same 200ms
    // curve the bars use, so text and bar move as one.
    val subtitleShiftPx by animateFloatAsState(
        targetValue = if (controlsVisible) bottomBarHeightPx.value.toFloat() else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "subtitleShift",
    )
    // Computed directly in the body, NOT in a derivedStateOf: `state` is a
    // plain data class (not snapshot-observable), so a derivedStateOf would
    // capture the first `state` instance forever and never see
    // minimize/fullscreen flips — the gesture layer would stay in NORMAL
    // mode forever (no mini-drag, no fullscreen volume/brightness).
    // isCollapsedNow only flips on scroll-collapse/layout changes, so this
    // read costs no per-frame recompositions.
    val overlayMode =
        computePlayerOverlayMode(
            state.isMinimized,
            state.isFullscreen,
            surface.isCollapsedNow(isLandscape),
        )
    // The details panel's first layout is heavy (comments, recommendations,
    // live chat), so its compose/uncompose must land on a STILL frame,
    // never mid-motion. A pure "alpha > threshold" gate mounted partway
    // through the floating->normal morph and unmounted partway through the
    // fullscreen morph — a visible frame-drop / pop. Use hysteresis instead:
    // - not composed: compose only when visible AND the morph/fullscreen
    //   axes are at rest, so the heavy first mount lands after the motion
    //   settles (the 300 ms fade-in below covers its appearance);
    // - composed: stay composed while visible OR while the axes are moving,
    //   so the panel fades smoothly (no pop) and the unmount lands on the
    //   still frame at rest, not mid-motion at fsP/mP ~0.4.
    val detailsComposed = remember(surface) { mutableStateOf(false) }
    val detailsVisible by remember(surface, isLandscape) {
        derivedStateOf {
            val visible = surface.detailsAlphaNow(isLandscape) > 0.01f
            val moving = surface.isAnyAxisMoving()
            if (detailsComposed.value) visible || moving else visible && !moving
        }
    }
    LaunchedEffect(detailsVisible) { detailsComposed.value = detailsVisible }
    // Reset the pinch zoom whenever the player changes mode.
    LaunchedEffect(state.isFullscreen, state.isMinimized) {
        zoomScale = 1f
        zoomPanX = 0f
        zoomPanY = 0f
    }
    // Time-based fade-IN: the p-based alpha window (0.1-0.4) is traversed in
    // only ~90ms of the 300ms click-to-expand tween, so the details would
    // pop in. Multiply by a settle that runs 0->1 whenever the details
    // (re)appear. The 100ms wait lets the details subtree's first heavy
    // compose/measure frame land while the alpha is still 0, so the fade
    // itself runs on lighter frames. Fade-OUT stays p-based, so drags
    // remain tied to the finger. settle stays 0 while the panel is hidden so
    // a re-compose can never flash a full-alpha frame before the fade starts
    // (that flash was the fullscreen->normal blink).
    val detailsSettle = remember { Animatable(0f) }
    LaunchedEffect(detailsVisible) {
        if (detailsVisible) {
            detailsSettle.snapTo(0f)
            kotlinx.coroutines.delay(100)
            detailsSettle.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        } else {
            detailsSettle.snapTo(0f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ==================== 1. Persistent video surface ====================
        // The black plate behind the floating mini player is the page scrim
        // in PlayerView — it follows the video box through the morph and
        // lands exactly on the mini rect, so no separate scrim is needed
        // here.
        PlayerVideoSurface(
            playbackEngine = playbackEngine,
            modifier =
                videoModifier.graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    // graphicsLayer applies translation AFTER the scale
                    // (around the pivot), so translationX/Y are already in
                    // screen px — set them directly for 1:1 finger tracking.
                    translationX = zoomPanX
                    translationY = zoomPanY
                },
        )

        // Media3's still-image output is lost when the player surface is
        // recreated (PiP entry/exit), which left demo videos black after
        // returning from PiP. A demo "video" is just its thumbnail; draw it
        // on the same video rect so it survives every surface swap.
        val demoThumb =
            state.currentVideo
                ?.takeIf { it.url.startsWith(DemoPlayback.URL_PREFIX) }
                ?.thumbnailUrl
        if (demoThumb != null) {
            AsyncImage(
                url = demoThumb,
                contentDescription = null,
                modifier =
                    videoModifier.graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = zoomPanX
                        translationY = zoomPanY
                    },
            )
        }

        // Demo playback is a Media3 image item: the PiP surface does not
        // repaint it after a surface re-attach (PiP entry/exit), leaving a
        // black frame. Draw the card's artwork directly over the surface so
        // it survives PiP transitions and the normal page never goes black.
        val demoImage =
            state.currentVideo?.takeIf { it.url.startsWith(DemoPlayback.URL_PREFIX) }
        if (demoImage != null) {
            AsyncImage(
                url = demoImage.thumbnailUrl,
                contentDescription = null,
                modifier = videoModifier,
                contentScale = ContentScale.Crop,
            )
        }

        // ==================== 1a. End-of-playback dim ====================
        // When playback ends (no autoplay next / queue drained), dim the
        // frozen surface so it doesn't read as "still playing". Uses the
        // same video-rect modifier as the subtitle overlay, so the scrim
        // follows the surface across morph/fullscreen transitions.
        val endDim = remember { Animatable(0f) }
        LaunchedEffect(state.isCompleted) {
            if (state.isCompleted) {
                // Grace period: an auto-advanced video passes through
                // STATE_ENDED for a beat — don't flash the dim between
                // videos; a real end sits in STATE_ENDED with nothing
                // following.
                kotlinx.coroutines.delay(400)
                endDim.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
            } else {
                endDim.snapTo(0f)
            }
        }
        Box(
            modifier =
                videoModifier.background(
                    Color.Black.copy(alpha = 0.45f * endDim.value),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.player_the_end),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = endDim.value),
            )
        }

        // ==================== 1b. Subtitle overlay ====================
        // Rendered inside the video's offset/size space (clipped with it) so
        // captions follow the surface across morph/fullscreen transitions.
        // Constant font size regardless of surface size - see SubtitleStyle.
        // Hidden in floating (mini) mode: the surface is too small for them.
        if (state.subtitleText.isNotBlank() && showSubtitles) {
            val subtitleTextStyle =
                MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = SubtitleStyle.fontFamily,
                    fontWeight = SubtitleStyle.fontWeight,
                    fontStyle = SubtitleStyle.fontStyle,
                    fontSize = SubtitleStyle.fontSize.sp,
                    lineHeight = SubtitleStyle.lineHeight.sp,
                    textAlign = TextAlign.Center,
                )
            // Crisp glyph outline: a 3x3 ring of offset copies (no spread
            // radius in compose 1.10's Shadow, so fake it the classic way).
            val halfOutlinePx = (SubtitleStyle.outlineWidth / 2f * density.density).roundToInt()
            val outlineOffsets =
                if (halfOutlinePx > 0) {
                    buildList {
                        for (dx in intArrayOf(-halfOutlinePx, 0, halfOutlinePx)) {
                            for (dy in intArrayOf(-halfOutlinePx, 0, halfOutlinePx)) {
                                if (dx != 0 || dy != 0) add(IntOffset(dx, dy))
                            }
                        }
                    }
                } else {
                    emptyList()
                }
            Box(
                modifier = videoModifier,
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier =
                        Modifier
                            .offset { IntOffset(0, -subtitleShiftPx.roundToInt()) }
                            .padding(horizontal = 16.dp)
                            .padding(bottom = SubtitleStyle.bottomPadding)
                            .then(
                                if (SubtitleStyle.backdropEnabled) {
                                    Modifier
                                        .background(
                                            SubtitleStyle.backdropColor,
                                            MaterialTheme.shapes.medium,
                                        ).padding(horizontal = 8.dp)
                                        .padding(vertical = 2.dp)
                                } else {
                                    Modifier
                                },
                            ),
                ) {
                    outlineOffsets.forEach { offset ->
                        Text(
                            text = state.subtitleText,
                            style = subtitleTextStyle,
                            color = SubtitleStyle.outlineColor,
                            maxLines = 4,
                            modifier = Modifier.offset { offset },
                        )
                    }
                    Text(
                        text = state.subtitleText,
                        style = subtitleTextStyle,
                        color = SubtitleStyle.textColor,
                        maxLines = 4,
                    )
                }
            }
        }

        // ==================== 1c. New-source loading cover ====================
        // ExoPlayer keeps the previous video's last frame on the surface until
        // the new source renders its first one — so switching videos used to
        // show the old frame under an already-updated UI. Cover it with the
        // incoming thumbnail. Initial load only: mid-play rebuffering is
        // state.isLoading, not this, and keeps the current frame visible.
        AnimatedVisibility(
            visible = state.isSourceLoading,
            modifier = videoModifier,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(220)),
        ) {
            PlayerSourceLoadingOverlay(
                thumbnailUrl = state.currentVideo?.thumbnailUrl,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // ==================== 2. GestureLayer ====================
        // containerSize only changes on layout changes (rare); isDraggingMiniPlayer
        // only flips on drag start/end — both safe as direct body reads.
        PlayerGestureSystem(
            modifier = Modifier.fillMaxSize(),
            surface = surface,
            overlayMode = overlayMode,
            isLandscape = isLandscape,
            gestureConfigs = gestureConfigs,
            pipeline = gesturePipeline,
            isScrubbing = isScrubbing,
            onTap = onTap,
            // Pinch-to-zoom (default, non-configurable): the gesture system
            // recognises the second pointer inside its own loop and reports
            // an incremental scale per move (1.0 = no change). The video
            // surface carries the resulting scale (graphicsLayer above).
            // This must NOT be a separate detectTransformGestures layer on
            // top: in foundation 1.12.0-beta01 that detector tracks the
            // single-pointer centroid as pan and consumes every move past
            // touch slop, starving all single-finger gestures on the video.
            onPinchScale = { scale ->
                zoomScale = (zoomScale * scale).coerceIn(1f, 3f)
                clampZoomPan()
            },
            // While zoomed in, single-finger drags (and the pinch centroid)
            // pan the zoom window with screen-px deltas; the surface above
            // carries the accumulated (clamped) offset.
            onZoomPan = { dx, dy ->
                zoomPanX += dx
                zoomPanY += dy
                clampZoomPan()
            },
            zoomActive = { zoomScale > 1f },
            // Floating mode
            onOffsetChanged = onMiniOffsetChanged,
            onExpand = onExpand,
            )

        // ==================== 3. Details panel (LazyColumn) ====================
        // Rendered on top of the gesture layer so the LazyColumn can receive scroll
        // events in the area below the video. The panel fades in/out smoothly via alpha
        // during fullscreen exit and morph transitions. Once fully faded (alpha < 0.01),
        // it is removed from composition so the LazyColumn no longer intercepts pointer
        // events, allowing the feed behind the floating mini player to be scrolled.
        //
        // The video height (offset), cascade alpha, and slide are per-frame values —
        // they are read inside modifier lambdas so the LazyColumn subtree below
        // never recomposes while they animate. The nested scroll connection is always
        // attached; it self-gates to NORMAL mode at scroll time (see PlayerView).
        if (detailsVisible) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .offset {
                            // roundToInt to match the video surface's exact
                            // pixel height — floor/round mix left a 1px seam
                            // depending on the fractional height.
                            IntOffset(0, surface.videoLayout(isLandscape, density).heightPx.roundToInt())
                        }
                        .fillMaxHeight()
                        .graphicsLayer {
                            val a =
                                surface.detailsAlphaNow(isLandscape) * detailsSettle.value
                            val ty = surface.detailsTranslateYNow()
                            alpha = a
                            translationY = ty
                            // The details panel is the largest element on
                            // screen (≈3/4 of the screen in portrait, 30% in
                            // landscape). A graphicsLayer is NOT rasterized by
                            // default: while its alpha/translation animate, the
                            // whole details draw list is re-issued every frame
                            // — 3.4× more draw work in portrait, which is what
                            // made portrait morphs drop frames while landscape
                            // survived the identical animation. Rasterize only
                            // mid-animation: the per-frame cost becomes a cheap
                            // bitmap composite; settled (alpha 0/1, no slide)
                            // runs the normal on-screen path with no cache.
                            if (a in 0.01f..0.99f || ty != 0f) {
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                        }
                        .background(surfaceColor(SurfaceKeys.VIDEO_PAGE, MaterialTheme.colorScheme.surface))
                        .surfaceTexture(SurfaceKeys.VIDEO_PAGE)
                        .nestedScroll(nestedScrollConnection),
            ) {
                PlayerDetails(
                    state = state,
                    scrollState = scrollState,
                    expandedDescription = expandedDescription,
                    onToggleDescription = onToggleDescription,
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                    onRecommendedClick = onRecommendedClick,
                    gridColumns = gridColumns,
                    onLoadMoreComments = onLoadMoreComments,
                    onLoadMoreRecommendations = onLoadMoreRecommendations,
                    onChannelClick = onChannelClick,
                    onLike = onLike,
                    onDislike = onDislike,
                    onMore = onMore,
                    isSubscribedChannel = isSubscribedChannel,
                    onSubscribe = onSubscribe,
                    isLive = isLive,
                    liveChat = liveChat,
                    onTimestampClick = onTimestampClick,
                    onLinkClick = onLinkClick,
                    onOverdragStart = onDetailsOverdragStart,
                    onOverdrag = onDetailsOverdrag,
                    onOverdragEnd = onDetailsOverdragEnd,
                )
            }
        }

        // ==================== 4. ControlsLayer ====================
        PlayerControls(
            modifier = Modifier.fillMaxSize(),
            surface = surface,
            isLandscape = isLandscape,
            controlsVisible = controlsVisible,
            badgeState = badgeState,
            onBadgeSessionEnded = onBadgeSessionEnded,
            state = state,
            positionMs = positionMs,
            seekThumbnails = seekThumbnails,
            subtitlesOn = subtitlesOn,
            isScrubbing = isScrubbing,
            scrubPositionMs = scrubPositionMs,
            seekPreviewMs = seekPreviewMs,
            onSubtitleToggle = onSubtitleToggle,
            onPlayPause = onPlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            onChapters = onChapters,
            onFullscreenToggle = onFullscreenToggle,
            onMinimize = onMinimize,
            onClose = onClose,
            onWatchLater = onWatchLater,
            isWatchLater = isWatchLater,
            loopMode = loopMode,
            onLoopMode = onLoopMode,
            onQueue = onQueue,
            onOptions = onOptions,
            onSeek = onSeek,
            onScrubFinished = onScrubFinished,
            bottomBarHeightPx = bottomBarHeightPx,
            )
    }
}
