package com.drivepro.app.di

import com.drivepro.app.core.common.commonModule
import com.drivepro.app.core.crypto.cryptoModule
import com.drivepro.app.core.dispatchers.dispatchersModule
import com.drivepro.app.core.files.filesModule
import com.drivepro.app.core.files.sharedFilesModule
import com.drivepro.app.core.logging.debugLogModule
import com.drivepro.app.core.media.mediaModule
import com.drivepro.app.core.network.networkModule
import com.drivepro.app.core.power.powerModule
import com.drivepro.app.core.permissions.permissionsModule
import com.drivepro.app.core.proxy.proxyModule
import com.drivepro.app.core.publish.publishModule
import com.drivepro.app.core.security.securityModule
import com.drivepro.app.core.telegram.telegramModule
import com.drivepro.app.core.transfer.transferEngineModule
import com.drivepro.app.core.transfer.transferModule
import com.drivepro.app.core.update.updateModule
import com.drivepro.app.data.local.database.daosModule
import com.drivepro.app.data.local.database.databaseModule
import com.drivepro.app.data.local.preferences.preferencesModule
import com.drivepro.app.data.repository.localDataModule
import com.drivepro.app.data.repository.repositoryModule
import com.drivepro.app.domain.usecase.useCaseModule
import com.drivepro.app.presentation.presentationModule

val appModules = listOf(
    commonModule,
    cryptoModule,
    dispatchersModule,
    filesModule,
    mediaModule,
    networkModule,
    powerModule,
    permissionsModule,
    proxyModule,
    publishModule,
    securityModule,
    telegramModule,
    transferModule,
    updateModule,
    databaseModule,
    daosModule,
    preferencesModule,
    repositoryModule,
    localDataModule,
    sharedFilesModule,
    debugLogModule,
    transferEngineModule,
    useCaseModule,
    presentationModule
)
