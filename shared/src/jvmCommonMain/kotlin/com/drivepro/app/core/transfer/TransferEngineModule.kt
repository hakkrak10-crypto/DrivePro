package com.drivepro.app.core.transfer

import com.drivepro.app.core.files.CacheTrimmer
import com.drivepro.app.core.media.LocalStreamServer
import com.drivepro.app.core.media.MediaSourceFactory
import com.drivepro.app.core.media.StreamedFiles
import com.drivepro.app.core.media.StreamedFrameSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val transferEngineModule = module {
    singleOf(::PreviewUploader)
    singleOf(::PartUploader)
    singleOf(::PartDownloader)
    single { UploadVerifier(get(), get(), get()) }
    singleOf(::DamagedUploads)
    singleOf(::LocalStreamServer)
    single { StreamedFiles(get(), get(), get(), get()) }
    singleOf(::CacheTrimmer)
    singleOf(::MediaSourceFactory)
    singleOf(::StreamedFrameSource)
    singleOf(::MissingSourceCleaner)
    singleOf(::TransferExecutor)
    singleOf(::TransferQueueDrainer)
}
