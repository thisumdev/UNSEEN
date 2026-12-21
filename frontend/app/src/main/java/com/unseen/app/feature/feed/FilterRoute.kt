package com.unseen.app.feature.feed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.place.FilteredPlacesScreen

@Composable
fun FilterRoute(
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    viewModel: FilterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FilteredPlacesScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenPlace = onOpenPlace,
        onProvinceSelected = viewModel::onProvinceSelected,
        onCategorySelected = viewModel::onCategorySelected,
        onRemoveProvince = viewModel::onRemoveProvince,
        onRemoveCategory = viewModel::onRemoveCategory,
        onApply = viewModel::onApply,
        onClear = viewModel::onClear,
        onToggleSave = viewModel::onToggleSave,
        onRetry = viewModel::onRetry,
        onMessageShown = viewModel::onMessageShown
    )
}
