package com.drivepro.app.presentation.common

import com.drivepro.app.core.common.AppError
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.error_code_expired
import com.drivepro.app.resources.error_phone_banned
import com.drivepro.app.resources.error_phone_flood
import org.junit.Assert.assertEquals
import org.junit.Test

class AppErrorTextTest {

    @Test
    fun `sign-in failures read as sentences`() {
        assertEquals(
            Res.string.error_phone_banned,
            (AppError.PhoneNumberBanned.toUiText() as UiText.Resource).resource
        )
        assertEquals(
            Res.string.error_phone_flood,
            (AppError.PhoneNumberFlood.toUiText() as UiText.Resource).resource
        )
        assertEquals(
            Res.string.error_code_expired,
            (AppError.CodeExpired.toUiText() as UiText.Resource).resource
        )
    }
}
