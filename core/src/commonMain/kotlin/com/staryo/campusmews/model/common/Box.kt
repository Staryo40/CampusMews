package com.staryo.campusmews.model.common

import kotlinx.serialization.Serializable

@Serializable
data class Box(
    val x1: Int, 
    val y1: Int, 
    val x2: Int, 
    val y2: Int,
)
