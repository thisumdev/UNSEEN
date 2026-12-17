package com.unseen.app.core.data.repository

import android.content.Context
import android.net.Uri
import com.unseen.app.core.data.local.dao.ProfileDao
import com.unseen.app.core.data.local.entity.ProfileCacheEntity
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ProfileResponseDto
import com.unseen.app.core.data.remote.dto.ProfileUpdateDto
import com.unseen.app.core.domain.model.UserProfile
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.core.session.SessionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val profileDao: ProfileDao,
    private val sessionManager: SessionManager,
    private val json: Json,
    @param:ApplicationContext private val context: Context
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

    override suspend fun saveDisplayName(displayName: String): Result<Unit> {
        println("[profile] saving a new display name")
        return try {
            val profile = api.updateProfile(ProfileUpdateDto(displayName = displayName))
            profileDao.upsert(profile.toEntity())
            Result.success(Unit)
        } catch (error: Exception) {
            println("[profile] could not save the name: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun saveProfileDetails(displayName: String, bio: String): Result<Unit> {
        println("[profile] saving the name and description")
        return try {
            val profile = api.updateProfile(
                ProfileUpdateDto(displayName = displayName, bio = bio)
            )
            profileDao.upsert(profile.toEntity())
            Result.success(Unit)
        } catch (error: Exception) {
            println("[profile] could not save the details: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun saveAvatar(photoUri: String): Result<Unit> {
        println("[profile] uploading a profile photo")
        return try {
            val uri = Uri.parse(photoUri)
            val type = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IOException("Could not read the selected photo")

            val extension = type.substringAfter('/', "jpeg")
            val part = MultipartBody.Part.createFormData(
                "file",
                "avatar.$extension",
                bytes.toRequestBody(type.toMediaTypeOrNull())
            )
            val profile = api.setAvatar(part)
            profileDao.upsert(profile.toEntity())
            Result.success(Unit)
        } catch (error: Exception) {
            println("[profile] avatar upload failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    private fun ProfileResponseDto.toEntity() = ProfileCacheEntity(
        id = id,
        displayName = displayName,
        email = email,
        role = role,
        themePreference = themePreference,
        avatarUrl = avatarUrl,
        bio = bio,
        createdAt = createdAt,
        uploadCount = uploadCount,
        savedCount = savedCount
    )

    private fun ProfileCacheEntity.toUserProfile() = UserProfile(
        id = id,
        displayName = displayName,
        email = email,
        role = UserRole.fromApi(role),
        themePreference = themePreference,
        avatarUrl = avatarUrl,
        bio = bio,
        createdAt = createdAt,
        uploadCount = uploadCount,
        savedCount = savedCount
    )
}
