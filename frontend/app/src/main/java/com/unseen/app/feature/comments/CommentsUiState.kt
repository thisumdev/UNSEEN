package com.unseen.app.feature.comments

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Comment
import com.unseen.app.core.domain.model.Place

// What the Comments & Reactions screen draws. currentUserId decides which comments show
// their Edit and Delete buttons, so one member can never touch another member's comment.
data class CommentsUiState(
    val place: Place? = null,
    val comments: List<Comment> = emptyList(),
    val currentUserId: String = "",
    val input: String = "",
    val editingCommentId: String? = null,
    val isLoading: Boolean = true,
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    // The comment waiting for the D5 confirmation, if any.
    val pendingDeleteId: String? = null,
    @param:StringRes val message: Int? = null
)
