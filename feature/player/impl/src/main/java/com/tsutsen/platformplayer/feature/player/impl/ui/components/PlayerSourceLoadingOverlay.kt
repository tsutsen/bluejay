package com.tsutsen.platformplayer.feature.player.impl

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import com.tsutsen.platformplayer.core.designsystem.icon.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.tsutsen.platformplayer.core.ui.AsyncImage
import kotlin.math.roundToInt

/**
 * Opaque cover for the window between "new video selected" and "first frame
 * rendered".
 *
 * ExoPlayer keeps the previous video's last frame on the surface until the new
 * source produces one, so without a cover the player shows the old frame while
 * every other piece of UI (title, thumbnails, chapters, queue) has already
 * switched. The cover is fully opaque by design — it must hide that frame, not
 * just decorate it — and it only appears for the initial load of a source,
 * never for a mid-play rebuffer (see PlayerState.isSourceLoading).
 *
 * Visual: the incoming video's 16:9 thumbnail (same shape as the feed cards)
 * bounces in the middle of the surface, lit by a halo in the accent color and
 * squashing slightly on each impact.
 */
@Composable
internal fun PlayerSourceLoadingOverlay(
    thumbnailUrl: String?,
    modifier: Modifier = Modifier,
) {
    // Freeze the thumbnail for the whole load. The card's thumbnail is
    // swapped for the (higher-res) details thumbnail mid-load, and following
    // that change made Coil start a second request — the card visibly
    // "reloaded" halfway through the animation. Re-freezes only if the first
    // value was blank and a real one arrives later.
    val thumbnail = remember(thumbnailUrl.isNullOrBlank()) { thumbnailUrl }

    val accent = MaterialTheme.colorScheme.primary

    BoxWithConstraints(modifier = modifier.background(Color.Black)) {
        // Opaque plate + spotlight: the plate hides the stale frame, the
        // spotlight keeps the surface from reading as a dead black rect.
        Box(
            modifier =
                Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        0f to accent.copy(alpha = 0.07f),
                        0.6f to accent.copy(alpha = 0.02f),
                        1f to Color.Transparent,
                    ),
                ),
        )

        val base = minOf(maxWidth, maxHeight)
        // 16:9 like the feed's video cards, sized off the surface height so it
        // scales from the mini player to fullscreen (clamped so it never
        // becomes a speck or a billboard).
        val thumbHeight = (base * 0.26f).coerceIn(40.dp, 150.dp)
        val thumbWidth = thumbHeight * 16f / 9f
        val density = LocalDensity.current
        val bouncePx = with(density) { (thumbHeight * 0.5f).toPx() }

        val transition = rememberInfiniteTransition(label = "sourceLoading")
        val cycle by
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(durationMillis = 1200, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                label = "bounceCycle",
            )
        // 0 = on the ground, 1 = apex.
        val height = bounceCurve(cycle)
        // Squash only near the ground, and briefly.
        val impact = (1f - height).let { it * it * it * it }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Soft accent halo behind the card, dimmer at the apex.
            Box(
                modifier =
                    Modifier
                        .size(thumbWidth * 1.35f)
                        .background(
                            Brush.radialGradient(
                                0f to accent.copy(alpha = 0.22f - 0.11f * height),
                                0.55f to accent.copy(alpha = 0.08f - 0.04f * height),
                                1f to Color.Transparent,
                            ),
                        ),
            )
            Box(
                modifier =
                    Modifier
                        .offset { IntOffset(0, -(bouncePx * height).roundToInt()) }
                        .size(width = thumbWidth, height = thumbHeight)
                        .graphicsLayer {
                            // Anchor the squash to the bottom edge, like a
                            // ball meeting the floor.
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            scaleX = 1f + 0.10f * impact
                            scaleY = 1f - 0.12f * impact
                        }
                        .clip(RoundedCornerShape(thumbHeight * 0.10f))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(
                            width = 1.dp,
                            color = accent.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(thumbHeight * 0.10f),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbnail.isNullOrBlank()) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxSize(0.35f),
                    )
                } else {
                    AsyncImage(
                        url = thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/**
 * Vertical position of the bouncing card for one animation cycle [t] ∈ [0,1]:
 * a decelerating rise, an accelerating fall, then a small rebound. Returns
 * 0 (ground) .. 1 (apex).
 */
private fun bounceCurve(t: Float): Float =
    when {
        // Rise.
        t < 0.42f -> {
            val x = t / 0.42f
            1f - (1f - x) * (1f - x)
        }

        // Fall.
        t < 0.80f -> {
            val x = (t - 0.42f) / 0.38f
            1f - x * x
        }

        // Rebound: up to 22% of the height and back down.
        t < 0.91f -> {
            val x = (t - 0.80f) / 0.11f
            0.22f * (1f - (1f - x) * (1f - x))
        }

        // Last hop down to rest; the cycle restarts seamlessly.
        else -> {
            val x = (t - 0.91f) / 0.09f
            0.22f * (1f - x * x)
        }
    }
