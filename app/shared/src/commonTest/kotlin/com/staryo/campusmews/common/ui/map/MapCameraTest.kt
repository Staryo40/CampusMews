package com.staryo.campusmews.common.ui.map

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class MapCameraTest {
    private val middle = Offset(800f, 900f)

    @Test
    fun zoomKeepsThePointUnderTheFingersStill() {
        val camera = MapCamera(middle, 1f)
        val focus = Offset(100f, -50f)
        val before = camera.centre + focus / camera.scale

        camera.transform(focus, 2f, Offset.Zero)

        val after = camera.centre + focus / camera.scale
        assertEquals(before.x, after.x, 0.01f)
        assertEquals(before.y, after.y, 0.01f)
        assertEquals(2f, camera.scale)
    }

    @Test
    fun panMovesTheMapWithTheFinger() {
        val camera = MapCamera(middle, 2f)

        camera.transform(Offset.Zero, 1f, Offset(40f, 0f))

        assertEquals(middle.x - 20f, camera.centre.x, 0.01f)
    }

    @Test
    fun zoomStopsAtTheLimits() {
        val camera = MapCamera(middle, 1f)

        camera.transform(Offset.Zero, 100f, Offset.Zero)
        assertEquals(MAX_DP_PER_METRE, camera.scale)
        assertTrue(camera.atMaxZoom)

        camera.transform(Offset.Zero, 0.001f, Offset.Zero)
        assertEquals(MIN_DP_PER_METRE, camera.scale)
    }

    @Test
    fun theViewStaysOnTheMap() {
        val camera = MapCamera(middle, 1f)

        camera.transform(Offset.Zero, 1f, Offset(1_000_000f, -1_000_000f))

        assertEquals(Offset(0f, BaseMap.HEIGHT_METRES), camera.centre)
    }

    @Test
    fun eachZoomGetsItsLevel() {
        assertSame(MapLevels.Far, MapLevels.forScale(0.4f))
        assertSame(MapLevels.Mid, MapLevels.forScale(1f))
        assertSame(MapLevels.Near, MapLevels.forScale(2f))
    }
}
