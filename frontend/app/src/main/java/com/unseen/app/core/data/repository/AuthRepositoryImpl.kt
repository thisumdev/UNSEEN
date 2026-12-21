package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.UnseenDatabase
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.LoginRequestDto
import com.unseen.app.core.data.remote.dto.RegisterRequestDto
import com.unseen.app.core.data.remote.dto.TokenResponseDto
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.model.UserSession
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.session.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val sessionManager: SessionManager,
    private val database: UnseenDatabase,
    private val json: Json
) : AuthRepository {

    override val session: Flow<UserSession?> = sessionManager.session

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        bio: String?
    ): Result<UserSession> {
        println("[auth] registering $email")
        return try {
            val response = api.register(RegisterRequestDto(email, password, displayName, bio))
            Result.success(storeSession(response))
        } catch (error: Exception) {
            println("[auth] register failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun login(
        email: String,
        password: String,
        keepSignedIn: Boolean
    ): Result<UserSession> {
        println("[auth] logging in $email, keep signed in = $keepSignedIn")
        return try {
            val response = api.login(LoginRequestDto(email, password))
            Result.success(storeSession(response, keepSignedIn))
        } catch (error: Exception) {
            println("[auth] login failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun logout() {
        // The spec requires log out to leave nothing of the old user behind: token, cache and outbox.
        try {
            database.placeDao().clear()
            database.savedDao().clear()
            database.profileDao().clear()
            database.pendingOperationDao().clear()
        } catch (error: Exception) {
            println("[auth] could not clear the local data: $error")
        }
        sessionManager.clear()
        println("[auth] logged out")
    }

    override suspend fun recordActivity() {
        sessionManager.recordActivity()
    }

    override suspend fun endSessionIfInactive(): Boolean {
        val signedIn = sessionManager.session.first() != null
        if (!signedIn || !sessionManager.isInactiveTooLong()) {
            return false
        }
        println("[auth] the session sat idle too long, signing out")
        logout()
        return true
    }

    private suspend fun storeSession(
        response: TokenResponseDto,
        keepSignedIn: Boolean = false
    ): UserSession {
        val session = UserSession(
            userId = response.userId,
            displayName = response.displayName,
            role = UserRole.fromApi(response.role),
            accessToken = response.accessToken,
            refreshToken = response.refreshToken
        )
        sessionManager.save(session, keepSignedIn)
        return session
    }

}
