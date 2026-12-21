package com.unseen.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onToggleKeepSignedIn() {
        _uiState.update { it.copy(keepSignedIn = !it.keepSignedIn) }
    }

    fun onSubmit() {
        val state = _uiState.value
        val emailError = if (state.email.isBlank()) R.string.error_email_empty else null
        val passwordError = if (state.password.isBlank()) R.string.error_password_empty else null

        if (emailError != null || passwordError != null) {
            println("[login] blocked by validation")
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(
                state.email.trim(),
                state.password,
                state.keepSignedIn
            )
            result.fold(
                onSuccess = { session ->
                    println("[login] signed in as ${session.role}")
                    _uiState.update { it.copy(isLoading = false, signedInAs = session.role) }
                },
                onFailure = { error ->
                    println("[login] failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }
}
