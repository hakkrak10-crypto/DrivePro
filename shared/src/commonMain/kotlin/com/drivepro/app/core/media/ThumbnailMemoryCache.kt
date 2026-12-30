package com.drivepro.app.core.media

interface ThumbnailMemoryCache {

    fun remove(fileId: String)

    fun clear()
}
