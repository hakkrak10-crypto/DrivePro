package com.drivepro.app.data.repository

import com.drivepro.app.core.files.MergedFolders
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.drivepro.app.core.crypto.StreamCrypto
import com.drivepro.app.core.crypto.WrappedKeyRepository
import com.drivepro.app.core.files.NoteStore
import com.drivepro.app.data.local.database.DriveProDatabase
import com.drivepro.app.data.remote.telegram.ManifestCodec
import com.drivepro.app.data.remote.telegram.RemoteFileManifest
import com.drivepro.app.domain.model.UserPreferences
import com.drivepro.app.testing.testDriveKeys
import com.drivepro.app.testing.unused
import java.io.File
import kotlinx.coroutines.Dispatchers

internal class SyncHarness(
    keys: WrappedKeyRepository = object : WrappedKeyRepository by unused() {
        override fun exists(name: String): Boolean = false
        override fun get(name: String): ByteArray? = null
    }
) : AutoCloseable {
    private val dbFile = File.createTempFile("drivepro-sync", ".db")
    val database: DriveProDatabase = Room.databaseBuilder<DriveProDatabase>(name = dbFile.absolutePath)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    val settings = FakeSettings(UserPreferences(storageChatId = TEST_CHAT))
    val telegram = FakeTelegram()
    val scheduler = CountingScheduler()
    val driveKeys = testDriveKeys(
        keys,
        settings,
        database.storageChannelDao()
    )
    val codec = ManifestCodec(StreamCrypto(), driveKeys)
    val activeChannel = ActiveChannel(settings)
    val folderPaths = FolderPathResolver(
        database.folderDao(),
        activeChannel,
        database.folderTombstoneDao()
    )
    val storagePaths = FakeStoragePaths()
    val folderMerger = FolderMerger(
        database.folderDao(),
        database.fileDao(),
        database.folderTombstoneDao(),
        database,
        MergedFolders()
    )
    val folderState = FolderStateSynchronizer(
        storagePaths,
        telegram,
        database.folderDao(),
        database.folderTombstoneDao(),
        settings,
        StreamCrypto(),
        driveKeys,
        folderMerger,
        database.captionOverrideDao()
    )
    val indexSnapshot = IndexSnapshot(storagePaths, telegram, folderState)
    val noteStore = NoteStore(storagePaths)

    fun newSync() = SyncRepositoryImpl(
        telegramClient = telegram,
        fileDao = database.fileDao(),
        manifestCodec = codec,
        driveKeys = driveKeys,
        pendingDeleteDao = database.pendingDeleteDao(),
        filePartDao = database.filePartDao(),
        folderDao = database.folderDao(),
        folderPathResolver = folderPaths,
        activeChannel = activeChannel,
        channelOwnership = ChannelOwnership(
            database.fileDao(),
            database.folderDao(),
            database.exclusionDao()
        ),
        folderStateSynchronizer = folderState,
        folderMerger = folderMerger,
        indexSnapshot = indexSnapshot,
        publishScheduler = scheduler,
        settingsRepository = settings,
        noteStore = noteStore,
        transferDao = database.transferDao(),
        captionOverrideDao = database.captionOverrideDao(),
        database = database
    )

    fun caption(manifest: RemoteFileManifest) = codec.encode(manifest, encrypt = false, chatId = TEST_CHAT)

    override fun close() {
        database.close()
        dbFile.delete()
        telegram.cleanUp()
        storagePaths.cacheDir.deleteRecursively()
        storagePaths.filesDir.deleteRecursively()
    }
}
