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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.feature.feed.FeedUiState
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.AppDropdownField
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.components.OfflineBanner
import com.unseen.app.ui.components.PlaceCard
import com.unseen.app.ui.theme.Dimens

// Screen 03: the community feed. It only draws what the ViewModel gives it. The filter button
// opens a sheet from the bottom of this same screen, so there is no separate filter page.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onOpenPlace: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onProvinceSelected: (Province) -> Unit,
    onCategorySelected: (PlaceCategory) -> Unit,
    onRemoveProvince: (Province) -> Unit,
    onRemoveCategory: (PlaceCategory) -> Unit,
    onApplyFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onToggleSave: (Place) -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.message?.let { stringResource(it) }

    // Whether the sheet is up is pure UI, so it stays here instead of in the ViewModel.
    var sheetOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val appliedCount = uiState.appliedProvinces.size + uiState.appliedCategories.size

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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                title = stringResource(R.string.tab_home),
                leadingIcon = R.drawable.ic_explore,
                titleStyle = MaterialTheme.typography.titleLarge,
                titleColor = MaterialTheme.colorScheme.primary
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.feed_create_place)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // The cache is still worth showing when the refresh failed, so the banner explains it.
            if (uiState.errorMessage != null && uiState.places.isNotEmpty()) {
                OfflineBanner()
            }

            FeedBrandRow(
                filterCount = appliedCount,
                onOpenFilter = { sheetOpen = true }
            )

            ListHeader(
                title = stringResource(R.string.feed_title),
                subtitle = stringResource(R.string.feed_subtitle)
            )

            // What the member filtered by sits above the posts, so the shorter list is explained.
            if (appliedCount > 0) {
                AppliedFilters(
                    uiState = uiState,
                    onRemoveProvince = onRemoveProvince,
                    onRemoveCategory = onRemoveCategory
                )
            }

            when {
                uiState.places.isEmpty() && uiState.isLoading -> LoadingState()

                uiState.places.isEmpty() && uiState.errorMessage != null ->
                    ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                // An empty list means something different once a filter is on.
                uiState.places.isEmpty() -> EmptyState(
                    if (appliedCount > 0) {
                        stringResource(R.string.filter_no_matches)
                    } else {
                        stringResource(R.string.feed_empty)
                    }
                )

                // Dragging the list down refreshes it; onRetry is the same refresh the error
                // state uses, so a pull just re-runs it and new places arrive through Room.
                else -> PullToRefreshBox(
                    isRefreshing = uiState.isLoading,
                    onRefresh = onRetry
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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
                    onApplyFilters()
                    sheetOpen = false
                },
                onClear = {
                    onClearFilters()
                    sheetOpen = false
                }
            )
        }
    }
}

// The applied provinces and categories, plus how many places are left, shown above the posts.
// Dropping a chip here narrows differently straight away, without reopening the sheet.
@Composable
private fun AppliedFilters(
    uiState: FeedUiState,
    onRemoveProvince: (Province) -> Unit,
    onRemoveCategory: (PlaceCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
        ) {
            uiState.appliedProvinces.forEach { province ->
                AppChip(
                    text = province.apiName,
                    onRemove = { onRemoveProvince(province) }
                )
            }
            uiState.appliedCategories.forEach { category ->
                AppChip(
                    text = category.apiName,
                    onRemove = { onRemoveCategory(category) }
                )
            }
        }
        Text(
            text = stringResource(R.string.filter_result_count, uiState.places.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Dimens.SpaceExtraSmall)
        )
    }
}

// The filter form: both pickers are dropdowns, and what has been picked sits under each one
// as a chip that can be dropped again.
@Composable
private fun FilterSheet(
    uiState: FeedUiState,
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

// The design puts the UNSEEN wordmark and the filter button inside the page, under the top
// bar, rather than in the bar itself.
@Composable
private fun FeedBrandRow(filterCount: Int, onOpenFilter: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_unseen_logo),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .padding(start = Dimens.SpaceExtraSmall)
        )
        Surface(
            shape = CircleShape,
            // Filled once a filter is on, so the button itself says the feed is narrowed.
            color = if (filterCount > 0) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            shadowElevation = 2.dp
        ) {
            IconButton(onClick = onOpenFilter, modifier = Modifier.size(44.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_filter),
                    contentDescription = stringResource(R.string.feed_open_filter),
                    tint = if (filterCount > 0) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
