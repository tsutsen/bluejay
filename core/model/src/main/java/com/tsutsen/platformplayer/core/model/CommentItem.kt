package com.tsutsen.platformplayer.core.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CommentItem(
    val id: String,
    val author: String,
    val authorThumbnailUrl: String?,
    val text: String,
    val likeCount: Long,
    val replyCount: Int,
    val publishedAtMs: Long?,
    /** Replies loaded on demand ("View N replies"); empty until asked. */
    val replies: List<CommentItem> = emptyList(),
    /** True while more reply pages are still being fetched. */
    val repliesLoading: Boolean = false,
) : Parcelable
