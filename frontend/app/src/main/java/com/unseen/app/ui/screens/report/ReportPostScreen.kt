package com.unseen.app.ui.screens.report

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.unseen.app.ui.components.AppTextField
import com.unseen.app.R
import com.unseen.app.core.domain.model.ReportReason
import com.unseen.app.feature.report.ReportUiState
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.theme.Dimens

// Screen 13: pick one of the five reasons, add optional details, send it to the moderators.
@Composable
fun ReportPostScreen(
    uiState: ReportUiState,
    onBack: () -> Unit,
    onReasonSelected: (ReportReason) -> Unit,
    onDetailsChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onDismissDialog: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            // The design keeps the large title on Report Post even though it has a back arrow.
            AppTopBar(
                title = stringResource(R.string.report_title),
                onBack = onBack,
                titleStyle = MaterialTheme.typography.titleLarge
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding)
        ) {
            if (uiState.isSent) {
                SentState(onDone = onDone)
                return@Column
            }

            uiState.place?.let { place ->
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
                            modifier = Modifier.size(64.dp),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            place.photoUrls.firstOrNull()?.let { cover ->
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
                        Column {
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
                Spacer(Modifier.height(Dimens.SpaceLarge))
            }

            Text(
                text = stringResource(R.string.report_question),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))

            ReportReason.entries.forEach { reason ->
                Spacer(Modifier.height(Dimens.SpaceSmall))
                ReasonRow(
                    label = reasonLabel(reason),
                    selected = uiState.reason == reason,
                    onClick = { onReasonSelected(reason) }
                )
            }

            if (uiState.reasonError != null) {
                Text(
                    text = stringResource(uiState.reasonError),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AppTextField(
                label = stringResource(R.string.report_details_label),
                value = uiState.details,
                onValueChange = onDetailsChange,
                placeholder = stringResource(R.string.report_details_hint),
                singleLine = false,
                helperText = stringResource(
                    R.string.report_details_counter,
                    uiState.details.length
                )
            )

            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            AppButton(
                text = stringResource(R.string.report_submit),
                onClick = onSubmit,
                isLoading = uiState.isSending
            )
        }
    }

    // D6 from the specification.
    if (uiState.showConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_report_title),
            message = stringResource(R.string.dialog_report_message),
            confirmText = stringResource(R.string.action_submit),
            cancelText = stringResource(R.string.action_cancel),
            onConfirm = onConfirmSubmit,
            onDismiss = onDismissDialog
        )
    }
}

@Composable
private fun SentState(onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(Dimens.SpaceLarge))
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(Modifier.height(Dimens.SpaceLarge))
        Text(
            text = stringResource(R.string.report_sent_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(Dimens.SpaceSmall))
        Text(
            text = stringResource(R.string.report_sent_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Dimens.SpaceLarge))
        AppButton(text = stringResource(R.string.action_done), onClick = onDone)
    }
}

@Composable
private fun ReasonRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TouchTarget)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        // The chosen reason is tinted, the way the design marks the selection.
        color = if (selected) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            modifier = Modifier.padding(Dimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(
                    if (selected) R.drawable.ic_radio_on else R.drawable.ic_radio_off
                ),
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

// The reason text shown to the member; the value sent to the backend comes from the enum.
@Composable
private fun reasonLabel(reason: ReportReason): String = stringResource(
    when (reason) {
        ReportReason.INAPPROPRIATE_PHOTO -> R.string.report_reason_photo
        ReportReason.RESTRICTED_LOCATION -> R.string.report_reason_restricted
        ReportReason.WRONG_LOCATION -> R.string.report_reason_wrong_location
        ReportReason.SPAM -> R.string.report_reason_spam
        ReportReason.OTHER -> R.string.report_reason_other
    }
)
