package com.drivepro.app.core.telegram

interface TdlibDatabaseKeyProvider {
    fun databaseKey(): ByteArray
}
