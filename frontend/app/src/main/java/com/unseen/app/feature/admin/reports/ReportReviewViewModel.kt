package com.unseen.app.feature.admin.reports

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.ReportDecision
import com.unseen.app.core.domain.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportReviewViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String = savedStateHandle["placeId"] ?: ""

    private val _uiState = MutableStateFlow(ReportReviewUiState())
    val uiState: StateFlow<ReportReviewUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            adminRepository.reportedPost(placeId).fold(
                onSuccess = { detail ->
                    println("[admin] review screen ready for $placeId")
                    _uiState.update {
                        it.copy(
                            place = detail.place,
                            reports = detail.reports,
                            isLoading = false
                        )
                    }
                },
                onFailure = { error ->
                    println("[admin] could not open $placeId: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onRemoveClicked() {
        _uiState.update { it.copy(dialog = ReviewDialog.REMOVE_POST) }
    }

    fun onKeepClicked() {
        _uiState.update { it.copy(dialog = ReviewDialog.KEEP_POST) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    // Both decisions close every open report on the post; only REMOVED also deletes it.
    fun onConfirmDialog() {
        val dialog = _uiState.value.dialog ?: return
        val decision = if (dialog == ReviewDialog.REMOVE_POST) {
            ReportDecision.REMOVED
        } else {
            ReportDecision.DISMISSED
        }

        viewModelScope.launch {
            _uiState.update { it.copy(dialog = null, isLoading = true) }
            adminRepository.resolveReports(placeId, decision).fold(
                onSuccess = {
                    println("[admin] $placeId resolved as $decision")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = if (decision == ReportDecision.REMOVED) {
                                R.string.admin_post_removed
                            } else {
                                R.string.admin_reports_closed
                            }
                        )
                    }
                },
                onFailure = { error ->
                    println("[admin] could not resolve $placeId: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    // The screen reports back once the snackbar has been read, and only then does the route
    // go back to the queue.
    fun onMessageShown() {
        _uiState.update { it.copy(message = null, isResolved = true) }
    }
}
