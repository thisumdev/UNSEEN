package com.unseen.app.feature.report

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.ReportReason

// What the Report Post screen draws. isSent switches the form for the "report sent" state.
data class ReportUiState(
    val place: Place? = null,
    val reason: ReportReason? = null,
    val details: String = "",
    val isSending: Boolean = false,
    val isSent: Boolean = false,
    val showConfirm: Boolean = false,
    @param:StringRes val reasonError: Int? = null,
    val errorMessage: String? = null
)
