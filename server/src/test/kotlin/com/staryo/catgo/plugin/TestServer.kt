package com.staryo.catgo.plugin

import com.staryo.catgo.config.AdminConfig
import com.staryo.catgo.config.AuthConfig
import com.staryo.catgo.feature.account.repository.AccountRepository
import com.staryo.catgo.feature.account.service.AccountService
import com.staryo.catgo.feature.account.service.FakeIdentityVerifier
import com.staryo.catgo.feature.account.service.IdentityVerifier
import com.staryo.catgo.feature.account.service.TokenService
import com.staryo.catgo.feature.capture.service.FakeImageStore
import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.cat.service.CatService
import com.staryo.catgo.feature.collection.repository.CollectionRepository
import com.staryo.catgo.feature.collection.service.CollectionService
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.feature.zone.service.MapService
import com.staryo.catgo.storage.ImageStore
import com.staryo.catgo.storage.ImageUrls
import com.staryo.catgo.storage.LocalImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.uuid.Uuid

internal object TestServer {
    val tokens = TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false))

    fun modules(database: Database, admins: Set<Uuid> = emptySet()): List<Module> = listOf(
        module {
            single { database }
            single { tokens }
            single { AccountRepository() }
            single<ImageStore> { FakeImageStore() }
            single<ImageUrls> { LocalImageUrls("http://test") }
            single { AccountService(get(), get(), get(), get(), get()) }
            single { AdminConfig(admins) }
            single { CatRepository() }
            single { CollectionRepository() }
            single { ZoneRepository() }
            single { MapService(get(), get()) }
            single { CatService(get(), get(), get(), get(), get()) }
            single { CollectionService(get(), get(), get(), get()) }
            single<Map<String, IdentityVerifier>> { mapOf("google" to FakeIdentityVerifier()) }
        },
    )
}
