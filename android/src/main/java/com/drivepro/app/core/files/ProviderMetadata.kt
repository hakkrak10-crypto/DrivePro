package com.drivepro.app.core.files

internal data class ProviderMetadata(
    val name: String,
    val size: Long,
    val modifiedAt: Long?
)
