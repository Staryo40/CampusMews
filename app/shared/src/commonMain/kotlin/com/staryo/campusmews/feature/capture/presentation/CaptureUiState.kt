package com.staryo.campusmews.feature.capture.presentation

data class CaptureUiState(
    val phase: CapturePhase = CapturePhase.Ready,
    val block: ShutterBlock? = null,
    // the zone you're standing in, for the camera's chip
    val placeName: String? = null,
    // the camera has been shown once; walking out of campus then keeps it, with the shutter off
    val cameraOpen: Boolean = false,
    val detectionMode: DetectionMode = DetectionMode.Boxes,
    val flash: FlashMode = FlashMode.Auto,
    val lastShot: LastShot? = null,
    val demoPhotos: Boolean? = null,
) {
    val canShoot: Boolean get() = block == null && phase == CapturePhase.Ready

    val showsBlockedPage: Boolean
        get() = phase == CapturePhase.Ready && block != null && !opensCamera(block) && !(cameraOpen && block is ShutterBlock.OutsideCampus)
}

// a fuzzy fix shows the camera with its own status line
fun opensCamera(block: ShutterBlock?): Boolean = block == null || block == ShutterBlock.FuzzyLocation
