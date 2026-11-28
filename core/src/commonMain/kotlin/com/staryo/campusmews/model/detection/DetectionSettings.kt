package com.staryo.campusmews.model.detection

data class DetectionSettings(
    val detectConf: Float,
    val catClass: Int,
    val rescueClasses: Set<Int>,
    val partContain: Float,
    val relConf: Float,
)
