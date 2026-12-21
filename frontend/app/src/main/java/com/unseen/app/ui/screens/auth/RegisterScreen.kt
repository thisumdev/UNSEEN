package com.unseen.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.unseen.app.R
import com.unseen.app.feature.auth.RegisterUiState
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppLogo
import com.unseen.app.ui.components.AppTextField
import com.unseen.app.ui.components.AuthSwitchPrompt
import com.unseen.app.ui.components.PasswordStrengthMeter
import com.unseen.app.ui.theme.Dimens
import com.unseen.app.ui.theme.UnseenTheme

@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onTermsChange: (Boolean) -> Unit,
    onOpenLegal: () -> Unit,
    onSubmit: () -> Unit,
    onGoToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
    ) {
        Spacer(Modifier.height(Dimens.SpaceSmall))
        AppLogo()

        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        AppTextField(
            label = stringResource(R.string.field_full_name),
            value = uiState.fullName,
            onValueChange = onFullNameChange,
            placeholder = stringResource(R.string.hint_full_name),
            leadingIcon = R.drawable.ic_person,
            error = uiState.nameError?.let { stringResource(it) }
        )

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
            placeholder = stringResource(R.string.hint_password_create),
            leadingIcon = R.drawable.ic_lock,
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = uiState.passwordVisible,
            onToggleVisibility = onTogglePasswordVisibility,
            error = uiState.passwordError?.let { stringResource(it) },
            helperText = stringResource(R.string.hint_password_length)
        )

        PasswordStrengthMeter(strength = uiState.passwordStrength)

        AppTextField(
            label = stringResource(R.string.field_confirm_password),
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = stringResource(R.string.hint_password_repeat),
            leadingIcon = R.drawable.ic_lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            // The confirmation follows whatever the password field is showing.
            isPassword = true,
            passwordVisible = uiState.passwordVisible,
            error = uiState.confirmPasswordError?.let { stringResource(it) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = uiState.acceptedTerms, onCheckedChange = onTermsChange)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.register_terms),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // The user has to be able to read what they are ticking, so this opens the
                // guidelines, the privacy policy and the terms.
                Text(
                    text = stringResource(R.string.register_terms_action),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onOpenLegal)
                )
            }
        }
        if (uiState.termsError != null) {
            Text(
                text = stringResource(uiState.termsError),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        AppButton(
            text = stringResource(R.string.action_continue),
            onClick = onSubmit,
            isLoading = uiState.isLoading
        )

        AuthSwitchPrompt(
            question = stringResource(R.string.register_have_account),
            action = stringResource(R.string.login_action),
            onActionClick = onGoToLogin
        )
        Spacer(Modifier.height(Dimens.SpaceSmall))
    }
}

// Previews: the screen is stateless, so Android Studio can draw it from a plain UiState.
@Preview(name = "Register - light", showBackground = true)
@Preview(name = "Register - dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegisterScreenPreview() {
    UnseenTheme {
        Surface {
            RegisterScreen(
                uiState = RegisterUiState(
                    fullName = "Kavinda Senanayake",
                    email = "kavinda@unseen.lk",
                    password = "hiddenplaces",
                    confirmPassword = "hiddenplaces",
                    acceptedTerms = true
                ),
                onFullNameChange = {},
                onEmailChange = {},
                onPasswordChange = {},
                onConfirmPasswordChange = {},
                onTogglePasswordVisibility = {},
                onTermsChange = {},
                onOpenLegal = {},
                onSubmit = {},
                onGoToLogin = {}
            )
        }
    }
}
