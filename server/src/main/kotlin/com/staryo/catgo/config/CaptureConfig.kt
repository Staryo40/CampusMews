package com.staryo.catgo.config

import java.nio.file.Path

data class CaptureConfig(
    val identifier: IdentifierKind,
    val artifactDir: Path?,
    val imageDir: Path,
    val geofenceEnabled: Boolean,
) {
    companion object {
        fun fromEnvironment(): CaptureConfig = CaptureConfig(
            identifier = IdentifierKind.valueOf((System.getenv("IDENTIFIER") ?: "onnx").uppercase()),
            artifactDir = System.getenv("ARTIFACT_DIR")?.takeIf { it.isNotBlank() }?.let { Path.of(it) },
            imageDir = Path.of(System.getenv("IMAGE_DIR") ?: "images"),
            geofenceEnabled = System.getenv("GEOFENCE") != "off",
        )
    }
}
