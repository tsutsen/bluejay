package com.tsutsen.platformplayer.feature.player.impl

import android.util.Log
import com.tsutsen.platformplayer.core.data.repository.CommentRepository
import com.tsutsen.platformplayer.core.data.repository.PlayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pagination of the player's side content (comments, recommendations) into
 * the shared [PlayerState]. Extracted from [PlayerViewModel]; the ViewModel
 * keeps thin delegating methods.
 */
internal class PlayerSideContentLoader(
    private val playerRepository: PlayerRepository,
    private val commentRepository: CommentRepository,
    private val scope: CoroutineScope,
) {
    fun loadMoreComments(contentUrl: String) {
        scope.launch {
            // Guard: a faster switch to a new video supersedes this request.
            if (playerRepository.playerState.value.currentVideo
                    ?.url != contentUrl
            ) {
                return@launch
            }
            try {
                val moreComments =
                    withContext(Dispatchers.IO) {
                        commentRepository.loadMoreComments(contentUrl)
                    }

                if (moreComments.isNotEmpty()) {
                    val current = playerRepository.playerState.value
                    playerRepository.setVideoExtras(
                        current.comments + moreComments,
                        current.recommendations,
                    )
                }
            } catch (e: Exception) {
                Log.e("PlayerViewModel", "Failed to load more comments", e)
            }
        }
    }

    /**
     * "View N replies": mark the thread as loading immediately (so the card
     * expands with a spinner before the network answers), then collect the
     * repository's per-page flow and append each page as it arrives.
     */
    fun loadReplies(contentUrl: String, commentId: String) {
        val current = playerRepository.playerState.value
        if (current.currentVideo?.url != contentUrl) return
        val target = current.comments.firstOrNull { it.id == commentId } ?: return
        if (target.replies.isNotEmpty() || target.repliesLoading) return

        // Synchronous so the very next frame shows the expanded loading row.
        playerRepository.setVideoExtras(
            current.comments.map {
                if (it.id == commentId) it.copy(repliesLoading = true) else it
            },
            current.recommendations,
        )

        scope.launch {
            try {
                commentRepository.getReplies(contentUrl, commentId).collect { replies ->
                    val latest = playerRepository.playerState.value
                    if (latest.currentVideo?.url != contentUrl) return@collect
                    playerRepository.setVideoExtras(
                        latest.comments.map { comment ->
                            if (comment.id == commentId) {
                                comment.copy(replies = replies, repliesLoading = true)
                            } else {
                                comment
                            }
                        },
                        latest.recommendations,
                    )
                }
            } catch (e: Exception) {
                Log.e("PlayerViewModel", "Failed to load replies", e)
            } finally {
                // Flow finished (or failed): keep whatever pages arrived and
                // clear the loading flag.
                val latest = playerRepository.playerState.value
                if (latest.currentVideo?.url == contentUrl) {
                    playerRepository.setVideoExtras(
                        latest.comments.map { comment ->
                            if (comment.id == commentId) {
                                comment.copy(repliesLoading = false)
                            } else {
                                comment
                            }
                        },
                        latest.recommendations,
                    )
                }
            }
        }
    }

    /** Recommendations tab: fetch the next page and append it to the shared list. */
    fun loadMoreRecommendations(contentUrl: String) {
        scope.launch {
            // Guard: a faster switch to a new video supersedes this request.
            if (playerRepository.playerState.value.currentVideo
                    ?.url != contentUrl
            ) {
                return@launch
            }
            try {
                withContext(Dispatchers.IO) {
                    playerRepository.loadMoreRecommendations(contentUrl)
                }
            } catch (e: Exception) {
                Log.e("PlayerViewModel", "Failed to load more recommendations", e)
            }
        }
    }
}
