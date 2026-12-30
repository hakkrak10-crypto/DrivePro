package com.drivepro.app.core.telegram

import com.drivepro.app.core.common.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class TelegramErrorMappingTest {

    @Test
    fun `a banned number is not a raw telegram error`() {
        assertEquals(
            AppError.PhoneNumberBanned,
            TelegramException.from(400, "PHONE_NUMBER_BANNED").toAppError()
        )
    }

    @Test
    fun `too many numbers tried is not a raw telegram error`() {
        assertEquals(
            AppError.PhoneNumberFlood,
            TelegramException.from(400, "PHONE_NUMBER_FLOOD").toAppError()
        )
    }

    @Test
    fun `an expired code is not a raw telegram error`() {
        assertEquals(
            AppError.CodeExpired,
            TelegramException.from(400, "PHONE_CODE_EXPIRED").toAppError()
        )
    }

    @Test
    fun `an unknown failure keeps its raw text`() {
        assertEquals(
            AppError.TelegramError(400, "SOMETHING_NEW"),
            TelegramException.from(400, "SOMETHING_NEW").toAppError()
        )
    }
}
