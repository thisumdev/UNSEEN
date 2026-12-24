package com.unseen.app.ui.screens.comments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.feature.comments.CommentsUiState
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.CommentItem
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.components.EmptyState
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 08: the comment thread of one place, plus the like button for the post itself.
@Composable
fun CommentsScreen(
    uiState: CommentsUiState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onStartEdit: (String, String) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteClicked: (String) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDialog: () -> Unit,
    onToggleLike: () -> Unit,
    onRetry: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.message?.let { stringResource(it) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.comments_title), onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Header(uiState = uiState, onToggleLike = onToggleLike)

            Column(modifier = Modifier.weight(1f)) {
                when {
                    uiState.isLoading -> LoadingState()

                    uiState.comments.isEmpty() && uiState.errorMessage != null ->
                        ErrorState(message = uiState.errorMessage, onRetry = onRetry)

                    uiState.comments.isEmpty() -> EmptyState(stringResource(R.string.comments_empty))

                    else -> LazyColumn(
                        contentPadding = PaddingValues(Dimens.ScreenPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
                    ) {
                        items(uiState.comments, key = { it.id }) { comment ->
                            CommentItem(
                                comment = comment,
                                isMine = comment.authorId == uiState.currentUserId,
                                onEdit = { onStartEdit(comment.id, comment.text) },
                                onDelete = { onDeleteClicked(comment.id) }
                            )
                        }
                    }
                }
            }

            Composer(
                uiState = uiState,
                onInputChange = onInputChange,
                onSend = onSend,
                onCancelEdit = onCancelEdit
            )
        }
    }

    // D5 from the specification.
    if (uiState.pendingDeleteId != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_comment_title),
            message = stringResource(R.string.dialog_delete_comment_message),
            confirmText = stringResource(R.string.action_delete),
            cancelText = stringResource(R.string.action_cancel),
            destructive = true,
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDialog
        )
    }
}

// The design opens the screen with a small card for the place the thread belongs to.
@Composable
private fun Header(uiState: CommentsUiState, onToggleLike: () -> Unit) {
    val place = uiState.place ?: return
    val cover = place.photoUrls.firstOrNull()

    Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier.padding(Dimens.SpaceMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    if (cover != null) {
                        AsyncImage(
                            model = cover,
                            contentDescription = stringResource(
                                R.string.photo_of_place,
                                place.title
                            ),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                    Text(
                        text = place.exactLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(Dimens.SpaceMedium))
        // The two reactions read as one pair of pills: the heart is the button, the bubble is
        // just the count of the thread below.
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
            ReactionChip(
                iconRes = R.drawable.ic_favorite,
                text = place.likeCount.toString(),
                active = place.isLiked,
                contentDescription = stringResource(R.string.action_like),
                onClick = onToggleLike
            )
            ReactionChip(
                iconRes = R.drawable.ic_comment,
                text = place.commentCount.toString(),
                active = false,
                contentDescription = stringResource(R.string.comments_title),
                onClick = null
            )
        }
    }
}

// One pill for a reaction. A filled pill means the member has already liked the place, so a
// second tap takes the like back.
@Composable
private fun ReactionChip(
    iconRes: Int,
    text: String,
    active: Boolean,
    contentDescription: String,
    onClick: (() -> Unit)?
) {
    Surface(
        modifier = if (onClick == null) {
            Modifier.heightIn(min = Dimens.TouchTarget)
        } else {
            Modifier
                .heightIn(min = Dimens.TouchTarget)
                .clickable(onClick = onClick)
        },
        shape = CircleShape,
        color = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (active) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(18.dp)
            )
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun Composer(
    uiState: CommentsUiState,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onCancelEdit: () -> Unit
) {
    Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(Dimens.SpaceExtraSmall))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = uiState.input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Dimens.TouchTarget),
                placeholder = { Text(stringResource(R.string.comments_hint)) },
                shape = MaterialTheme.shapes.medium,
                enabled = !uiState.isSending
            )
            IconButton(onClick = onSend, enabled = !uiState.isSending) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = stringResource(R.string.comments_send)
                )
            }
        }

        // Only shown while an existing comment is being rewritten.
        if (uiState.editingCommentId != null) {
            TextButton(onClick = onCancelEdit, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.comments_cancel_edit))
            }
        }
    }
}
