package com.staryo.campusmews.feature.capture.rule.identify.mock

import com.staryo.campusmews.model.common.Box

data class MockCat(
    val box: Box,
    val embedding: FloatArray,
)
