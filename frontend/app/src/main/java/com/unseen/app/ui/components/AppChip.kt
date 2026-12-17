package com.unseen.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.unseen.app.R
import com.unseen.app.ui.theme.Dimens

// A plain label chip, used for province and category on cards and on Place Details.
// Every chip in the design is a full pill, so the shape is fixed here rather than per caller.
@Composable
fun AppChip(
    text: String,
    modifier: Modifier = Modifier,
    // Reported counts and flagged members use the error tint instead of the plain one.
    container: androidx.compose.ui.graphics.Color? = null,
    content: androidx.compose.ui.graphics.Color? = null
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container ?: MaterialTheme.colorScheme.surfaceVariant,
        contentColor = content ?: MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceExtraSmall
            )
        )
    }
}

// The same chip when it can be picked, used by the category row on Filtered Places.
@Composable
fun AppFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, style = MaterialTheme.typography.labelMedium) },
        modifier = modifier,
        shape = CircleShape,
        // The design fills the chosen category solid green and puts a check in front of it.
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}
