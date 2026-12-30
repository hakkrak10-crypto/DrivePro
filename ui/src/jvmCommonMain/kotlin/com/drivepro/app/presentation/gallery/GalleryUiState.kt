package com.drivepro.app.presentation.gallery

import com.drivepro.app.domain.model.FileSortField
import com.drivepro.app.domain.model.MediaAlbum
import com.drivepro.app.domain.model.SortDirection
import com.drivepro.app.domain.model.ViewMode
import com.drivepro.app.presentation.components.SelectionCapabilities

data class GalleryUiState(
    val tab: GalleryTab = GalleryTab.ALL,
    val albums: List<MediaAlbum> = emptyList(),
    val albumTitle: String? = null,
    val viewMode: ViewMode = ViewMode.GRID,
    val isAlbumView: Boolean = false,
    val gridSize: Int = 3,
    val albumGridSize: Int = 3,
    val loaded: Boolean = false,
    val capabilities: SelectionCapabilities = SelectionCapabilities(),
    val sortField: FileSortField = FileSortField.DATE_TAKEN,
    val sortDirection: SortDirection = SortDirection.DESCENDING,
    val albumSortField: FileSortField = FileSortField.DATE_TAKEN,
    val albumSortDirection: SortDirection = SortDirection.DESCENDING,
    val selection: Set<String> = emptySet()
) {
    val selectionMode: Boolean get() = selection.isNotEmpty()
    val allSelectedFavorite: Boolean get() = selectionMode && !capabilities.anyUnfavorited
    val allSelectedAvailableOffline: Boolean get() = selectionMode && !capabilities.anyNotAvailableOffline
}
