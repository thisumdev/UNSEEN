package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the FastAPI schemas in backend/app/schemas/place.py field for field.

@Serializable
data class PlaceRequestDto(
    @SerialName("title") val title: String,
    @SerialName("province") val province: String,
    @SerialName("exact_location") val exactLocation: String,
    @SerialName("category") val category: String,
    @SerialName("description") val description: String
)

@Serializable
data class PlaceResponseDto(
    @SerialName("id") val id: String,
    @SerialName("author_id") val authorId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("title") val title: String,
    @SerialName("province") val province: String,
    @SerialName("exact_location") val exactLocation: String,
    @SerialName("category") val category: String,
    @SerialName("description") val description: String,
    @SerialName("photo_urls") val photoUrls: List<String>,
    @SerialName("like_count") val likeCount: Int,
    @SerialName("comment_count") val commentCount: Int,
    @SerialName("is_liked") val isLiked: Boolean,
    @SerialName("is_saved") val isSaved: Boolean,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)
