package com.drdisagree.teledrive.domain.model

/** Pure, testable CloudPro advanced-feature logic. UI/persistence wiring is stepwise. */

fun normalizeTags(raw: Collection<String>): List<String> =
    raw.map { it.trim().lowercase().removePrefix("#") }.filter { it.isNotEmpty() }.distinct().sorted()

fun fileMatchesSearch(file: DriveFile, query: String, tags: Collection<String> = emptyList(), extractedText: String = ""): Boolean {
    val terms = query.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (terms.isEmpty()) return true
    val haystack = (file.name + " " + file.mimeType + " " + normalizeTags(tags).joinToString(" ") + " " + extractedText).lowercase()
    return terms.all { it in haystack }
}

data class DuplicateGroup(val contentHash: String, val files: List<DriveFile>, val wastedBytes: Long)
fun findDuplicates(files: List<DriveFile>): List<DuplicateGroup> =
    files.filter { !it.contentHash.isNullOrBlank() && !it.isTrashed }
        .groupBy { it.contentHash!! }.values.filter { it.size > 1 }
        .map { g -> DuplicateGroup(g.first().contentHash!!, g, g.drop(1).sumOf { it.sizeBytes }) }
        .sortedByDescending { it.wastedBytes }

enum class IntegrityStatus { OK, MISSING_REMOTE, MISSING_HASH, TRASHED }
fun integrityStatus(file: DriveFile): IntegrityStatus = when {
    file.isTrashed -> IntegrityStatus.TRASHED
    !file.hasRemoteCopy -> IntegrityStatus.MISSING_REMOTE
    file.contentHash.isNullOrBlank() -> IntegrityStatus.MISSING_HASH
    else -> IntegrityStatus.OK
}
fun integrityReport(files: List<DriveFile>): Map<IntegrityStatus, Int> =
    files.groupingBy { integrityStatus(it) }.eachCount()

enum class UploadPriority(val weight: Int) { LOW(0), NORMAL(1), HIGH(2), URGENT(3) }
data class UploadJob(val fileId: String, val sizeBytes: Long, val uploadedBytes: Long, val priority: UploadPriority, val addedAt: Long)
fun orderUploadQueue(jobs: List<UploadJob>): List<UploadJob> =
    jobs.sortedWith(compareByDescending<UploadJob> { it.priority.weight }.thenBy { it.addedAt })
fun resumeOffset(job: UploadJob, partSizeBytes: Long): Long {
    require(partSizeBytes > 0)
    val doneParts = job.uploadedBytes / partSizeBytes
    return minOf(doneParts * partSizeBytes, job.sizeBytes)
}
fun bandwidthDelayMs(bytes: Long, maxBytesPerSecond: Long): Long =
    if (maxBytesPerSecond <= 0 || bytes <= 0) 0 else (bytes * 1000L) / maxBytesPerSecond

fun trashExpired(trashedAt: Long?, nowMs: Long, retentionDays: Int): Boolean =
    trashedAt != null && retentionDays >= 0 && nowMs - trashedAt >= retentionDays * 86_400_000L

data class FileVersion(val fileId: String, val version: Int, val contentHash: String?, val sizeBytes: Long, val createdAt: Long)
fun nextVersion(existing: List<FileVersion>, file: DriveFile, nowMs: Long): FileVersion =
    FileVersion(file.id, (existing.maxOfOrNull { it.version } ?: 0) + 1, file.contentHash, file.sizeBytes, nowMs)

data class DriveLockPolicy(val enabled: Boolean, val lockAfterMinutes: Int, val biometric: Boolean)
fun shouldLockDrive(policy: DriveLockPolicy, lastUnlockMs: Long, nowMs: Long): Boolean =
    policy.enabled && nowMs - lastUnlockMs >= policy.lockAfterMinutes.coerceAtLeast(0) * 60_000L

data class CloudProProfile(val id: String, val label: String, val telegramUserId: Long?)
data class TemporaryShare(val fileId: String, val expiresAtMs: Long, val readOnly: Boolean = true, val revoked: Boolean = false)
fun shareActive(share: TemporaryShare, nowMs: Long): Boolean = !share.revoked && nowMs < share.expiresAtMs

data class OcrIndexEntry(val fileId: String, val extractedText: String, val language: String?)
fun ocrSearch(entries: List<OcrIndexEntry>, query: String): List<OcrIndexEntry> {
    val q = query.lowercase().trim(); if (q.isEmpty()) return emptyList()
    return entries.filter { q in it.extractedText.lowercase() }
}

/** Design constants for encrypted local metadata (SQLCipher migration is a separate, risky step). */
object MetadataEncryptionDesign {
    const val ENGINE = "SQLCipher"
    const val KEY_SOURCE = "Android Keystore wrapped random key"
    const val MIGRATION = "copy-encrypt-verify-swap, keep plaintext backup until verified"
}
