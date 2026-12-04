package com.staryo.campusmews.di

import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.TokenSource
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.defaultServerUrl
import com.staryo.campusmews.common.network.httpEngine
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.presentation.ProfileViewModel
import com.staryo.campusmews.feature.account.presentation.SetupViewModel
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.capture.presentation.CaptureSummaryViewModel
import com.staryo.campusmews.feature.capture.presentation.CaptureViewModel
import com.staryo.campusmews.feature.capture.presentation.DeletePhotoViewModel
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.data.CatRepository
import com.staryo.campusmews.feature.cat.presentation.CatViewModel
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.feature.collection.data.CollectionRepository
import com.staryo.campusmews.feature.collection.presentation.CollectionViewModel
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.feature.map.presentation.CatMapViewModel
import com.staryo.campusmews.feature.map.presentation.MapViewModel
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.shell.presentation.ShellViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.uuid.Uuid

val clientModule = module {
    single { TokenStore(get()) } bind TokenSource::class
    single { createHttpClient(httpEngine(), defaultServerUrl(), get(), get<TokenStore>()::clear) }
    single { AccountApi(get()) }
    single { CatApi(get()) }
    single { CollectionApi(get()) }
    single { MapApi(get()) }
    single { CaptureApi(get()) }
    single { Session(get(), get(), get(), signups = get()) }
    // TODO: replace with each platform's real location once location permission exists
    single<LocationSource> { FixedLocationSource(LocationFix.At(GeoLocation(-6.8905, 107.6105))) }
    viewModel { ShellViewModel(get()) }
    single { AccountRepository(get(), get(), get()) }
    viewModel { SignInViewModel(get(), get(), getOrNull()) }
    viewModel { SetupViewModel(get(), get(), getOrNull()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
    single { CollectionRepository(get(), get()) }
    single { CatRepository(get()) }
    viewModel { CollectionViewModel(get(), get(), get()) }
    viewModel { (id: Uuid) -> CatViewModel(id, get()) }
    single { MapRepository(get(), get()) }
    viewModel { MapViewModel(get(), get(), get()) }
    viewModel { (id: Uuid, photo: Uuid?) -> CatMapViewModel(id, photo, get(), get()) }
    single { CaptureRepository(get(), get()) }
    viewModel { CaptureViewModel(get(), get(), get(), get(), get()) }
    viewModel { (id: Uuid) -> CaptureSummaryViewModel(id, get()) }
    viewModel { DeletePhotoViewModel(get(), get(), get()) }
}
