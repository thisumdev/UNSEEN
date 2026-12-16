package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the FastAPI schemas in backend/app/schemas/admin.py field for field.

@Serializable
data class AdminReportCardDto(
    @SerialName("place_id") val placeId: String,
    @SerialName("title") val title: String,
    @SerialName("cover_photo") val coverPhoto: String? = null,
    @SerialName("author_name") val authorName: String,
    @SerialName("report_count") val reportCount: Int,
    @SerialName("reasons") val reasons: List<String>,
    @SerialName("last_reported_at") val lastReportedAt: String
)

@Serializable
data class AdminReportRowDto(
    @SerialName("id") val id: String,
    @SerialName("reason") val reason: String,
    @SerialName("details") val details: String? = null,
    @SerialName("reporter_name") val reporterName: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class AdminReportDetailDto(
    @SerialName("place") val place: PlaceResponseDto,
    @SerialName("reports") val reports: List<AdminReportRowDto>
)

// The backend accepts only "REMOVED" or "DISMISSED" here.
@Serializable
data class ResolveRequestDto(
    @SerialName("action") val action: String
)

@Serializable
data class AdminUserCardDto(
    @SerialName("id") val id: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("post_count") val postCount: Int,
    @SerialName("report_count") val reportCount: Int
)
