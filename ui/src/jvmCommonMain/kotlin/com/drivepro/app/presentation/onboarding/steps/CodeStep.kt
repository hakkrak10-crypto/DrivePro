package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.drivepro.app.core.telegram.CodeDeliveryChannel
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import com.drivepro.app.presentation.onboarding.components.NoteCard
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_code
import com.drivepro.app.resources.onboarding_code_account
import com.drivepro.app.resources.onboarding_code_change_number
import com.drivepro.app.resources.onboarding_code_digits
import com.drivepro.app.resources.onboarding_code_missing_devices
import com.drivepro.app.resources.onboarding_code_missing_number
import com.drivepro.app.resources.onboarding_code_missing_title
import com.drivepro.app.resources.onboarding_code_missing_wait
import com.drivepro.app.resources.onboarding_code_resend_in
import com.drivepro.app.resources.onboarding_code_sent
import com.drivepro.app.resources.onboarding_code_where_title
import com.drivepro.app.resources.onboarding_enter_code
import com.drivepro.app.resources.onboarding_resend_code
import com.drivepro.app.resources.onboarding_verify
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CodeStep(
    working: Boolean,
    error: UiText?,
    errorDetail: String?,
    phoneNumber: String,
    channel: CodeDeliveryChannel,
    codeLength: Int?,
    resendRemainingSeconds: Int,
    onSubmit: (String) -> Unit,
    onResend: () -> Unit,
    onChangeNumber: () -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }
    val complete = codeLength?.let { code.length == it } ?: code.isNotBlank()
    val provenance = codeDeliveryText(channel, phoneNumber)
    val numberShown = phoneNumber.isNotBlank() && provenance.contains(phoneNumber)

    OnboardingPage(
        icon = Icons.Filled.Sms,
        title = stringResource(Res.string.onboarding_enter_code),
        description = stringResource(Res.string.onboarding_code_sent)
    ) {
        NoteCard(icon = Icons.Filled.Sms, title = stringResource(Res.string.onboarding_code_where_title)) {
            Text(
                text = boldTarget(provenance, phoneNumber),
                style = MaterialTheme.typography.bodySmall
            )

            if (!numberShown && phoneNumber.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = boldTarget(
                        stringResource(Res.string.onboarding_code_account, phoneNumber),
                        phoneNumber
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        OnboardingField(
            value = code,
            onChange = { input ->
                code = input.filter(Char::isDigit).let {
                    if (codeLength != null) it.take(codeLength) else it
                }
            },
            label = stringResource(Res.string.onboarding_code),
            supportingText = codeLength
                ?.takeIf { code.isNotEmpty() && code.length < it }
                ?.let { stringResource(Res.string.onboarding_code_digits, it) },
            isError = codeLength?.let { code.isNotEmpty() && code.length < it } ?: false,
            keyboardType = KeyboardType.NumberPassword,
            enabled = !working
        )

        ErrorAndAction(
            working = working,
            error = error,
            details = errorDetail,
            actionLabel = stringResource(Res.string.onboarding_verify),
            enabled = complete,
            onAction = { onSubmit(code) }
        )

        ResendButton(
            working = working,
            remainingSeconds = resendRemainingSeconds,
            onResend = onResend,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(14.dp))

        NoteCard(icon = Icons.Filled.Schedule, title = stringResource(Res.string.onboarding_code_missing_title)) {
            MissingCodeLine(stringResource(Res.string.onboarding_code_missing_devices))
            MissingCodeLine(stringResource(Res.string.onboarding_code_missing_number))
            MissingCodeLine(stringResource(Res.string.onboarding_code_missing_wait))

            TextButton(
                onClick = onChangeNumber,
                enabled = !working,
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                Text(stringResource(Res.string.onboarding_code_change_number))
            }
        }
    }
}

@Composable
private fun ResendButton(
    working: Boolean,
    remainingSeconds: Int,
    onResend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val waiting = remainingSeconds > 0

    TextButton(
        onClick = onResend,
        enabled = !working && !waiting,
        modifier = modifier
    ) {
        if (waiting) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                modifier = Modifier.size(RESEND_ICON)
            )
            Spacer(Modifier.size(6.dp))
            Text(stringResource(Res.string.onboarding_code_resend_in, countdown(remainingSeconds)))
        } else {
            Text(stringResource(Res.string.onboarding_resend_code))
        }
    }
}

@Composable
private fun MissingCodeLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

/** The number is the one thing the user must be able to check at a glance, so it is bold. */
private fun boldTarget(sentence: String, target: String): AnnotatedString = buildAnnotatedString {
    val index = if (target.isBlank()) -1 else sentence.indexOf(target)
    if (index < 0) {
        append(sentence)
        return@buildAnnotatedString
    }

    append(sentence.substring(0, index))
    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)) {
        append(target)
    }
    append(sentence.substring(index + target.length))
}

private fun countdown(seconds: Int): String =
    "%d:%02d".format(seconds / 60, seconds % 60)

private val RESEND_ICON = 16.dp
