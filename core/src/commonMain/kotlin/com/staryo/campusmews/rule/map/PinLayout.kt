package com.staryo.campusmews.rule.map

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.uuid.Uuid

const val PIN_GAP_DP = 48.0
const val MAX_SPREAD = 8

data class Spot(
    val x: Double,
    val y: Double,
)

data class PinPoint(
    val catId: Uuid,
    val spot: Spot,
)

sealed interface PinMark {
    val spot: Spot

    // trueSpot differs from spot when the pin was spread away from its place
    data class Single(
        val catId: Uuid,
        override val spot: Spot,
        val trueSpot: Spot,
    ) : PinMark

    data class Cluster(
        val catIds: List<Uuid>,
        override val spot: Spot,
    ) : PinMark
}

private class PinGroup(
    val members: List<PinPoint>,
) {
    val centre = Spot(members.sumOf { it.spot.x } / members.size, members.sumOf { it.spot.y } / members.size)
    val firstId = members.minOf { it.catId.toString() }
}

fun layoutPins(
    points: List<PinPoint>,
    atMaxZoom: Boolean,
    gap: Double = PIN_GAP_DP,
): List<PinMark> {
    val close = mergeCloseGroups(points.sortedBy { it.catId.toString() }.map { PinGroup(listOf(it)) }, gap)
    val (groups, rings) = if (atMaxZoom) fittingRings(close, gap) else close to emptyMap()

    return groups.flatMap { group ->
        val ring = rings[group]
        when {
            ring != null -> ring
            group.members.size == 1 -> group.members.map { PinMark.Single(it.catId, it.spot, it.spot) }
            else -> listOf(PinMark.Cluster(group.members.map { it.catId }.sortedBy { it.toString() }, group.centre))
        }
    }
}

private fun mergeCloseGroups(
    start: List<PinGroup>,
    gap: Double,
): List<PinGroup> {
    val groups = start.toMutableList()
    while (true) {
        var closest: Pair<Int, Int>? = null
        var closestDistance = gap
        for (i in groups.indices) {
            for (j in i + 1..<groups.size) {
                val d = distance(groups[i].centre, groups[j].centre)
                if (d < closestDistance) {
                    closestDistance = d
                    closest = i to j
                }
            }
        }
        val (i, j) = closest ?: return groups
        val merged = PinGroup(groups[i].members + groups[j].members)
        groups.removeAt(j)
        groups[i] = merged
    }
}

// smaller piles first; a ring that would touch another mark takes that mark in and spreads again; past the spread limit the pile stays as it was
private fun fittingRings(
    start: List<PinGroup>,
    gap: Double,
): Pair<List<PinGroup>, Map<PinGroup, List<PinMark.Single>>> {
    val groups = start.toMutableList()
    val rings = mutableMapOf<PinGroup, List<PinMark.Single>>()
    val candidates =
        groups
            .filter { it.members.size in 2..MAX_SPREAD }
            .sortedWith(compareBy<PinGroup> { it.members.size }.thenBy { it.firstId })

    for (candidate in candidates) {
        if (candidate !in groups) continue
        val keptGroups = groups.toList()
        val keptRings = rings.toMap()
        var group = candidate
        while (true) {
            val ring = ringOf(group, gap)
            val touched =
                groups.filter { other ->
                    other !== group &&
                        (rings[other]?.map { it.spot } ?: listOf(other.centre)).any { spot -> ring.any { distance(it.spot, spot) < gap } }
                }
            if (touched.isEmpty()) {
                rings[group] = ring
                break
            }
            val grown = PinGroup(group.members + touched.flatMap { it.members })
            if (grown.members.size > MAX_SPREAD) {
                groups.clear()
                groups += keptGroups
                rings.clear()
                rings += keptRings
                break
            }
            groups[groups.indexOf(group)] = grown
            groups.removeAll(touched)
            for (touchedGroup in touched) {
                rings.remove(touchedGroup)
            }
            group = grown
        }
    }
    return groups to rings
}

private fun ringOf(
    group: PinGroup,
    gap: Double,
): List<PinMark.Single> {
    val count = group.members.size
    // the chord between neighbouring slots is exactly the gap
    val radius = gap / (2 * sin(PI / count)) + 1e-6
    val byAngle =
        group.members.sortedWith(
            compareBy<PinPoint> { angleOf(group.centre, it.spot) }.thenBy { it.catId.toString() },
        )
    val start = byAngle.first().spot.let { if (distance(it, group.centre) < 1e-9) -PI / 2 else angleOf(group.centre, it) }

    return byAngle.mapIndexed { index, pin ->
        val angle = start + index * 2 * PI / count
        PinMark.Single(pin.catId, Spot(group.centre.x + radius * cos(angle), group.centre.y + radius * sin(angle)), pin.spot)
    }
}

private fun angleOf(
    centre: Spot,
    spot: Spot,
): Double = atan2(spot.y - centre.y, spot.x - centre.x)

internal fun distance(
    a: Spot,
    b: Spot,
): Double = hypot(a.x - b.x, a.y - b.y)
