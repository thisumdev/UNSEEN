package com.unseen.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.ui.theme.Dimens

// The top bar every admin screen uses: the title, the "Admin" badge and the log-out icon.
@Composable
fun AdminTopBar(
    title: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    AppTopBar(
        title = title,
        modifier = modifier,
        onBack = onBack,
        // The admin screens carry the large title, like the other root screens do.
        titleStyle = if (onBack == null) MaterialTheme.typography.titleLarge else null
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Text(
                text = stringResource(R.string.admin_badge),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(
                    horizontal = Dimens.SpaceSmall,
                    vertical = Dimens.SpaceExtraSmall
                )
            )
        }
        IconButton(onClick = onLogout) {
            Icon(
                painter = painterResource(R.drawable.ic_logout),
                contentDescription = stringResource(R.string.settings_log_out)
            )
        }
    }
}
