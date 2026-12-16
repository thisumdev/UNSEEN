package com.unseen.app.core.domain.model

// One row in User Management. reportCount is how many reports exist against this member's posts.
data class AdminUser(
    val id: String,
    val displayName: String,
    val email: String,
    val role: UserRole,
    val createdAt: String,
    val postCount: Int,
    val reportCount: Int
)
