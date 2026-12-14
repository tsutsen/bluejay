package com.tsutsen.platformplayer.di

import android.util.Log
import com.tsutsen.platformplayer.api.media.models.comments.IPlatformComment
import com.tsutsen.platformplayer.api.media.models.ratings.IRating
import com.tsutsen.platformplayer.api.media.models.ratings.RatingLikeDislikes
import com.tsutsen.platformplayer.api.media.models.ratings.RatingLikes
import com.tsutsen.platformplayer.core.data.repository.CommentRepository
import com.tsutsen.platformplayer.core.model.CommentItem
import com.tsutsen.platformplayer.states.*
import com.tsutsen.platformplayer.states.StatePlatform
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Engine-based comment repository.
 * Fetches comments from the engine plugin (YouTube, etc.) and maps them to CommentItem.
 */
@Singleton
class EngineCommentRepository @Inject constructor() : CommentRepository {

    private val TAG = "EngineCommentRepository"
    private val commentPagers = mutableMapOf<String, Any>()
    private val fetchedUrls = mutableSetOf<String>()

    /**
     * Platform comment objects of the CURRENT video, keyed by the synthetic
     * [CommentItem.id]. Replies are fetched from these objects (the engine
     * needs the original comment, including its continuation context), so
     * they are kept only while their video is the loaded one.
     */
    private val commentObjects = java.util.concurrent.ConcurrentHashMap<String, IPlatformComment>()
    @Volatile private var commentObjectsUrl: String? = null

    override suspend fun getComments(contentUrl: String): List<CommentItem> {
        return try {
            Log.i(TAG, "========================================")
            Log.i(TAG, "Fetching comments for: $contentUrl")
            Log.i(TAG, "========================================")

            if (commentObjectsUrl != contentUrl) {
                commentObjects.clear()
                commentObjectsUrl = contentUrl
            }
            // Get or create pager
            if (commentPagers[contentUrl] == null) {
                Log.i(TAG, "Getting new pager...")
                val pager = StatePlatform.instance.getComments(contentUrl)
                commentPagers[contentUrl] = pager
            }

            val pager = commentPagers[contentUrl] as com.tsutsen.platformplayer.api.media.structures.IPager<*>
            val comments: List<CommentItem>
            if (contentUrl !in fetchedUrls) {
                fetchedUrls.add(contentUrl)
                // Plugin pagers usually arrive with their first page already
                // loaded (JSPager caches it on construction). Calling
                // nextPage() before reading it skipped the top comments —
                // and made replies come back empty because their only page
                // was skipped the same way.
                var results = pager.getResults()
                if (results.isEmpty() && pager.hasMorePages()) {
                    pager.nextPage()
                    results = pager.getResults()
                }
                Log.i(TAG, "Results size: ${results.size}")
                comments = mapAll(results)
            } else {
                comments = mapAll(pager.getResults())
            }

            Log.i(TAG, "Fetched ${comments.size} comments (${comments.count { it.replyCount > 0 }} with replies)")
            comments
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch comments", e)
            emptyList()
        }
    }

    override suspend fun loadMoreComments(contentUrl: String): List<CommentItem> {
        return try {
            Log.i(TAG, "Loading more comments for: $contentUrl")

            val pager = commentPagers[contentUrl] ?: return emptyList()
            val iPager = pager as com.tsutsen.platformplayer.api.media.structures.IPager<*>
            iPager.nextPage()
            // Pager.getResults() returns only the page that was just
            // fetched, not the accumulated list. Subtracting the previous
            // page size (the old delta logic) dropped the whole page and
            // left "load more" returning nothing after the second page.
            val results = iPager.getResults()

            Log.i(TAG, "More results size: ${results.size}")
            val comments = mapAll(results)
            Log.i(TAG, "Loaded ${comments.size} more comments")
            comments
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load more comments", e)
            emptyList()
        }
    }

    /**
     * The platform has no per-comment id — [IPlatformComment.contextUrl] is
     * the *video* url, so every comment of a video would share one id and
     * any keyed Lazy* list crashes on the second comment. Synthesize unique
     * ids instead (nothing persists them, so a fresh value per mapping is
     * fine).
     */
    private val commentIdCounter = AtomicInteger(0)

    /** Maps one pager page to UI comments, keeping the platform objects. */
    private fun mapAll(results: List<*>): List<CommentItem> {
        val comments = mutableListOf<CommentItem>()
        for (item in results) {
            if (item is IPlatformComment) {
                mapToCommentItem(item)?.let { comments.add(it) }
            }
        }
        return comments
    }

    private fun mapToCommentItem(comment: IPlatformComment): CommentItem? {
        return try {
            val author = comment.author
            val (likeCount, _) = extractLikesDislikes(comment.rating)

            val item =
                CommentItem(
                    id = "${comment.contextUrl}#${commentIdCounter.incrementAndGet()}",
                    author = author?.name ?: "Unknown",
                    authorThumbnailUrl = author?.thumbnail,
                    text = comment.message,
                    likeCount = likeCount ?: 0,
                    replyCount = comment.replyCount ?: 0,
                    publishedAtMs = comment.date?.toInstant()?.toEpochMilli(),
                )
            commentObjects[item.id] = comment
            item
        } catch (e: Exception) {
            Log.e(TAG, "Failed to map comment", e)
            null
        }
    }

    override suspend fun getReplies(contentUrl: String, commentId: String): List<CommentItem> {
        return try {
            val comment = commentObjects[commentId] ?: return emptyList()
            Log.i(
                TAG,
                "Fetching replies for $commentId (continuation=${
                    (comment as? com.tsutsen.platformplayer.api.media.platforms.js.models.JSComment)
                        ?.context?.containsKey("replyContinuation")
                }, count=${comment.replyCount})",
            )
            val pager = StatePlatform.instance.getSubComments(comment)
            // Same initial-page rule as getComments: the returned pager
            // already carries the first reply page. Then walk every
            // continuation page — the plugin returns replies ~10 at a time,
            // so a "23 replies" thread otherwise stopped at 10.
            var results = pager.getResults()
            if (results.isEmpty() && pager.hasMorePages()) {
                pager.nextPage()
                results = pager.getResults()
            }
            val collected = results.filterIsInstance<IPlatformComment>().toMutableList()
            val wanted = comment.replyCount?.takeIf { it > 0 } ?: Int.MAX_VALUE
            while (pager.hasMorePages() && collected.size < wanted && collected.size < MAX_REPLIES) {
                pager.nextPage()
                val page = pager.getResults().filterIsInstance<IPlatformComment>()
                if (page.isEmpty()) break
                collected += page
            }
            val replies = mapAll(collected)
            Log.i(TAG, "Fetched ${replies.size} replies for $commentId (wanted $wanted)")
            replies
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch replies", e)
            emptyList()
        }
    }

    private companion object {
        /** Safety cap for a runaway reply continuation chain. */
        const val MAX_REPLIES = 1_000
    }

    private fun extractLikesDislikes(rating: IRating?): Pair<Long?, Long?> {
        if (rating == null) return Pair(null, null)
        return when (rating) {
            is RatingLikes -> Pair(rating.likes, null)
            is RatingLikeDislikes -> Pair(rating.likes, rating.dislikes)
            else -> Pair(null, null)
        }
    }
}
