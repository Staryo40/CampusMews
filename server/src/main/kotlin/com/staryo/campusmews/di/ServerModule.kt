package com.staryo.campusmews.di

import com.staryo.campusmews.config.AdminConfig
import com.staryo.campusmews.config.ArtifactManifest
import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.config.CaptureConfig
import com.staryo.campusmews.config.DatabaseConfig
import com.staryo.campusmews.config.IdentifierKind
import com.staryo.campusmews.config.ImageStoreKind
import com.staryo.campusmews.config.StorageConfig
import com.staryo.campusmews.db.connectDatabase
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.service.AccountService
import com.staryo.campusmews.feature.account.service.GitHubIdentityVerifier
import com.staryo.campusmews.feature.account.service.GoogleIdentityVerifier
import com.staryo.campusmews.feature.account.service.IdentityVerifier
import com.staryo.campusmews.feature.account.service.MockIdentityVerifier
import com.staryo.campusmews.feature.account.service.TokenService
import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.admin.service.curation.CurationService
import com.staryo.campusmews.feature.admin.service.curation.RemovalService
import com.staryo.campusmews.feature.admin.service.profile.AdminProfileService
import com.staryo.campusmews.feature.admin.service.review.ReviewService
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.identify.IdentifierSettings
import com.staryo.campusmews.feature.capture.rule.identify.mock.MockIdentifier
import com.staryo.campusmews.feature.capture.rule.identify.onnx.OnnxIdentifier
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.campusmews.feature.capture.rule.match.score.ScoreFormula
import com.staryo.campusmews.feature.capture.service.CaptureService
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.service.CollectionService
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.feature.sample.repository.SampleRepository
import com.staryo.campusmews.feature.sample.rule.demoPhotosOf
import com.staryo.campusmews.feature.sample.rule.mockCatsOf
import com.staryo.campusmews.feature.sample.service.SAMPLE_EMBEDDING_DIM
import com.staryo.campusmews.feature.sample.service.SampleJournalService
import com.staryo.campusmews.feature.seed.repository.SeedRepository
import com.staryo.campusmews.feature.seed.service.SeedCatalogService
import com.staryo.campusmews.feature.seed.service.ThumbBackfillService
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.feature.zone.service.MapService
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.ImageUrls
import com.staryo.campusmews.storage.LocalImageStore
import com.staryo.campusmews.storage.LocalImageUrls
import com.staryo.campusmews.storage.R2Connection
import com.staryo.campusmews.storage.R2ImageStore
import com.staryo.campusmews.storage.R2ImageUrls
import org.koin.dsl.module
import org.slf4j.LoggerFactory

val serverModule =
    module {
        single(createdAtStart = true) { connectDatabase(DatabaseConfig.fromEnvironment()) }
        single(createdAtStart = true) {
            StorageConfig.fromEnvironment().also {
                LoggerFactory
                    .getLogger(
                        "StorageConfig",
                    ).info("Images stored ${if (it.kind == ImageStoreKind.R2) "on R2 bucket ${it.r2?.bucket}" else "in ${it.imageDir}"}")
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
                    "Identifier ${it.identifier}, models ${it.artifactDir ?: "none"}, geofence ${if (it.geofenceEnabled) "on" else "off"}",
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
                    val manifest =
                        ArtifactManifest.read(
                            requireNotNull(config.artifactDir) { "No models found: add an artifact/ folder or set ARTIFACT_DIR" },
                        )
                    OnnxIdentifier(manifest.detectorDir, manifest.embedderDir, IdentifierSettings.read(manifest.settingsFile))
                }

                IdentifierKind.MOCK -> {
                    val demoPhotos = demoPhotosOf(requireNotNull(javaClass.getResource("/sample/demo.json")).readText())
                    MockIdentifier(SAMPLE_EMBEDDING_DIM, knownPhotos = mockCatsOf(demoPhotos, SAMPLE_EMBEDDING_DIM))
                }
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
        single { AccountService(get(), get(), get(), get(), get(), get(), get()) }
        single<Map<String, IdentityVerifier>> {
            val config = get<AuthConfig>()
            if (config.mockAuth) {
                LoggerFactory
                    .getLogger(
                        "AuthConfig",
                    ).warn("MOCK_AUTH is on: sign-in is mocked; credential \"sample\" is the sample player, any other value a new player")
                MockIdentityVerifier().let { mapOf("google" to it, "github" to it) }
            } else {
                buildMap {
                    put(
                        "google",
                        GoogleIdentityVerifier(
                            config.googleClientIds,
                            config.googleWeb,
                            config.googleDesktop,
                            config.callbackUrl("google"),
                        ),
                    )
                    config.github?.let { put("github", GitHubIdentityVerifier(it, config.callbackUrl("github"))) }
                }
            }
        }
        single { CaptureRepository() }
        single { ZoneRepository() }
        single { MapService(get(), get()) }
        single { SampleRepository() }
        single { SampleJournalService(get(), get(), get(), get(), get(), get()) }
        single { SeedRepository() }
        single { SeedCatalogService(get(), get(), get(), get(), get(), get(), get(), get()) }
        single { ThumbBackfillService(get(), get(), get()) }
        single { CatRepository() }
        single { CollectionRepository() }
        single { CatService(get(), get(), get(), get(), get()) }
        single { CollectionService(get(), get(), get(), get(), get()) }
        single { CaptureService(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        single { CleanupService(get(), get()) }
        single { RemovalService(get(), get(), get(), get()) }
        single { AdminRepository() }
        single { AdminProfileService(get(), get(), get(), get(), get()) }
        single { CurationService(get(), get(), get(), get(), get()) }
        single { ReviewService(get(), get(), get(), get(), get(), get(), get(), get()) }
    }
