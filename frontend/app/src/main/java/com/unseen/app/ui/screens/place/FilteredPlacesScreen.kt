package com.unseen.app.ui.screens.place

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.feature.feed.FilterUiState
import com.unseen.app.ui.components.AppDropdownField
import com.unseen.app.ui.components.AppFilterChip
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.components.PlaceCard
import com.unseen.app.ui.theme.Dimens

// Screen 04: narrow the community list by province and category. No text search, as the spec says.
@Composable
fun FilteredPlacesScreen(
    uiState: FilterUiState,
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    onProvinceSelected: (Province?) -> Unit,
    onCategorySelected: (PlaceCategory?) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    onToggleSave: (Place) -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = uiState.message?.let { stringResource(it) }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onMessageShown()
        }
    }

    // The first entry means "do not narrow by province", so index 0 maps back to null.
    val provinceOptions = listOf(stringResource(R.string.filter_all_provinces)) +
        Province.entries.map { it.apiName }

    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(title = stringResource(R.string.filter_title), onBack = onBack)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            ListHeader(
                title = stringResource(R.string.filter_title),
                subtitle = stringResource(R.string.filter_subtitle),
                eyebrow = stringResource(R.string.filter_eyebrow),
                titleColor = MaterialTheme.colorScheme.primary
            )

            // The design keeps the whole filter form on one raised card.
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.ScreenPadding),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
            Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
                AppDropdownField(
                    label = stringResource(R.string.filter_province_label),
                    selectedText = uiState.selectedProvince?.apiName
                        ?: stringResource(R.string.filter_all_provinces),
                    options = provinceOptions,
                    onSelect = { index ->
                        onProvinceSelected(if (index == 0) null else Province.entries[index - 1])
                    }
                )

                Spacer(Modifier.height(Dimens.SpaceMedium))
                Text(
                    text = stringResource(R.string.filter_category_label),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
                ) {
                    PlaceCategory.entries.forEach { category ->
                        val selected = uiState.selectedCategory == category
                        AppFilterChip(
                            text = category.apiName,
                            selected = selected,
                            // Tapping the chosen category again clears it.
                            onClick = { onCategorySelected(if (selected) null else category) }
                        )
                    }
                }

                Spacer(Modifier.height(Dimens.SpaceMedium))
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
                    // The design draws Clear as a filled neutral block, not an outline.
                    Button(
                        onClick = onClear,
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.TouchTarget),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(stringResource(R.string.filter_clear))
                    }
                    Button(
                        onClick = onApply,
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.TouchTarget),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.filter_apply))
                    }
                }
            }
            }

            when {
                uiState.places.isEmpty() && uiState.isLoading -> LoadingState()

                uiState.places.isEmpty() && uiState.errorMessage != null ->
                    ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                uiState.places.isEmpty() -> EmptyState(stringResource(R.string.filter_no_matches))

                else -> {
                    Text(
                        text = stringResource(R.string.filter_result_count, uiState.places.size),
                        // The design sets the result count as a heading, not a caption.
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ScreenPadding)
                    )
                    LazyColumn(
                        contentPadding = PaddingValues(Dimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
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
}
