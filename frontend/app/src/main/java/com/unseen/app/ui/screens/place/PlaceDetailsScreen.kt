package com.unseen.app.ui.screens.place

import androidx.compose.foundation.BorderStroke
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
        CoverArea(
            place = place,
            onOpenGallery = onOpenGallery,
            onOpenReport = onOpenReport
        )

        Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
            Text(
                text = place.title,
                style = MaterialTheme.typography.headlineMedium
            )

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
            Column {
                Text(
                    text = stringResource(R.string.details_documented_by, place.authorName),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    // The API sends an ISO timestamp; the first ten characters are the date.
                    text = stringResource(R.string.details_added_on, place.createdAt.take(10)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Like, comments, save and report — the four actions the specification puts on this screen.
@Composable
private fun ActionRow(
    place: Place,
    onOpenComments: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit
) {
    // The design lays the three actions out as equal bordered tiles, each with its count
    // above a caption, rather than as a row of bare icon buttons.
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
        ActionTile(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_favorite,
            value = place.likeCount.toString(),
            caption = stringResource(R.string.details_likes_caption),
            active = place.isLiked,
            onClick = onToggleLike
        )
        ActionTile(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_comment,
            value = place.commentCount.toString(),
            caption = stringResource(R.string.details_comments_caption),
            active = false,
            onClick = { onOpenComments(place.id) }
        )
        ActionTile(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_bookmark,
            // The tile states what the place is now, so a tap visibly flips it.
            value = if (place.isSaved) {
                stringResource(R.string.details_saved)
            } else {
                stringResource(R.string.details_save)
            },
            caption = stringResource(R.string.details_place),
            active = place.isSaved,
            onClick = onToggleSave
        )
    }
}

@Composable
private fun ActionTile(
    iconRes: Int,
    value: String,
    caption: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Active means already liked or already saved, which the design shows by colouring it.
    val tint = if (active) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
                Text(text = value, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Reporting sits on the photo itself, as the word plus the flag, so it reads as an action
// rather than as a bare icon next to the title.
@Composable
private fun ReportPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.error
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceExtraSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
        ) {
            Text(
                text = stringResource(R.string.action_report_short),
                style = MaterialTheme.typography.labelMedium
            )
            Icon(
                painter = painterResource(R.drawable.ic_flag),
                contentDescription = stringResource(R.string.action_report),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun HeroPill(
    text: String,
    container: Color = MaterialTheme.colorScheme.surface,
    content: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content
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
private fun CoverArea(
    place: Place,
    onOpenGallery: (String) -> Unit,
    onOpenReport: (String) -> Unit
) {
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
                // A post can exist before its photos upload, and reporting must still be reachable.
                ReportPill(
                    onClick = { onOpenReport(place.id) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Dimens.SpaceMedium)
                )
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Square-bottomed and the same ratio as the feed card, the way the design draws it.
            .aspectRatio(16f / 10f)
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
        ReportPill(
            onClick = { onOpenReport(place.id) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(Dimens.SpaceMedium)
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // A place can carry up to three categories, so each gets its own pill.
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)) {
                place.categories.forEach { category -> HeroPill(category) }
            }
            Spacer(Modifier.weight(1f))
            // The design sets the province apart in the gold accent.
            HeroPill(
                text = place.province,
                container = MaterialTheme.colorScheme.tertiary,
                content = MaterialTheme.colorScheme.onTertiary
            )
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
