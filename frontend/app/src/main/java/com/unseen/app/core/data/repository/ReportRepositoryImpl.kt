package com.unseen.app.core.data.repository

import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ReportRequestDto
import com.unseen.app.core.data.sync.Outbox
import com.unseen.app.core.data.sync.PendingOperationType
import com.unseen.app.core.domain.model.ReportReason
import com.unseen.app.core.domain.repository.ReportRepository
import com.unseen.app.core.session.ConnectivityObserver
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val outbox: Outbox,
    private val connectivityObserver: ConnectivityObserver,
    private val json: Json
) : ReportRepository {

    override suspend fun sendReport(
        placeId: String,
        reason: ReportReason,
        details: String?
    ): Result<Unit> {
        println("[report] reporting $placeId for ${reason.apiName}")

        val body = ReportRequestDto(
            placeId = placeId,
            reason = reason.apiName,
            // An empty details box is sent as nothing, not as an empty string.
            details = details?.trim()?.ifBlank { null }
        )

        // A report made offline is queued, so the member still sees "Report sent" and the
        // moderators get it as soon as the phone is back online.
        if (!connectivityObserver.isOnline()) {
            outbox.add(PendingOperationType.REPORT, json.encodeToString(body))
            return Result.success(Unit)
        }

        return try {
            api.createReport(body)
            Result.success(Unit)
        } catch (error: Exception) {
            println("[report] report failed for $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }
}
