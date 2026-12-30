package com.drivepro.app.presentation.settings

import com.drivepro.app.core.telegram.TelegramConnectionState
import com.drivepro.app.core.telegram.TelegramUser
import com.drivepro.app.domain.model.UserPreferences
import com.drivepro.app.domain.repository.CacheStats

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val user: TelegramUser? = null,
    val connection: TelegramConnectionState = TelegramConnectionState.CONNECTING,
    val cacheStats: CacheStats = CacheStats(0, 0, 0, 0, 0),
    val syncing: Boolean = false,
    val loading: Boolean = true
)
