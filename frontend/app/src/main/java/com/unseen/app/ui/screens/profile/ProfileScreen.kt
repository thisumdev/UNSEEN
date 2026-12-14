package com.unseen.app.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.core.domain.model.UserProfile
import com.unseen.app.feature.profile.ProfileUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 11: the member's name, their two counts, and the way into My Uploads and Settings.
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onOpenMyUploads: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(title = stringResource(R.string.profile_title)) {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = stringResource(R.string.settings_title)
                    )
                }
            }
        }
    ) { innerPadding ->
        val profile = uiState.profile
        Column(modifier = Modifier.padding(innerPadding)) {
            when {
                profile != null -> ProfileContent(
                    profile = profile,
                    onOpenMyUploads = onOpenMyUploads,
                    onOpenSettings = onOpenSettings
                )

                uiState.isLoading -> LoadingState()

                else -> ErrorState(
                    message = uiState.errorMessage ?: stringResource(R.string.profile_not_loaded),
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    profile: UserProfile,
    onOpenMyUploads: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
        Text(text = profile.displayName, style = MaterialTheme.typography.titleLarge)
        Text(
            text = profile.role.name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Dimens.SpaceLarge))
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)) {
            CountTile(
                value = profile.uploadCount,
                label = stringResource(R.string.profile_uploads),
                modifier = Modifier.weight(1f)
            )
            CountTile(
                value = profile.savedCount,
                label = stringResource(R.string.profile_saved),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Dimens.SpaceLarge))
        ProfileRow(text = stringResource(R.string.profile_my_uploads), onClick = onOpenMyUploads)
        Spacer(Modifier.height(Dimens.SpaceSmall))
        ProfileRow(text = stringResource(R.string.settings_title), onClick = onOpenSettings)
    }
}

@Composable
private fun CountTile(value: Int, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Text(text = value.toString(), style = MaterialTheme.typography.titleLarge)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileRow(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TouchTarget)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
