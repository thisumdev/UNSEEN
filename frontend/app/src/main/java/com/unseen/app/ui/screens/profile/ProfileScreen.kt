package com.unseen.app.ui.screens.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.UserProfile
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.feature.profile.ProfileUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 11: the member's photo, name and description, their two counts, and the way into
// My Uploads and Settings.
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onOpenMyUploads: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    onEditClicked: () -> Unit,
    onEditedNameChange: (String) -> Unit,
    onEditedBioChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
    onCancelEdit: () -> Unit,
    onChangePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.profile_title),
                titleStyle = MaterialTheme.typography.titleLarge,
                titleColor = MaterialTheme.colorScheme.primary
            ) {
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
                    errorMessage = uiState.errorMessage,
                    onOpenMyUploads = onOpenMyUploads,
                    onOpenSettings = onOpenSettings,
                    onEditClicked = onEditClicked,
                    onChangePhoto = onChangePhoto
                )

                uiState.isLoading -> LoadingState()

                else -> ErrorState(
                    message = uiState.errorMessage ?: stringResource(R.string.profile_not_loaded),
                    onRetry = onRetry
                )
            }
        }
    }

    if (uiState.editedName != null) {
        EditProfileDialog(
            name = uiState.editedName,
            bio = uiState.editedBio,
            errorMessage = uiState.editError,
            isSaving = uiState.isSaving,
            onNameChange = onEditedNameChange,
            onBioChange = onEditedBioChange,
            onConfirm = onSaveProfile,
            onDismiss = onCancelEdit
        )
    }
}

// The name and description are edited together, so one save call covers both.
@Composable
private fun EditProfileDialog(
    name: String,
    bio: String,
    @StringRes errorMessage: Int?,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.field_full_name)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
                Spacer(Modifier.height(Dimens.SpaceSmall))
                OutlinedTextField(
                    value = bio,
                    onValueChange = onBioChange,
                    label = { Text(stringResource(R.string.profile_bio_label)) },
                    minLines = 3,
                    maxLines = 5,
                    shape = MaterialTheme.shapes.small
                )
                Text(
                    text = stringResource(R.string.profile_bio_count, bio.length),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimens.SpaceExtraSmall),
                    textAlign = TextAlign.End
                )
                if (errorMessage != null) {
                    Text(
                        text = stringResource(errorMessage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSaving) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun ProfileContent(
    profile: UserProfile,
    errorMessage: String?,
    onOpenMyUploads: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditClicked: () -> Unit,
    onChangePhoto: () -> Unit
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding)
    ) {
        HeroCard(
            profile = profile,
            onEditClicked = onEditClicked,
            onChangePhoto = onChangePhoto
        )

        // A failed save or refresh is shown here, under the card it belongs to.
        if (errorMessage != null) {
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(Dimens.SpaceMedium))
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)) {
            StatCard(
                icon = R.drawable.ic_image,
                value = profile.uploadCount,
                label = stringResource(R.string.profile_uploads),
                caption = stringResource(R.string.profile_uploads_caption),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = R.drawable.ic_bookmark,
                value = profile.savedCount,
                label = stringResource(R.string.profile_saved),
                caption = stringResource(R.string.profile_saved_caption),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Dimens.SpaceLarge))
        Text(
            text = stringResource(R.string.profile_section).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Dimens.SpaceSmall))
        ProfileRow(
            icon = R.drawable.ic_image,
            title = stringResource(R.string.profile_my_uploads),
            caption = stringResource(R.string.profile_my_uploads_caption),
            onClick = onOpenMyUploads
        )
        Spacer(Modifier.height(Dimens.SpaceSmall))
        ProfileRow(
            icon = R.drawable.ic_settings,
            title = stringResource(R.string.settings_title),
            caption = stringResource(R.string.profile_settings_caption),
            onClick = onOpenSettings
        )
        Spacer(Modifier.height(Dimens.SpaceLarge))
    }
}

// The card at the top of the design: photo, name, email, a role pill and the description.
@Composable
private fun HeroCard(
    profile: UserProfile,
    onEditClicked: () -> Unit,
    onChangePhoto: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpaceMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEditClicked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.profile_edit),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Avatar(profile = profile, onChangePhoto = onChangePhoto)

            Spacer(Modifier.height(Dimens.SpaceMedium))
            Text(text = profile.displayName, style = MaterialTheme.typography.titleLarge)
            Text(
                text = profile.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Dimens.SpaceSmall))
            RolePill(profile)

            Spacer(Modifier.height(Dimens.SpaceMedium))
            Text(
                text = profile.bio?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.profile_no_bio),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Avatar(profile: UserProfile, onChangePhoto: () -> Unit) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Surface(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(onClick = onChangePhoto),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            if (profile.avatarUrl == null) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                }
            } else {
                AsyncImage(
                    model = profile.avatarUrl,
                    contentDescription = stringResource(
                        R.string.profile_photo_description,
                        profile.displayName
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // The badge sits on the photo itself, so tapping either one opens the picker.
        Surface(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onChangePhoto),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_camera),
                    contentDescription = stringResource(R.string.profile_change_photo),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun RolePill(profile: UserProfile) {
    val role = if (profile.role == UserRole.ADMIN) R.string.role_admin else R.string.role_user
    // The backend sends a full timestamp; only the date part belongs on the pill.
    val joined = profile.createdAt?.take(10)

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = if (joined == null) {
                stringResource(role)
            } else {
                stringResource(role) + " • " + stringResource(R.string.profile_member_since, joined)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceSmall
            )
        )
    }
}

@Composable
private fun StatCard(
    @DrawableRes icon: Int,
    value: Int,
    label: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            IconPod(icon)
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value.toString(), style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = Dimens.SpaceExtraSmall, bottom = 3.dp)
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfileRow(
    @DrawableRes icon: Int,
    title: String,
    caption: String,
    onClick: () -> Unit
) {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
        ) {
            IconPod(icon)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// The rounded tinted square the design puts behind every list and stat icon.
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
