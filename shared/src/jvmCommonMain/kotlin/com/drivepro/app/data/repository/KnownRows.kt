package com.drivepro.app.data.repository

import com.drivepro.app.core.telegram.RemoteDocument
import com.drivepro.app.data.local.entity.FileEntity
import com.drivepro.app.data.remote.telegram.RemoteFileManifest

internal data class KnownRows(
    val manifests: Map<RemoteDocument, RemoteFileManifest?>,
    val byId: Map<String, FileEntity>,
    val byMessage: Map<Pair<Long?, Long?>, FileEntity>,
    val splitCounts: Map<String, Int>,
    val firstPartStored: Set<String>
) {
    fun sameMessage(document: RemoteDocument): FileEntity? =
        byMessage[document.chatId to document.messageId]
            ?.takeIf { it.remoteUniqueId == document.uniqueFileId }
}
