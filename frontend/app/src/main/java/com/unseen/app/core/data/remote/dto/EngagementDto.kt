package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the FastAPI schemas in backend/app/schemas/engagement.py field for field.

@Serializable
data class CommentRequestDto(
    @SerialName("text") val text: String
)

@Serializable
data class CommentResponseDto(
    @SerialName("id") val id: String,
    @SerialName("author_id") val authorId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("text") val text: String,
    @SerialName("created_at") val createdAt: String
)
