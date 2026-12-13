package com.unseen.app.core.domain.model

// Who is signed in and what the app may call on their behalf.
data class UserSession(
    val userId: String,
    val displayName: String,
    val role: UserRole,
    val accessToken: String,
    val refreshToken: String
)
