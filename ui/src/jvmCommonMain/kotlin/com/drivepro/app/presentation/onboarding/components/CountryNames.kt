package com.drivepro.app.presentation.onboarding.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocaleList
import com.drivepro.app.domain.model.Country
import java.text.Collator
import java.util.Locale

/**
 * TDLib hands out country names in English, so a French or Arabic screen would read "Morocco".
 * The ISO code is stable and the platform knows that country's name in every language.
 */
internal fun Country.localized(locale: Locale?): Country {
    if (locale == null) return this

    val region = isoCode.uppercase(Locale.ROOT)

    // ZZ and friends are not ISO regions: the platform would answer "unknown region" for them.
    if (region !in ISO_COUNTRIES) return this

    val display = runCatching {
        Locale.Builder().setRegion(region).build().getDisplayCountry(locale)
    }.getOrNull()

    return if (display.isNullOrBlank() || display.equals(isoCode, ignoreCase = true)) {
        this
    } else {
        copy(name = display)
    }
}

private val ISO_COUNTRIES: Set<String> = Locale.getISOCountries().toSet()

/** The language the app is showing right now, so a language change renames the list. */
@Composable
private fun rememberAppLocale(): Locale? {
    val appLocale = LocalLocaleList.current.localeList.firstOrNull()
    val language = appLocale?.language
    val region = appLocale?.region

    return remember(language, region) {
        language?.let {
            val tag = listOfNotNull(it, region).joinToString("-")
            runCatching { Locale.forLanguageTag(tag) }.getOrNull()
        }
    }
}

@Composable
internal fun localizedCountry(country: Country?): Country? {
    val locale = rememberAppLocale()
    return remember(country, locale) { country?.localized(locale) }
}

/** The picker sorts what it shows, so it sorts on the names the user can read. */
@Composable
internal fun rememberLocalizedCountries(countries: List<Country>): List<Country> {
    val locale = rememberAppLocale()

    return remember(countries, locale) {
        val collator = Collator.getInstance(locale ?: Locale.getDefault())
        countries
            .map { it.localized(locale) }
            .sortedWith { first, second -> collator.compare(first.name, second.name) }
    }
}
