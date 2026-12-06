package com.staryo.campusmews.rule.map

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class PinLayoutTest {
    @Test
    fun farApartPinsStayAtTheirPlaces() {
        val points = listOf(pin(1, 0.0, 0.0), pin(2, 100.0, 0.0), pin(3, 0.0, 100.0))

        val marks = layoutPins(points, atMaxZoom = false)

        assertEquals(points.map { PinMark.Single(it.catId, it.spot, it.spot) }.toSet(), marks.toSet())
    }

    @Test
    fun closePinsMergeIntoAClusterAtTheirMiddle() {
        val marks = layoutPins(listOf(pin(1, 0.0, 0.0), pin(2, 20.0, 0.0)), atMaxZoom = false)

        val cluster = assertIs<PinMark.Cluster>(marks.single())
        assertEquals(listOf(id(1), id(2)), cluster.catIds)
        assertEquals(Spot(10.0, 0.0), cluster.spot)
    }

    @Test
    fun aChainOfClosePinsKeepsMergingUntilMarksAreApart() {
        val points = (0..<4).map { pin(it, it * 40.0, 0.0) }

        val marks = layoutPins(points, atMaxZoom = false)

        assertMarksApart(marks)
        assertEveryCatOnce(points, marks)
    }

    @Test
    fun aPileAtMaxZoomSpreadsIntoSinglePins() {
        val points = (1..3).map { pin(it, 50.0, 50.0) }

        val marks = layoutPins(points, atMaxZoom = true)

        assertEquals(3, marks.size)
        for (mark in marks) {
            assertEquals(Spot(50.0, 50.0), assertIs<PinMark.Single>(mark).trueSpot)
        }
        assertMarksApart(marks)
    }

    @Test
    fun aPileBelowMaxZoomStaysACluster() {
        val marks = layoutPins((1..3).map { pin(it, 50.0, 50.0) }, atMaxZoom = false)

        assertEquals(3, assertIs<PinMark.Cluster>(marks.single()).catIds.size)
    }

    @Test
    fun aPileTooBigToSpreadStaysAClusterAtMaxZoom() {
        val marks = layoutPins((1..MAX_SPREAD + 1).map { pin(it, 0.0, 0.0) }, atMaxZoom = true)

        assertEquals(MAX_SPREAD + 1, assertIs<PinMark.Cluster>(marks.single()).catIds.size)
    }

    @Test
    fun aRingThatWouldTouchANeighbourTakesItIn() {
        val pile = (1..3).map { pin(it, 0.0, 0.0) }
        val neighbour = pin(9, 0.0, -55.0)

        val marks = layoutPins(pile + neighbour, atMaxZoom = true)

        assertEquals(4, marks.size)
        assertEquals(Spot(0.0, -55.0), marks.filterIsInstance<PinMark.Single>().single { it.catId == id(9) }.trueSpot)
        assertMarksApart(marks)
    }

    @Test
    fun aRingThatWouldGrowPastTheSpreadLimitStaysACluster() {
        val pile = (1..MAX_SPREAD).map { pin(it, 0.0, 0.0) }
        val neighbour = pin(99, 60.0, 0.0)

        val marks = layoutPins(pile + neighbour, atMaxZoom = true)

        assertEquals(
            MAX_SPREAD,
            marks
                .filterIsInstance<PinMark.Cluster>()
                .single()
                .catIds.size,
        )
        assertMarksApart(marks)
    }

    @Test
    fun theLayoutDoesNotDependOnInputOrder() {
        val points = randomPoints(Random(7), 30, 200.0)

        assertEquals(layoutPins(points, atMaxZoom = true).toSet(), layoutPins(points.reversed(), atMaxZoom = true).toSet())
    }

    @Test
    fun atMaxZoomEveryCatIsTappableInRandomLayouts() {
        val random = Random(2027)
        repeat(300) {
            val points = randomPoints(random, random.nextInt(1, 60), random.nextDouble(50.0, 600.0))
            assertTappable(points)
        }
    }

    @Test
    fun atMaxZoomEveryCatIsTappableInWorstCasePiles() {
        val onOneSpot = (0..<40).map { pin(it, 0.0, 0.0) }
        val tightGrid = (0..<49).map { pin(it, (it % 7) * 10.0, (it / 7) * 10.0) }
        val pilesSideBySide = (0..<24).map { pin(it, (it % 3) * 70.0, 0.0) }
        val pilesInALine = (0..<30).map { pin(it, (it / 2) * 47.0, 0.0) }

        for (layout in listOf(onOneSpot, tightGrid, pilesSideBySide, pilesInALine)) {
            assertTappable(layout)
        }
    }

    private fun assertTappable(points: List<PinPoint>) {
        val marks = layoutPins(points, atMaxZoom = true)
        assertEveryCatOnce(points, marks)
        assertMarksApart(marks)
    }

    private fun assertEveryCatOnce(
        points: List<PinPoint>,
        marks: List<PinMark>,
    ) {
        val ids =
            marks.flatMap { mark ->
                when (mark) {
                    is PinMark.Single -> listOf(mark.catId)
                    is PinMark.Cluster -> mark.catIds
                }
            }
        assertEquals(points.map { it.catId }.sortedBy { it.toString() }, ids.sortedBy { it.toString() })
    }

    private fun assertMarksApart(marks: List<PinMark>) {
        for (i in marks.indices) {
            for (j in i + 1..<marks.size) {
                val d = distance(marks[i].spot, marks[j].spot)
                assertTrue(d >= PIN_GAP_DP - 1e-6, "marks $i and $j are $d dp apart")
            }
        }
    }

    private fun randomPoints(
        random: Random,
        count: Int,
        size: Double,
    ): List<PinPoint> = (0..<count).map { pin(it, random.nextDouble(size), random.nextDouble(size)) }

    private fun pin(
        n: Int,
        x: Double,
        y: Double,
    ) = PinPoint(id(n), Spot(x, y))

    private fun id(n: Int) = Uuid.fromLongs(0, n.toLong())
}
