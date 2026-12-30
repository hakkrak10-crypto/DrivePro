package com.drivepro.app.core.update

import com.drivepro.app.BuildConfig
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val updateModule = module {
    single { UpdateChecker(BuildConfig.VERSION_NAME) }
    singleOf(::UpdateNotices)
    workerOf(::UpdateCheckWorker)
}
