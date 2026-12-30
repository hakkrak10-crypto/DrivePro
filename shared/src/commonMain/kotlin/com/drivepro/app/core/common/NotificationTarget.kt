package com.drivepro.app.core.common

data class NotificationTarget(
    val destination: String,
    val chatId: Long? = null
)
