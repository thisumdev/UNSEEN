package com.unseen.app.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

// Keeps the signed-in user in DataStore so the app still knows who they are after a restart.
@Singleton
class SessionManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    private val userIdKey = stringPreferencesKey("user_id")
    private val displayNameKey = stringPreferencesKey("display_name")
    private val roleKey = stringPreferencesKey("role")
    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val themeKey = stringPreferencesKey("theme_preference")
    private val keepSignedInKey = booleanPreferencesKey("keep_signed_in")
    private val lastActiveKey = longPreferencesKey("last_active_at")

    // A damaged DataStore file would otherwise throw on every read, so fall back to "nobody signed in".
    private val preferences: Flow<Preferences> = dataStore.data
        .catch { error ->
            println("[session] could not read the session: $error")
            emit(emptyPreferences())
        }

    val session: Flow<UserSession?> = preferences.map { stored ->
        val userId = stored[userIdKey]
        val accessToken = stored[accessTokenKey]
        if (userId.isNullOrBlank() || accessToken.isNullOrBlank()) {
            null
        } else {
            UserSession(
                userId = userId,
                displayName = stored[displayNameKey].orEmpty(),
                role = UserRole.fromApi(stored[roleKey].orEmpty()),
                accessToken = accessToken,
                refreshToken = stored[refreshTokenKey].orEmpty()
            )
        }
    }

    // "light" or "dark"; null means nobody has chosen yet, so the system setting wins.
    val theme: Flow<String?> = preferences.map { stored -> stored[themeKey] }

    suspend fun saveTheme(theme: String) {
        try {
            dataStore.edit { stored -> stored[themeKey] = theme }
            println("[session] theme set to $theme")
        } catch (error: Exception) {
            println("[session] could not save the theme: $error")
        }
    }

    // keepSignedIn comes from the tick box on the login screen: true means the session is kept
    // until the user logs out by hand, false means the six hour inactivity rule applies.
    suspend fun save(session: UserSession, keepSignedIn: Boolean = false) {
        try {
            dataStore.edit { stored ->
                stored[userIdKey] = session.userId
                stored[displayNameKey] = session.displayName
                stored[roleKey] = session.role.name
                stored[accessTokenKey] = session.accessToken
                stored[refreshTokenKey] = session.refreshToken
                stored[keepSignedInKey] = keepSignedIn
                stored[lastActiveKey] = System.currentTimeMillis()
            }
            println("[session] saved session for ${session.userId} as ${session.role}, kept = $keepSignedIn")
        } catch (error: Exception) {
            // Losing the session only means the user has to sign in again, so it must not crash the app.
            println("[session] could not save the session: $error")
        }
    }

    suspend fun clear() {
        try {
            dataStore.edit { stored -> stored.clear() }
            println("[session] session cleared")
        } catch (error: Exception) {
            println("[session] could not clear the session: $error")
        }
    }

    // Stamped every time the app leaves the foreground, so the gap since then is the idle time.
    suspend fun recordActivity() {
        try {
            dataStore.edit { stored -> stored[lastActiveKey] = System.currentTimeMillis() }
        } catch (error: Exception) {
            println("[session] could not record the activity time: $error")
        }
    }

    // True only for a session that was not asked to be kept and has sat unused for over six hours.
    suspend fun isInactiveTooLong(): Boolean = try {
        val stored = preferences.first()
        val keepSignedIn = stored[keepSignedInKey] ?: false
        val lastActive = stored[lastActiveKey] ?: 0L
        val idleFor = System.currentTimeMillis() - lastActive
        val expired = !keepSignedIn && lastActive > 0L && idleFor > INACTIVITY_LIMIT_MILLIS
        println("[session] idle for ${idleFor / 60000} minutes, kept = $keepSignedIn, expired = $expired")
        expired
    } catch (error: Exception) {
        // A read failure must not throw the user out, so treat it as "still valid".
        println("[session] could not check the inactivity: $error")
        false
    }

    // The OkHttp interceptor runs off the main thread and cannot suspend, so it reads the token this way.
    fun accessTokenBlocking(): String? = try {
        runBlocking { preferences.first()[accessTokenKey] }
    } catch (error: Exception) {
        println("[session] could not read the access token: $error")
        null
    }

    private companion object {
        // Six hours of not opening the app signs a non-remembered user out.
        const val INACTIVITY_LIMIT_MILLIS = 6 * 60 * 60 * 1000L
    }
}
