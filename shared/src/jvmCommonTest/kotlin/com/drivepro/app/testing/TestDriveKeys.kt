package com.drivepro.app.testing

import com.drivepro.app.core.crypto.DriveKeys
import com.drivepro.app.core.crypto.WrappedKeyRepository
import com.drivepro.app.data.local.dao.StorageChannelDao
import com.drivepro.app.data.local.entity.StorageChannelEntity
import com.drivepro.app.domain.repository.SettingsRepository

internal fun testDriveKeys(
    keys: WrappedKeyRepository = unused(),
    settings: SettingsRepository = unused(),
    channelDao: StorageChannelDao = sharedKeyChannels(emptySet())
): DriveKeys = DriveKeys(keys, channelDao, settings)

internal fun sharedKeyChannels(chatIds: Set<Long>): StorageChannelDao =
    object : StorageChannelDao by unused() {
        override suspend fun ownKeyChatIds(): List<Long> = emptyList()
        override suspend fun sharedKeyChatIds(): List<Long> = chatIds.toList()
        override suspend fun shareKeyWithUntouchedDrives() = Unit
        override suspend fun byId(chatId: Long): StorageChannelEntity? = null
    }
