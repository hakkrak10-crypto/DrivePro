package com.drivepro.app.presentation.onboarding

import com.drivepro.app.presentation.common.UiText

import com.drivepro.app.core.telegram.CodeDeliveryChannel
import com.drivepro.app.domain.model.Country
import com.drivepro.app.domain.model.DriveChannel

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val working: Boolean = false,
    val error: UiText? = null,
    val errorDetail: String? = null,
    val codePhoneNumber: String = "",
    val codeChannel: CodeDeliveryChannel = CodeDeliveryChannel.TELEGRAM_APP,
    val codeLength: Int? = null,
    val resendRemainingSeconds: Int = 0,
    val passwordHint: String? = null,
    val registrationRequired: Boolean = false,
    val qrLink: String? = null,
    val qrMode: Boolean = false,
    val countries: List<Country> = emptyList(),
    val countryLoadState: CountryLoadState = CountryLoadState.LOADING,
    val selectedCountry: Country? = null,
    val channels: List<DriveChannel> = emptyList(),
    val selectedChatId: Long? = null,
    val channelCreated: Boolean = false,
    val backupDcim: Boolean = true,
    val cameraFolderAvailable: Boolean = true,
    val backupConditionsAvailable: Boolean = true,
    val backupPictures: Boolean = true,
    val backupMovies: Boolean = false,
    val autoBackupEnabled: Boolean = true,
    val wifiOnly: Boolean = false,
    val finishing: Boolean = false
)
