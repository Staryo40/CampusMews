package com.staryo.catgo.feature.capture.identify

enum class ResampleFilter(val support: Double) {
    BILINEAR(1.0),
    BICUBIC(2.0),
}
