package com.staryo.campusmews.storage

import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PhotoFilesTest {
    private val photo = BufferedImage(2000, 1000, BufferedImage.TYPE_INT_RGB)

    @Test
    fun thumbnailFitsTheLongestSideIn400() {
        val thumb = ImageIO.read(ByteArrayInputStream(thumbnailOf(photo)))

        assertEquals(400, thumb.width)
        assertEquals(200, thumb.height)
    }

    @Test
    fun savingAPhotoAlsoSavesItsThumbnail() {
        val images = FakeImageStore()

        images.savePhoto("captures/a.jpg", encodeJpeg(photo), photo)

        assertNotNull(images.saved["captures/a.jpg"])
        assertNotNull(images.saved["thumbs/captures/a.jpg"])
    }

    @Test
    fun deletingAPhotoAlsoDeletesItsThumbnail() {
        val images = FakeImageStore()
        images.savePhoto("captures/a.jpg", encodeJpeg(photo), photo)

        images.deletePhoto("captures/a.jpg")

        assertTrue(images.saved.isEmpty())
    }
}
