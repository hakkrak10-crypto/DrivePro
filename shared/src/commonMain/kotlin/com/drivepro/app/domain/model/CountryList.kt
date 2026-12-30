package com.drivepro.app.domain.model

data class CountryList(
    val countries: List<Country>,
    val detected: Country?
)
