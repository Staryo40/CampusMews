package com.staryo.campusmews.feature.common.rule.image

enum class ResampleFilter(
    val support: Double,
) {
    BILINEAR(1.0),
    BICUBIC(2.0),
}
