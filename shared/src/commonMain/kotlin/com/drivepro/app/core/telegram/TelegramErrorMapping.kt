package com.drivepro.app.core.telegram

import com.drivepro.app.core.common.AppError

/**
 * Telegram answers sign-in with these strings; the UI shows a sentence instead, and keeps the raw
 * text for the Details section.
 */
internal fun TelegramException.toAppError(): AppError = when {
    isRateLimit -> AppError.RateLimited(retryAfterSeconds ?: 0)
    code == 401 -> AppError.AuthenticationRequired

    message.contains("PHONE_NUMBER_INVALID") ->
        AppError.InvalidPhoneNumber

    message.contains("PHONE_NUMBER_BANNED") ->
        AppError.PhoneNumberBanned

    message.contains("PHONE_NUMBER_FLOOD") ->
        AppError.PhoneNumberFlood

    message.contains("PHONE_CODE_EXPIRED") ->
        AppError.CodeExpired

    message.contains("PHONE_CODE_INVALID") ->
        AppError.IncorrectCode

    message.contains("PASSWORD_HASH_INVALID") ->
        AppError.IncorrectPassword

    message.contains("API_ID_INVALID") ->
        AppError.InvalidApiCredentials

    else -> AppError.TelegramError(code, message)
}
