package com.tsutsen.platformplayer.feature.player.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.tsutsen.platformplayer.core.designsystem.icon.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tsutsen.platformplayer.core.ui.R
import com.tsutsen.platformplayer.core.designsystem.component.LinkifiedText
import com.tsutsen.platformplayer.core.model.CommentItem
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.ui.AsyncImage

/**
 * Comment card for the main (front) player's comments list. Styled to match
 * the secondary-screen [CommentCardView]: a surfaceContainer card, an image
 * avatar, and the like label pinned to the right (no reply button).
 */
@Composable
internal fun CommentCard(
    username: String,
    timeAgo: String,
    text: String,
    likeCount: Int,
    authorThumbnailUrl: String? = null,
    modifier: Modifier = Modifier,
    /** Platform-reported reply count; 0 hides the affordance. */
    replyCount: Int = 0,
    /** Loaded replies ("View N replies" was tapped). */
    replies: List<CommentItem> = emptyList(),
    /** True while reply pages are still arriving. */
    repliesLoading: Boolean = false,
    onShowReplies: (() -> Unit)? = null,
    onTimestampClick: ((Long) -> Unit)? = null,
    onLinkClick: ((String) -> Unit)? = null,
) {
    // Replies can be collapsed again after being expanded; the state lives
    // per comment (the host list keys by comment id).
    var repliesExpanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BluejayTokens().radius.md),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar: author thumbnail, or initials on a tinted circle.
                Box(
                    modifier =
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    if (authorThumbnailUrl != null) {
                        AsyncImage(
                            url = authorThumbnailUrl,
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Text(
                            text = username.first().toString().uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = username,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = timeAgo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Timestamps/links become clickable when the host provides handlers.
            if (onTimestampClick != null || onLinkClick != null) {
                LinkifiedText(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    onTimestampClick = onTimestampClick ?: {},
                    onLinkClick = onLinkClick ?: {},
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Like count and the reply toggle share one row (same height,
            // same text style) — likes on the left, replies on the right.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = stringResource(R.string.video_like),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatViewCount(likeCount.toLong()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val toggleText =
                    when {
                        repliesExpanded -> stringResource(R.string.player_hide_replies)
                        replyCount > 0 ->
                            pluralStringResource(R.plurals.player_view_replies, replyCount, replyCount)
                        else -> null
                    }
                if (toggleText != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    RepliesToggle(
                        text = toggleText,
                        onClick = {
                            if (repliesExpanded) {
                                repliesExpanded = false
                            } else {
                                repliesExpanded = true
                                if (replies.isEmpty()) onShowReplies?.invoke()
                            }
                        },
                    )
                }
            }

            AnimatedVisibility(
                // Expand as soon as the toggle is tapped; the contents load
                // progressively (loading row first, then one page at a time).
                visible = repliesExpanded,
                enter =
                    expandVertically(animationSpec = tween(durationMillis = 220)) +
                        fadeIn(animationSpec = tween(durationMillis = 140)),
                exit =
                    shrinkVertically(animationSpec = tween(durationMillis = 180)) +
                        fadeOut(animationSpec = tween(durationMillis = 100)),
            ) {
                Column(
                    modifier = Modifier.padding(top = 6.dp).animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (replies.isNotEmpty()) {
                        replies.forEach { reply ->
                            CommentReplyRow(
                                reply = reply,
                                onTimestampClick = onTimestampClick,
                                onLinkClick = onLinkClick,
                            )
                        }
                        if (repliesLoading) {
                            RepliesLoadingRow()
                        }
                    } else if (repliesLoading) {
                        RepliesLoadingRow()
                    }
                }
            }
        }
    }
}

/** Small inline spinner shown while reply pages arrive. */
@Composable
private fun RepliesLoadingRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            modifier = Modifier.size(14.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.player_loading_replies),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Compact reply toggle. A Material TextButton has a 48 dp minimum height,
 * which left a lot of empty space under short comments; this is a plain
 * clickable label with a small vertical touch area.
 */
@Composable
private fun RepliesToggle(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

/**
 * One indented reply inside a comment card: smaller avatar, author/time on
 * one row, then the text and its like count.
 */
@Composable
private fun CommentReplyRow(
    reply: CommentItem,
    onTimestampClick: ((Long) -> Unit)?,
    onLinkClick: ((String) -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 40.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier =
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (reply.authorThumbnailUrl != null) {
                AsyncImage(
                    url = reply.authorThumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = reply.author.firstOrNull()?.toString()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = reply.author,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatRelativeTime(reply.publishedAtMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            if (onTimestampClick != null || onLinkClick != null) {
                LinkifiedText(
                    text = reply.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    onTimestampClick = onTimestampClick ?: {},
                    onLinkClick = onLinkClick ?: {},
                )
            } else {
                Text(
                    text = reply.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (reply.likeCount > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = stringResource(R.string.video_like),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = formatViewCount(reply.likeCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
