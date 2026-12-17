package com.unseen.app.ui.screens.admin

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.feature.admin.reports.ReportedPostsUiState
import com.unseen.app.ui.components.AdminTopBar
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.components.ReportedPostCard
import com.unseen.app.ui.theme.Dimens

// Screen 15: the review queue, most reported post first.
@Composable
fun ReportedPostsScreen(
    uiState: ReportedPostsUiState,
    onOpenReview: (String) -> Unit,
    onLogout: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            AdminTopBar(
                title = stringResource(R.string.admin_reports_title),
                onLogout = onLogout
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // The section heading sits right under the top strip whatever the list is doing,
            // so loading, empty and error all keep the same page title.
            ListHeader(
                title = stringResource(R.string.admin_reports_count, uiState.posts.size),
                subtitle = stringResource(R.string.admin_reports_subtitle)
            )
            when {
                uiState.isLoading && uiState.posts.isEmpty() -> LoadingState()

                uiState.posts.isEmpty() && uiState.errorMessage != null ->
                    ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                uiState.posts.isEmpty() -> EmptyState(stringResource(R.string.admin_reports_empty))

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(Dimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
                    ) {
                        items(uiState.posts, key = { it.placeId }) { post ->
                            ReportedPostCard(
                                post = post,
                                onReview = { onOpenReview(post.placeId) }
                            )
                        }
                    }
                }
            }
        }
    }
}
