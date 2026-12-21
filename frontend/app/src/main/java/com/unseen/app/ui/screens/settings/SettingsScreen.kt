package com.unseen.app.ui.screens.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.unseen.app.BuildConfig
import com.unseen.app.R
import com.unseen.app.feature.settings.SettingsDialog
import com.unseen.app.feature.settings.SettingsUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.theme.Dimens

// Screen 12: appearance, the account details, what the build is, and log out.
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onOpenLegal: () -> Unit,
    onThemeSelected: (String) -> Unit,
    onEditNameClicked: () -> Unit,
    onEditedNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onCancelEditName: () -> Unit,
    onLogoutClicked: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding)
        ) {
            Header()

            Spacer(Modifier.height(Dimens.SpaceLarge))
            SectionTitle(stringResource(R.string.settings_appearance))
            Spacer(Modifier.height(Dimens.SpaceSmall))
            // IntrinsicSize.Min makes the Row as tall as the taller card, so both match even
            // though the Light caption wraps onto two lines and the Dark one does not.
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
            ) {
                ThemeCard(
                    icon = R.drawable.ic_light_mode,
                    label = stringResource(R.string.settings_theme_light),
                    caption = stringResource(R.string.settings_theme_light_caption),
                    selected = uiState.theme == THEME_LIGHT,
                    onClick = { onThemeSelected(THEME_LIGHT) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                ThemeCard(
                    icon = R.drawable.ic_dark_mode,
                    label = stringResource(R.string.settings_theme_dark),
                    caption = stringResource(R.string.settings_theme_dark_caption),
                    selected = uiState.theme == THEME_DARK,
                    onClick = { onThemeSelected(THEME_DARK) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            SectionTitle(stringResource(R.string.settings_account))
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    DetailRow(
                        label = stringResource(R.string.field_full_name),
                        value = uiState.displayName,
                        action = stringResource(R.string.settings_edit),
                        onClick = onEditNameClicked
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    // The email comes from the sign-in account, so it cannot be changed here.
                    DetailRow(
                        label = stringResource(R.string.field_email),
                        value = uiState.email
                    )
                }
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            SectionTitle(stringResource(R.string.settings_app_info))
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    DetailRow(
                        label = stringResource(R.string.settings_version),
                        value = stringResource(
                            R.string.settings_version_value,
                            BuildConfig.VERSION_NAME
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow(
                        label = stringResource(R.string.settings_sync),
                        value = if (uiState.pendingCount == 0) {
                            stringResource(R.string.settings_sync_done)
                        } else {
                            stringResource(R.string.settings_sync_waiting, uiState.pendingCount)
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailRow(
                        label = stringResource(R.string.settings_legal),
                        value = stringResource(R.string.settings_legal_value),
                        action = stringResource(R.string.settings_view),
                        onClick = onOpenLegal
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            Button(
                onClick = onLogoutClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.TouchTarget),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_logout),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.settings_log_out),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = Dimens.SpaceSmall)
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            Text(
                text = stringResource(R.string.settings_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Dimens.SpaceLarge))
        }
    }

    if (uiState.editedName != null) {
        EditNameDialog(
            value = uiState.editedName,
            onValueChange = onEditedNameChange,
            onConfirm = onSaveName,
            onDismiss = onCancelEditName
        )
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
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_eyebrow).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.settings_heading),
                style = MaterialTheme.typography.headlineMedium
            )
        }
        IconPod(R.drawable.ic_settings)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ThemeCard(
    @DrawableRes icon: Int,
    label: String,
    caption: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    // Fixed so the sun and the moon read at the same weight in both cards.
                    modifier = Modifier.size(Dimens.IconSize)
                )
                Spacer(Modifier.weight(1f))
                // The tick only appears on the theme that is in use, as in the design.
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimens.IconSize)
                    )
                }
            }
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// One line of the Account and App cards: a small label with the value under it.
@Composable
private fun DetailRow(
    label: String,
    value: String,
    action: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(Dimens.SpaceMedium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = value, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
        if (action != null) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EditNameDialog(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_edit_name_title)) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                shape = MaterialTheme.shapes.small
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun IconPod(@DrawableRes icon: Int) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimens.IconSize)
            )
        }
    }
}

private const val THEME_LIGHT = "light"
private const val THEME_DARK = "dark"
