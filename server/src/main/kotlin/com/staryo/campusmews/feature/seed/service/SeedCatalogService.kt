package com.staryo.campusmews.feature.seed.service

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.identify.mock.MockIdentifier
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.rule.image.fitWithin
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.feature.seed.repository.SeedRepository
import com.staryo.campusmews.feature.seed.rule.CoverCandidate
import com.staryo.campusmews.feature.seed.rule.SeedCatalog
import com.staryo.campusmews.feature.seed.rule.SeedPhoto
import com.staryo.campusmews.feature.seed.rule.coverOf
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.rule.username.usernameKey
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.deletePhoto
import com.staryo.campusmews.storage.savePhoto
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.Instant
import kotlin.uuid.Uuid

const val SEED_USERNAME = "CampusMews"
const val SEED_MAX_SIDE = 2048
private const val PROGRESS_EVERY = 50

// the profiled cats as photos from the campusmews account, which nobody can sign in to
class SeedCatalogService(
    private val database: Database,
    private val accountRepository: AccountRepository,
    private val catRepository: CatRepository,
    private val captureRepository: CaptureRepository,
    private val seedRepository: SeedRepository,
    private val catService: CatService,
    private val imageStore: ImageStore,
    private val identifier: Identifier,
) {
    fun seed(
        catalog: SeedCatalog,
        photoBytes: (String) -> ByteArray,
        log: (String) -> Unit = {},
    ): SeedResult {
        if (identifier is MockIdentifier) return SeedResult.NeedsModel
        if (transaction(database) { accountRepository.usernameKeyTaken(usernameKey(SEED_USERNAME)) }) return SeedResult.AlreadySeeded

        val skipped = mutableListOf<SkippedPhoto>()
        val prepared = mutableListOf<PreparedPhoto>()
        for ((index, photo) in catalog.photos.withIndex()) {
            prepare(photo, photoBytes).fold({ prepared += it }, { skipped += SkippedPhoto(photo.path, it.message ?: it.toString()) })
            if ((index + 1) % PROGRESS_EVERY == 0) log("${index + 1} / ${catalog.photos.size} photos, ${skipped.size} skipped")
        }

        val userId =
            try {
                transaction(database) { store(catalog, prepared) }
            } catch (e: Exception) {
                for (photo in prepared) {
                    imageStore.deletePhoto(photo.imageKey)
                }
                throw e
            }

        return SeedResult.Seeded(prepared.map { it.photo.cat }.toSet().size, prepared.size, skipped, userId)
    }

    // the photo is stored shrunk, so the box is found on the same pixels the app will show
    private fun prepare(
        photo: SeedPhoto,
        photoBytes: (String) -> ByteArray,
    ): Result<PreparedPhoto> =
        runCatching {
            val image = fitWithin(loadUprightImage(photoBytes(photo.path)), SEED_MAX_SIDE)
            val jpeg = encodeJpeg(image)
            val cats = identifier.identify(jpeg)
            require(cats.size == 1) { if (cats.isEmpty()) "no cat found" else "${cats.size} cats found" }
            val imageKey = "seed/${Uuid.random()}.jpg"
            imageStore.savePhoto(imageKey, jpeg, image)
            PreparedPhoto(photo, Instant.parse(photo.takenAt), cats.single(), imageKey, image.width, image.height)
        }

    private fun store(
        catalog: SeedCatalog,
        prepared: List<PreparedPhoto>,
    ): Uuid {
        val userId = accountRepository.createUser(SEED_USERNAME)
        val byCat = prepared.sortedBy { it.takenAt }.groupBy { it.photo.cat }
        val cats = catalog.cats.associateBy { it.key }
        val detections = mutableListOf<Pair<Uuid, Uuid>>()

        // numbers follow the first time each cat was met
        for ((key, photos) in byCat.entries.sortedBy { (_, photos) -> photos.first().takenAt }) {
            val profileId = catRepository.createProfile()
            val cat = cats[key]
            cat?.name?.let { seedRepository.nameCat(profileId, it) }
            val captures =
                photos.associate { photo ->
                    val captureId = captureRepository.insertCapture(userId, photo.imageKey, GeoLocation(photo.photo.lat, photo.photo.lon))
                    seedRepository.setTakenAt(captureId, photo.takenAt)
                    val detectionId =
                        captureRepository.insertDetection(
                            captureId = captureId,
                            box = photo.cat.box,
                            profileId = profileId,
                            state = DetectionIdentityState.CONFIRMED,
                            isRevealed = true,
                        )
                    captureRepository.insertEmbedding(detectionId, photo.cat.embeddingVersion, photo.cat.embedding)
                    detections += detectionId to profileId
                    photo.photo.path to captureId
                }
            val candidates = photos.map { CoverCandidate(it.photo.path, it.cat.box, it.width, it.height) }
            coverOf(candidates, cat?.cover)?.let { seedRepository.setCover(profileId, captures.getValue(it.path)) }
        }
        for ((detectionId, profileId) in detections) {
            captureRepository.setRevealedName(detectionId, catService.summary(profileId, userId)?.displayName)
        }
        return userId
    }
}

private data class PreparedPhoto(
    val photo: SeedPhoto,
    val takenAt: Instant,
    val cat: IdentifiedCat,
    val imageKey: String,
    val width: Int,
    val height: Int,
)
