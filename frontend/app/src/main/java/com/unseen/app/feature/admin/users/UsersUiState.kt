package com.unseen.app.feature.admin.users

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.AdminUser

// What User Management draws. pendingDelete is the member D11 is asking about, so the dialog
// can name them; it is null whenever no dialog is on screen.
data class UsersUiState(
    val users: List<AdminUser> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pendingDelete: AdminUser? = null,
    @param:StringRes val message: Int? = null
)
