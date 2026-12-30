package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.drivepro.app.core.telegram.CodeDeliveryChannel
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_code
import com.drivepro.app.resources.onboarding_enter_code
import com.drivepro.app.resources.onboarding_resend_code
import com.drivepro.app.resources.onboarding_verify
import org.jetbrains.compose.resources.stringResource
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import androidx.compose.material.icons.filled.Sms

@Composable
internal fun CodeStep(
    working: Boolean,
    error: UiText?,
    phoneNumber: String,
    channel: CodeDeliveryChannel,
    codeLength: Int?,
    onSubmit: (String) -> Unit,
    onResend: () -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }

    OnboardingPage(
        icon = Icons.Filled.Sms,
        title = stringResource(Res.string.onboarding_enter_code),
        description = codeDeliveryText(channel, phoneNumber)
    ) {
        OnboardingField(
            value = code,
            onChange = { input ->
                code = input.filter(Char::isDigit).let {
                    if (codeLength != null) it.take(codeLength) else it
                }
            },
            label = stringResource(Res.string.onboarding_code),
            keyboardType = KeyboardType.NumberPassword,
            enabled = !working
        )

        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_verify),
            enabled = code.isNotBlank(),
            onAction = { onSubmit(code) }
        )

        TextButton(
            onClick = onResend,
            enabled = !working,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text(stringResource(Res.string.onboarding_resend_code)) }
    }
}
