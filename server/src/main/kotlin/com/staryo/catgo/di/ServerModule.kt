package com.staryo.catgo.di

import com.staryo.catgo.config.DatabaseConfig
import com.staryo.catgo.db.connectDatabase
import org.koin.dsl.module

val serverModule = module {
    single(createdAtStart = true) { 
        connectDatabase(DatabaseConfig.fromEnvironment()) 
    }
}
