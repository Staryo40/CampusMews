package com.staryo.catgo.feature.capture.presentation

import com.staryo.catgo.common.network.Failure

data class CaptureUiState(
    val phase: CapturePhase = CapturePhase.Ready,
    val block: ShutterBlock? = null,
    val boundaryLoaded: Boolean = false,
    val failure: Failure? = null,
) {
    val canShoot: Boolean get() = boundaryLoaded && block == null && phase == CapturePhase.Ready
}
