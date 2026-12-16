package com.unseen.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.ui.navigation.UnseenDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import javax.inject.Inject

// Decides which screen the app opens on. Null means the stored session has not been read yet,
// so nothing is drawn for that first moment and the user never sees Login flash past.
@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    profileRepository: ProfileRepository
) : ViewModel() {

    // The stored theme choice, or null while the app still follows the system setting.
    val theme: StateFlow<String?> = profileRepository.theme
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val startDestination: StateFlow<String?> = authRepository.session
        // Only the first value matters: a NavHost reads its start destination once.
        .take(1)
        .map { session ->
            val destination = when (session?.role) {
                UserRole.ADMIN -> UnseenDestinations.ADMIN_GRAPH
                UserRole.USER -> UnseenDestinations.MEMBER_GRAPH
                null -> UnseenDestinations.LOGIN
            }
            println("[app] opening at $destination")
            destination
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
