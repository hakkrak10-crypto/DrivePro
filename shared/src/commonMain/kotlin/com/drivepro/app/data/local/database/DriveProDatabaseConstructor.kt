package com.drivepro.app.data.local.database

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object DriveProDatabaseConstructor : RoomDatabaseConstructor<DriveProDatabase> {
    override fun initialize(): DriveProDatabase
}
