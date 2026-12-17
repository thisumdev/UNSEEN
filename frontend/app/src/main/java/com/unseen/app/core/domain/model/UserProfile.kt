package com.unseen.app.core.domain.model

// What the Profile screen shows: the member's name, role, theme choice and their two counts.
data class UserProfile(
    val id: String,
    val displayName: String,
    val email: String,
    val role: UserRole,
    val themePreference: String,
    val avatarUrl: String?,
    val bio: String?,
    val createdAt: String?,
    val uploadCount: Int,
    val savedCount: Int
)
