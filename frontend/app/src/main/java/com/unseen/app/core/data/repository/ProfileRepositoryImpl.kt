package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.ProfileDao
import com.unseen.app.core.data.local.entity.ProfileCacheEntity
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ProfileResponseDto
import com.unseen.app.core.data.remote.dto.ProfileUpdateDto
import com.unseen.app.core.domain.model.UserProfile
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.core.session.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val profileDao: ProfileDao,
    private val sessionManager: SessionManager,
    private val json: Json
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile?> =
        profileDao.observeProfile().map { row -> row?.toUserProfile() }

    override val theme: Flow<String?> = sessionManager.theme

    override suspend fun refreshProfile(): Result<Unit> {
        println("[profile] refreshing the profile")
        return try {
            val profile = api.getProfile()
            profileDao.upsert(profile.toEntity())
            // Keep the phone's theme in step with the account, so a restart opens the same way.
            sessionManager.saveTheme(profile.themePreference)
            Result.success(Unit)
        } catch (error: Exception) {
            println("[profile] refresh failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun saveTheme(theme: String): Result<Unit> {
        println("[profile] saving the $theme theme")
        // Saved on the phone first, so the switch answers immediately even on a slow network.
        sessionManager.saveTheme(theme)
        return try {
            val profile = api.updateProfile(ProfileUpdateDto(themePreference = theme))
            profileDao.upsert(profile.toEntity())
            Result.success(Unit)
        } catch (error: Exception) {
            println("[profile] could not save the theme on the server: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    private fun ProfileResponseDto.toEntity() = ProfileCacheEntity(
        id = id,
        displayName = displayName,
        role = role,
        themePreference = themePreference,
        uploadCount = uploadCount,
        savedCount = savedCount
    )

    private fun ProfileCacheEntity.toUserProfile() = UserProfile(
        id = id,
        displayName = displayName,
        role = UserRole.fromApi(role),
        themePreference = themePreference,
        uploadCount = uploadCount,
        savedCount = savedCount
    )
}
