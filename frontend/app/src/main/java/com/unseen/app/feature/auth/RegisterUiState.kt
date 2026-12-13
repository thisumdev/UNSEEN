package com.unseen.app.feature.auth

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.UserRole

// Everything the Register screen draws, including the four field errors it can show at once.
data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val acceptedTerms: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val confirmPasswordError: Int? = null,
    @param:StringRes val termsError: Int? = null,
    val errorMessage: String? = null,
    val signedInAs: UserRole? = null
)
