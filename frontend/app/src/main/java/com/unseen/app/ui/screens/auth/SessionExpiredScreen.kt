package com.unseen.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unseen.app.R
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.theme.Dimens
import com.unseen.app.ui.theme.UnseenTheme

// Shown when a stored session has gone stale: the user is already signed out by this point,
// so the only way on is the Log In button. Laid out like the No Network screen so the two match.
@Composable
fun SessionExpiredScreen(
    onGoToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Monogram()

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LockPod()

            Spacer(Modifier.height(Dimens.SpaceLarge))
            Text(
                text = stringResource(R.string.session_expired_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(
                text = stringResource(R.string.session_expired_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            StatusPill()
        }

        AppButton(
            text = stringResource(R.string.session_expired_action),
            onClick = onGoToLogin,
            modifier = Modifier.padding(bottom = Dimens.SpaceLarge)
        )
    }
}

@Composable
private fun Monogram() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = Dimens.SpaceLarge)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_unseen_logo),
                    contentDescription = stringResource(R.string.logo_description),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(Dimens.SpaceExtraSmall))
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 4.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The same three nested circles the No Network screen uses, with a padlock in the middle.
@Composable
private fun LockPod() {
    Box(contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(176.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {}
        Surface(
            modifier = Modifier.size(144.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.outline
        ) {}
        Surface(
            modifier = Modifier.size(112.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusPill() {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            modifier = Modifier.padding(
                horizontal = Dimens.SpaceMedium,
                vertical = Dimens.SpaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.session_expired_pill).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Session expired - light", showBackground = true)
@Preview(
    name = "Session expired - dark",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SessionExpiredScreenPreview() {
    UnseenTheme {
        Surface {
            SessionExpiredScreen(onGoToLogin = {})
        }
    }
}
