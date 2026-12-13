package com.tsutsen.platformplayer.core.data.repository

import com.tsutsen.platformplayer.core.model.CommentItem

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
     * Replies to one already-loaded comment. Empty when the platform does
     * not expose replies or the comment is gone.
     */
    suspend fun getReplies(contentUrl: String, commentId: String): List<CommentItem>
}
