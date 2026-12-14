package com.unseen.app.core.data.repository

import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ReportRequestDto
import com.unseen.app.core.domain.model.ReportReason
import com.unseen.app.core.domain.repository.ReportRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val json: Json
) : ReportRepository {

    override suspend fun sendReport(
        placeId: String,
        reason: ReportReason,
        details: String?
    ): Result<Unit> {
        println("[report] reporting $placeId for ${reason.apiName}")
        return try {
            api.createReport(
                ReportRequestDto(
                    placeId = placeId,
                    reason = reason.apiName,
                    // An empty details box is sent as nothing, not as an empty string.
                    details = details?.trim()?.ifBlank { null }
                )
            )
            Result.success(Unit)
        } catch (error: Exception) {
            println("[report] report failed for $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }
}
