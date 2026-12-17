package com.unseen.app.feature.admin.reports

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.admin.ReportedPostsScreen

@Composable
fun ReportedPostsRoute(
    onOpenReview: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: ReportedPostsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Reloading on resume is what makes a removed or kept post disappear from the queue
    // when the admin comes back from Report Review.
    LifecycleResumeEffect(Unit) {
        viewModel.load()
        onPauseOrDispose { }
    }

    ReportedPostsScreen(
        uiState = uiState,
        onOpenReview = onOpenReview,
        onLogout = onLogout,
        onRetry = viewModel::load
    )
}
