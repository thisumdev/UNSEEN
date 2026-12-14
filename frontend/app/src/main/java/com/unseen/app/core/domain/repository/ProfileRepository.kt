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
}
