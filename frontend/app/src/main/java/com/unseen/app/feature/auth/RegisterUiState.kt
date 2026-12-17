package com.unseen.app.feature.auth

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.UserRole

// How strong the typed password looks. NONE is the empty field, before anything is typed.
enum class PasswordStrength { NONE, WEAK, MEDIUM, STRONG }

// Registering happens over two pages: the details form, then the profile setup.
enum class RegisterStep { DETAILS, SETUP }

// Everything the Register screen draws, including the four field errors it can show at once.
data class RegisterUiState(
    val step: RegisterStep = RegisterStep.DETAILS,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val passwordStrength: PasswordStrength = PasswordStrength.NONE,
    val acceptedTerms: Boolean = false,
    // Set on the second page; both are optional, so both can stay empty.
    val photoUri: String? = null,
    val bio: String = "",
    val isLoading: Boolean = false,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val confirmPasswordError: Int? = null,
    @param:StringRes val termsError: Int? = null,
    val errorMessage: String? = null,
    val signedInAs: UserRole? = null
)
