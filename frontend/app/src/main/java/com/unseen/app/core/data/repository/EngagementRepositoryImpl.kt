package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.CommentRequestDto
import com.unseen.app.core.data.remote.dto.CommentResponseDto
import com.unseen.app.core.data.sync.Outbox
import com.unseen.app.core.data.sync.PendingOperationType
import com.unseen.app.core.domain.model.Comment
import com.unseen.app.core.domain.repository.EngagementRepository
import com.unseen.app.core.session.ConnectivityObserver
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EngagementRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val placeDao: PlaceDao,
    private val outbox: Outbox,
    private val connectivityObserver: ConnectivityObserver,
    private val json: Json
) : EngagementRepository {

    override suspend fun toggleLike(placeId: String): Result<Unit> {
        println("[engagement] toggling the like on $placeId")

        // Offline the heart still fills: Room is changed now and the call is queued for later.
        if (!connectivityObserver.isOnline()) {
            return queueLike(placeId)
        }

        return try {
            // The like call answers with the whole updated place, so the cache is written
            // from that answer and every screen showing the place updates itself.
            val updated = api.toggleLike(placeId)
            placeDao.upsertAll(listOf(updated.toEntity()))
            Result.success(Unit)
        } catch (error: Exception) {
            println("[engagement] like failed on $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    // Flips the cached like by hand, marks the place as waiting and puts it in the outbox.
    private suspend fun queueLike(placeId: String): Result<Unit> = try {
        val cached = placeDao.placeById(placeId)
        if (cached == null) {
            Result.failure(Exception("This place is not available offline."))
        } else {
            placeDao.upsertAll(
                listOf(
                    cached.copy(
                        isLiked = !cached.isLiked,
                        likeCount = if (cached.isLiked) {
                            (cached.likeCount - 1).coerceAtLeast(0)
                        } else {
                            cached.likeCount + 1
                        },
                        hasPendingChange = true
                    )
                )
            )
            outbox.add(PendingOperationType.LIKE, placeId)
            Result.success(Unit)
        }
    } catch (error: Exception) {
        println("[engagement] could not queue the like on $placeId: $error")
        Result.failure(Exception("Could not save your like. Please try again."))
    }

    override suspend fun comments(placeId: String): Result<List<Comment>> = try {
        val comments = api.getComments(placeId).map { it.toComment() }
        println("[engagement] loaded ${comments.size} comments for $placeId")
        Result.success(comments)
    } catch (error: Exception) {
        println("[engagement] could not load the comments of $placeId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun addComment(placeId: String, text: String): Result<Unit> = try {
        api.addComment(placeId, CommentRequestDto(text.trim()))
        refreshCommentCount(placeId)
        println("[engagement] comment added to $placeId")
        Result.success(Unit)
    } catch (error: Exception) {
        println("[engagement] could not add a comment to $placeId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun editComment(
        placeId: String,
        commentId: String,
        text: String
    ): Result<Unit> = try {
        api.editComment(placeId, commentId, CommentRequestDto(text.trim()))
        println("[engagement] comment $commentId edited")
        Result.success(Unit)
    } catch (error: Exception) {
        println("[engagement] could not edit comment $commentId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun deleteComment(placeId: String, commentId: String): Result<Unit> = try {
        api.deleteComment(placeId, commentId)
        refreshCommentCount(placeId)
        println("[engagement] comment $commentId deleted")
        Result.success(Unit)
    } catch (error: Exception) {
        println("[engagement] could not delete comment $commentId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    // The comment endpoints answer with the comment, not the place, so the count on the
    // cached place would stay stale without this extra read.
    private suspend fun refreshCommentCount(placeId: String) {
        try {
            placeDao.upsertAll(listOf(api.getPlace(placeId).toEntity()))
        } catch (error: Exception) {
            println("[engagement] could not refresh the comment count of $placeId: $error")
        }
    }

    private fun CommentResponseDto.toComment() = Comment(
        id = id,
        authorId = authorId,
        authorName = authorName,
        text = text,
        createdAt = createdAt
    )
}
