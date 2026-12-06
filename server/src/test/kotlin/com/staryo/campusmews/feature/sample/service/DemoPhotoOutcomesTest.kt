package com.staryo.campusmews.feature.sample.service

import com.staryo.campusmews.config.CaptureConfig
import com.staryo.campusmews.config.IdentifierKind
import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.mock.MockIdentifier
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.campusmews.feature.capture.service.CaptureService
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.feature.sample.repository.SampleRepository
import com.staryo.campusmews.feature.sample.rule.demoPhotosOf
import com.staryo.campusmews.feature.sample.rule.mockCatsOf
import com.staryo.campusmews.feature.sample.rule.sampleJournalOf
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.storage.LocalImageUrls
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.exposed.v1.jdbc.Database
import java.awt.image.BufferedImage
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class DemoPhotoOutcomesTest {
    private val appFolder = File("../app/shared/src/commonMain/composeResources/files/demo")
    private val places =
        Json.parseToJsonElement(File(appFolder, "demo.json").readText()).jsonArray.associate {
            val place = it.jsonObject
            place.getValue("file").jsonPrimitive.content to
                GeoLocation(place.getValue("lat").jsonPrimitive.double, place.getValue("lon").jsonPrimitive.double)
        }
    private lateinit var database: Database
    private lateinit var service: CaptureService
    private lateinit var judge: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        val images = FakeImageStore()
        val journal = sampleJournalOf(javaClass.classLoader.getResource("sample/journal.json")!!.readText())
        SampleJournalService(database, AccountRepository(), CatRepository(), CaptureRepository(), SampleRepository(), images)
            .seedIfMissing(journal, { encodeJpeg(BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB)) })
        val demoPhotos = demoPhotosOf(javaClass.classLoader.getResource("sample/demo.json")!!.readText())
        val settings = MatchSettings.parse(javaClass.getResource("/identifier-settings.json")!!.readText())
        val imageUrls = LocalImageUrls("http://test")
        service =
            CaptureService(
                database = database,
                config = CaptureConfig(IdentifierKind.MOCK, null, true),
                identifier = MockIdentifier(SAMPLE_EMBEDDING_DIM, knownPhotos = mockCatsOf(demoPhotos, SAMPLE_EMBEDDING_DIM)),
                captureRepository = CaptureRepository(),
                catRepository = CatRepository(),
                catService = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), imageUrls),
                zoneRepository = ZoneRepository(),
                imageStore = images,
                imageUrls = imageUrls,
                matchSettings = settings,
                formula = FloorPenaltyFormula(settings.locationFloorM, settings.locationWeightPer100m),
                cleanupService = CleanupService(CaptureRepository(), CatRepository()),
            )
        judge = TestRows(database).user("judge")
    }

    private fun upload(file: String): CaptureSummary = service.upload(judge, File(appFolder, file).readBytes(), places.getValue(file))

    @Test
    fun anotherPhotoOfSitiIsSiti() {
        val summary = upload("siti.jpg")

        assertEquals(RevealTier.MATCHED, summary.main.tier)
        assertEquals("Siti", summary.main.cat.displayName)
    }

    @Test
    fun anotherPhotoOfTheCalicoIsMatched() {
        assertEquals(RevealTier.MATCHED, upload("calico.jpg").main.tier)
    }

    @Test
    fun aCatNobodyMetIsNew() {
        assertEquals(RevealTier.NEW, upload("new-cat.jpg").main.tier)
    }

    @Test
    fun theLookalikeLooksLikeSiti() {
        val summary = upload("look-alike.jpg")

        assertEquals(RevealTier.SUSPECTED, summary.main.tier)
        assertEquals("Siti", summary.main.cat.displayName)
    }

    @Test
    fun theLookalikeStillLooksLikeSitiAfterSitiIsMetNearby() {
        upload("siti.jpg")

        assertEquals(RevealTier.SUSPECTED, upload("look-alike.jpg").main.tier)
    }

    @Test
    fun theFamilyIsThreeCatsMetBefore() {
        val summary = upload("family.jpg")

        assertEquals(List(3) { RevealTier.MATCHED }, (listOf(summary.main) + summary.others).map { it.tier })
    }
}
