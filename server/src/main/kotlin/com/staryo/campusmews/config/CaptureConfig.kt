package com.staryo.campusmews.config

import java.nio.file.Path
import kotlin.io.path.exists

private val DEFAULT_ARTIFACT_DIR: Path = Path.of("artifact")

data class CaptureConfig(
    val identifier: IdentifierKind,
    val artifactDir: Path?,
    val geofenceEnabled: Boolean,
) {
    companion object {
        fun fromEnvironment(): CaptureConfig {
            val artifactDir = findArtifactDir()

            return CaptureConfig(
                identifier =
                    env("IDENTIFIER")?.let { IdentifierKind.valueOf(it.uppercase()) }
                        ?: if (artifactDir != null) IdentifierKind.ONNX else IdentifierKind.MOCK,
                artifactDir = artifactDir,
                geofenceEnabled = env("GEOFENCE") == "on",
            )
        }

        private fun findArtifactDir(): Path? {
            if (DEFAULT_ARTIFACT_DIR.resolve("MANIFEST.json").exists()) return DEFAULT_ARTIFACT_DIR

            return env("ARTIFACT_DIR")?.let { Path.of(it) }
        }

        private fun env(name: String): String? = System.getenv(name)?.takeIf { it.isNotBlank() }
    }
}
