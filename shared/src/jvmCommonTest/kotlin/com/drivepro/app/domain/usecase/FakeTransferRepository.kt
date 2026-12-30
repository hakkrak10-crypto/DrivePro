package com.drivepro.app.domain.usecase

import com.drivepro.app.core.common.AppResult
import com.drivepro.app.domain.repository.TransferRepository
import com.drivepro.app.testing.unused

internal class FakeTransferRepository : TransferRepository by unused() {
    val downloads = mutableListOf<String>()

    override suspend fun enqueueDownload(fileId: String, priority: Int): AppResult<String> {
        downloads += fileId
        return AppResult.Success(fileId)
    }
}
