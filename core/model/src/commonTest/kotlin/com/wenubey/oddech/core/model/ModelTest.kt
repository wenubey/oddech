package com.wenubey.oddech.core.model

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelTest {

    @Test
    fun levelFromValueMapsTheGiosScaleAndFallsBackToNoData() {
        assertEquals(AirQualityLevel.VERY_GOOD, AirQualityLevel.fromValue(0))
        assertEquals(AirQualityLevel.VERY_BAD, AirQualityLevel.fromValue(5))
        assertEquals(AirQualityLevel.NO_DATA, AirQualityLevel.fromValue(-1))
        assertEquals(AirQualityLevel.NO_DATA, AirQualityLevel.fromValue(null))
        assertEquals(AirQualityLevel.NO_DATA, AirQualityLevel.fromValue(42))
    }

    @Test
    fun pollutantFromCodeIgnoresCaseAndRejectsUnknownCodes() {
        assertEquals(Pollutant.PM25, Pollutant.fromCode("pm2.5"))
        assertEquals(Pollutant.NO2, Pollutant.fromCode("NO2"))
        assertNull(Pollutant.fromCode("C6H6"))
    }

    @Test
    fun distanceWarsawToKrakowIsAbout252Km() {
        val warsaw = GeoPoint(52.2297, 21.0122)
        val krakow = GeoPoint(50.0647, 19.9450)
        val km = warsaw.distanceKmTo(krakow)
        assertTrue(abs(km - 252.0) < 3.0, "was $km")
    }

    @Test
    fun distanceToSelfIsZero() {
        val p = GeoPoint(50.9, 15.3)
        assertEquals(0.0, p.distanceKmTo(p), 1e-9)
    }
}
