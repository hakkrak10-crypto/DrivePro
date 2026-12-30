package com.drivepro.app.presentation.platform

import kotlinx.coroutines.flow.Flow

interface PowerSaveMonitor {

    val powerSaving: Flow<Boolean>
}
