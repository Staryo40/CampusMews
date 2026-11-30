package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CaptureSummary

sealed interface CapturePhase {
    data object Ready : CapturePhase
    data class Uploading(val upload: PendingUpload) : CapturePhase
    data class Failed(val upload: PendingUpload) : CapturePhase
    // the server found no cat in the photo; nothing was stored
    data class NotProcessed(val upload: PendingUpload, val placeName: String) : CapturePhase
    data class Revealing(val summary: CaptureSummary) : CapturePhase
}
