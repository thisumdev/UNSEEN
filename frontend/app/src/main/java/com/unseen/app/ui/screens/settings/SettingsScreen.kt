package com.unseen.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.feature.settings.SettingsDialog
import com.unseen.app.feature.settings.SettingsUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.theme.Dimens

// Screen 12: theme, sync status and log out.
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onThemeSelected: (String) -> Unit,
    onLogoutClicked: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), onBack = onBack) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(Dimens.ScreenPadding)) {
            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            ThemeOption(
                label = stringResource(R.string.settings_theme_light),
                selected = uiState.theme == THEME_LIGHT,
                onClick = { onThemeSelected(THEME_LIGHT) }
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            ThemeOption(
                label = stringResource(R.string.settings_theme_dark),
                selected = uiState.theme == THEME_DARK,
                onClick = { onThemeSelected(THEME_DARK) }
            )

            Spacer(Modifier.height(Dimens.SpaceLarge))
            Text(
                text = stringResource(R.string.settings_sync),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(Dimens.SpaceExtraSmall))
            Text(
                // Nothing can be waiting yet; the outbox starts filling in the sync step.
                text = if (uiState.pendingCount == 0) {
                    stringResource(R.string.settings_sync_done)
                } else {
                    stringResource(R.string.settings_sync_waiting, uiState.pendingCount)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            OutlinedButton(
                onClick = onLogoutClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.TouchTarget),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = stringResource(R.string.settings_log_out),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    // D7, or D12 when the outbox still holds something.
    when (uiState.dialog) {
        SettingsDialog.LOG_OUT -> ConfirmDialog(
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_logout_message),
            confirmText = stringResource(R.string.settings_log_out),
            cancelText = stringResource(R.string.action_cancel),
            destructive = true,
            onConfirm = onConfirmLogout,
            onDismiss = onDismissDialog
        )

        SettingsDialog.UNSYNCED_LOG_OUT -> ConfirmDialog(
            title = stringResource(R.string.dialog_unsynced_title),
            message = stringResource(R.string.dialog_unsynced_message),
            confirmText = stringResource(R.string.dialog_unsynced_confirm),
            cancelText = stringResource(R.string.dialog_unsynced_cancel),
            destructive = true,
            onConfirm = onConfirmLogout,
            onDismiss = onDismissDialog
        )

        null -> Unit
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TouchTarget)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(
                    if (selected) R.drawable.ic_radio_on else R.drawable.ic_radio_off
                ),
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = Dimens.SpaceSmall)
            )
        }
    }
}

private const val THEME_LIGHT = "light"
private const val THEME_DARK = "dark"
