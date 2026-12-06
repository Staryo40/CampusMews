package com.staryo.campusmews.feature.sample.service

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.service.MOCK_PROVIDER
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.feature.sample.repository.SampleRepository
import com.staryo.campusmews.feature.sample.rule.SampleJournal
import com.staryo.campusmews.feature.sample.rule.sampleCatVector
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.savePhoto
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

const val SAMPLE_PROVIDER = MOCK_PROVIDER
const val SAMPLE_EMBEDDING_VERSION = "mock"
const val SAMPLE_EMBEDDING_DIM = 1024
private const val JOINED_DAYS_AGO = 4
private const val MINUTES_BETWEEN_PHOTOS = 20

class SampleJournalService(
    private val database: Database,
    private val accountRepository: AccountRepository,
    private val catRepository: CatRepository,
    private val captureRepository: CaptureRepository,
    private val sampleRepository: SampleRepository,
    private val imageStore: ImageStore,
) {
    fun seedIfMissing(
        journal: SampleJournal,
        photoBytes: (String) -> ByteArray,
        now: Instant = Clock.System.now(),
    ): Boolean =
        transaction(database) {
            if (accountRepository.userByOauth(SAMPLE_PROVIDER, journal.players.first().account) != null) return@transaction false

            val players =
                journal.players.associate { player ->
                    val userId = accountRepository.createUser(player.username)
                    accountRepository.linkOauth(userId, SAMPLE_PROVIDER, player.account)
                    sampleRepository.setJoinedAt(userId, now - JOINED_DAYS_AGO.days)
                    player.key to userId
                }
            val cats =
                journal.cats.associate { cat ->
                    val profileId = catRepository.createProfile()
                    cat.name?.let { sampleRepository.nameCat(profileId, it) }
                    cat.key to profileId
                }
            val photos = journal.photos.sortedByDescending { it.daysAgo }

            for ((index, photo) in photos.withIndex()) {
                val imageKey = "sample/${photo.file}"
                val bytes = photoBytes(photo.file)
                imageStore.savePhoto(imageKey, bytes, loadUprightImage(bytes))
                val captureId = captureRepository.insertCapture(players.getValue(photo.player), imageKey, GeoLocation(photo.lat, photo.lon))
                sampleRepository.setTakenAt(captureId, now - photo.daysAgo.days - ((photos.size - index) * MINUTES_BETWEEN_PHOTOS).minutes)

                for ((position, detection) in photo.cats.withIndex()) {
                    val (x1, y1, x2, y2) = detection.box
                    val detectionId =
                        captureRepository.insertDetection(
                            captureId = captureId,
                            box = Box(x1, y1, x2, y2),
                            profileId = cats.getValue(detection.cat),
                            state = stateOf(detection.state),
                            isRevealed = position == 0,
                        )
                    captureRepository.insertEmbedding(
                        detectionId,
                        SAMPLE_EMBEDDING_VERSION,
                        sampleCatVector(detection.cat, SAMPLE_EMBEDDING_DIM),
                    )
                    detection.firstGuess?.let { sampleRepository.setFirstGuess(detectionId, cats.getValue(it.cat), stateOf(it.state)) }
                }
            }
            true
        }
}

private fun stateOf(name: String): DetectionIdentityState = DetectionIdentityState.valueOf(name.uppercase())
