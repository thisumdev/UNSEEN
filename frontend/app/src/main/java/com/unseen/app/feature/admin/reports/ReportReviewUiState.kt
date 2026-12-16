package com.unseen.app.feature.admin.reports

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.ReportEntry

// Which confirmation is on screen: D9 removes the post, D10 keeps it and closes its reports.
enum class ReviewDialog { REMOVE_POST, KEEP_POST }

// What the Report Review screen draws. isResolved turns true once the decision has been saved
// and its snackbar has been shown, which is the signal to go back to the queue.
data class ReportReviewUiState(
    val place: Place? = null,
    val reports: List<ReportEntry> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val dialog: ReviewDialog? = null,
    @param:StringRes val message: Int? = null,
    val isResolved: Boolean = false
)
