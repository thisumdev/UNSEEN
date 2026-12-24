package com.unseen.app.feature.auth

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.UserRole

// Everything the Login screen draws. Field errors are string resources so the text stays in
// strings.xml; errorMessage is the sentence the backend sent back.
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    // Ticked means the session is kept until a manual log out; left clear it expires after idling.
    val keepSignedIn: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    val errorMessage: String? = null,
    // Set once the login succeeds; the screen uses it to decide which area to open.
    val signedInAs: UserRole? = null
)
