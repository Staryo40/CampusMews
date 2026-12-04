package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class CameraAccess { Starting, Ready, NotAllowed, NoCamera }

// the phone's own camera behind the overlay
interface LiveCamera {
    val access: CameraAccess

    // the system dialog while it can still come up, the app's settings after
    fun askAgain()

    // an upright JPEG, or null when the camera couldn't take one
    suspend fun takePhoto(): ByteArray?

    @Composable
    fun Preview(modifier: Modifier)
}

// null where there's no live camera yet, so the demo photos stand in; active: only open while the overlay shows
@Composable
expect fun rememberLiveCamera(active: Boolean): LiveCamera?
