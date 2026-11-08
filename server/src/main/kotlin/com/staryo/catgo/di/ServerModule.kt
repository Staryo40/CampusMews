package com.staryo.catgo.di

import com.staryo.catgo.config.DatabaseConfig
import com.staryo.catgo.db.connectDatabase
import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.cat.service.CatService
import com.staryo.catgo.feature.collection.repository.CollectionRepository
import com.staryo.catgo.feature.collection.service.CollectionService
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.storage.ImageUrls
import com.staryo.catgo.storage.LocalImageUrls
import org.koin.dsl.module

val serverModule = module {
    single(createdAtStart = true) { 
        connectDatabase(DatabaseConfig.fromEnvironment()) 
    }
    single<ImageUrls> { 
        LocalImageUrls(System.getenv("PUBLIC_BASE_URL") ?: "http://localhost:8080") 
    }
    single { ZoneRepository() }
    single { CatRepository() }
    single { CollectionRepository() }
    single { CatService(get(), get(), get(), get(), get()) }
    single { CollectionService(get(), get(), get(), get()) }
}
