package com.wenubey.oddech.feature.map

import com.wenubey.oddech.core.model.GeoPoint
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Checks the bundled outlines against real cities, so a bad regeneration of the JSON is caught. */
class VoivodeshipsTest {

    private fun regionOf(regions: List<Region>, lat: Double, lon: Double) =
        regions.filter { it.contains(GeoPoint(lat, lon)) }.map { it.name }

    @Test
    fun bigCitiesFallInTheirVoivodeship() = runTest {
        val regions = loadVoivodeships()
        assertEquals(16, regions.size)
        assertEquals(listOf("mazowieckie"), regionOf(regions, 52.23, 21.01))   // Warszawa
        assertEquals(listOf("małopolskie"), regionOf(regions, 50.06, 19.94))   // Kraków
        assertEquals(listOf("pomorskie"), regionOf(regions, 54.35, 18.65))     // Gdańsk
        assertEquals(listOf("podlaskie"), regionOf(regions, 53.13, 23.16))     // Białystok
        assertEquals(listOf("dolnośląskie"), regionOf(regions, 51.11, 17.03))  // Wrocław
        assertEquals(emptyList(), regionOf(regions, 52.52, 13.40))             // Berlin
    }
}
