package com.drivepro.app.core.transfer

import com.drivepro.app.data.local.dao.StorageChannelDao
import com.drivepro.app.domain.model.DriveChannel

class DriveLabels(
    private val channelDao: StorageChannelDao
) {

    suspend fun titled(title: String, chatId: Long?): String =
        labelOf(chatId)?.let { "$title · $it" } ?: title

    private suspend fun labelOf(chatId: Long?): String? {
        val channels = channelDao.all()
        if (channels.size < 2) return null

        return channels.firstOrNull { it.chatId == chatId }
            ?.let { DriveChannel.displayNameOf(it.title) }
    }
}
