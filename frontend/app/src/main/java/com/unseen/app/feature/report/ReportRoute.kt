package com.unseen.app.feature.report

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.report.ReportPostScreen

@Composable
fun ReportRoute(
    onBack: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReportPostScreen(
        uiState = uiState,
        onBack = onBack,
        onReasonSelected = viewModel::onReasonSelected,
        onDetailsChange = viewModel::onDetailsChange,
        onSubmit = viewModel::onSubmit,
        onConfirmSubmit = viewModel::onConfirmSubmit,
        onDismissDialog = viewModel::onDismissDialog,
        onDone = onBack
    )
}
