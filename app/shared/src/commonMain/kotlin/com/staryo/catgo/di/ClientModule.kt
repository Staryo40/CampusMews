package com.staryo.catgo.di

import com.staryo.catgo.common.location.FixedLocationSource
import com.staryo.catgo.common.location.LocationSource
import com.staryo.catgo.common.network.TokenSource
import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.network.defaultServerUrl
import com.staryo.catgo.common.network.httpEngine
import com.staryo.catgo.common.session.Session
import com.staryo.catgo.common.session.TokenStore
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.account.data.AccountRepository
import com.staryo.catgo.feature.account.presentation.ProfileViewModel
import com.staryo.catgo.feature.account.presentation.SignInViewModel
import com.staryo.catgo.feature.account.presentation.UsernameViewModel
import com.staryo.catgo.feature.capture.api.CaptureApi
import com.staryo.catgo.feature.capture.data.CaptureRepository
import com.staryo.catgo.feature.capture.presentation.CaptureSummaryViewModel
import com.staryo.catgo.feature.capture.presentation.CaptureViewModel
import com.staryo.catgo.feature.cat.api.CatApi
import com.staryo.catgo.feature.cat.data.CatRepository
import com.staryo.catgo.feature.cat.presentation.CatViewModel
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.feature.collection.data.CollectionRepository
import com.staryo.catgo.feature.collection.presentation.CollectionViewModel
import com.staryo.catgo.feature.map.api.MapApi
import com.staryo.catgo.feature.map.data.MapRepository
import com.staryo.catgo.feature.map.presentation.CatMapViewModel
import com.staryo.catgo.feature.map.presentation.MapViewModel
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.shell.ShellViewModel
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
    single { Session(get(), get()) }
    // TODO: replace with each platform's real location once location permission exists
    single<LocationSource> { FixedLocationSource(GeoLocation(-6.8905, 107.6105)) }
    viewModel { ShellViewModel(get()) }
    single { AccountRepository(get(), get(), get()) }
    viewModel { SignInViewModel(get()) }
    viewModel { UsernameViewModel(get()) }
    viewModel { ProfileViewModel(get(), get()) }
    single { CollectionRepository(get(), get()) }
    single { CatRepository(get()) }
    viewModel { CollectionViewModel(get(), get()) }
    viewModel { (id: Uuid) -> CatViewModel(id, get()) }
    single { MapRepository(get(), get()) }
    viewModel { MapViewModel(get(), get()) }
    viewModel { (id: Uuid) -> CatMapViewModel(id, get()) }
    single { CaptureRepository(get(), get()) }
    viewModel { CaptureViewModel(get(), get()) }
    viewModel { (id: Uuid) -> CaptureSummaryViewModel(id, get()) }
}
