package com.staryo.catgo.rule.detection

import com.staryo.catgo.model.detection.Detection
import com.staryo.catgo.model.detection.DetectionSettings

fun acceptDetections(candidates: List<Detection>, settings: DetectionSettings): List<Detection> {
    val confident = candidates.filter { it.score >= settings.detectConf }
    val cats = confident.filter { it.classId == settings.catClass }
    
    if (cats.isNotEmpty()) return cats
    
    val rescued = confident.filter { it.classId in settings.rescueClasses }.maxByOrNull { it.score }
    return listOfNotNull(rescued)
}
