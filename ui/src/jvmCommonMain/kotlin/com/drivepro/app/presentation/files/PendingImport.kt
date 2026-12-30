package com.drivepro.app.presentation.files

import com.drivepro.app.core.files.ImportedFile

data class PendingImport(
    val file: ImportedFile,
    val destination: String?,
    val clashingIds: List<String>
)
