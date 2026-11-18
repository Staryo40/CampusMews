package com.staryo.catgo.di

import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.network.defaultServerUrl
import com.staryo.catgo.common.network.httpEngine
import org.koin.dsl.module

val clientModule = module {
    single { createHttpClient(httpEngine(), defaultServerUrl()) }
}
