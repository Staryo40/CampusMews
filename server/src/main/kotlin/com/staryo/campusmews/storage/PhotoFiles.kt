package com.staryo.campusmews.storage

import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.rule.image.fitWithin
import java.awt.image.BufferedImage

const val THUMB_MAX_SIDE = 400

fun thumbKeyOf(imageKey: String): String = "thumbs/$imageKey"

fun thumbnailOf(image: BufferedImage): ByteArray = encodeJpeg(fitWithin(image, THUMB_MAX_SIDE))

fun ImageStore.savePhoto(
    imageKey: String,
    jpeg: ByteArray,
    image: BufferedImage,
) {
    save(imageKey, jpeg)
    save(thumbKeyOf(imageKey), thumbnailOf(image))
}

fun ImageStore.deletePhoto(imageKey: String) {
    delete(imageKey)
    delete(thumbKeyOf(imageKey))
}
