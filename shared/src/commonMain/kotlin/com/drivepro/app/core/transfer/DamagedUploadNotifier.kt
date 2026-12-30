package com.drivepro.app.core.transfer

fun interface DamagedUploadNotifier {
    suspend fun report(fileName: String, chatId: Long?)
}
