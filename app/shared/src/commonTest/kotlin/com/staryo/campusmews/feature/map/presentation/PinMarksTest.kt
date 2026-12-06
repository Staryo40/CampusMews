package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.ui.map.MAX_DP_PER_METRE
import com.staryo.campusmews.common.ui.map.MIN_DP_PER_METRE
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.rule.map.PinMark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class PinMarksTest {
    private val here = sampleCat().copy(id = Uuid.fromLongs(0, 1), pin = GeoLocation(-6.8905, 107.6105))

    // about 30 m north of it
    private val north = sampleCat().copy(id = Uuid.fromLongs(0, 2), pin = GeoLocation(-6.8905 + 30 / 111_320.0, 107.6105))
    private val sameSpot = sampleCat().copy(id = Uuid.fromLongs(0, 3), pin = here.pin)

    @Test
    fun theLayoutZoomNeverPassesTheRealOne() {
        var scale = MIN_DP_PER_METRE
        while (scale < MAX_DP_PER_METRE) {
            val layout = layoutScaleOf(scale)
            assertTrue(layout <= scale && layout > scale / 1.05f, "$scale gave $layout")
            scale *= 1.013f
        }
        assertEquals(MAX_DP_PER_METRE, layoutScaleOf(MAX_DP_PER_METRE))
        assertEquals(2.195f, layoutScaleOf(2.195f))
    }

    @Test
    fun catsCloseOnScreenShareACluster() {
        val marks = pinMarksAt(listOf(here, north), layoutScale = 0.5f, atMaxZoom = false)

        assertEquals(setOf(here.id, north.id), assertIs<PinMark.Cluster>(marks.single()).catIds.toSet())
    }

    @Test
    fun catsFarApartOnScreenGetTheirOwnPins() {
        val marks = pinMarksAt(listOf(here, north), layoutScale = 2f, atMaxZoom = false)

        assertEquals(2, marks.filterIsInstance<PinMark.Single>().size)
    }

    @Test
    fun aClusterJumpsToTheZoomWhereItSplits() {
        val cats = listOf(here, north)
        val cluster = pinMarksAt(cats, 0.5f, atMaxZoom = false).single() as PinMark.Cluster

        val split = assertNotNull(splitScaleOf(cluster, cats, from = 0.5f))

        assertTrue(split > 1.5f && split < MAX_DP_PER_METRE, "split at $split")
        assertEquals(2, pinMarksAt(cats, layoutScaleOf(split), atMaxZoom = false).size)
    }

    @Test
    fun catsOnOneSpotOnlySplitAtMaxZoom() {
        val cats = listOf(here, sameSpot)
        val cluster = pinMarksAt(cats, 0.5f, atMaxZoom = false).single() as PinMark.Cluster

        assertNull(splitScaleOf(cluster, cats, from = 0.5f))
        assertEquals(2, pinMarksAt(cats, MAX_DP_PER_METRE, atMaxZoom = true).filterIsInstance<PinMark.Single>().size)
    }

    @Test
    fun aPileTooBigToSpreadStaysPiledAtMaxZoom() {
        val pile = (10L..18L).map { sampleCat().copy(id = Uuid.fromLongs(0, it), pin = here.pin) }
        val cluster = pinMarksAt(pile, 0.5f, atMaxZoom = false).single() as PinMark.Cluster

        assertTrue(stillPiledAtMaxZoom(cluster, pile))
    }

    @Test
    fun aPileThatSpreadsOrSplitsIsNotStillPiled() {
        val small = listOf(here, sameSpot)
        val spread = pinMarksAt(small, 0.5f, atMaxZoom = false).single() as PinMark.Cluster
        val apart = listOf(here, north)
        val splits = pinMarksAt(apart, 0.5f, atMaxZoom = false).single() as PinMark.Cluster

        assertFalse(stillPiledAtMaxZoom(spread, small))
        assertFalse(stillPiledAtMaxZoom(splits, apart))
    }
}
