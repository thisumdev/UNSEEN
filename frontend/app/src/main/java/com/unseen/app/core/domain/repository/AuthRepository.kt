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

    suspend fun login(
        email: String,
        password: String,
        keepSignedIn: Boolean = false
    ): Result<UserSession>

    suspend fun logout()

    /** Notes that the app was just in use, so the inactivity clock starts again from now. */
    suspend fun recordActivity()

    /** Logs a stale session out and reports it, so the app can show the Session Expired screen. */
    suspend fun endSessionIfInactive(): Boolean
}
