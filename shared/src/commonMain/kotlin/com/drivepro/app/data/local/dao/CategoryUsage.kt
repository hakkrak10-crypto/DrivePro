package com.drivepro.app.data.local.dao

import com.drivepro.app.domain.model.FileCategory

data class CategoryUsage(
    val category: FileCategory,
    val fileCount: Int,
    val totalBytes: Long
)
