package com.unseen.app.ui.screens.place

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.feature.place.PlaceDetailsUiState
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 05: the full story of one place. Liking, saving, commenting and reporting are added
// in the engagement and report steps; the counts here are read-only for now.
@Composable
fun PlaceDetailsScreen(
    uiState: PlaceDetailsUiState,
    onBack: () -> Unit,
    onOpenGallery: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(title = stringResource(R.string.details_title), onBack = onBack)
        }
    ) { innerPadding ->
        val place = uiState.place
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                place != null -> PlaceDetailsContent(place = place, onOpenGallery = onOpenGallery)
                uiState.isLoading -> LoadingState()
                else -> ErrorState(
                    message = uiState.errorMessage ?: stringResource(R.string.details_not_found),
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
private fun PlaceDetailsContent(place: Place, onOpenGallery: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        CoverArea(place = place, onOpenGallery = onOpenGallery)

        Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
                AppChip(place.province)
                AppChip(place.category)
            }

            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(text = place.title, style = MaterialTheme.typography.titleLarge)

            Spacer(Modifier.height(Dimens.SpaceExtraSmall))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.SpaceMedium),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.size(Dimens.SpaceExtraSmall))
                Text(
                    text = place.exactLocation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(
                // The API sends an ISO timestamp; the first ten characters are the date.
                text = stringResource(
                    R.string.details_shared_by,
                    place.authorName,
                    place.createdAt.take(10)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge)) {
                Text(
                    text = stringResource(R.string.details_likes, place.likeCount),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = stringResource(R.string.details_comments, place.commentCount),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            Text(
                text = stringResource(R.string.details_about),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(text = place.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Dimens.SpaceLarge))
        }
    }
}

@Composable
private fun CoverArea(place: Place, onOpenGallery: (String) -> Unit) {
    val cover = place.photoUrls.firstOrNull()

    if (cover == null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.photo_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    AsyncImage(
        model = cover,
        contentDescription = stringResource(R.string.photo_of_place, place.title),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clickable { onOpenGallery(place.id) },
        contentScale = ContentScale.Crop
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.details_photo_count, place.photoUrls.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { onOpenGallery(place.id) }) {
            Text(stringResource(R.string.details_view_all))
        }
    }
}
