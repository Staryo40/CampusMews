package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CaptureSummary

sealed interface CapturePhase {
    data object Ready : CapturePhase
    data class Uploading(val upload: PendingUpload) : CapturePhase
    data class Failed(val upload: PendingUpload) : CapturePhase
    data class Revealing(val summary: CaptureSummary) : CapturePhase
}
