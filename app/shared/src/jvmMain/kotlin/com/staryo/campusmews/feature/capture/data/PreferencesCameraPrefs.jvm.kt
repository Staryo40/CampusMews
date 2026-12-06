package com.staryo.campusmews.feature.capture.data

import java.util.prefs.Preferences

private const val DETECTION_MODE_KEY = "detection_mode"

class PreferencesCameraPrefs(
    private val node: Preferences = Preferences.userRoot().node("itbcatproject/camera"),
) : CameraPrefs {
    override fun readDetectionMode(): String? = node.get(DETECTION_MODE_KEY, null)

    override fun writeDetectionMode(mode: String) {
        node.put(DETECTION_MODE_KEY, mode)
    }
}
