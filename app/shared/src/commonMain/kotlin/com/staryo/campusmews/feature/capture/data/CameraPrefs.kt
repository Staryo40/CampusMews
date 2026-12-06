package com.staryo.campusmews.feature.capture.data

// the camera's remembered choices, kept per device
interface CameraPrefs {
    fun readDetectionMode(): String?

    fun writeDetectionMode(mode: String)
}
