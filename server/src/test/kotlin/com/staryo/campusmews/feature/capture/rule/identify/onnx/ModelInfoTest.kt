package com.staryo.campusmews.feature.capture.rule.identify.onnx

import java.nio.file.Files
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class ModelInfoTest {
    @Test
    fun readsDetectorInfo() {
        val folder = Files.createTempDirectory("detector")
        folder.resolve("model.json").writeText(
            """
            {"name":"dfine","input":{"name":"pixel_values","width":640,"height":640},
             "outputs":{"logits":{"shape":[1,300,80]}},"decode":{"top_k":300}}
            """,
        )
        assertEquals(DetectorInfo("dfine", "pixel_values", 640, 640, 80, 300), DetectorInfo.read(folder))
    }

    @Test
    fun readsEmbedderInfo() {
        val folder = Files.createTempDirectory("embedder")
        folder.resolve("model.json").writeText(
            """
            {"name":"dino","input":{"name":"pixel_values","shape":["n",3,224,224],
             "mean":[0.485,0.456,0.406],"std":[0.229,0.224,0.225]},"dim":1024}
            """,
        )
        val info = EmbedderInfo.read(folder)
        assertEquals("dino", info.name)
        assertEquals(224, info.size)
        assertEquals(1024, info.dim)
        assertContentEquals(floatArrayOf(0.485f, 0.456f, 0.406f), info.mean)
        assertContentEquals(floatArrayOf(0.229f, 0.224f, 0.225f), info.std)
    }
}
