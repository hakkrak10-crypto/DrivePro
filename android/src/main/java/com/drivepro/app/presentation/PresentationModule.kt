package com.drivepro.app.presentation

import com.drivepro.app.presentation.di.sharedUiModule
import com.drivepro.app.presentation.platform.AndroidPlatformCapabilities
import com.drivepro.app.presentation.platform.AndroidPowerSaveMonitor
import com.drivepro.app.presentation.platform.AndroidStandardFolderPaths
import com.drivepro.app.presentation.platform.PlatformCapabilities
import com.drivepro.app.presentation.platform.PowerSaveMonitor
import com.drivepro.app.presentation.platform.StandardFolderPaths
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val presentationModule = module {
    singleOf(::AndroidStandardFolderPaths) bind StandardFolderPaths::class
    singleOf(::AndroidPlatformCapabilities) bind PlatformCapabilities::class
    singleOf(::AndroidPowerSaveMonitor) bind PowerSaveMonitor::class
    includes(sharedUiModule)
}
