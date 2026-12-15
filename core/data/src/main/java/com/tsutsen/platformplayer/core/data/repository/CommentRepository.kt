package com.tsutsen.platformplayer.core.data.repository

import com.tsutsen.platformplayer.core.model.CommentItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for fetching video comments.
 * Implementations in the app module handle engine-specific comment fetching.
 */
interface CommentRepository {
    suspend fun getComments(contentUrl: String): List<CommentItem>
    
    /**
     * Load the next page of comments for the given content URL.
     * Returns new comments to append to the existing list.
     */
    suspend fun loadMoreComments(contentUrl: String): List<CommentItem>

    /**
     * Replies to one already-loaded comment, streamed page by page so the
     * caller can render them progressively. Emits the accumulated replies
     * after each page arrives; completes empty when the platform does not
     * expose replies or the comment is gone.
     */
    fun getReplies(contentUrl: String, commentId: String): Flow<List<CommentItem>>
}
