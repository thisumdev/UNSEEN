package com.unseen.app.ui.screens.profile

import androidx.annotation.DrawableRes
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding)
    ) {
        HeroCard(profile)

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
private fun HeroCard(profile: UserProfile) {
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
            Avatar(profile)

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
private fun Avatar(profile: UserProfile) {
    Surface(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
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
