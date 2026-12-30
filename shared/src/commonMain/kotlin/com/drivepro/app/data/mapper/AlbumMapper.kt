package com.drivepro.app.data.mapper

import com.drivepro.app.data.local.entity.AlbumSummary
import com.drivepro.app.domain.model.MediaAlbum

fun AlbumSummary.toDomain(): MediaAlbum = MediaAlbum(
    folderId = folderId,
    name = name,
    itemCount = itemCount,
    coverFileId = coverFileId,
    latestAt = latestAt
)
