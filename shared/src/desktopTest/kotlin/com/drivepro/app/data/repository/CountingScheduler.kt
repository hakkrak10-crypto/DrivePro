package com.drivepro.app.data.repository

import com.drivepro.app.core.publish.PublishScheduler

internal class CountingScheduler : PublishScheduler {
    var kicks = 0

    override fun kick() {
        kicks++
    }
}
