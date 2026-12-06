package com.staryo.campusmews.feature.capture.data

import android.content.Context

private const val PREFERENCES_NAME = "itbcatproject_camera"
private const val DETECTION_MODE_KEY = "detection_mode"

class SharedPreferencesCameraPrefs(
    context: Context,
) : CameraPrefs {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun readDetectionMode(): String? = preferences.getString(DETECTION_MODE_KEY, null)

    override fun writeDetectionMode(mode: String) {
        preferences.edit().putString(DETECTION_MODE_KEY, mode).apply()
    }
}
