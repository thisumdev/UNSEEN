package com.unseen.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.ui.theme.Dimens

// The feed card from the design: a 16:10 cover with the category badge and the bookmark
// floating on it, then the title, the location, the author strip and the two counts.
@Composable
fun PlaceCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Passed in by the lists that let a member bookmark straight from the card.
    onToggleSave: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small
    ) {
        Box {
            CoverPhoto(place.photoUrls.firstOrNull(), place.title)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpaceSmall),
                verticalAlignment = Alignment.Top
            ) {
                // Three badges would not fit over the cover photo, so the card shows the first.
                OverlayBadge(place.categories.firstOrNull() ?: place.category)
                Spacer(Modifier.weight(1f))
                if (onToggleSave != null) {
                    BookmarkButton(isSaved = place.isSaved, onClick = onToggleSave)
                }
            }
        }

        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Text(
                text = place.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(Dimens.SpaceExtraSmall))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.SpaceMedium),
                    // The design picks out the pin in the gold accent, not the muted text colour.
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.size(Dimens.SpaceExtraSmall))
                Text(
                    text = place.exactLocation + " • " + place.province,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AuthorStrip(place)

            Spacer(Modifier.height(Dimens.SpaceSmall))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge)
            ) {
                CountLabel(R.drawable.ic_favorite, place.likeCount)
                CountLabel(R.drawable.ic_comment, place.commentCount)
                Spacer(Modifier.weight(1f))
                // Warm Gold marker while a like or bookmark on this place is still queued.
                if (place.hasPendingChange) {
                    PendingSyncChip()
                }
            }
        }
    }
}

// The author block the design draws on its own tinted panel inside the card.
@Composable
private fun AuthorStrip(place: Place) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.authorName,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    // The backend sends a full timestamp; the date alone is enough here.
                    text = place.createdAt.take(10),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OverlayBadge(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceExtraSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
        ) {
            // The small status dot the design puts in front of every category label.
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
            Text(text = text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun BookmarkButton(isSaved: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_bookmark),
                contentDescription = stringResource(R.string.action_save_place),
                tint = if (isSaved) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// A post can exist before its photos finish uploading, so the card needs a stand-in.
@Composable
private fun CoverPhoto(url: String?, title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f),
        contentAlignment = Alignment.Center
    ) {
        if (url == null) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_image),
                        contentDescription = stringResource(R.string.photo_none),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            AsyncImage(
                model = url,
                contentDescription = stringResource(R.string.photo_of_place, title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // The design deepens the photo into green at the bottom, which is what the white
            // badges and the title underneath are read against.
            val scrim = MaterialTheme.colorScheme.primary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.20f),
                                Color.Transparent,
                                scrim.copy(alpha = 0.60f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun PendingSyncChip() {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary
    ) {
        Text(
            text = stringResource(R.string.state_pending_sync),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceSmall,
                vertical = Dimens.SpaceExtraSmall
            )
        )
    }
}

@Composable
private fun CountLabel(iconRes: Int, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(Dimens.SpaceMedium),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.size(Dimens.SpaceExtraSmall))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
