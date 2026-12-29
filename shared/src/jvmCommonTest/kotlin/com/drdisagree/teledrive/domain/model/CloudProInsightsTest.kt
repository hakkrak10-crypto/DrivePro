package com.drdisagree.teledrive.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CloudProInsightsTest {
    @Test fun summaryTotalsAndLargestCategory() {
        val summary = StorageStatsSummary.from(listOf(
            StorageSlice(FileCategory.IMAGE, 2, 300),
            StorageSlice(FileCategory.VIDEO, 1, 900)
        ))
        assertEquals(3, summary.fileCount)
        assertEquals(1200, summary.totalBytes)
        assertEquals(FileCategory.VIDEO, summary.largestCategory)
    }

    @Test fun failedFilesAlertWinsOverStaleBackup() {
        assertEquals(
            BackupHealthAlert.FAILED_FILES,
            backupHealthAlert(failedCount = 1, lastBackupAt = 0, now = Long.MAX_VALUE / 2)
        )
        assertEquals(
            BackupHealthAlert.STALE_BACKUP,
            backupHealthAlert(failedCount = 0, lastBackupAt = 0, now = 8L * 24 * 60 * 60 * 1000)
        )
    }

    @Test fun manifestEscapesNamesAndExcludesPrivatePaths() {
        val file = DriveFile(
            id = "1", folderId = null, name = "a \"quoted\".pdf", sizeBytes = 42,
            mimeType = "application/pdf", category = FileCategory.DOCUMENT,
            localPath = "/private/path", contentHash = "abc", chatId = 99, messageId = 7,
            remoteFileId = "remote", remoteUniqueId = "unique",
            backupState = BackupState.BACKED_UP, isHidden = false, isArchived = false,
            isFavorite = false, isEncrypted = true, width = null, height = null,
            durationMs = null, trashedAt = null, createdAt = 1, modifiedAt = 2, addedAt = 3
        )
        val manifest = buildBackupManifest(listOf(file), exportedAt = 123)
        assertTrue(manifest.contains("a \\\"quoted\\\".pdf"))
        assertFalse(manifest.contains("/private/path"))
        assertFalse(manifest.contains("remote"))
    }
}
