package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drivepro.app.domain.model.Country
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.CountryLoadState
import com.drivepro.app.presentation.onboarding.components.BlockedNetworkCard
import com.drivepro.app.presentation.onboarding.components.CountryField
import com.drivepro.app.presentation.onboarding.components.CountryPickerSheet
import com.drivepro.app.presentation.onboarding.components.ErrorAndAction
import com.drivepro.app.presentation.onboarding.components.NoteCard
import com.drivepro.app.presentation.onboarding.components.OnboardingField
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_include_country_code_like
import com.drivepro.app.resources.onboarding_number
import com.drivepro.app.resources.onboarding_phone_number
import com.drivepro.app.resources.onboarding_phone_number_telegram_account
import com.drivepro.app.resources.onboarding_phone_too_long
import com.drivepro.app.resources.onboarding_phone_too_short
import com.drivepro.app.resources.onboarding_phone_will_send
import com.drivepro.app.resources.onboarding_qr_sign_in
import com.drivepro.app.resources.onboarding_send_code
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PhoneStep(
    working: Boolean,
    error: UiText?,
    errorDetail: String?,
    registrationRequired: Boolean,
    countries: List<Country>,
    selectedCountry: Country?,
    countryLoadState: CountryLoadState,
    onLoadCountries: () -> Unit,
    onSelectCountry: (Country) -> Unit,
    onUseQrCode: () -> Unit,
    onOpenProxy: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var national by rememberSaveable { mutableStateOf("") }
    var picking by rememberSaveable { mutableStateOf(false) }
    var typedBeforeCountries by rememberSaveable { mutableStateOf(false) }
    val manual = countryLoadState == CountryLoadState.FAILED || typedBeforeCountries
    val callingCode = if (manual) "" else selectedCountry?.callingCode.orEmpty()
    val tooShort = national.isNotEmpty() && national.length < MIN_NATIONAL_DIGITS
    val tooLong = national.length > MAX_NATIONAL_DIGITS
    val plausible = national.length in MIN_NATIONAL_DIGITS..MAX_NATIONAL_DIGITS

    LaunchedEffect(Unit) { onLoadCountries() }

    OnboardingPage(
        icon = Icons.Filled.PhoneAndroid,
        title = stringResource(Res.string.onboarding_number),
        description = stringResource(Res.string.onboarding_phone_number_telegram_account)
    ) {
        NoteCard(icon = Icons.Filled.Info) {
            Text(
                text = stringResource(Res.string.onboarding_phone_will_send),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(18.dp))

        if (!manual) {
            CountryField(
                country = selectedCountry,
                loading = countryLoadState == CountryLoadState.LOADING,
                enabled = !working && countries.isNotEmpty(),
                onClick = { picking = true }
            )
            Spacer(Modifier.height(12.dp))
        }

        OnboardingField(
            value = national,
            onChange = { entry ->
                if (countryLoadState == CountryLoadState.LOADING) typedBeforeCountries = true
                national = entry.filter { it.isDigit() }.take(MAX_NATIONAL_DIGITS)
            },
            label = stringResource(Res.string.onboarding_phone_number),
            supportingText = when {
                manual -> stringResource(Res.string.onboarding_include_country_code_like)
                tooShort -> stringResource(Res.string.onboarding_phone_too_short)
                tooLong -> stringResource(Res.string.onboarding_phone_too_long)
                else -> null
            },
            isError = tooShort || tooLong,
            keyboardType = KeyboardType.Phone,
            enabled = !working,
            prefix = "+$callingCode"
        )

        ErrorAndAction(
            working = working,
            error = error,
            details = errorDetail,
            actionLabel = stringResource(Res.string.onboarding_send_code),
            enabled = plausible && !registrationRequired,
            onAction = { onSubmit("+$callingCode$national") }
        )

        TextButton(
            onClick = onUseQrCode,
            enabled = !working,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = Icons.Filled.QrCode2,
                contentDescription = null,
                modifier = Modifier.size(QR_BUTTON_ICON)
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.onboarding_qr_sign_in))
        }

        Spacer(Modifier.height(12.dp))
        BlockedNetworkCard(onOpenProxy = onOpenProxy)
    }

    if (picking) {
        CountryPickerSheet(
            countries = countries,
            onDismiss = { picking = false },
            onSelect = { country ->
                onSelectCountry(country)
                picking = false
            }
        )
    }
}

private val QR_BUTTON_ICON = 18.dp

/** E.164 allows up to fifteen digits, country code included. */
private const val MAX_NATIONAL_DIGITS = 15

/** Below six digits no national number is plausible, and Telegram would reject it anyway. */
private const val MIN_NATIONAL_DIGITS = 6
