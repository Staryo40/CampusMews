package com.staryo.campusmews.feature.capture.presentation

// what the camera draws over each detected cat; tapping the control cycles through them
enum class DetectionMode {
    NoBoxes,
    Boxes,
    BoxesAndScore,
    ;

    fun next(): DetectionMode = entries[(ordinal + 1) % entries.size]
}
