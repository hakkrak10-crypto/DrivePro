package com.drivepro.app.data.repository

import com.drivepro.app.core.common.AppError
import com.drivepro.app.core.common.AppResult
import com.drivepro.app.core.telegram.TelegramAuthState
import com.drivepro.app.core.telegram.TelegramClient
import com.drivepro.app.core.telegram.TelegramConnectionState
import com.drivepro.app.core.telegram.TelegramCredentials
import com.drivepro.app.core.telegram.TelegramException
import com.drivepro.app.core.telegram.TelegramUser
import com.drivepro.app.domain.model.CountryList
import com.drivepro.app.domain.repository.ProxyRepository
import com.drivepro.app.domain.repository.SettingsRepository
import com.drivepro.app.domain.repository.TelegramAuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow

class TelegramAuthRepositoryImpl(
    private val telegramClient: TelegramClient,
    private val settingsRepository: SettingsRepository,
    private val proxyRepository: ProxyRepository
) : TelegramAuthRepository {

    override val authState: StateFlow<TelegramAuthState> = telegramClient.authState

    override val sessionRevoked: Flow<Unit> get() = telegramClient.sessionRevoked

    override val connectionState: StateFlow<TelegramConnectionState> =
        telegramClient.connectionState

    override fun hasCredentials(): Flow<Boolean> = flow {
        emit(settingsRepository.getTelegramCredentials() != null)
    }

    override suspend fun configure(credentials: TelegramCredentials): AppResult<Unit> {
        if (credentials.apiId <= 0 || credentials.apiHash.length < 16) {
            return AppResult.Failure(
                AppError.InvalidApiCredentials
            )
        }

        settingsRepository.setTelegramCredentials(credentials)
        return runTelegram {
            telegramClient.start(credentials)
            proxyRepository.applyActive()
        }
    }

    override suspend fun startFromStoredCredentials(): AppResult<Boolean> {
        val credentials = settingsRepository.getTelegramCredentials()
            ?: return if (settingsRepository.hasStoredTelegramCredentials()) {
                AppResult.Failure(AppError.InvalidApiCredentials)
            } else {
                AppResult.Success(false)
            }

        return when (val result = runTelegram {
            telegramClient.start(credentials)
            proxyRepository.applyActive()
        }) {
            is AppResult.Success -> AppResult.Success(true)
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
    }

    override suspend fun countries(): AppResult<CountryList> = try {
        val all = telegramClient.countries()
        val detectedCode = runCatching { telegramClient.detectedCountryCode() }.getOrNull()

        AppResult.Success(
            CountryList(
                countries = all,
                detected = detectedCode?.let { code ->
                    all.firstOrNull { it.isoCode.equals(code, ignoreCase = true) }
                }
            )
        )
    } catch (e: TelegramException) {
        AppResult.Failure(e.toAppError())
    }

    override suspend fun submitPhoneNumber(phoneNumber: String): AppResult<Unit> =
        runTelegram { telegramClient.submitPhoneNumber(phoneNumber) }

    override suspend fun requestQrCodeAuthentication(): AppResult<Unit> =
        runTelegram { telegramClient.requestQrCodeAuthentication() }

    override suspend fun restartAuthentication(): AppResult<Unit> =
        runTelegram { telegramClient.restartAuthentication() }

    override suspend fun submitEmailAddress(email: String): AppResult<Unit> =
        runTelegram { telegramClient.submitEmailAddress(email) }

    override suspend fun submitEmailCode(code: String): AppResult<Unit> =
        runTelegram { telegramClient.submitEmailCode(code) }

    override suspend fun submitCode(code: String): AppResult<Unit> =
        runTelegram { telegramClient.submitCode(code) }

    override suspend fun submitPassword(password: String): AppResult<Unit> =
        runTelegram { telegramClient.submitPassword(password) }

    override suspend fun resendCode(): AppResult<Unit> =
        runTelegram { telegramClient.resendCode() }

    override suspend fun logout(): AppResult<Unit> =
        runTelegram { telegramClient.logout() }

    override suspend fun getCurrentUser(): AppResult<TelegramUser> = try {
        AppResult.Success(telegramClient.getCurrentUser())
    } catch (e: TelegramException) {
        AppResult.Failure(e.toAppError())
    }

    private suspend inline fun runTelegram(block: suspend () -> Unit): AppResult<Unit> = try {
        block()
        AppResult.Success(Unit)
    } catch (e: TelegramException) {
        AppResult.Failure(e.toAppError())
    }

    private fun TelegramException.toAppError(): AppError = when {
        isRateLimit -> AppError.RateLimited(retryAfterSeconds ?: 0)
        code == 401 -> AppError.AuthenticationRequired

        message.contains("PHONE_NUMBER_INVALID") ->
            AppError.InvalidPhoneNumber

        message.contains("PHONE_CODE_INVALID") ->
            AppError.IncorrectCode

        message.contains("PASSWORD_HASH_INVALID") ->
            AppError.IncorrectPassword

        message.contains("API_ID_INVALID") ->
            AppError.InvalidApiCredentials

        else -> AppError.TelegramError(code, message)
    }
}
