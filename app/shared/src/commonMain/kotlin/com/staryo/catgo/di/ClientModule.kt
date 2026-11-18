package com.staryo.catgo.di

import com.staryo.catgo.common.network.TokenSource
import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.network.defaultServerUrl
import com.staryo.catgo.common.network.httpEngine
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.capture.api.CaptureApi
import com.staryo.catgo.feature.cat.api.CatApi
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.feature.map.api.MapApi
import org.koin.dsl.module

val clientModule = module {
    single { TokenSource { null } }
    single { createHttpClient(httpEngine(), defaultServerUrl(), get()) }
    single { AccountApi(get()) }
    single { CatApi(get()) }
    single { CollectionApi(get()) }
    single { MapApi(get()) }
    single { CaptureApi(get()) }
}
