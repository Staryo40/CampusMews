package com.staryo.campusmews.feature.capture.rule.identify

import com.staryo.campusmews.model.common.Box

data class IdentifiedCat(
    val box: Box,
    val classId: Int,
    val detectorScore: Float,
    val embedding: FloatArray,
    val embeddingVersion: String,
)
