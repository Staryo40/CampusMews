package com.staryo.campusmews.feature.capture.rule.image

import com.staryo.campusmews.feature.common.rule.image.ResampleFilter
import com.staryo.campusmews.feature.common.rule.image.resize
import com.staryo.campusmews.model.common.Box
import java.awt.image.BufferedImage

fun cropAndResize(
    image: BufferedImage,
    box: Box,
    size: Int,
): BufferedImage {
    val crop = image.getSubimage(box.x1, box.y1, box.x2 - box.x1, box.y2 - box.y1)
    return resize(crop, size, size, ResampleFilter.BICUBIC)
}
