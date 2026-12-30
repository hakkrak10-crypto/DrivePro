package com.drivepro.app.presentation.home

import com.drivepro.app.domain.model.BackupSession

internal fun List<BackupSession>.ofDrive(chatId: Long?): BackupSession? =
    firstOrNull { it.chatId == chatId } ?: firstOrNull { it.chatId == null }
