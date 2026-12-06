package com.staryo.campusmews.feature.capture.data

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import com.staryo.campusmews.model.detection.Detection
import com.staryo.campusmews.model.detection.DetectionSettings
import com.staryo.campusmews.rule.detection.acceptDetections
import com.staryo.campusmews.rule.detection.countDetections
import com.staryo.campusmews.rule.detection.decodeDetections
import java.nio.FloatBuffer

private const val MODEL_ASSET = "detector/model.onnx"
private const val INPUT_SIZE = 640
private const val NUM_CLASSES = 80
private const val TOP_K = 300

private val Settings =
    DetectionSettings(
        detectConf = 0.25f,
        catClass = 15,
        rescueClasses = setOf(16, 17, 18, 19, 20, 21, 22, 23, 77),
        partContain = 0.5f,
        relConf = 0.5f,
    )

class CatDetector private constructor(
    context: Context,
) {
    private val env = OrtEnvironment.getEnvironment()
    private val session = env.createSession(context.assets.open(MODEL_ASSET).use { it.readBytes() }, OrtSession.SessionOptions())
    private val inputName = session.inputNames.first()
    private val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
    private val input = FloatArray(3 * INPUT_SIZE * INPUT_SIZE)

    fun detect(frame: Bitmap): List<Detection> {
        val scaled = Bitmap.createScaledBitmap(frame, INPUT_SIZE, INPUT_SIZE, true)
        scaled.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        if (scaled !== frame) scaled.recycle()

        val plane = INPUT_SIZE * INPUT_SIZE
        for (i in 0 until plane) {
            val p = pixels[i]
            input[i] = ((p shr 16) and 0xFF) / 255f
            input[plane + i] = ((p shr 8) and 0xFF) / 255f
            input[2 * plane + i] = (p and 0xFF) / 255f
        }

        return OnnxTensor
            .createTensor(
                env,
                FloatBuffer.wrap(input),
                longArrayOf(1, 3, INPUT_SIZE.toLong(), INPUT_SIZE.toLong()),
            ).use { tensor ->
                session.run(mapOf(inputName to tensor)).use { out ->
                    val logits = out.floats("logits")
                    val boxes = out.floats("pred_boxes")
                    countDetections(acceptDetections(decodeDetections(logits, boxes, NUM_CLASSES, TOP_K), Settings), Settings)
                }
            }
    }

    private fun OrtSession.Result.floats(name: String): FloatArray {
        val buffer = (get(name).get() as OnnxTensor).floatBuffer
        return FloatArray(buffer.remaining()).also { buffer.get(it) }
    }

    companion object {
        @Volatile
        private var shared: CatDetector? = null

        fun of(context: Context): CatDetector =
            shared ?: synchronized(this) {
                shared ?: CatDetector(context.applicationContext).also { shared = it }
            }
    }
}
