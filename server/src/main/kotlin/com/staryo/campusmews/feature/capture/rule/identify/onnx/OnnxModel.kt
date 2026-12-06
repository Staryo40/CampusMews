package com.staryo.campusmews.feature.capture.rule.identify.onnx

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer
import java.nio.file.Path

class OnnxModel(
    modelFile: Path,
) : AutoCloseable {
    private val environment = OrtEnvironment.getEnvironment()
    private val session = environment.createSession(modelFile.toString(), OrtSession.SessionOptions())

    fun run(
        inputName: String,
        input: FloatArray,
        shape: LongArray,
    ): Map<String, FloatArray> {
        OnnxTensor.createTensor(environment, FloatBuffer.wrap(input), shape).use { tensor ->
            session.run(mapOf(inputName to tensor)).use { result ->
                return result.associate { (name, value) -> name to toFloatArray(value as OnnxTensor) }
            }
        }
    }

    override fun close() {
        session.close()
    }
}

private fun toFloatArray(tensor: OnnxTensor): FloatArray {
    val buffer = tensor.floatBuffer
    return FloatArray(buffer.remaining()).also { buffer.get(it) }
}
