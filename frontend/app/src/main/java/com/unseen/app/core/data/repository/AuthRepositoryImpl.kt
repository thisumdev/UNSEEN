package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.UnseenDatabase
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ErrorResponseDto
import com.unseen.app.core.data.remote.dto.LoginRequestDto
import com.unseen.app.core.data.remote.dto.RegisterRequestDto
import com.unseen.app.core.data.remote.dto.TokenResponseDto
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.model.UserSession
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.session.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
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
        displayName: String
    ): Result<UserSession> {
        println("[auth] registering $email")
        return try {
            val response = api.register(RegisterRequestDto(email, password, displayName))
            Result.success(storeSession(response))
        } catch (error: Exception) {
            println("[auth] register failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error)))
        }
    }

    override suspend fun login(email: String, password: String): Result<UserSession> {
        println("[auth] logging in $email")
        return try {
            val response = api.login(LoginRequestDto(email, password))
            Result.success(storeSession(response))
        } catch (error: Exception) {
            println("[auth] login failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error)))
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

    private suspend fun storeSession(response: TokenResponseDto): UserSession {
        val session = UserSession(
            userId = response.userId,
            displayName = response.displayName,
            role = UserRole.fromApi(response.role),
            accessToken = response.accessToken,
            refreshToken = response.refreshToken
        )
        sessionManager.save(session)
        return session
    }

    // Turns whatever went wrong into one sentence a screen can show.
    private fun readableMessage(error: Exception): String = when (error) {
        is IOException -> "No internet connection. Please try again."
        is HttpException -> backendDetail(error) ?: "Something went wrong. Please try again."
        else -> "Something went wrong. Please try again."
    }

    private fun backendDetail(error: HttpException): String? = try {
        val body = error.response()?.errorBody()?.string()
        if (body.isNullOrBlank()) null else json.decodeFromString<ErrorResponseDto>(body).detail
    } catch (parseError: Exception) {
        // FastAPI's own validation errors put a list in "detail", which does not parse here.
        println("[auth] could not read the error body: $parseError")
        null
    }
}
