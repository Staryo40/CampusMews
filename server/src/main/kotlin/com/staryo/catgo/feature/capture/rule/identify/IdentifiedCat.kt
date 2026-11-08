package com.staryo.catgo.feature.capture.rule.identify

import com.staryo.catgo.model.common.Box

data class IdentifiedCat(
    val box: Box,
    val classId: Int,
    val detectorScore: Float,
    val embedding: FloatArray,
    val embeddingVersion: String,
)
