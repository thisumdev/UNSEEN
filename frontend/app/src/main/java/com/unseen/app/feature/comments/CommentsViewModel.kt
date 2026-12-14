package com.unseen.app.feature.comments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.EngagementRepository
import com.unseen.app.core.domain.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsViewModel @Inject constructor(
    private val engagementRepository: EngagementRepository,
    private val placeRepository: PlaceRepository,
    authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String = savedStateHandle.get<String>("placeId").orEmpty()

    private val _uiState = MutableStateFlow(CommentsUiState())
    val uiState: StateFlow<CommentsUiState> = _uiState.asStateFlow()

    init {
        // The header is drawn from the cached place, so it appears before the comments load.
        viewModelScope.launch {
            placeRepository.observePlace(placeId)
                .catch { error -> println("[comments] could not read the cached place: $error") }
                .collect { place -> _uiState.update { it.copy(place = place) } }
        }
        viewModelScope.launch {
            authRepository.session.collect { session ->
                _uiState.update { it.copy(currentUserId = session?.userId.orEmpty()) }
            }
        }
        loadComments()
    }

    fun loadComments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            engagementRepository.comments(placeId).fold(
                onSuccess = { comments ->
                    _uiState.update { it.copy(isLoading = false, comments = comments) }
                },
                onFailure = { error ->
                    println("[comments] could not load the thread: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onInputChange(value: String) {
        _uiState.update { it.copy(input = value, errorMessage = null) }
    }

    fun onStartEdit(commentId: String, text: String) {
        _uiState.update { it.copy(editingCommentId = commentId, input = text) }
    }

    fun onCancelEdit() {
        _uiState.update { it.copy(editingCommentId = null, input = "") }
    }

    // Sends a new comment, or saves the one being edited.
    fun onSend() {
        val state = _uiState.value
        val text = state.input.trim()
        if (text.isEmpty() || text.length > MAX_COMMENT_LENGTH) {
            _uiState.update { it.copy(errorMessage = null, message = R.string.comments_invalid) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }
            val editingId = state.editingCommentId
            val result = if (editingId == null) {
                engagementRepository.addComment(placeId, text)
            } else {
                engagementRepository.editComment(placeId, editingId, text)
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            input = "",
                            editingCommentId = null,
                            message = if (editingId == null) {
                                R.string.comments_added
                            } else {
                                R.string.comments_updated
                            }
                        )
                    }
                    loadComments()
                },
                onFailure = { error ->
                    println("[comments] could not send the comment: ${error.message}")
                    _uiState.update { it.copy(isSending = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onDeleteClicked(commentId: String) {
        _uiState.update { it.copy(pendingDeleteId = commentId) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(pendingDeleteId = null) }
    }

    fun onConfirmDelete() {
        val commentId = _uiState.value.pendingDeleteId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(pendingDeleteId = null) }
            engagementRepository.deleteComment(placeId, commentId).fold(
                onSuccess = {
                    _uiState.update { it.copy(message = R.string.comments_deleted) }
                    loadComments()
                },
                onFailure = { error ->
                    println("[comments] could not delete the comment: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onToggleLike() {
        viewModelScope.launch {
            engagementRepository.toggleLike(placeId).onFailure { error ->
                println("[comments] like failed: ${error.message}")
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private companion object {
        // The backend refuses anything longer, so the screen stops it here.
        const val MAX_COMMENT_LENGTH = 500
    }
}
