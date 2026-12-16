package com.unseen.app.feature.admin.reports

import com.unseen.app.core.domain.model.ReportedPost

// What the Reported Posts queue draws. Admin data is never cached, so an empty list with an
// error means there is nothing at all to show and the No Network screen takes over.
data class ReportedPostsUiState(
    val posts: List<ReportedPost> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val showNoNetwork: Boolean = false
)
