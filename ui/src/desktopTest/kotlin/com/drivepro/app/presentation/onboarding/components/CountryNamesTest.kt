package com.drivepro.app.presentation.onboarding.components

import com.drivepro.app.domain.model.Country
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CountryNamesTest {

    private val morocco = Country(isoCode = "MA", name = "Morocco", callingCode = "212")

    @Test
    fun `a country name follows the app language`() {
        assertEquals("Maroc", morocco.localized(Locale.FRANCE).name)
        assertEquals("Morocco", morocco.localized(Locale.ENGLISH).name)
    }

    @Test
    fun `a country name is translated in arabic too`() {
        val arabic = morocco.localized(Locale.forLanguageTag("ar")).name

        assertNotEquals("Morocco", arabic)
        assertTrue(arabic.isNotBlank())
    }

    @Test
    fun `an unknown region keeps the telegram name`() {
        val unknown = Country(isoCode = "ZZ", name = "Nowhere", callingCode = "999")

        assertEquals("Nowhere", unknown.localized(Locale.FRANCE).name)
    }
}
