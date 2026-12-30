package com.drivepro.app.data.local.database

import org.koin.dsl.module

val daosModule = module {
    single { get<DriveProDatabase>().storageChannelDao() }
    single { get<DriveProDatabase>().fileDao() }
    single { get<DriveProDatabase>().folderDao() }
    single { get<DriveProDatabase>().transferDao() }
    single { get<DriveProDatabase>().backupDao() }
    single { get<DriveProDatabase>().exclusionDao() }
    single { get<DriveProDatabase>().thumbnailDao() }
    single { get<DriveProDatabase>().cacheDao() }
    single { get<DriveProDatabase>().pendingDeleteDao() }
    single { get<DriveProDatabase>().filePartDao() }
    single { get<DriveProDatabase>().proxyDao() }
    single { get<DriveProDatabase>().folderTombstoneDao() }
    single { get<DriveProDatabase>().playbackPositionDao() }
    single { get<DriveProDatabase>().captionOverrideDao() }
}
