package com.drivepro.app.core.media

internal class OpenPart(
    val part: MediaPart,
    val index: Int,
    val fileId: Int,
    val storedSize: Long,
    val salt: ByteArray?,
    val file: StreamedFile?
)
