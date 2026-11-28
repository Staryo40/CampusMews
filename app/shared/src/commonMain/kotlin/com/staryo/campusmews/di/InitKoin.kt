package com.staryo.campusmews.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module

fun initKoin(platform: Module) {
    startKoin {
        modules(platform, clientModule)
    }
}
