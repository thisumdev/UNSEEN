package com.unseen.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.core.session.ConnectivityObserver
import com.unseen.app.ui.navigation.UnseenDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// How long the "connection is back" banner stays up before it gets out of the way.
private const val BACK_ONLINE_BANNER_MS = 2500L

// Decides which screen the app opens on. Null means the stored session has not been read yet,
// so nothing is drawn for that first moment and the user never sees Login flash past.
@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    profileRepository: ProfileRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    // The stored theme choice, or null while the app still follows the system setting.
    val theme: StateFlow<String?> = profileRepository.theme
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // The one connection listener for the whole app: every screen is covered by the
    // No Network screen MainActivity draws over them while this is false.
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    // Set when the member chooses Browse offline, so the No Network screen steps aside
    // and the cached Room data underneath becomes readable.
    private val _browsingOffline = MutableStateFlow(false)
    val browsingOffline: StateFlow<Boolean> = _browsingOffline.asStateFlow()

    // True for a couple of seconds right after the connection returns, for the banner.
    private val _backOnline = MutableStateFlow(false)
    val backOnline: StateFlow<Boolean> = _backOnline.asStateFlow()

    init {
        viewModelScope.launch {
            connectivityObserver.online.collect { online ->
                println("[app] connection is now ${if (online) "up" else "down"}")
                val wasOffline = !_isOnline.value
                _isOnline.value = online
                if (online && wasOffline) {
                    onConnectionReturned()
                } else if (!online) {
                    // A fresh drop shows the No Network screen again, even after Browse offline.
                    _browsingOffline.value = false
                }
            }
        }
    }

    // Clears the offline browsing choice and flashes the banner while the screens reload.
    private suspend fun onConnectionReturned() {
        println("[app] connection returned, screens can reload")
        _browsingOffline.value = false
        _backOnline.value = true
        try {
            delay(BACK_ONLINE_BANNER_MS)
        } catch (error: Exception) {
            println("[app] back online banner ended early: $error")
        }
        _backOnline.value = false
    }

    /** Browse offline on the No Network screen: hide it and show whatever Room has. */
    fun onBrowseOffline() {
        println("[app] browsing the cached data offline")
        _browsingOffline.value = true
    }

    /** Try Again on the No Network screen: ask the system once more. */
    fun recheckConnection() {
        val online = connectivityObserver.isOnline()
        println("[app] rechecked the connection: $online")
        val wasOffline = !_isOnline.value
        _isOnline.value = online
        if (online && wasOffline) {
            viewModelScope.launch { onConnectionReturned() }
        }
    }

    // Raised when the app comes back to a session that went stale while it was away.
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    // The cold start is already covered by startDestination, so that first call is skipped here.
    private var firstResume = true

    /** Called when the app comes to the foreground: a session idle too long ends here. */
    fun onAppResumed() {
        if (firstResume) {
            firstResume = false
            return
        }
        viewModelScope.launch {
            if (authRepository.endSessionIfInactive()) {
                println("[app] the stored session expired while the app was away")
                _sessionExpired.value = true
            }
        }
    }

    /** Called when the app leaves the foreground, so the idle clock starts from this moment. */
    fun onAppPaused() {
        viewModelScope.launch { authRepository.recordActivity() }
    }

    /** The Session Expired screen is now open, so the flag must not fire the navigation again. */
    fun onSessionExpiryHandled() {
        _sessionExpired.value = false
    }

    val startDestination: StateFlow<String?> = flow {
        // Checked before the session is read, so a stale token never opens the app.
        val expired = authRepository.endSessionIfInactive()
        val session = authRepository.session.first()
        val destination = when {
            expired -> UnseenDestinations.SESSION_EXPIRED
            session?.role == UserRole.ADMIN -> UnseenDestinations.ADMIN_GRAPH
            session?.role == UserRole.USER -> UnseenDestinations.MEMBER_GRAPH
            else -> UnseenDestinations.LOGIN
        }
        println("[app] opening at $destination")
        emit(destination)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
