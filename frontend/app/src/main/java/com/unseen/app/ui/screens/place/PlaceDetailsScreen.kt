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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
    onOpenComments: (String) -> Unit,
    onOpenReport: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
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
        topBar = {
            AppTopBar(title = stringResource(R.string.details_title), onBack = onBack)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val place = uiState.place
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                place != null -> PlaceDetailsContent(
                    place = place,
                    onOpenGallery = onOpenGallery,
                    onOpenComments = onOpenComments,
                    onOpenReport = onOpenReport,
                    onToggleLike = onToggleLike,
                    onToggleSave = onToggleSave
                )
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
private fun PlaceDetailsContent(
    place: Place,
    onOpenGallery: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onOpenReport: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        CoverArea(place = place, onOpenGallery = onOpenGallery)

        Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
            Text(text = place.title, style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(Dimens.SpaceExtraSmall))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.size(Dimens.SpaceExtraSmall))
                Text(
                    text = place.exactLocation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AuthorCard(place)

            Spacer(Modifier.height(Dimens.SpaceMedium))
            ActionRow(
                place = place,
                onOpenComments = onOpenComments,
                onOpenReport = onOpenReport,
                onToggleLike = onToggleLike,
                onToggleSave = onToggleSave
            )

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

// The design gives the contributor their own panel under the title.
@Composable
private fun AuthorCard(place: Place) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                // The API sends an ISO timestamp; the first ten characters are the date.
                text = stringResource(
                    R.string.details_shared_by,
                    place.authorName,
                    place.createdAt.take(10)
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Like, comments, save and report — the four actions the specification puts on this screen.
@Composable
private fun ActionRow(
    place: Place,
    onOpenComments: (String) -> Unit,
    onOpenReport: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onToggleLike) {
            Icon(
                painter = painterResource(R.drawable.ic_favorite),
                contentDescription = stringResource(R.string.action_like),
                // The filled colour is what tells the member they have already liked it.
                tint = if (place.isLiked) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Text(text = place.likeCount.toString(), style = MaterialTheme.typography.labelMedium)

        IconButton(onClick = { onOpenComments(place.id) }) {
            Icon(
                painter = painterResource(R.drawable.ic_comment),
                contentDescription = stringResource(R.string.action_comments),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(text = place.commentCount.toString(), style = MaterialTheme.typography.labelMedium)

        Spacer(Modifier.weight(1f))

        IconButton(onClick = onToggleSave) {
            Icon(
                painter = painterResource(R.drawable.ic_bookmark),
                contentDescription = stringResource(R.string.action_save_place),
                tint = if (place.isSaved) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        IconButton(onClick = { onOpenReport(place.id) }) {
            Icon(
                painter = painterResource(R.drawable.ic_flag),
                contentDescription = stringResource(R.string.action_report),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun HeroPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceExtraSmall
            )
        )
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .clickable { onOpenGallery(place.id) }
    ) {
        AsyncImage(
            model = cover,
            contentDescription = stringResource(R.string.photo_of_place, place.title),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // The scrim keeps the two pills readable whatever the photo looks like.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                    )
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroPill(place.category)
            Spacer(Modifier.weight(1f))
            HeroPill(place.province)
        }
    }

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
