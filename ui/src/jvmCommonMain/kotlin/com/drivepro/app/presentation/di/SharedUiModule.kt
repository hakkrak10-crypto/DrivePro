package com.drivepro.app.presentation.di

import com.drivepro.app.presentation.AppViewModel
import com.drivepro.app.presentation.channels.ChannelsViewModel
import com.drivepro.app.presentation.collection.CollectionViewModel
import com.drivepro.app.presentation.files.FileClipboard
import com.drivepro.app.presentation.files.FilesViewModel
import com.drivepro.app.presentation.gallery.GalleryViewModel
import com.drivepro.app.presentation.home.HomeViewModel
import com.drivepro.app.presentation.onboarding.OnboardingViewModel
import com.drivepro.app.presentation.note.NoteEditorViewModel
import com.drivepro.app.presentation.preview.PreviewContentResolver
import com.drivepro.app.presentation.preview.PreviewViewModel
import com.drivepro.app.presentation.proxy.ProxyViewModel
import com.drivepro.app.presentation.search.SearchViewModel
import com.drivepro.app.presentation.settings.ExclusionsViewModel
import com.drivepro.app.presentation.settings.SettingsViewModel
import com.drivepro.app.presentation.transfers.TransfersViewModel
import com.drivepro.app.presentation.trash.TrashViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.drivepro.app.presentation.common.UserNotices

val sharedUiModule = module {
    singleOf(::PreviewContentResolver)
    singleOf(::FileClipboard)
    single { UserNotices() }

    viewModelOf(::AppViewModel)
    viewModelOf(::PreviewViewModel)
    viewModelOf(::ChannelsViewModel)
    viewModelOf(::CollectionViewModel)
    viewModelOf(::FilesViewModel)
    viewModelOf(::GalleryViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::NoteEditorViewModel)
    viewModelOf(::ProxyViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ExclusionsViewModel)
    viewModelOf(::TransfersViewModel)
    viewModelOf(::TrashViewModel)
}
