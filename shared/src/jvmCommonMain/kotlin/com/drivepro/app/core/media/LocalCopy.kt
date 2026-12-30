package com.drivepro.app.core.media

import com.drivepro.app.core.telegram.TelegramFileInfo
import java.io.File

internal val TelegramFileInfo.hasLocalCopy: Boolean
    get() = isDownloadingCompleted && localPath?.let { File(it).isFile } == true

internal fun TelegramFileInfo.holds(position: Long, count: Long): Boolean {
    if (isDownloadingCompleted) return hasLocalCopy
    return position >= downloadOffset && position + count <= downloadOffset + downloadedPrefixSize
}
