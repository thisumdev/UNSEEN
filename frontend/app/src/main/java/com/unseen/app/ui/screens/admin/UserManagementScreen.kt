package com.unseen.app.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.R
import com.unseen.app.core.domain.model.AdminUser
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.feature.admin.users.UsersUiState
import com.unseen.app.ui.components.AdminTopBar
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 17: every member with their counts, and the delete action behind dialog D11.
@Composable
fun UserManagementScreen(
    uiState: UsersUiState,
    onLogout: () -> Unit,
    onDeleteClicked: (AdminUser) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.message?.let { stringResource(it) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AdminTopBar(
                title = stringResource(R.string.admin_users_title),
                onLogout = onLogout
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // The section heading sits right under the top strip whatever the list is doing,
            // so loading, empty and error all keep the same page title.
            ListHeader(
                title = stringResource(R.string.admin_users_count, uiState.users.size),
                subtitle = stringResource(R.string.admin_users_subtitle)
            )
            when {
                uiState.isLoading && uiState.users.isEmpty() -> LoadingState()

                uiState.users.isEmpty() && uiState.errorMessage != null ->
                    ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                uiState.users.isEmpty() -> EmptyState(stringResource(R.string.admin_users_empty))

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(Dimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
                    ) {
                        items(uiState.users, key = { it.id }) { user ->
                            UserRow(user = user, onDeleteClicked = { onDeleteClicked(user) })
                        }
                    }
                }
            }
        }
    }

    // D11 names the member, because the account and everything of theirs goes with it.
    val pending = uiState.pendingDelete
    if (pending != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_user_title),
            message = stringResource(R.string.dialog_delete_user_message, pending.displayName),
            confirmText = stringResource(R.string.admin_delete_user),
            cancelText = stringResource(R.string.action_cancel),
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDialog,
            destructive = true
        )
    }
}

// The design gives every member a green disc with their initials instead of a photo.
@Composable
private fun InitialsAvatar(displayName: String) {
    val initials = displayName.trim().split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    Surface(
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = initials, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun UserRow(user: AdminUser, onDeleteClicked: () -> Unit) {
    // Avatar on the left, the member's details stacked in the middle, the bin on the right.
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
        ) {
            InitialsAvatar(user.displayName)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
            ) {
                // Every row states whether the account is an admin or an ordinary user, so the
                // status is never read from the missing delete button.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
                ) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (user.role == UserRole.ADMIN) {
                        AppChip(
                            text = stringResource(R.string.admin_badge),
                            container = MaterialTheme.colorScheme.primary,
                            content = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        AppChip(stringResource(R.string.admin_badge_user))
                    }
                }
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.admin_user_counts,
                        user.createdAt.take(10),
                        user.postCount
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Flagged members read as a warning in the design, not a plain chip.
                if (user.reportCount > 0) {
                    AppChip(
                        text = stringResource(R.string.admin_user_reported, user.reportCount),
                        container = MaterialTheme.colorScheme.errorContainer,
                        content = MaterialTheme.colorScheme.error
                    )
                }
            }

            // The backend refuses to delete an admin, so that row is not offered the action.
            if (user.role != UserRole.ADMIN) {
                IconButton(onClick = onDeleteClicked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = stringResource(R.string.admin_delete_user),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
