package com.drivepro.app.data.repository

data class FolderStatePull(
    val folderChanges: Int = 0,
    val changedOverrides: Set<Long> = emptySet()
)
