package com.staryo.catgo.di

import org.koin.core.context.startKoin

fun initKoin() {
    startKoin {
        modules(clientModule)
    }
}
