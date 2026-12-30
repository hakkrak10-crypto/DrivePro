package com.drivepro.app.data.repository

import com.drivepro.app.core.files.AppStoragePaths
import com.drivepro.app.testing.unused
import java.io.File

internal class FakeStoragePaths : AppStoragePaths by unused() {
    private val root = File.createTempFile("drivepro-paths", "").also {
        it.delete()
        it.mkdirs()
    }

    override val cacheDir: File = File(root, "cache").also { it.mkdirs() }
    override val filesDir: File = File(root, "files").also { it.mkdirs() }
}
