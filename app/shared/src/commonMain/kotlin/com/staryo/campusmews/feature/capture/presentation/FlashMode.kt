package com.staryo.campusmews.feature.capture.presentation

enum class FlashMode {
    Auto,
    On,
    Off,
    ;

    fun next(): FlashMode = entries[(ordinal + 1) % entries.size]
}
