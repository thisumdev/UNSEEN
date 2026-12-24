package com.unseen.app.ui.screens.legal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ListHeader
import com.unseen.app.ui.theme.Dimens

// The guidelines, the privacy policy and the terms, opened from the sign-up checkbox and from
// Settings. It is plain text, so it has no ViewModel and no route file of its own.
@Composable
fun LegalScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.legal_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            ListHeader(
                title = stringResource(R.string.legal_heading),
                subtitle = stringResource(R.string.legal_subtitle),
                eyebrow = stringResource(R.string.legal_eyebrow),
                titleColor = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.legal_updated),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)
            )

            Section(
                title = stringResource(R.string.legal_guidelines_title),
                body = stringResource(R.string.legal_guidelines_body)
            )
            Section(
                title = stringResource(R.string.legal_privacy_title),
                body = stringResource(R.string.legal_privacy_body)
            )
            Section(
                title = stringResource(R.string.legal_terms_title),
                body = stringResource(R.string.legal_terms_body)
            )

            Spacer(Modifier.height(Dimens.SpaceLarge))
        }
    }
}

// One raised card per part, the same card the Settings and Filter screens use.
@Composable
private fun Section(title: String, body: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceSmall),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(Dimens.ScreenPadding)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
