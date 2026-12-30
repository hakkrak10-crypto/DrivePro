package com.drivepro.app.core.transfer

import com.drivepro.app.core.crypto.StreamCrypto
import com.drivepro.app.core.media.ThumbnailMemoryCache
import com.drivepro.app.core.media.ThumbnailStore
import com.drivepro.app.core.telegram.TelegramClient
import com.drivepro.app.data.local.database.DriveProDatabase
import com.drivepro.app.data.remote.telegram.ManifestCodec
import com.drivepro.app.data.repository.ActiveChannel
import com.drivepro.app.data.repository.FileManifestPublisher
import com.drivepro.app.data.repository.FolderPathResolver
import com.drivepro.app.testing.testDriveKeys
import com.drivepro.app.testing.unused

internal fun testPreviewUploader(
    database: DriveProDatabase,
    telegram: TelegramClient = unused(),
    thumbnails: ThumbnailStore = unused()
): PreviewUploader = PreviewUploader(
    telegramClient = telegram,
    driveKeys = testDriveKeys(),
    streamCrypto = StreamCrypto(),
    thumbnailStore = thumbnails,
    storagePaths = unused(),
    fileDao = database.fileDao(),
    thumbnailDao = database.thumbnailDao(),
    thumbnailMemoryCache = object : ThumbnailMemoryCache {
        override fun remove(fileId: String) = Unit
        override fun clear() = Unit
    },
    manifestPublisher = FileManifestPublisher(
        telegram,
        ManifestCodec(StreamCrypto(), testDriveKeys()),
        FolderPathResolver(
            database.folderDao(),
            ActiveChannel(unused()),
            database.folderTombstoneDao()
        ),
        database.filePartDao(),
        database.captionOverrideDao()
    )
)
