package com.tsutsen.platformplayer.feature.player.impl.ui.overlays

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.tsutsen.platformplayer.core.data.repository.SeekThumbnailFrame
import com.tsutsen.platformplayer.core.data.repository.SeekThumbnailProvider
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Storyboard frame preview for seeks that run without the control bar
 * (the hold-to-seek gesture): the same bubble the timeline slider draws
 * while dragging, anchored to the seek target along the video width.
 *
 * Renders nothing without a thumbnail provider or a known duration.
 */
@Composable
internal fun SeekPreviewOverlay(
    seekMs: Long?,
    durationMs: Long,
    seekThumbnails: StateFlow<SeekThumbnailProvider?>? = null,
    modifier: Modifier = Modifier,
) {
    if (seekMs == null || durationMs <= 0) return

    val emptyThumbnails = remember { MutableStateFlow<SeekThumbnailProvider?>(null) }
    val thumbnailProvider by (seekThumbnails ?: emptyThumbnails).collectAsState()
    var previewFrame by remember { mutableStateOf<SeekThumbnailFrame?>(null) }
    val previewQuantum = thumbnailProvider?.intervalMs?.coerceAtLeast(1L) ?: 1L
    LaunchedEffect(thumbnailProvider, durationMs, seekMs / previewQuantum) {
        val provider = thumbnailProvider
        if (provider == null) {
            previewFrame = null
            return@LaunchedEffect
        }
        previewFrame =
            withContext(Dispatchers.IO) {
                runCatching { provider.thumbnailFor(seekMs) }.getOrNull()
            }
    }
    val sheetBitmap = rememberSheetBitmap(previewFrame?.sheetUrl)
    val frame = previewFrame ?: return
    val sheet = sheetBitmap ?: return

    BoxWithConstraints(modifier = modifier) {
        val fraction = (seekMs.toFloat() / durationMs).coerceIn(0f, 1f)
        val previewWidth = 108.dp
        val previewHeight = (previewWidth * frame.height / frame.width.coerceAtLeast(1))
        val bubbleOffsetX =
            (maxWidth * fraction - previewWidth / 2).coerceIn(0.dp, maxWidth - previewWidth)
        val bubbleOffsetY = -previewHeight - 14.dp
        // Same tokens as the timeline bubble: container = sm, image =
        // container minus the padding; background = secondary.
        val bubbleRadius = BluejayTokens().radius.sm
        val imageRadius = (bubbleRadius - Tokens.SpaceXs).coerceAtLeast(0.dp)
        Column(
            modifier =
                Modifier
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(androidx.compose.ui.unit.Constraints())
                        layout(0, 0) {
                            placeable.placeRelative(
                                bubbleOffsetX.roundToPx(),
                                bubbleOffsetY.roundToPx(),
                            )
                        }
                    }
                    .background(
                        MaterialTheme.colorScheme.secondary,
                        RoundedCornerShape(bubbleRadius),
                    )
                    .padding(Tokens.SpaceXs),
        ) {
            Canvas(
                modifier =
                    Modifier
                        .size(previewWidth, previewHeight)
                        .clip(RoundedCornerShape(imageRadius)),
            ) {
                drawImage(
                    image = sheet,
                    srcOffset = IntOffset(frame.x, frame.y),
                    srcSize = IntSize(frame.width, frame.height),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                )
            }
        }
    }
}
