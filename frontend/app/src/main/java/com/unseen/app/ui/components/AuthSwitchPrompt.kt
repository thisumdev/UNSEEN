package com.unseen.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// "Don't have an account? Register" on Login, and the mirror image of it on Register.
@Composable
fun AuthSwitchPrompt(
    question: String,
    action: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onActionClick) {
            Text(text = action, style = MaterialTheme.typography.labelLarge)
        }
    }
}
