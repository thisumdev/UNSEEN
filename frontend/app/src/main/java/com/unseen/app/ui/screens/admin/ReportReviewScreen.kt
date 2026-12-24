package com.unseen.app.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.ReportEntry
import com.unseen.app.feature.admin.reports.ReportReviewUiState
import com.unseen.app.feature.admin.reports.ReviewDialog
import com.unseen.app.ui.components.AdminTopBar
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.components.ErrorState
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 16: the whole reported post, every open report on it, and the two decisions.
@Composable
fun ReportReviewScreen(
    uiState: ReportReviewUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onRemoveClicked: () -> Unit,
    onKeepClicked: () -> Unit,
    onConfirmDialog: () -> Unit,
    onDismissDialog: () -> Unit,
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AdminTopBar(
                title = stringResource(R.string.admin_review_title),
                onLogout = onLogout,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            val place = uiState.place
            when {
                place == null && uiState.isLoading -> LoadingState()

                place == null -> ErrorState(
                    message = uiState.errorMessage ?: stringResource(R.string.details_not_found),
                    onRetry = onRetry
                )

                else -> ReviewBody(
                    place = place,
                    reports = uiState.reports,
                    onRemoveClicked = onRemoveClicked,
                    onKeepClicked = onKeepClicked
                )
            }
        }
    }

    // D9 and D10. Removing is destructive, so its button is Terracotta.
    if (uiState.dialog != null && uiState.place != null) {
        val isRemove = uiState.dialog == ReviewDialog.REMOVE_POST
        ConfirmDialog(
            title = stringResource(
                if (isRemove) R.string.dialog_remove_post_title else R.string.dialog_keep_post_title
            ),
            message = if (isRemove) {
                stringResource(R.string.dialog_remove_post_message, uiState.place.title)
            } else {
                stringResource(R.string.dialog_keep_post_message)
            },
            confirmText = stringResource(
                if (isRemove) R.string.admin_remove_post else R.string.admin_keep_post
            ),
            cancelText = stringResource(R.string.action_cancel),
            onConfirm = onConfirmDialog,
            onDismiss = onDismissDialog,
            destructive = isRemove
        )
    }
}

@Composable
private fun ReviewBody(
    place: Place,
    reports: List<ReportEntry>,
    onRemoveClicked: () -> Unit,
    onKeepClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
    ) {
        ReviewCoverPhoto(place.photoUrls.firstOrNull(), place.title)

        Text(text = place.title, style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
            AppChip(place.province)
            place.categories.forEach { category -> AppChip(category) }
        }

        Text(
            text = place.exactLocation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(
                R.string.details_shared_by,
                place.authorName,
                place.createdAt.take(10)
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = place.description, style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(Dimens.SpaceSmall))
        Text(
            text = stringResource(R.string.admin_reports_heading, reports.size),
            style = MaterialTheme.typography.titleMedium
        )

        reports.forEach { report -> ReportRow(report) }

        Spacer(Modifier.height(Dimens.SpaceMedium))
        AppButton(
            text = stringResource(R.string.admin_keep_post),
            onClick = onKeepClicked,
            modifier = Modifier.fillMaxWidth()
        )
        AppButton(
            text = stringResource(R.string.admin_remove_post),
            onClick = onRemoveClicked,
            modifier = Modifier.fillMaxWidth(),
            destructive = true
        )
    }
}

// One report: the reason, when it came in, the note and who sent it.
@Composable
private fun ReportRow(report: ReportEntry) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Column(modifier = Modifier.padding(Dimens.SpaceMedium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_flag),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(Dimens.SpaceExtraSmall))
                Text(
                    text = report.reason,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = Dimens.SpaceSmall)
                )
            }
            if (!report.details.isNullOrBlank()) {
                Text(text = report.details, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = stringResource(
                    R.string.admin_reported_by,
                    report.reporterName,
                    report.createdAt.take(10)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// The post may already have no photos left, so the admin still needs something to look at.
@Composable
private fun ReviewCoverPhoto(url: String?, title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f),
        contentAlignment = Alignment.Center
    ) {
        if (url == null) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_image),
                        contentDescription = stringResource(R.string.photo_none),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            AsyncImage(
                model = url,
                contentDescription = stringResource(R.string.photo_of_place, title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
