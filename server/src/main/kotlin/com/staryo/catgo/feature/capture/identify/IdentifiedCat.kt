package com.staryo.catgo.feature.capture.identify

import com.staryo.catgo.model.common.Box

data class IdentifiedCat(
    val box: Box,
    val classId: Int,
    val embedding: FloatArray,
    val embeddingVersion: String,
)
