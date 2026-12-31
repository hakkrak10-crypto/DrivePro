package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_email_continue
import com.drivepro.app.resources.onboarding_email_description
import com.drivepro.app.resources.onboarding_email_label
import com.drivepro.app.resources.onboarding_email_title
import org.jetbrains.compose.resources.stringResource
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import androidx.compose.material.icons.filled.Email

@Composable
internal fun EmailAddressStep(
    working: Boolean,
    error: UiText?,
    errorDetail: String?,
    onSubmit: (String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }

    OnboardingPage(
        icon = Icons.Filled.Email,
        title = stringResource(Res.string.onboarding_email_title),
        description = stringResource(Res.string.onboarding_email_description)
    ) {
        OnboardingField(
            value = email,
            onChange = { email = it },
            label = stringResource(Res.string.onboarding_email_label),
            keyboardType = KeyboardType.Email,
            enabled = !working
        )

        ErrorAndAction(
            working = working,
            error = error,
            details = errorDetail,
            actionLabel = stringResource(Res.string.onboarding_email_continue),
            enabled = email.isNotBlank(),
            onAction = { onSubmit(email) }
        )
    }
}
