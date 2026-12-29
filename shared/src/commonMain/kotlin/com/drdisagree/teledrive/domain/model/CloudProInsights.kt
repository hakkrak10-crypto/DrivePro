package com.drdisagree.teledrive.domain.model

data class StorageStatsSummary(
    val fileCount: Int,
    val totalBytes: Long,
    val largestCategory: FileCategory?,
    val largestCategoryBytes: Long
) {
    companion object {
        fun from(slices: List<StorageSlice>): StorageStatsSummary {
            val largest = slices.maxByOrNull { it.totalBytes }
            return StorageStatsSummary(
                fileCount = slices.sumOf { it.fileCount.coerceAtLeast(0) },
                totalBytes = slices.sumOf { it.totalBytes.coerceAtLeast(0L) },
                largestCategory = largest?.category,
                largestCategoryBytes = largest?.totalBytes?.coerceAtLeast(0L) ?: 0L
            )
        }
    }
}

enum class BackupHealthAlert { NONE, FAILED_FILES, STALE_BACKUP }

fun backupHealthAlert(
    failedCount: Int,
    lastBackupAt: Long?,
    now: Long,
    staleAfterMs: Long = 7L * 24 * 60 * 60 * 1000
): BackupHealthAlert = when {
    failedCount > 0 -> BackupHealthAlert.FAILED_FILES
    lastBackupAt != null && now - lastBackupAt > staleAfterMs -> BackupHealthAlert.STALE_BACKUP
    else -> BackupHealthAlert.NONE
}

/**
 * Portable inventory export. It intentionally excludes local paths and Telegram identifiers;
 * it is a recovery checklist, not a copy of file contents or encryption keys.
 */
fun buildBackupManifest(files: List<DriveFile>, exportedAt: Long): String {
    val live = files.filterNot { it.isTrashed }.sortedBy { it.name.lowercase() }
    val stats = StorageStatsSummary.from(
        live.groupBy { it.category }.map { (category, group) ->
            StorageSlice(category, group.size, group.sumOf { it.sizeBytes.coerceAtLeast(0L) })
        }
    )
    return buildString {
        append("{\n")
        append("  \"format\": \"cloudpro-backup-manifest\",\n")
        append("  \"version\": 1,\n")
        append("  \"exportedAt\": ").append(exportedAt).append(",\n")
        append("  \"fileCount\": ").append(stats.fileCount).append(",\n")
        append("  \"totalBytes\": ").append(stats.totalBytes).append(",\n")
        append("  \"files\": [\n")
        live.forEachIndexed { index, file ->
            append("    {")
            append("\"name\": ").append(jsonString(file.name)).append(", ")
            append("\"sizeBytes\": ").append(file.sizeBytes.coerceAtLeast(0L)).append(", ")
            append("\"mimeType\": ").append(jsonString(file.mimeType)).append(", ")
            append("\"category\": ").append(jsonString(file.category.name)).append(", ")
            append("\"backupState\": ").append(jsonString(file.backupState.name)).append(", ")
            append("\"encrypted\": ").append(file.isEncrypted).append(", ")
            append("\"contentHash\": ").append(file.contentHash?.let(::jsonString) ?: "null").append(", ")
            append("\"modifiedAt\": ").append(file.modifiedAt)
            append("}")
            if (index < live.lastIndex) append(",")
            append("\n")
        }
        append("  ]\n}\n")
    }
}

private fun jsonString(value: String): String = buildString {
    append('"')
    value.forEach { char ->
        when (char) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (char.code < 0x20) {
                append("\\u").append(char.code.toString(16).padStart(4, '0'))
            } else append(char)
        }
    }
    append('"')
}
