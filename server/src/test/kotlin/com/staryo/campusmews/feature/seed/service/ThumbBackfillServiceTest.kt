package com.staryo.campusmews.feature.seed.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.awt.image.BufferedImage
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ThumbBackfillServiceTest {
    private val photoBytes = encodeJpeg(BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB))
    private val oldThumb = byteArrayOf(1, 2, 3)
    private lateinit var database: Database
    private lateinit var images: FakeImageStore

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        images = FakeImageStore()
        transaction(database) {
            val shooter = AccountRepository().createUser("shooter")
            listOf("captures/new.jpg", "captures/done.jpg", "captures/lost.jpg").forEach {
                CaptureRepository().insertCapture(shooter, it, GeoLocation(-6.89, 107.61))
            }
        }
        images.save("captures/new.jpg", photoBytes)
        images.save("captures/done.jpg", photoBytes)
        images.save("thumbs/captures/done.jpg", oldThumb)
    }

    @Test
    fun makesOnlyTheMissingThumbnails() {
        val result = ThumbBackfillService(database, CaptureRepository(), images).backfill()

        assertEquals(1, result.made)
        assertEquals(1, result.existing)
        assertEquals(listOf("captures/lost.jpg"), result.missing)
        assertNotNull(images.saved["thumbs/captures/new.jpg"])
        assertContentEquals(oldThumb, images.saved["thumbs/captures/done.jpg"])
    }
}
