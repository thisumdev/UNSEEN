package com.unseen.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.shape.CircleShape
import com.unseen.app.R
import com.unseen.app.feature.auth.LoginUiState
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppLogoStacked
import com.unseen.app.ui.components.AppTextField
import com.unseen.app.ui.components.AuthSwitchPrompt
import com.unseen.app.ui.theme.Dimens
import com.unseen.app.ui.theme.UnseenTheme

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleKeepSignedIn: () -> Unit,
    onSubmit: () -> Unit,
    onGoToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            // Scrollable so the form still works on a small phone or with a large system font.
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(Dimens.SpaceLarge))
        AppLogoStacked()
        Spacer(Modifier.height(Dimens.SpaceSmall))
        // The design sets the tagline in a small pill under the wordmark.
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
                text = stringResource(R.string.app_tagline).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = Dimens.SpaceMedium,
                    vertical = Dimens.SpaceExtraSmall
                )
            )
        }

        Spacer(Modifier.height(Dimens.SpaceLarge))
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Dimens.SpaceSmall))
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Dimens.SpaceLarge))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
            ) {
                AppTextField(
                    label = stringResource(R.string.field_email),
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    placeholder = stringResource(R.string.hint_email),
                    leadingIcon = R.drawable.ic_mail,
                    keyboardType = KeyboardType.Email,
                    error = uiState.emailError?.let { stringResource(it) }
                )

                AppTextField(
                    label = stringResource(R.string.field_password),
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    placeholder = stringResource(R.string.field_password),
                    leadingIcon = R.drawable.ic_lock,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true,
                    passwordVisible = uiState.passwordVisible,
                    onToggleVisibility = onTogglePasswordVisibility,
                    error = uiState.passwordError?.let { stringResource(it) }
                )

                // Keeps the session alive until a manual log out; otherwise it expires when idle.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleKeepSignedIn),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
                ) {
                    Checkbox(
                        checked = uiState.keepSignedIn,
                        onCheckedChange = { onToggleKeepSignedIn() }
                    )
                    Text(
                        text = stringResource(R.string.login_keep_signed_in),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                AppButton(
                    text = stringResource(R.string.login_action),
                    onClick = onSubmit,
                    isLoading = uiState.isLoading
                )
            }
        }

        Spacer(Modifier.height(Dimens.SpaceMedium))
        AuthSwitchPrompt(
            question = stringResource(R.string.login_no_account),
            action = stringResource(R.string.register_action),
            onActionClick = onGoToRegister
        )
        Spacer(Modifier.height(Dimens.SpaceLarge))
    }
}

// Previews: the screen is stateless, so Android Studio can draw it from a plain UiState.
@Preview(name = "Login - light", showBackground = true)
@Preview(name = "Login - dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginScreenPreview() {
    UnseenTheme {
        Surface {
            LoginScreen(
                uiState = LoginUiState(email = "kavinda@unseen.lk", password = "hiddenplaces"),
                onEmailChange = {},
                onPasswordChange = {},
                onTogglePasswordVisibility = {},
                onToggleKeepSignedIn = {},
                onSubmit = {},
                onGoToRegister = {}
            )
        }
    }
}
