package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

// Register, login and log out. All of it needs internet and is never queued offline.
interface AuthRepository {

    val session: Flow<UserSession?>

    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        bio: String?
    ): Result<UserSession>

    suspend fun login(email: String, password: String): Result<UserSession>

    suspend fun logout()
}
