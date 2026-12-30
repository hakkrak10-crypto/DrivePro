package com.drivepro.app.core.media

import com.drivepro.app.core.files.AppStoragePaths
import com.drivepro.app.testing.unused
import java.io.File

internal class FakeDisk(
    private val total: Long,
    private val used: () -> Long
) : AppStoragePaths by unused() {

    override val filesDir: File = object : File(".") {
        override fun getTotalSpace(): Long = total

        override fun getUsableSpace(): Long = total - used()
    }
}
