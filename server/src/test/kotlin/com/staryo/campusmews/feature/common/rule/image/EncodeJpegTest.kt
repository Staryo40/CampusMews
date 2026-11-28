package com.staryo.campusmews.feature.common.rule.image

import com.drew.imaging.ImageMetadataReader
import com.drew.metadata.exif.ExifIFD0Directory
import com.staryo.campusmews.feature.common.rule.TestImages.isRed
import com.staryo.campusmews.feature.common.rule.TestImages.jpegWithOrientation
import com.staryo.campusmews.feature.common.rule.TestImages.redTopLeftQuadrant
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EncodeJpegTest {
    private val rotated = jpegWithOrientation(redTopLeftQuadrant(), 6)

    @Test
    fun storedImageIsUpright() {
        val stored = ImageIO.read(ByteArrayInputStream(encodeJpeg(loadUprightImage(rotated))))
        assertEquals(64, stored.width)
        assertEquals(32, stored.height)
        assertTrue(isRed(stored.getRGB(48, 8)))
    }

    @Test
    fun storedImageHasNoExif() {
        val stored = encodeJpeg(loadUprightImage(rotated))
        assertNull(ImageMetadataReader.readMetadata(ByteArrayInputStream(stored)).getFirstDirectoryOfType(ExifIFD0Directory::class.java))
    }
}
