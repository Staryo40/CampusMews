package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.map.MAX_DP_PER_METRE
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.rule.map.PIN_GAP_DP
import com.staryo.campusmews.rule.map.PinMark
import com.staryo.campusmews.rule.map.PinPoint
import com.staryo.campusmews.rule.map.Spot
import com.staryo.campusmews.rule.map.layoutPins
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow

// pins are laid out again only when the zoom crosses one of these steps
private const val ZOOM_STEP = 1.04

// a cluster tap looks for its split this many steps apart
private const val SPLIT_STEPS = 3

// the zoom step at or below a scale; laying out there keeps marks at least the gap apart at the real scale
fun layoutScaleOf(scale: Float): Float {
    if (scale >= MAX_DP_PER_METRE - 0.01f) return scale
    return ZOOM_STEP.pow(stepOf(scale)).toFloat()
}

// the cats' pins and clusters at a zoom, placed in map metres
fun pinMarksAt(
    cats: List<CatSummary>,
    layoutScale: Float,
    atMaxZoom: Boolean,
): List<PinMark> {
    val points =
        cats.map { cat ->
            val metres = BaseMap.metresOf(cat.pin)
            PinPoint(cat.id, Spot(metres.x.toDouble(), metres.y.toDouble()))
        }
    return layoutPins(points, atMaxZoom, gap = PIN_GAP_DP / layoutScale)
}

// the first zoom above this one where the cluster's cats no longer share one mark; null when only max zoom splits it
fun splitScaleOf(
    cluster: PinMark.Cluster,
    cats: List<CatSummary>,
    from: Float,
): Float? {
    var step = stepOf(from)
    while (true) {
        step += SPLIT_STEPS
        val scale = ZOOM_STEP.pow(step).toFloat()
        if (scale >= MAX_DP_PER_METRE) return null
        val together =
            pinMarksAt(cats, scale, atMaxZoom = false).any { mark ->
                mark is PinMark.Cluster && mark.catIds.containsAll(cluster.catIds)
            }
        if (!together) return scale
    }
}

// a scale that is a step itself (after Float rounding) counts as that step
private fun stepOf(scale: Float): Int = floor(ln(scale.toDouble()) / ln(ZOOM_STEP) + 1e-4).toInt()

fun stillPiledAtMaxZoom(
    cluster: PinMark.Cluster,
    cats: List<CatSummary>,
): Boolean =
    pinMarksAt(cats, MAX_DP_PER_METRE, atMaxZoom = true).any { mark ->
        mark is PinMark.Cluster && mark.catIds.containsAll(cluster.catIds)
    }
