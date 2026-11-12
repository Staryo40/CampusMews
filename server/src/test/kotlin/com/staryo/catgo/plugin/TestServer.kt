package com.staryo.catgo.plugin

import com.staryo.catgo.config.AdminConfig
import com.staryo.catgo.config.AuthConfig
import com.staryo.catgo.config.CaptureConfig
import com.staryo.catgo.config.IdentifierKind
import com.staryo.catgo.config.ImageStoreKind
import com.staryo.catgo.config.StorageConfig
import com.staryo.catgo.feature.account.repository.AccountRepository
import com.staryo.catgo.feature.account.service.AccountService
import com.staryo.catgo.feature.account.service.FakeIdentityVerifier
import com.staryo.catgo.feature.account.service.IdentityVerifier
import com.staryo.catgo.feature.account.service.TokenService
import com.staryo.catgo.feature.admin.repository.AdminRepository
import com.staryo.catgo.feature.admin.service.curation.CurationService
import com.staryo.catgo.feature.admin.service.curation.RemovalService
import com.staryo.catgo.feature.admin.service.profile.AdminProfileService
import com.staryo.catgo.feature.admin.service.review.ReviewService
import com.staryo.catgo.feature.capture.repository.CaptureRepository
import com.staryo.catgo.feature.capture.rule.identify.Identifier
import com.staryo.catgo.feature.capture.rule.match.MatchFixtures
import com.staryo.catgo.feature.capture.rule.match.MatchSettings
import com.staryo.catgo.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.catgo.feature.capture.rule.match.score.ScoreFormula
import com.staryo.catgo.feature.capture.service.CaptureService
import com.staryo.catgo.feature.capture.service.FakeIdentifier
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
import java.nio.file.Path
import kotlin.uuid.Uuid

internal object TestServer {
    val tokens = TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false))

    fun modules(
        database: Database,
        admins: Set<Uuid> = emptySet(),
        identifier: Identifier = FakeIdentifier(),
        images: ImageStore = FakeImageStore(),
        imageDir: Path = Path.of("unused"),
    ): List<Module> = listOf(
        module {
            single { database }
            single { tokens }
            single { AccountRepository() }
            single<ImageStore> { images }
            single<ImageUrls> { LocalImageUrls("http://test") }
            single { AccountService(get(), get(), get(), get(), get()) }
            single { AdminConfig(admins) }
            single { CatRepository() }
            single { CollectionRepository() }
            single { ZoneRepository() }
            single { MapService(get(), get()) }
            single { CatService(get(), get(), get(), get(), get()) }
            single { CollectionService(get(), get(), get(), get()) }
            single { CaptureConfig(IdentifierKind.MOCK, null, geofenceEnabled = true) }
            single { StorageConfig(ImageStoreKind.LOCAL, imageDir, r2 = null) }
            single { identifier }
            single { CaptureRepository() }
            single { MatchFixtures.settings() }
            single<ScoreFormula> { FloorPenaltyFormula(get<MatchSettings>().locationFloorM, get<MatchSettings>().locationWeightPer100m) }
            single { CaptureService(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
            single { AdminRepository() }
            single { ReviewService(get(), get(), get(), get(), get(), get(), get(), get()) }
            single { AdminProfileService(get(), get(), get(), get(), get()) }
            single { RemovalService(get(), get(), get(), get()) }
            single { CurationService(get(), get(), get(), get(), get()) }
            single<Map<String, IdentityVerifier>> { mapOf("google" to FakeIdentityVerifier()) }
        },
    )
}
