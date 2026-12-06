package com.staryo.campusmews.feature.common.rule

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

internal object TestImages {
    const val RED = 0xFF0000
    const val BLUE = 0x0000FF

    fun image(
        width: Int,
        height: Int,
        pixel: (x: Int, y: Int) -> Int,
    ): BufferedImage {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        for (y in 0 until height) {
            for (x in 0 until width) {
                image.setRGB(x, y, pixel(x, y))
            }
        }
        return image
    }

    fun pixels(image: BufferedImage): List<Int> =
        image.getRGB(0, 0, image.width, image.height, null, 0, image.width).map { it and 0xFFFFFF }

    fun redTopLeftQuadrant(): BufferedImage = image(32, 64) { x, y -> if (x < 16 && y < 32) RED else BLUE }

    fun jpeg(image: BufferedImage): ByteArray = ByteArrayOutputStream().also { ImageIO.write(image, "jpg", it) }.toByteArray()

    fun jpegWithOrientation(
        image: BufferedImage,
        orientation: Int,
    ): ByteArray {
        val plain = jpeg(image)
        val payload =
            byteArrayOf(
                0x45,
                0x78,
                0x69,
                0x66,
                0x00,
                0x00,
                0x49,
                0x49,
                0x2A,
                0x00,
                0x08,
                0x00,
                0x00,
                0x00,
                0x01,
                0x00,
                0x12,
                0x01,
                0x03,
                0x00,
                0x01,
                0x00,
                0x00,
                0x00,
                orientation.toByte(),
                0x00,
                0x00,
                0x00,
                0x00,
                0x00,
                0x00,
                0x00,
            )
        val length = payload.size + 2
        val app1 = byteArrayOf(0xFF.toByte(), 0xE1.toByte(), (length shr 8).toByte(), length.toByte()) + payload
        return plain.copyOfRange(0, 2) + app1 + plain.copyOfRange(2, plain.size)
    }

    fun isRed(rgb: Int): Boolean = ((rgb shr 16) and 0xFF) > 200 && (rgb and 0xFF) < 60
}
