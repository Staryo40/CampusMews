package com.staryo.catgo.di

import com.staryo.catgo.config.AdminConfig
import com.staryo.catgo.config.ArtifactManifest
import com.staryo.catgo.config.AuthConfig
import com.staryo.catgo.config.CaptureConfig
import com.staryo.catgo.config.DatabaseConfig
import com.staryo.catgo.config.IdentifierKind
import com.staryo.catgo.config.ImageStoreKind
import com.staryo.catgo.config.StorageConfig
import com.staryo.catgo.db.connectDatabase
import com.staryo.catgo.feature.account.repository.AccountRepository
import com.staryo.catgo.feature.account.service.AccountService
import com.staryo.catgo.feature.account.service.GoogleIdentityVerifier
import com.staryo.catgo.feature.account.service.IdentityVerifier
import com.staryo.catgo.feature.account.service.MockIdentityVerifier
import com.staryo.catgo.feature.account.service.TokenService
import com.staryo.catgo.feature.admin.repository.AdminRepository
import com.staryo.catgo.feature.admin.service.curation.CurationService
import com.staryo.catgo.feature.admin.service.curation.RemovalService
import com.staryo.catgo.feature.admin.service.profile.AdminProfileService
import com.staryo.catgo.feature.admin.service.review.ReviewService
import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.capture.repository.CaptureRepository
import com.staryo.catgo.feature.capture.rule.identify.Identifier
import com.staryo.catgo.feature.capture.rule.identify.IdentifierSettings
import com.staryo.catgo.feature.capture.rule.identify.mock.MockIdentifier
import com.staryo.catgo.feature.capture.rule.identify.onnx.OnnxIdentifier
import com.staryo.catgo.feature.capture.rule.match.MatchSettings
import com.staryo.catgo.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.catgo.feature.capture.rule.match.score.ScoreFormula
import com.staryo.catgo.feature.capture.service.CaptureService
import com.staryo.catgo.feature.cat.service.CatService
import com.staryo.catgo.feature.collection.repository.CollectionRepository
import com.staryo.catgo.feature.collection.service.CollectionService
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.feature.zone.service.MapService
import com.staryo.catgo.storage.ImageStore
import com.staryo.catgo.storage.ImageUrls
import com.staryo.catgo.storage.LocalImageStore
import com.staryo.catgo.storage.LocalImageUrls
import com.staryo.catgo.storage.R2Connection
import com.staryo.catgo.storage.R2ImageStore
import com.staryo.catgo.storage.R2ImageUrls
import org.koin.dsl.module
import org.slf4j.LoggerFactory

val serverModule = module {
    single(createdAtStart = true) { connectDatabase(DatabaseConfig.fromEnvironment()) }
    single(createdAtStart = true) {
        StorageConfig.fromEnvironment().also {
            LoggerFactory.getLogger("StorageConfig").info("Images stored ${if (it.kind == ImageStoreKind.R2) "on R2 bucket ${it.r2?.bucket}" else "in ${it.imageDir}"}")
        }
    }
    single { R2Connection(requireNotNull(get<StorageConfig>().r2)) }
    single<ImageUrls> {
        val config = get<StorageConfig>()
        when (config.kind) {
            ImageStoreKind.LOCAL -> LocalImageUrls(System.getenv("PUBLIC_BASE_URL") ?: "http://localhost:8080")
            ImageStoreKind.R2 -> R2ImageUrls(get<R2Connection>().presigner, config.r2!!.bucket)
        }
    }
    single(createdAtStart = true) {
        CaptureConfig.fromEnvironment().also {
            LoggerFactory.getLogger("CaptureConfig").info(
                "Identifier ${it.identifier}, models ${it.artifactDir ?: "none"}, geofence ${if (it.geofenceEnabled) "on" else "off"}"
            )
        }
    }
    single<ImageStore> {
        val config = get<StorageConfig>()
        when (config.kind) {
            ImageStoreKind.LOCAL -> LocalImageStore(config.imageDir)
            ImageStoreKind.R2 -> R2ImageStore(get<R2Connection>().client, config.r2!!.bucket)
        }
    }
    single<Identifier>(createdAtStart = true) {
        val config = get<CaptureConfig>()
        when (config.identifier) {
            IdentifierKind.ONNX -> {
                val manifest = ArtifactManifest.read(requireNotNull(config.artifactDir) { "No models found: add an artifact/ folder or set ARTIFACT_DIR" })
                OnnxIdentifier(manifest.detectorDir, manifest.embedderDir, IdentifierSettings.read(manifest.settingsFile))
            }
            IdentifierKind.MOCK -> MockIdentifier()
        }
    }
    single {
        val artifactDir = get<CaptureConfig>().artifactDir
        if (artifactDir != null) {
            MatchSettings.read(ArtifactManifest.read(artifactDir).settingsFile)
        } else {
            MatchSettings.parse(requireNotNull(javaClass.getResource("/identifier-settings.json")).readText())
        }
    }
    single<ScoreFormula> {
        val settings = get<MatchSettings>()
        FloorPenaltyFormula(settings.locationFloorM, settings.locationWeightPer100m)
    }
    single { AuthConfig.fromEnvironment() }
    single { AdminConfig.fromEnvironment() }
    single { TokenService(get()) }
    single { AccountRepository() }
    single { AccountService(get(), get(), get(), get(), get()) }
    single<Map<String, IdentityVerifier>> {
        val config = get<AuthConfig>()
        if (config.mockAuth) {
            LoggerFactory.getLogger("AuthConfig").warn("MOCK_AUTH is on: every sign-in uses the shared reviewer account")
            mapOf("google" to MockIdentityVerifier())
        } else {
            mapOf("google" to GoogleIdentityVerifier(config.googleClientIds))
        }
    }
    single { CaptureRepository() }
    single { ZoneRepository() }
    single { MapService(get(), get()) }
    single { CatRepository() }
    single { CollectionRepository() }
    single { CatService(get(), get(), get(), get(), get()) }
    single { CollectionService(get(), get(), get(), get()) }
    single { CaptureService(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    single { RemovalService(get(), get(), get(), get()) }
    single { AdminRepository() }
    single { AdminProfileService(get(), get(), get(), get(), get()) }
    single { CurationService(get(), get(), get(), get(), get()) }
    single { ReviewService(get(), get(), get(), get(), get(), get(), get(), get()) }
}
