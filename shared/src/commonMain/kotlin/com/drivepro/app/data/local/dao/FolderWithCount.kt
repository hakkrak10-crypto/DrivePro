package com.drivepro.app.data.local.dao

import androidx.room.Embedded
import com.drivepro.app.data.local.entity.FolderEntity

data class FolderWithCount(
    @Embedded val folder: FolderEntity,
    val fileCount: Int,
    val folderCount: Int
)
