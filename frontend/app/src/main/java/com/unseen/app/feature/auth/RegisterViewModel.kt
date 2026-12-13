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
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onTermsChange(accepted: Boolean) {
        _uiState.update { it.copy(acceptedTerms = accepted, termsError = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        val name = state.fullName.trim()

        // The same limits the backend enforces, checked here so a bad form never leaves the phone.
        val nameError = if (name.length !in 2..60) R.string.error_name_length else null
        val emailError = if (state.email.isBlank()) R.string.error_email_empty else null
        val passwordError = if (state.password.length !in 8..72) R.string.error_password_length else null
        val confirmError = if (state.password != state.confirmPassword) R.string.error_password_mismatch else null
        val termsError = if (!state.acceptedTerms) R.string.error_terms_required else null

        if (listOfNotNull(nameError, emailError, passwordError, confirmError, termsError).isNotEmpty()) {
            println("[register] blocked by validation")
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    termsError = termsError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.register(state.email.trim(), state.password, name)
            result.fold(
                onSuccess = { session ->
                    println("[register] created account as ${session.role}")
                    _uiState.update { it.copy(isLoading = false, signedInAs = session.role) }
                },
                onFailure = { error ->
                    println("[register] failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }
}
