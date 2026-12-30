package com.drivepro.app.presentation.home

import com.drivepro.app.core.network.NetworkStatus
import com.drivepro.app.core.permissions.AppPermission
import com.drivepro.app.core.telegram.TelegramConnectionState
import com.drivepro.app.domain.model.BackupHold
import com.drivepro.app.domain.model.BackupSession
import com.drivepro.app.domain.model.DriveChannel

internal data class HomeMisc(
    val syncing: Boolean,
    val session: BackupSession?,
    val connection: TelegramConnectionState,
    val network: NetworkStatus,
    val missing: List<AppPermission>,
    val activeDrive: DriveChannel?,
    val autoBackupEnabled: Boolean,
    val appLockEnabled: Boolean,
    val showArchivedSection: Boolean,
    val showHiddenSection: Boolean,
    val showRecentSection: Boolean,
    val backupHold: BackupHold?
)
