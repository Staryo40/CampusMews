package com.staryo.campusmews.model.detection

data class Detection(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val classId: Int,
    val score: Float,
)
