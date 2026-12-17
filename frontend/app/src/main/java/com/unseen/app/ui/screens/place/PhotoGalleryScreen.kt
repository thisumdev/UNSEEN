package com.unseen.app.ui.screens.place

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.feature.place.PlaceDetailsUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 06: every photo of one place, swiped left and right.
@Composable
fun PhotoGalleryScreen(
    uiState: PlaceDetailsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photos = uiState.place?.photoUrls.orEmpty()
    val title = uiState.place?.title.orEmpty()

    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(title = stringResource(R.string.gallery_title), onBack = onBack)
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                photos.isNotEmpty() -> PhotoPager(photos = photos, title = title)
                uiState.isLoading -> LoadingState()
                else -> EmptyState(stringResource(R.string.photo_none))
            }
        }
    }
}

@Composable
private fun PhotoPager(photos: List<String>, title: String) {
    val pagerState = rememberPagerState(pageCount = { photos.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(Dimens.ScreenPadding)
                .clip(MaterialTheme.shapes.medium)
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = photos[page],
                    contentDescription = stringResource(R.string.photo_of_place, title),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            // The dots sit on the photo, the way the design marks the position in the set.
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(Dimens.SpaceMedium),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
            ) {
                repeat(photos.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == pagerState.currentPage) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.ScreenPadding),
            contentAlignment = Alignment.Center
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    // currentPage counts from zero, so the label adds one for the reader.
                    text = stringResource(
                        R.string.gallery_counter,
                        pagerState.currentPage + 1,
                        photos.size
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        horizontal = Dimens.SpaceMedium,
                        vertical = Dimens.SpaceExtraSmall
                    )
                )
            }
        }
    }
}
