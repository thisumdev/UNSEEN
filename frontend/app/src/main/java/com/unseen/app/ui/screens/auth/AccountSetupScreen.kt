package com.unseen.app.ui.screens.auth

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.feature.auth.RegisterUiState
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppLogo
import com.unseen.app.ui.components.AppTextField
import com.unseen.app.ui.theme.Dimens

// The second half of registering: a profile photo and a short description, both optional.
// The account itself is only created when this page is submitted.
@Composable
fun AccountSetupScreen(
    uiState: RegisterUiState,
    onPickPhoto: () -> Unit,
    onBioChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
    ) {
        Spacer(Modifier.height(Dimens.SpaceSmall))
        AppLogo()

        Text(
            text = stringResource(R.string.setup_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.setup_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        AvatarPicker(photoUri = uiState.photoUri, onPickPhoto = onPickPhoto)

        TextButton(onClick = onPickPhoto) {
            Text(
                text = if (uiState.photoUri == null) {
                    stringResource(R.string.setup_photo_add)
                } else {
                    stringResource(R.string.setup_photo_change)
                }
            )
        }

        AppTextField(
            label = stringResource(R.string.setup_bio_label),
            value = uiState.bio,
            onValueChange = onBioChange,
            placeholder = stringResource(R.string.setup_bio_hint),
            singleLine = false,
            minLines = 4,
            imeAction = ImeAction.Done,
            helperText = stringResource(R.string.setup_bio_counter, uiState.bio.length)
        )

        Text(
            text = stringResource(R.string.setup_skip_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        AppButton(
            text = stringResource(R.string.register_action),
            onClick = onSubmit,
            isLoading = uiState.isLoading
        )
        TextButton(onClick = onBack, enabled = !uiState.isLoading) {
            Text(text = stringResource(R.string.action_back))
        }
        Spacer(Modifier.height(Dimens.SpaceSmall))
    }
}

@Composable
private fun AvatarPicker(photoUri: String?, onPickPhoto: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .clickable(onClick = onPickPhoto),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        if (photoUri == null) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_person),
                    contentDescription = stringResource(R.string.setup_photo_label),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
            }
        } else {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.setup_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
