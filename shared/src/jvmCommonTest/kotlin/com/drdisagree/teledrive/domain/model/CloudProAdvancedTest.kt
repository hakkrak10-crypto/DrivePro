package com.drdisagree.teledrive.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CloudProAdvancedTest {
    private fun file(id: String, hash: String? = "h", trashedAt: Long? = null) = DriveFile(
        id = id, folderId = null, name = "Report $id.pdf", sizeBytes = 100,
        mimeType = "application/pdf", category = FileCategory.DOCUMENT,
        localPath = null, contentHash = hash, chatId = 1, messageId = 2,
        remoteFileId = null, remoteUniqueId = null, backupState = BackupState.BACKED_UP,
        isHidden = false, isArchived = false, isFavorite = false, isEncrypted = false,
        width = null, height = null, durationMs = null, trashedAt = trashedAt,
        createdAt = 1, modifiedAt = 2, addedAt = 3
    )

    @Test fun tagsSearchDuplicatesIntegrity() {
        assertEquals(listOf("tax", "work"), normalizeTags(listOf("#Work", " tax ", "work")))
        assertTrue(fileMatchesSearch(file("1"), "report tax", listOf("tax")))
        assertEquals(100, findDuplicates(listOf(file("1"), file("2"))).single().wastedBytes)
        assertEquals(IntegrityStatus.MISSING_HASH, integrityStatus(file("1", hash = null)))
    }

    @Test fun uploadQueueResumeBandwidth() {
        val jobs = listOf(
            UploadJob("a", 1000, 0, UploadPriority.NORMAL, 1),
            UploadJob("b", 1000, 450, UploadPriority.URGENT, 2)
        )
        assertEquals("b", orderUploadQueue(jobs).first().fileId)
        assertEquals(400, resumeOffset(jobs[1], 200))
        assertEquals(2000, bandwidthDelayMs(2000, 1000))
    }

    @Test fun trashVersionLockShareOcr() {
        assertTrue(trashExpired(0, 31L * 86_400_000, 30))
        assertEquals(2, nextVersion(listOf(FileVersion("1", 1, "h", 1, 1)), file("1"), 9).version)
        assertTrue(shouldLockDrive(DriveLockPolicy(true, 5, true), 0, 6 * 60_000))
        assertFalse(shareActive(TemporaryShare("1", 100), 100))
        assertEquals(1, ocrSearch(listOf(OcrIndexEntry("1", "Invoice total", "en")), "invoice").size)
    }
}
