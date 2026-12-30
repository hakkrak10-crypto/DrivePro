package com.drivepro.app.data.repository

import com.drivepro.app.core.files.FileNameUtils
import com.drivepro.app.data.local.dao.FileDao

internal suspend fun FileDao.freeNameIn(
    folderId: String?,
    desired: String,
    excludeId: String? = null
): String {
    val taken = if (excludeId == null) {
        namesInFolder(folderId)
    } else {
        namesInFolderExcluding(folderId, excludeId)
    }

    return FileNameUtils.uniqueName(desired) { candidate ->
        taken.any { it.equals(candidate, ignoreCase = true) }
    }
}
