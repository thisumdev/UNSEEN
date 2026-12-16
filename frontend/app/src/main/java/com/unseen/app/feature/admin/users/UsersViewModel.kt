package com.unseen.app.feature.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.AdminUser
import com.unseen.app.core.domain.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersUiState())
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            adminRepository.users().fold(
                onSuccess = { users ->
                    println("[admin] user list has ${users.size} rows")
                    _uiState.update { it.copy(users = users, isLoading = false) }
                },
                onFailure = { error ->
                    println("[admin] user list failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onDeleteClicked(user: AdminUser) {
        _uiState.update { it.copy(pendingDelete = user) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    // D11. The backend removes their posts, photos and saves; the list is reloaded after.
    fun onConfirmDelete() {
        val user = _uiState.value.pendingDelete ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(pendingDelete = null, isLoading = true) }
            adminRepository.deleteUser(user.id).fold(
                onSuccess = {
                    println("[admin] deleted ${user.id}")
                    _uiState.update { it.copy(message = R.string.admin_user_deleted) }
                    load()
                },
                onFailure = { error ->
                    println("[admin] could not delete ${user.id}: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
