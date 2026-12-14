package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.ReportReason

// Reporting a post. The backend refuses a report on your own post and a second open report.
interface ReportRepository {

    suspend fun sendReport(placeId: String, reason: ReportReason, details: String?): Result<Unit>
}
