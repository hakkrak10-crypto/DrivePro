package com.drivepro.app.presentation.common

import com.drivepro.app.domain.model.DriveFile
import com.drivepro.app.domain.model.FileSortField

fun DriveFile.dateFor(field: FileSortField): Long = when (field) {
    FileSortField.DATE_ADDED -> addedAt
    FileSortField.DATE_TAKEN -> createdAt
    else -> modifiedAt
}
