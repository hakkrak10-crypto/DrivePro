package com.drivepro.app.presentation.search

import com.drivepro.app.domain.model.FileCategory
import com.drivepro.app.domain.model.FileSortField
import com.drivepro.app.domain.model.SortDirection

data class SearchFilters(
    val category: FileCategory? = null,
    val backedUpOnly: Boolean = false,
    val notBackedUpOnly: Boolean = false,
    val minSizeMb: Int? = null,
    val sortField: FileSortField = FileSortField.DATE_MODIFIED,
    val sortDirection: SortDirection = SortDirection.DESCENDING
)
