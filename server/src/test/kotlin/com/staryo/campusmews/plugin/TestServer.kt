package com.staryo.campusmews.plugin

import com.staryo.campusmews.config.AdminConfig
import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.config.CaptureConfig
import com.staryo.campusmews.config.IdentifierKind
import com.staryo.campusmews.config.ImageStoreKind
import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.config.StorageConfig
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.service.AccountService
import com.staryo.campusmews.feature.account.service.FakeIdentityVerifier
import com.staryo.campusmews.feature.account.service.IdentityVerifier
import com.staryo.campusmews.feature.account.service.TokenService
import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.admin.service.curation.CurationService
import com.staryo.campusmews.feature.admin.service.curation.RemovalService
import com.staryo.campusmews.feature.admin.service.profile.AdminProfileService
import com.staryo.campusmews.feature.admin.service.review.ReviewService
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.campusmews.feature.capture.rule.match.score.ScoreFormula
import com.staryo.campusmews.feature.capture.service.CaptureService
import com.staryo.campusmews.feature.capture.service.FakeIdentifier
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.service.CollectionService
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.feature.zone.service.MapService
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.ImageUrls
import com.staryo.campusmews.storage.LocalImageUrls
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
        verifier: IdentityVerifier = FakeIdentityVerifier(),
    ): List<Module> =
        listOf(
            module {
                single { database }
                single { tokens }
                single {
                    AuthConfig(
                        jwtSecret = "test-secret",
                        googleClientIds = emptyList(),
                        mockAuth = false,
                        googleWeb = OAuthClient("web-id", "web-secret"),
                    )
                }
                single { AccountRepository() }
                single<ImageStore> { images }
                single<ImageUrls> { LocalImageUrls("http://test") }
                single { AccountService(get(), get(), get(), get(), get(), get(), get()) }
                single { AdminConfig(admins) }
                single { CatRepository() }
                single { CollectionRepository() }
                single { ZoneRepository() }
                single { MapService(get(), get()) }
                single { CatService(get(), get(), get(), get(), get()) }
                single { CollectionService(get(), get(), get(), get(), get()) }
                single { CaptureConfig(IdentifierKind.MOCK, null, geofenceEnabled = true) }
                single { StorageConfig(ImageStoreKind.LOCAL, imageDir, r2 = null) }
                single { identifier }
                single { CaptureRepository() }
                single { MatchFixtures.settings() }
                single<ScoreFormula> {
                    FloorPenaltyFormula(
                        get<MatchSettings>().locationFloorM,
                        get<MatchSettings>().locationWeightPer100m,
                    )
                }
                single { CaptureService(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
                single { AdminRepository() }
                single { ReviewService(get(), get(), get(), get(), get(), get(), get(), get()) }
                single { AdminProfileService(get(), get(), get(), get(), get()) }
                single { CleanupService(get(), get()) }
                single { RemovalService(get(), get(), get(), get()) }
                single { CurationService(get(), get(), get(), get(), get()) }
                single<Map<String, IdentityVerifier>> { mapOf("google" to verifier) }
            },
        )
}
