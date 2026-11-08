package com.staryo.catgo.feature.capture.rule.image

import com.drew.imaging.ImageMetadataReader
import com.drew.imaging.ImageProcessingException
import com.drew.metadata.exif.ExifIFD0Directory
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO

fun loadUprightImage(bytes: ByteArray): BufferedImage {
    val image = ImageIO.read(ByteArrayInputStream(bytes)) ?: throw IllegalArgumentException("Unsupported image format")
    
    return applyOrientation(image, readOrientation(bytes))
}

private fun readOrientation(bytes: ByteArray): Int {
    return try {
        val directory = ImageMetadataReader.readMetadata(ByteArrayInputStream(bytes))
            .getFirstDirectoryOfType(ExifIFD0Directory::class.java)
        if (directory != null && directory.containsTag(ExifIFD0Directory.TAG_ORIENTATION)) {
            directory.getInt(ExifIFD0Directory.TAG_ORIENTATION)
        } else {
            1
        }
    } catch (e: ImageProcessingException) {
        1
    }
}

private fun applyOrientation(image: BufferedImage, orientation: Int): BufferedImage {
    val w = image.width
    val h = image.height
    
    val swapsSides = orientation in 5..8
    val out = BufferedImage(if (swapsSides) h else w, if (swapsSides) w else h, BufferedImage.TYPE_INT_RGB)
    val pixels = image.getRGB(0, 0, w, h, null, 0, w)
    
    for (sy in 0 until h) {
        for (sx in 0 until w) {
            val (dx, dy) = when (orientation) {
                2 -> (w - 1 - sx) to sy
                3 -> (w - 1 - sx) to (h - 1 - sy)
                4 -> sx to (h - 1 - sy)
                5 -> sy to sx
                6 -> (h - 1 - sy) to sx
                7 -> (h - 1 - sy) to (w - 1 - sx)
                8 -> sy to (w - 1 - sx)
                else -> sx to sy
            }
            out.setRGB(dx, dy, pixels[sy * w + sx])
        }
    }
    
    return out
}
