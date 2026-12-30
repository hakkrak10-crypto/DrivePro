package com.drivepro.app.data.local.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.drivepro.app.data.local.dao.BackupDao
import com.drivepro.app.data.local.dao.CacheDao
import com.drivepro.app.data.local.dao.CaptionOverrideDao
import com.drivepro.app.data.local.dao.ExclusionDao
import com.drivepro.app.data.local.dao.FileDao
import com.drivepro.app.data.local.dao.FilePartDao
import com.drivepro.app.data.local.dao.ProxyDao
import com.drivepro.app.data.local.dao.FolderDao
import com.drivepro.app.data.local.dao.FolderTombstoneDao
import com.drivepro.app.data.local.dao.PendingDeleteDao
import com.drivepro.app.data.local.dao.PlaybackPositionDao
import com.drivepro.app.data.local.dao.StorageChannelDao
import com.drivepro.app.data.local.dao.ThumbnailDao
import com.drivepro.app.data.local.dao.TransferDao
import com.drivepro.app.data.local.entity.BackupRecordEntity
import com.drivepro.app.data.local.entity.BackupSessionEntity
import com.drivepro.app.data.local.entity.CacheEntryEntity
import com.drivepro.app.data.local.entity.CaptionOverrideEntity
import com.drivepro.app.data.local.entity.ExclusionEntity
import com.drivepro.app.data.local.entity.FileEntity
import com.drivepro.app.data.local.entity.FilePartEntity
import com.drivepro.app.data.local.entity.ProxyEntity
import com.drivepro.app.data.local.entity.FolderEntity
import com.drivepro.app.data.local.entity.FolderTombstoneEntity
import com.drivepro.app.data.local.entity.PendingDeleteEntity
import com.drivepro.app.data.local.entity.PlaybackPositionEntity
import com.drivepro.app.data.local.entity.StorageChannelEntity
import com.drivepro.app.data.local.entity.ThumbnailEntity
import com.drivepro.app.data.local.entity.TransferEntity

@Database(
    entities = [
        FileEntity::class,
        FolderEntity::class,
        TransferEntity::class,
        BackupSessionEntity::class,
        BackupRecordEntity::class,
        ExclusionEntity::class,
        ThumbnailEntity::class,
        CacheEntryEntity::class,
        StorageChannelEntity::class,
        PendingDeleteEntity::class,
        FilePartEntity::class,
        ProxyEntity::class,
        FolderTombstoneEntity::class,
        PlaybackPositionEntity::class,
        CaptionOverrideEntity::class
    ],
    version = 32,
    exportSchema = true
)
@ConstructedBy(DriveProDatabaseConstructor::class)
abstract class DriveProDatabase : RoomDatabase() {
    abstract fun fileDao(): FileDao
    abstract fun folderDao(): FolderDao
    abstract fun transferDao(): TransferDao
    abstract fun backupDao(): BackupDao
    abstract fun exclusionDao(): ExclusionDao
    abstract fun thumbnailDao(): ThumbnailDao
    abstract fun cacheDao(): CacheDao
    abstract fun storageChannelDao(): StorageChannelDao
    abstract fun pendingDeleteDao(): PendingDeleteDao
    abstract fun filePartDao(): FilePartDao
    abstract fun proxyDao(): ProxyDao
    abstract fun folderTombstoneDao(): FolderTombstoneDao
    abstract fun playbackPositionDao(): PlaybackPositionDao
    abstract fun captionOverrideDao(): CaptionOverrideDao

    companion object {
        const val NAME = "drivepro.db"
    }
}
