package com.unseen.app.ui.screens.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.feature.saved.SavedUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.components.OfflineBanner
import com.unseen.app.ui.components.PlaceCard
import com.unseen.app.ui.theme.Dimens

// Screen 09: the member's bookmarks. It is a tab, so it has no back arrow.
@Composable
fun SavedPlacesScreen(
    uiState: SavedUiState,
    onOpenPlace: (String) -> Unit,
    onToggleSave: (Place) -> Unit,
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
            AppTopBar(
                title = stringResource(R.string.saved_title),
                titleStyle = MaterialTheme.typography.titleLarge,
                titleColor = MaterialTheme.colorScheme.primary
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Bookmarks are the part of the app that has to work offline, so the cache is
            // shown with a banner rather than an error when the refresh fails.
            if (uiState.errorMessage != null && uiState.places.isNotEmpty()) {
                OfflineBanner()
            }

            ListHeader(
                title = stringResource(R.string.saved_title),
                subtitle = stringResource(R.string.saved_offline_note),
                countLabel = stringResource(R.string.saved_count, uiState.places.size),
                subtitleIcon = R.drawable.ic_bookmark
            )

            when {
                uiState.places.isEmpty() && uiState.isLoading -> LoadingState()

                uiState.places.isEmpty() && uiState.errorMessage != null ->
                    ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                uiState.places.isEmpty() -> EmptyState(stringResource(R.string.saved_empty))

                else -> LazyColumn(
                    contentPadding = PaddingValues(Dimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge)
                ) {
                    items(uiState.places, key = { it.id }) { place ->
                        PlaceCard(
                            place = place,
                            onClick = { onOpenPlace(place.id) },
                            onToggleSave = { onToggleSave(place) }
                        )
                    }
                }
            }
        }
    }
}
