package com.staryo.campusmews.feature.seed.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.identify.mock.MockIdentifier
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.repository.ProfileRow
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.seed.repository.SeedRepository
import com.staryo.campusmews.feature.seed.rule.SeedCat
import com.staryo.campusmews.feature.seed.rule.SeedCatalog
import com.staryo.campusmews.feature.seed.rule.SeedPhoto
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.storage.LocalImageUrls
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.awt.image.BufferedImage
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class SeedCatalogServiceTest {
    private val photoBytes = encodeJpeg(BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB))
    private lateinit var database: Database
    private lateinit var images: FakeImageStore

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        images = FakeImageStore()
    }

    private fun service(identifier: Identifier) =
        SeedCatalogService(
            database = database,
            accountRepository = AccountRepository(),
            catRepository = CatRepository(),
            captureRepository = CaptureRepository(),
            seedRepository = SeedRepository(),
            catService = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), LocalImageUrls("http://test")),
            imageStore = images,
            identifier = identifier,
        )

    // each photo's lat tells it apart in the database
    private fun photo(
        path: String,
        cat: Int,
        lat: Double,
        takenAt: String = "2026-10-20T09:00:00+07:00",
    ) = SeedPhoto(path, cat, lat, 107.61, takenAt)

    private fun seed(
        catalog: SeedCatalog,
        identifier: Identifier,
    ) = service(identifier).seed(catalog, { photoBytes })

    private fun profiles(): List<ProfileRow> = transaction(database) { CatRepository().profiles() }.sortedBy { it.number }

    private fun latOf(captureId: Uuid): Double =
        transaction(database) {
            Captures.selectAll().where { Captures.id eq captureId }.single()[Captures.lat]
        }

    @Test
    fun keepsPhotosWithOneCatAndSkipsTheRest() {
        val catalog =
            SeedCatalog(
                cats = listOf(SeedCat(1, name = "Siti")),
                photos = listOf(photo("one.jpg", 1, -6.1), photo("none.jpg", 1, -6.2), photo("two.jpg", 1, -6.3)),
            )

        val result = seed(catalog, QueueIdentifier(listOf(box()), emptyList(), listOf(box(), box())))

        assertIs<SeedResult.Seeded>(result)
        assertEquals(1, result.photos)
        assertEquals(listOf("none.jpg" to "no cat found", "two.jpg" to "2 cats found"), result.skipped.map { it.path to it.reason })
        assertEquals(1, images.photos.size)
        val detection = transaction(database) { Detections.selectAll().single() }
        assertEquals(DetectionIdentityState.CONFIRMED, detection[Detections.identityState])
        assertTrue(detection[Detections.isRevealed])
        assertEquals("Siti", profiles().single().name)
    }

    @Test
    fun usesThePickedCoverElseTheCatFillingMostOfTheFrame() {
        val catalog =
            SeedCatalog(
                cats = listOf(SeedCat(1, cover = "a-small.jpg"), SeedCat(2)),
                photos =
                    listOf(
                        photo("a-small.jpg", 1, -6.1),
                        photo("a-large.jpg", 1, -6.2),
                        photo("b-small.jpg", 2, -6.3),
                        photo("b-large.jpg", 2, -6.4),
                    ),
            )

        seed(catalog, QueueIdentifier(listOf(box(10)), listOf(box(80)), listOf(box(10)), listOf(box(80))))

        assertEquals(listOf(-6.1, -6.4), profiles().map { latOf(it.coverCaptureId!!) })
    }

    @Test
    fun catNumbersFollowWhenEachCatWasFirstMet() {
        val catalog =
            SeedCatalog(
                cats = listOf(SeedCat(1, name = "Later"), SeedCat(2, name = "Earlier")),
                photos =
                    listOf(
                        photo("later.jpg", 1, -6.1, "2026-10-28T09:00:00+07:00"),
                        photo("earlier.jpg", 2, -6.2, "2026-10-20T09:00:00+07:00"),
                    ),
            )

        seed(catalog, QueueIdentifier(listOf(box()), listOf(box())))

        assertEquals(listOf("Earlier", "Later"), profiles().map { it.name })
    }

    @Test
    fun seedsOnlyOnce() {
        val catalog = SeedCatalog(listOf(SeedCat(1)), listOf(photo("one.jpg", 1, -6.1)))

        seed(catalog, QueueIdentifier(listOf(box())))
        val again = seed(catalog, QueueIdentifier(listOf(box())))

        assertEquals(SeedResult.AlreadySeeded, again)
        assertEquals(1, profiles().size)
    }

    @Test
    fun seedsAsCampusMews() {
        val result = seed(SeedCatalog(listOf(SeedCat(1)), listOf(photo("one.jpg", 1, -6.1))), QueueIdentifier(listOf(box())))

        assertIs<SeedResult.Seeded>(result)
        assertEquals("CampusMews", transaction(database) { AccountRepository().user(result.userId) }?.username)
    }

    @Test
    fun anEarlierLowercaseSeedCountsAsSeeded() {
        transaction(database) { AccountRepository().createUser("campusmews") }

        val result = seed(SeedCatalog(listOf(SeedCat(1)), listOf(photo("one.jpg", 1, -6.1))), QueueIdentifier(listOf(box())))

        assertEquals(SeedResult.AlreadySeeded, result)
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun needsTheRealModel() {
        val catalog = SeedCatalog(listOf(SeedCat(1)), listOf(photo("one.jpg", 1, -6.1)))

        assertEquals(SeedResult.NeedsModel, seed(catalog, MockIdentifier()))
        assertTrue(images.saved.isEmpty())
    }

    private fun box(side: Int = 50) = Box(0, 0, side, side)
}

// answers each photo in turn with the given boxes
private class QueueIdentifier(
    vararg answers: List<Box>,
) : Identifier {
    override val embeddingVersion = "test"
    private val queue = ArrayDeque(answers.toList())

    override fun identify(image: ByteArray): List<IdentifiedCat> =
        queue.removeFirst().map { IdentifiedCat(it, 15, 0.9f, FloatArray(4) { 0.5f }, embeddingVersion) }
}
