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
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.report_title), onBack = onBack) }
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
                Text(text = place.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = place.exactLocation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Dimens.SpaceMedium))
            }

            Text(
                text = stringResource(R.string.report_question),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))

            ReportReason.entries.forEach { reason ->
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
            Text(
                text = stringResource(R.string.report_details_label),
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.height(Dimens.SpaceSmall))
            OutlinedTextField(
                value = uiState.details,
                onValueChange = onDetailsChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.TouchTarget),
                placeholder = { Text(stringResource(R.string.report_details_hint)) },
                singleLine = false,
                shape = MaterialTheme.shapes.medium
            )
            Text(
                text = stringResource(R.string.report_details_counter, uiState.details.length),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
    Column {
        Text(
            text = stringResource(R.string.report_sent_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(Dimens.SpaceSmall))
        Text(
            text = stringResource(R.string.report_sent_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Dimens.SpaceLarge))
        AppButton(text = stringResource(R.string.action_done), onClick = onDone)
    }
}

@Composable
private fun ReasonRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TouchTarget)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = Dimens.SpaceSmall)
        )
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
