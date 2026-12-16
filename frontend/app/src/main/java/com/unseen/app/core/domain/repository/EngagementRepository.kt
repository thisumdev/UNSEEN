package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.Comment

// Likes and comments. Both need internet for now; the outbox comes with the sync step.
interface EngagementRepository {

    suspend fun toggleLike(placeId: String): Result<Unit>

    suspend fun comments(placeId: String): Result<List<Comment>>

    suspend fun addComment(placeId: String, text: String): Result<Unit>

    suspend fun editComment(placeId: String, commentId: String, text: String): Result<Unit>

    suspend fun deleteComment(placeId: String, commentId: String): Result<Unit>
}
