package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import com.drivepro.app.presentation.onboarding.components.NoteCard
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_enter_password
import com.drivepro.app.resources.onboarding_password
import com.drivepro.app.resources.onboarding_password_hint
import com.drivepro.app.resources.onboarding_password_where_body
import com.drivepro.app.resources.onboarding_password_where_title
import com.drivepro.app.resources.onboarding_sign
import com.drivepro.app.resources.onboarding_two_step_verification
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PasswordStep(
    working: Boolean,
    error: UiText?,
    errorDetail: String?,
    hint: String?,
    onSubmit: (String) -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }

    OnboardingPage(
        icon = Icons.Filled.Lock,
        title = stringResource(Res.string.onboarding_two_step_verification),
        description = stringResource(Res.string.onboarding_enter_password)
    ) {
        NoteCard(
            icon = Icons.Filled.Lock,
            title = stringResource(Res.string.onboarding_password_where_title)
        ) {
            Text(
                text = stringResource(Res.string.onboarding_password_where_body),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(18.dp))

        hint?.let {
            Text(
                text = stringResource(Res.string.onboarding_password_hint, it),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        OnboardingField(
            value = password,
            onChange = { password = it },
            label = stringResource(Res.string.onboarding_password),
            keyboardType = KeyboardType.Password,
            password = true,
            enabled = !working
        )

        ErrorAndAction(
            working = working,
            error = error,
            details = errorDetail,
            actionLabel = stringResource(Res.string.onboarding_sign),
            enabled = password.isNotEmpty(),
            onAction = { onSubmit(password) }
        )
    }
}
