package com.drivepro.app.presentation.home

import com.drivepro.app.domain.model.DriveChannel
import com.drivepro.app.domain.model.UserPreferences

internal data class HomeSettings(
    val prefs: UserPreferences,
    val syncing: Boolean,
    val activeDrive: DriveChannel?,
    val charging: Boolean
)
