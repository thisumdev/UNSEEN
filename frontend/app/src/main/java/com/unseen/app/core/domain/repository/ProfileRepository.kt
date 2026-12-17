package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

// The signed-in member's own profile and their theme choice.
interface ProfileRepository {

    fun observeProfile(): Flow<UserProfile?>

    // "light", "dark", or null when nobody has chosen and the system setting decides.
    val theme: Flow<String?>

    suspend fun refreshProfile(): Result<Unit>

    suspend fun saveTheme(theme: String): Result<Unit>

    suspend fun saveDisplayName(displayName: String): Result<Unit>

    // The name and the description together, as the Profile screen edits them.
    suspend fun saveProfileDetails(displayName: String, bio: String): Result<Unit>

    // The picked image as a content:// string, the same way place photos are passed.
    suspend fun saveAvatar(photoUri: String): Result<Unit>
}
