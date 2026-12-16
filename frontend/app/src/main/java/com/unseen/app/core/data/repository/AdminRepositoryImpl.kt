package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.AdminReportCardDto
import com.unseen.app.core.data.remote.dto.AdminReportRowDto
import com.unseen.app.core.data.remote.dto.AdminUserCardDto
import com.unseen.app.core.data.remote.dto.ResolveRequestDto
import com.unseen.app.core.domain.model.AdminUser
import com.unseen.app.core.domain.model.ReportDecision
import com.unseen.app.core.domain.model.ReportEntry
import com.unseen.app.core.domain.model.ReportedPost
import com.unseen.app.core.domain.model.ReportedPostDetail
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.repository.AdminRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val placeDao: PlaceDao,
    private val json: Json
) : AdminRepository {

    override suspend fun reportedPosts(): Result<List<ReportedPost>> = try {
        val posts = api.getAdminReports().map { it.toReportedPost() }
        println("[admin] ${posts.size} posts in the review queue")
        Result.success(posts)
    } catch (error: Exception) {
        println("[admin] could not load the queue: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun reportedPost(placeId: String): Result<ReportedPostDetail> = try {
        val detail = api.getAdminReport(placeId)
        println("[admin] loaded $placeId with ${detail.reports.size} reports")
        Result.success(
            ReportedPostDetail(
                // The same mappers the member screens use, so the post looks identical here.
                place = detail.place.toEntity().toPlace(),
                reports = detail.reports.map { it.toReportEntry() }
            )
        )
    } catch (error: Exception) {
        println("[admin] could not load $placeId: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun resolveReports(
        placeId: String,
        decision: ReportDecision
    ): Result<Unit> {
        println("[admin] resolving $placeId as $decision")
        return try {
            api.resolveAdminReport(placeId, ResolveRequestDto(decision.name))
            // A removed post must disappear from this phone's feed too, not only from the queue.
            if (decision == ReportDecision.REMOVED) {
                removeFromCache(placeId)
            }
            Result.success(Unit)
        } catch (error: Exception) {
            println("[admin] could not resolve $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun users(): Result<List<AdminUser>> = try {
        val users = api.getAdminUsers().map { it.toAdminUser() }
        println("[admin] ${users.size} users loaded")
        Result.success(users)
    } catch (error: Exception) {
        println("[admin] could not load the users: ${error.javaClass.simpleName}")
        Result.failure(Exception(readableMessage(error, json)))
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        println("[admin] deleting user $userId")
        return try {
            api.deleteAdminUser(userId)
            Result.success(Unit)
        } catch (error: Exception) {
            println("[admin] could not delete user $userId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    private suspend fun removeFromCache(placeId: String) {
        try {
            placeDao.deleteById(placeId)
        } catch (error: Exception) {
            // The server has already deleted it, so a failed cache write is not worth an error.
            println("[admin] could not drop $placeId from the cache: $error")
        }
    }

    private fun AdminReportCardDto.toReportedPost() = ReportedPost(
        placeId = placeId,
        title = title,
        coverPhoto = coverPhoto,
        authorName = authorName,
        reportCount = reportCount,
        reasons = reasons,
        lastReportedAt = lastReportedAt
    )

    private fun AdminReportRowDto.toReportEntry() = ReportEntry(
        id = id,
        reason = reason,
        details = details,
        reporterName = reporterName,
        createdAt = createdAt
    )

    private fun AdminUserCardDto.toAdminUser() = AdminUser(
        id = id,
        displayName = displayName,
        email = email,
        role = UserRole.fromApi(role),
        createdAt = createdAt,
        postCount = postCount,
        reportCount = reportCount
    )
}
