package com.staryo.campusmews.feature.capture.rule.match

import com.staryo.campusmews.config.ArtifactManifest
import org.junit.Assume.assumeTrue
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.test.Test
import kotlin.test.assertEquals

// Runs only when real models are present (repo-root artifact/ or ARTIFACT_DIR)
class BundledSettingsDriftTest {
    @Test
    fun bundledSettingsMatchTheModelSettings() {
        val artifactDir =
            listOfNotNull(
                Path.of("../artifact"),
                System.getenv("ARTIFACT_DIR")?.takeIf { it.isNotBlank() }?.let { Path.of(it) },
            ).firstOrNull { it.resolve("MANIFEST.json").exists() }
        assumeTrue(artifactDir != null)

        val bundled = MatchSettings.parse(requireNotNull(javaClass.getResource("/identifier-settings.json")).readText())
        assertEquals(MatchSettings.read(ArtifactManifest.read(artifactDir!!).settingsFile), bundled)
    }
}
