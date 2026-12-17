package com.unseen.app.feature.admin.reports

import com.unseen.app.core.domain.model.ReportedPost

// What the Reported Posts queue draws. Admin data is never cached, so an empty list with an
// error means the load failed and the screen shows the error state.
data class ReportedPostsUiState(
    val posts: List<ReportedPost> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
