package com.unseen.app.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the FastAPI schemas in backend/app/schemas/user.py field for field.

@Serializable
data class ProfileResponseDto(
    @SerialName("id") val id: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("theme_preference") val themePreference: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("bio") val bio: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("upload_count") val uploadCount: Int,
    @SerialName("saved_count") val savedCount: Int
)

// Both fields are optional on the backend: Settings sends only the theme.
@Serializable
data class ProfileUpdateDto(
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("theme_preference") val themePreference: String? = null,
    @SerialName("bio") val bio: String? = null
)
