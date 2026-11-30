package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.network.Failure

data class CaptureUiState(
    val phase: CapturePhase = CapturePhase.Ready,
    val block: ShutterBlock? = null,
    val boundaryLoaded: Boolean = false,
    val failure: Failure? = null,
    // the zone you're standing in, for the camera's chip
    val placeName: String? = null,
    // the camera has been shown once; walking out of campus then keeps it, with the shutter off
    val cameraOpen: Boolean = false,
    val detectionMode: DetectionMode = DetectionMode.Boxes,
    val flash: FlashMode = FlashMode.Auto,
    val lastShot: LastShot? = null,
) {
    val canShoot: Boolean get() = boundaryLoaded && block == null && phase == CapturePhase.Ready

    val showsBlockedPage: Boolean
        get() = phase == CapturePhase.Ready && boundaryLoaded && block != null && !(cameraOpen && block is ShutterBlock.OutsideCampus)
}
