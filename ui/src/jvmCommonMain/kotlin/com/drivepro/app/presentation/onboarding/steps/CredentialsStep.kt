package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import com.drivepro.app.presentation.onboarding.components.InstructionCard
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.presentation.onboarding.components.rememberClipboardReader
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_action_continue
import com.drivepro.app.resources.onboarding_api_hash
import com.drivepro.app.resources.onboarding_api_hash_hint
import com.drivepro.app.resources.onboarding_api_hash_invalid
import com.drivepro.app.resources.onboarding_api_id
import com.drivepro.app.resources.onboarding_api_id_hint
import com.drivepro.app.resources.onboarding_api_id_invalid
import com.drivepro.app.resources.onboarding_api_next_step
import com.drivepro.app.resources.onboarding_api_paste
import com.drivepro.app.resources.onboarding_api_reassurance_body
import com.drivepro.app.resources.onboarding_api_reassurance_title
import com.drivepro.app.resources.onboarding_api_site_note
import com.drivepro.app.resources.onboarding_api_subtitle
import com.drivepro.app.resources.onboarding_api_title
import com.drivepro.app.resources.onboarding_choose_api_dev_tools
import com.drivepro.app.resources.onboarding_copy_api_keys
import com.drivepro.app.resources.onboarding_my_telegram_org
import com.drivepro.app.resources.onboarding_open_dev_page
import org.jetbrains.compose.resources.stringResource

private const val MY_TELEGRAM_ORG = "https://my.telegram.org"
private const val API_ID_MAX_LENGTH = 9
private const val API_HASH_LENGTH = 32

/** TDLib stores api_id as a 32-bit integer, so nine digits is the widest useful value. */
private val API_ID_PATTERN = Regex("\\d{5,$API_ID_MAX_LENGTH}")

/** Telegram hands out a 32 character hexadecimal api_hash. */
private val API_HASH_PATTERN = Regex("[0-9a-fA-F]{$API_HASH_LENGTH}")

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CredentialsStep(
    working: Boolean,
    error: UiText?,
    errorDetail: String?,
    onSubmit: (String, String) -> Unit
) {
    var apiId by rememberSaveable { mutableStateOf("") }
    var apiHash by rememberSaveable { mutableStateOf("") }
    val uriHandler = LocalUriHandler.current
    val readClipboard = rememberClipboardReader()

    val trimmedId = apiId.trim()
    val trimmedHash = apiHash.trim()
    val idValid = API_ID_PATTERN.matches(trimmedId)
    val hashValid = API_HASH_PATTERN.matches(trimmedHash)

    OnboardingPage(
        icon = Icons.Filled.Key,
        title = stringResource(Res.string.onboarding_api_title),
        description = stringResource(Res.string.onboarding_api_subtitle)
    ) {
        ReassuranceNote()

        Spacer(Modifier.height(18.dp))

        InstructionCard(number = 1) {
            Column {
                Text(
                    text = stringResource(Res.string.onboarding_open_dev_page),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = { uriHandler.openUri(MY_TELEGRAM_ORG) },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(Res.string.onboarding_my_telegram_org))
                }
            }
        }

        InstructionCard(number = 2) {
            Text(
                text = stringResource(Res.string.onboarding_choose_api_dev_tools),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        InstructionCard(number = 3) {
            Text(
                text = stringResource(Res.string.onboarding_copy_api_keys),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = stringResource(Res.string.onboarding_api_site_note),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, top = 10.dp)
        )

        Spacer(Modifier.height(22.dp))

        OnboardingField(
            value = apiId,
            onChange = { typed -> apiId = typed.filter { it.isDigit() }.take(API_ID_MAX_LENGTH) },
            label = stringResource(Res.string.onboarding_api_id),
            supportingText = stringResource(
                if (trimmedId.isNotEmpty() && !idValid) {
                    Res.string.onboarding_api_id_invalid
                } else {
                    Res.string.onboarding_api_id_hint
                }
            ),
            isError = trimmedId.isNotEmpty() && !idValid,
            keyboardType = KeyboardType.Number,
            enabled = !working
        )

        Spacer(Modifier.height(12.dp))

        OnboardingField(
            value = apiHash,
            onChange = { typed -> apiHash = typed.filter { it.isLetterOrDigit() }.take(API_HASH_LENGTH) },
            label = stringResource(Res.string.onboarding_api_hash),
            supportingText = stringResource(
                if (trimmedHash.isNotEmpty() && !hashValid) {
                    Res.string.onboarding_api_hash_invalid
                } else {
                    Res.string.onboarding_api_hash_hint
                }
            ),
            isError = trimmedHash.isNotEmpty() && !hashValid,
            monospace = true,
            enabled = !working,
            trailing = {
                TextButton(
                    onClick = {
                        val pasted = readClipboard()
                            ?.filter { it.isLetterOrDigit() }
                            ?.take(API_HASH_LENGTH)
                        if (!pasted.isNullOrEmpty()) apiHash = pasted
                    }
                ) {
                    Text(stringResource(Res.string.onboarding_api_paste))
                }
            }
        )

        Text(
            text = stringResource(Res.string.onboarding_api_next_step),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 14.dp)
        )

        ErrorAndAction(
            working = working,
            error = error,
            details = errorDetail,
            actionLabel = stringResource(Res.string.onboarding_action_continue),
            enabled = idValid && hashValid,
            onAction = { onSubmit(trimmedId, trimmedHash) }
        )
    }
}

@Composable
private fun ReassuranceNote() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.size(12.dp))
            Column {
                Text(
                    text = stringResource(Res.string.onboarding_api_reassurance_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.onboarding_api_reassurance_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
