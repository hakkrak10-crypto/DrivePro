package com.drivepro.app.presentation.components

internal object KeyboardHandoff {

    var armed = false

    fun take(): Boolean = armed.also { armed = false }
}
