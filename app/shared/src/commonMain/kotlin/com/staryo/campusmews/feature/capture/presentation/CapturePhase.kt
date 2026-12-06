package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CaptureSummary

sealed interface CapturePhase {
    data object Ready : CapturePhase

    // slow: the server is taking longer than usual
    data class Uploading(
        val upload: PendingUpload,
        val placeName: String,
        val slow: Boolean = false,
    ) : CapturePhase

    data class Failed(
        val upload: PendingUpload,
        val placeName: String,
        val reason: SendFailure,
    ) : CapturePhase

    // the server found no cat in the photo; nothing was stored
    data class NotProcessed(
        val upload: PendingUpload,
        val placeName: String,
    ) : CapturePhase

    // photo: the bytes just sent, drawn while the reveal zooms in
    class Revealing(
        val summary: CaptureSummary,
        val photo: ByteArray,
    ) : CapturePhase
}

enum class SendFailure { Offline, Rejected, SignedOut }
