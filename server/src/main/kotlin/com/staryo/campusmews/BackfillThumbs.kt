package com.staryo.campusmews

import com.staryo.campusmews.di.serverModule
import com.staryo.campusmews.feature.seed.service.ThumbBackfillService
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

fun main() {
    val koin = startKoin { modules(serverModule) }.koin
    val result = koin.get<ThumbBackfillService>().backfill(::println)
    stopKoin()

    result.missing.forEach { println("missing original: $it") }
    println("Made ${result.made} thumbnails; ${result.existing} already there; ${result.missing.size} originals missing")
}
