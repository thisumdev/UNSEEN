package com.unseen.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.core.domain.model.Comment
import com.unseen.app.ui.theme.Dimens

// One comment in the thread. Edit and Delete only appear on your own comment, which matches
// the rule the backend enforces anyway.
@Composable
fun CommentItem(
    comment: Comment,
    isMine: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    // The API sends an ISO timestamp; the first ten characters are the date.
                    text = comment.createdAt.take(10),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(Dimens.SpaceExtraSmall))
            Text(text = comment.text, style = MaterialTheme.typography.bodyMedium)

            if (isMine) {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
                    TextButton(onClick = onEdit) {
                        Text(stringResource(R.string.action_edit))
                    }
                    TextButton(onClick = onDelete) {
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
