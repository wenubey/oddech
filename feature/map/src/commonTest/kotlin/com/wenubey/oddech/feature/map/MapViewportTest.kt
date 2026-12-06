package com.wenubey.oddech.feature.map

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapViewportTest {

    private val square = Region("sq", doubleArrayOf(14.0, 49.0, 24.0, 49.0, 24.0, 55.0, 14.0, 55.0, 14.0, 49.0))
    private val viewport = MapViewport(PlaneBounds.of(listOf(square)), width = 1000f, height = 1000f, padding = 20f)

    private fun near(a: Double, b: Double) = abs(a - b) < 1e-6

    @Test
    fun screenAndGeoRoundTrip() {
        val zoomed = viewport.zoomedBy(3f, Offset(400f, 600f))
        val screen = zoomed.toScreen(longitude = 19.94, latitude = 50.06)
        val back = zoomed.toGeo(screen)
        assertTrue(near(back.longitude, 19.94) && near(back.latitude, 50.06), "$back")
    }

    @Test
    fun northIsUpAndTheMapIsCentred() {
        val north = viewport.toScreen(longitude = 19.0, latitude = 55.0)
        val south = viewport.toScreen(longitude = 19.0, latitude = 49.0)
        assertTrue(north.y < south.y)
        val west = viewport.toScreen(longitude = 14.0, latitude = 52.0).x
        val east = viewport.toScreen(longitude = 24.0, latitude = 52.0).x
        assertEquals(1000f - east, west, 0.5f) // equal margins left and right
    }

    @Test
    fun zoomKeepsTheFocusInPlaceAndStaysInBounds() {
        val focus = Offset(500f, 500f)
        val before = viewport.toGeo(focus)
        val zoomed = viewport.zoomedBy(2f, focus)
        val after = zoomed.toGeo(focus)
        assertTrue(near(before.longitude, after.longitude) && near(before.latitude, after.latitude))

        assertEquals(1f, viewport.zoomedBy(0.1f, focus).zoom)                   // never smaller than the whole country
        assertEquals(MapViewport.MAX_ZOOM, viewport.zoomedBy(100f, focus).zoom)
        assertEquals(Offset.Zero, viewport.pannedBy(Offset(300f, 300f)).pan)    // cannot drag Poland off screen
    }
}
