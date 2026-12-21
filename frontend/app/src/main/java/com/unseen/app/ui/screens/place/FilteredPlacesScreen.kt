package com.unseen.app.ui.screens.place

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.feature.feed.FilterUiState
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.AppDropdownField
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.components.PlaceCard
import com.unseen.app.ui.theme.Dimens

// Screen 04: narrow the community list by province and category. No text search, as the spec says.
// The form itself lives in a sheet that slides up from the bottom, and both pickers take up to
// three values.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilteredPlacesScreen(
    uiState: FilterUiState,
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    onProvinceSelected: (Province) -> Unit,
    onCategorySelected: (PlaceCategory) -> Unit,
    onRemoveProvince: (Province) -> Unit,
    onRemoveCategory: (PlaceCategory) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    onToggleSave: (Place) -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = uiState.message?.let { stringResource(it) }

    // Whether the sheet is up is pure UI, so it stays here instead of in the ViewModel.
    var sheetOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onMessageShown()
        }
    }

    val appliedCount = uiState.appliedProvinces.size + uiState.appliedCategories.size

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

            Button(
                onClick = { sheetOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenPadding)
                    .height(Dimens.TouchTarget),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_filter),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.IconSize)
                )
                Text(
                    text = if (appliedCount == 0) {
                        stringResource(R.string.filter_open_sheet)
                    } else {
                        stringResource(R.string.filter_open_sheet_count, appliedCount)
                    },
                    modifier = Modifier.padding(start = Dimens.SpaceSmall)
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))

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

    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            FilterSheet(
                uiState = uiState,
                onProvinceSelected = onProvinceSelected,
                onCategorySelected = onCategorySelected,
                onRemoveProvince = onRemoveProvince,
                onRemoveCategory = onRemoveCategory,
                onApply = {
                    onApply()
                    sheetOpen = false
                },
                onClear = {
                    onClear()
                    sheetOpen = false
                }
            )
        }
    }
}

// The filter form: both pickers are dropdowns, and what has been picked sits under each one
// as a chip that can be dropped again.
@Composable
private fun FilterSheet(
    uiState: FilterUiState,
    onProvinceSelected: (Province) -> Unit,
    onCategorySelected: (PlaceCategory) -> Unit,
    onRemoveProvince: (Province) -> Unit,
    onRemoveCategory: (PlaceCategory) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.ScreenPadding)
    ) {
        Text(
            text = stringResource(R.string.filter_sheet_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.filter_pick_up_to_three),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Dimens.SpaceMedium))
        AppDropdownField(
            label = stringResource(R.string.filter_province_label),
            selectedText = if (uiState.selectedProvinces.isEmpty()) {
                stringResource(R.string.filter_all_provinces)
            } else {
                uiState.selectedProvinces.joinToString { it.apiName }
            },
            options = Province.entries.map { it.apiName },
            onSelect = { index -> onProvinceSelected(Province.entries[index]) }
        )
        PickedChips(
            labels = uiState.selectedProvinces.map { it.apiName },
            onRemove = { index -> onRemoveProvince(uiState.selectedProvinces[index]) }
        )

        Spacer(Modifier.height(Dimens.SpaceMedium))
        AppDropdownField(
            label = stringResource(R.string.filter_category_label),
            selectedText = if (uiState.selectedCategories.isEmpty()) {
                stringResource(R.string.filter_all_categories)
            } else {
                uiState.selectedCategories.joinToString { it.apiName }
            },
            options = PlaceCategory.entries.map { it.apiName },
            onSelect = { index -> onCategorySelected(PlaceCategory.entries[index]) }
        )
        PickedChips(
            labels = uiState.selectedCategories.map { it.apiName },
            onRemove = { index -> onRemoveCategory(uiState.selectedCategories[index]) }
        )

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

@Composable
private fun PickedChips(labels: List<String>, onRemove: (Int) -> Unit) {
    if (labels.isEmpty()) return

    Spacer(Modifier.height(Dimens.SpaceSmall))
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
        labels.forEachIndexed { index, label ->
            AppChip(text = label, onRemove = { onRemove(index) })
        }
    }
}
