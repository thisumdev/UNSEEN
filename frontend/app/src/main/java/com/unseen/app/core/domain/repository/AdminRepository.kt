package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.AdminUser
import com.unseen.app.core.domain.model.ReportDecision
import com.unseen.app.core.domain.model.ReportedPost
import com.unseen.app.core.domain.model.ReportedPostDetail

// The admin side of the API. Nothing here is cached or queued: the spec makes every admin
// action online-only, so each call either reaches the server or fails with a message.
interface AdminRepository {

    suspend fun reportedPosts(): Result<List<ReportedPost>>

    suspend fun reportedPost(placeId: String): Result<ReportedPostDetail>

    suspend fun resolveReports(placeId: String, decision: ReportDecision): Result<Unit>

    suspend fun users(): Result<List<AdminUser>>

    suspend fun deleteUser(userId: String): Result<Unit>
}
