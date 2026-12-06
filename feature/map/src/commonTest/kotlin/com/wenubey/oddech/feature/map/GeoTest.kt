package com.wenubey.oddech.feature.map

import com.wenubey.oddech.core.model.AirQualityLevel.BAD
import com.wenubey.oddech.core.model.AirQualityLevel.GOOD
import com.wenubey.oddech.core.model.AirQualityLevel.MODERATE
import com.wenubey.oddech.core.model.AirQualityLevel.NO_DATA
import com.wenubey.oddech.core.model.AirQualityLevel.VERY_BAD
import com.wenubey.oddech.core.model.AirQualityLevel.VERY_GOOD
import com.wenubey.oddech.core.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeoTest {

    // A 3×3 "C": the square minus a notch (x 1..3, y 1..2) cut into its right side.
    private val cShape = Region(
        "c",
        doubleArrayOf(0.0, 0.0, 3.0, 0.0, 3.0, 1.0, 1.0, 1.0, 1.0, 2.0, 3.0, 2.0, 3.0, 3.0, 0.0, 3.0, 0.0, 0.0),
    )

    @Test
    fun pointInPolygonHandlesConcaveOutlines() {
        assertTrue(cShape.contains(GeoPoint(latitude = 0.5, longitude = 2.0)))  // lower arm
        assertTrue(cShape.contains(GeoPoint(latitude = 1.5, longitude = 0.5)))  // spine
        assertFalse(cShape.contains(GeoPoint(latitude = 1.5, longitude = 2.0))) // inside the notch
        assertFalse(cShape.contains(GeoPoint(latitude = 5.0, longitude = 1.0))) // outside
    }

    @Test
    fun regionLevelIsTheMedianRoundedTowardsWorse() {
        assertEquals(GOOD, regionLevel(listOf(VERY_GOOD, GOOD, VERY_BAD)))      // one bad station does not decide
        assertEquals(MODERATE, regionLevel(listOf(GOOD, MODERATE)))             // even count: the worse middle
        assertEquals(BAD, regionLevel(listOf(BAD, NO_DATA, NO_DATA)))           // stations without data are ignored
        assertEquals(NO_DATA, regionLevel(listOf(NO_DATA)))
        assertEquals(NO_DATA, regionLevel(emptyList()))
    }

    @Test
    fun parsesRegionsJson() {
        val regions = parseRegions("""[{"name":"x","ring":[0,0,1,0,1,1,0,0]}]""")
        assertEquals("x", regions.single().name)
        assertEquals(8, regions.single().ring.size)
    }
}
