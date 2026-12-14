package com.unseen.app.feature.report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.ReportReason
import com.unseen.app.core.domain.repository.PlaceRepository
import com.unseen.app.core.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    placeRepository: PlaceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String = savedStateHandle.get<String>("placeId").orEmpty()

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        // The header names the post being reported, read from the cache.
        viewModelScope.launch {
            placeRepository.observePlace(placeId)
                .catch { error -> println("[report] could not read the cached place: $error") }
                .collect { place -> _uiState.update { it.copy(place = place) } }
        }
    }

    fun onReasonSelected(reason: ReportReason) {
        _uiState.update { it.copy(reason = reason, reasonError = null, errorMessage = null) }
    }

    fun onDetailsChange(value: String) {
        if (value.length <= MAX_DETAILS_LENGTH) {
            _uiState.update { it.copy(details = value) }
        }
    }

    // D6: a reason has to be picked before the confirmation appears.
    fun onSubmit() {
        if (_uiState.value.reason == null) {
            println("[report] blocked: no reason picked")
            _uiState.update { it.copy(reasonError = R.string.error_reason_required) }
            return
        }
        _uiState.update { it.copy(showConfirm = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showConfirm = false) }
    }

    fun onConfirmSubmit() {
        val state = _uiState.value
        val reason = state.reason ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(showConfirm = false, isSending = true, errorMessage = null) }
            reportRepository.sendReport(placeId, reason, state.details).fold(
                onSuccess = {
                    println("[report] report sent for $placeId")
                    _uiState.update { it.copy(isSending = false, isSent = true) }
                },
                onFailure = { error ->
                    // The backend also refuses your own post and a second open report;
                    // its message is shown as it is.
                    println("[report] report failed: ${error.message}")
                    _uiState.update { it.copy(isSending = false, errorMessage = error.message) }
                }
            )
        }
    }

    private companion object {
        const val MAX_DETAILS_LENGTH = 300
    }
}
