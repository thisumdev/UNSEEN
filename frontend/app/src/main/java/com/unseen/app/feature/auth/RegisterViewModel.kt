package com.unseen.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MAX_BIO = 200

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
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
        _uiState.update {
            it.copy(
                password = value,
                passwordStrength = strengthOf(value),
                passwordError = null,
                errorMessage = null
            )
        }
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

    fun onPhotoPicked(uri: String) {
        _uiState.update { it.copy(photoUri = uri) }
    }

    fun onBioChange(value: String) {
        if (value.length > MAX_BIO) return
        _uiState.update { it.copy(bio = value) }
    }

    fun onBackToDetails() {
        _uiState.update { it.copy(step = RegisterStep.DETAILS, errorMessage = null) }
    }

    /** First page: check the form, then move on to the profile setup page. */
    fun onContinue() {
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

        println("[register] details accepted, opening account setup")
        _uiState.update { it.copy(step = RegisterStep.SETUP) }
    }

    /** Second page: create the account, then upload the photo if one was picked. */
    fun onSubmit() {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.register(
                email = state.email.trim(),
                password = state.password,
                displayName = state.fullName.trim(),
                bio = state.bio.trim().ifBlank { null }
            )
            result.fold(
                onSuccess = { session ->
                    println("[register] created account as ${session.role}")
                    // A failed photo upload must not undo a good registration, so it only logs.
                    val photoUri = state.photoUri
                    if (photoUri != null) {
                        profileRepository.saveAvatar(photoUri).onFailure { error ->
                            println("[register] profile photo not saved: ${error.message}")
                        }
                    }
                    _uiState.update { it.copy(isLoading = false, signedInAs = session.role) }
                },
                onFailure = { error ->
                    println("[register] failed: ${error.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = RegisterStep.DETAILS,
                            errorMessage = error.message
                        )
                    }
                }
            )
        }
    }

    // Length does most of the work; mixing letters, digits and symbols lifts it the rest of the way.
    private fun strengthOf(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.NONE

        val kinds = listOf(
            password.any { it.isLowerCase() },
            password.any { it.isUpperCase() },
            password.any { it.isDigit() },
            password.any { !it.isLetterOrDigit() }
        ).count { it }

        return when {
            password.length >= 12 && kinds >= 3 -> PasswordStrength.STRONG
            password.length >= 8 && kinds >= 2 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
    }
}
