package com.unseen.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.ReportedPost
import com.unseen.app.ui.theme.Dimens

// Screen 15's card: cover photo, title, author, how many reports and the reasons given.
// The report count uses Warm Gold, as the spec asks for report chips.
@Composable
fun ReportedPostCard(
    post: ReportedPost,
    onReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onReview),
        shape = MaterialTheme.shapes.medium
    ) {
        Box {
            ReportedCoverPhoto(post.coverPhoto, post.title)
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(Dimens.SpaceSmall)) {
                ReportCountChip(post.reportCount)
            }
        }

        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.admin_card_author, post.authorName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Dimens.SpaceSmall))
            // The design lays the reasons out across the card, wrapping only when they do not fit.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
            ) {
                post.reasons.forEach { reason -> AppChip(reason) }
            }

            Spacer(Modifier.height(Dimens.SpaceSmall))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.admin_card_last_reported,
                        post.lastReportedAt.take(10)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                // The design makes Review a solid pill button, not a line of green text.
                Button(
                    onClick = onReview,
                    shape = CircleShape,
                    contentPadding = PaddingValues(
                        horizontal = Dimens.SpaceMedium,
                        vertical = Dimens.SpaceSmall
                    )
                ) {
                    Text(
                        text = stringResource(R.string.admin_review),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(Dimens.SpaceExtraSmall))
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.SpaceMedium)
                    )
                }
            }
        }
    }
}

// The number of reports on the post, in Warm Gold so it reads as urgency.
@Composable
private fun ReportCountChip(count: Int) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceSmall,
                vertical = Dimens.SpaceExtraSmall
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_flag),
                contentDescription = null,
                modifier = Modifier.size(Dimens.SpaceMedium)
            )
            Spacer(Modifier.width(Dimens.SpaceExtraSmall))
            Text(
                text = stringResource(R.string.admin_report_count, count),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// A reported post may have had its photos removed already, so the card needs a stand-in.
@Composable
private fun ReportedCoverPhoto(url: String?, title: String) {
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
        }
    }
}
