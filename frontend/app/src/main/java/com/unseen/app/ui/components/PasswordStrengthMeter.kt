package com.unseen.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unseen.app.R
import com.unseen.app.feature.auth.PasswordStrength
import com.unseen.app.ui.theme.Dimens

// Three bars under the password field on Register. The number of filled bars and the colour
// both come from the strength the ViewModel worked out.
@Composable
fun PasswordStrengthMeter(strength: PasswordStrength, modifier: Modifier = Modifier) {
    if (strength == PasswordStrength.NONE) return

    val filled = when (strength) {
        PasswordStrength.WEAK -> 1
        PasswordStrength.MEDIUM -> 2
        else -> 3
    }
    val colour = when (strength) {
        PasswordStrength.WEAK -> MaterialTheme.colorScheme.error
        PasswordStrength.MEDIUM -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val label = when (strength) {
        PasswordStrength.WEAK -> R.string.password_strength_weak
        PasswordStrength.MEDIUM -> R.string.password_strength_medium
        else -> R.string.password_strength_strong
    }

    Column(modifier = modifier.fillMaxWidth().padding(top = Dimens.SpaceExtraSmall)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceExtraSmall)) {
            repeat(3) { index ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            color = if (index < filled) {
                                colour
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            shape = RoundedCornerShape(2.dp)
                        )
                ) {}
            }
        }
        Text(
            text = stringResource(R.string.password_strength) + ": " + stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = colour,
            modifier = Modifier.padding(top = Dimens.SpaceExtraSmall)
        )
    }
}
