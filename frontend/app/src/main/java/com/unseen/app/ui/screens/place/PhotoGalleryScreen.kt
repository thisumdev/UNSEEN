package com.unseen.app.ui.screens.place

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            AsyncImage(
                model = photos[page],
                contentDescription = stringResource(R.string.photo_of_place, title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.ScreenPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                // currentPage counts from zero, so the label adds one for the reader.
                text = stringResource(
                    R.string.gallery_counter,
                    pagerState.currentPage + 1,
                    photos.size
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
