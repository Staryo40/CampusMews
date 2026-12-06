package com.staryo.campusmews.feature.capture.data

private const val DETECTION_MODE_KEY = "itbcatproject.detectionMode"

class LocalStorageCameraPrefs : CameraPrefs {
    override fun readDetectionMode(): String? = getItem(DETECTION_MODE_KEY)

    override fun writeDetectionMode(mode: String) {
        setItem(DETECTION_MODE_KEY, mode)
    }
}

private fun getItem(key: String): String? = js("localStorage.getItem(key)")

private fun setItem(
    key: String,
    value: String,
): Unit = js("localStorage.setItem(key, value)")
