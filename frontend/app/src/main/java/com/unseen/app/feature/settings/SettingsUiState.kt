package com.unseen.app.feature.settings

// Which confirmation is on screen: D7 is the normal log out, D12 the warning shown when
// changes are still waiting in the outbox.
enum class SettingsDialog { LOG_OUT, UNSYNCED_LOG_OUT }

// What the Settings screen draws. theme is "light", "dark", or null while the app is still
// following the system setting.
data class SettingsUiState(
    val theme: String? = null,
    val displayName: String = "",
    val email: String = "",
    // Not null while the name dialog is open; holds whatever has been typed so far.
    val editedName: String? = null,
    val pendingCount: Int = 0,
    val dialog: SettingsDialog? = null,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null
)
