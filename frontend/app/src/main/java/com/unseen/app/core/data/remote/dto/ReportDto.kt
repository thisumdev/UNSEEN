package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the FastAPI schemas in backend/app/schemas/report.py field for field.

@Serializable
data class ReportRequestDto(
    @SerialName("place_id") val placeId: String,
    @SerialName("reason") val reason: String,
    @SerialName("details") val details: String? = null
)

@Serializable
data class ReportResponseDto(
    @SerialName("id") val id: String,
    @SerialName("place_id") val placeId: String,
    @SerialName("reason") val reason: String,
    @SerialName("details") val details: String? = null,
    @SerialName("status") val status: String,
    @SerialName("created_at") val createdAt: String
)
