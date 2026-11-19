package com.staryo.catgo.feature.capture.presentation

import com.staryo.catgo.model.capture.CaptureSummary

sealed interface CapturePhase {
    data object Ready : CapturePhase
    data class Uploading(val photo: ByteArray) : CapturePhase
    data object Failed : CapturePhase
    data class Revealing(val summary: CaptureSummary) : CapturePhase
}
