package com.drivepro.app.core.media

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import com.drivepro.app.core.crypto.DriveKeys
import com.drivepro.app.core.crypto.StreamCrypto
import com.drivepro.app.core.telegram.TelegramClient

@UnstableApi
class TelegramDataSourceFactory(
    private val telegramClient: TelegramClient,
    private val streamCrypto: StreamCrypto,
    private val driveKeys: DriveKeys,
    private val streamedFiles: StreamedFiles
) {

    fun newSession(): StreamSession = StreamSession(streamedFiles)

    fun create(remoteFileId: String, session: StreamSession): DataSource.Factory =
        DataSource.Factory { TelegramDataSource(streamedFiles, remoteFileId, session) }

    /**
     * The content key is read here rather than carried through the UI, keeping key material out of
     * composed state.
     */
    fun createParted(
        parts: List<MediaPart>,
        encrypted: Boolean,
        chatId: Long?,
        session: StreamSession
    ): DataSource.Factory = DataSource.Factory {
        val key = if (encrypted) driveKeys.get(chatId) else null
        PartedTelegramDataSource(
            telegramClient = telegramClient,
            streamCrypto = streamCrypto,
            parts = parts,
            encrypted = encrypted,
            contentKey = key,
            streamedFiles = streamedFiles,
            session = session
        )
    }
}
