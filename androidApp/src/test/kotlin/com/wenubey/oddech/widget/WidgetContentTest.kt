package com.wenubey.oddech.widget

import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.model.StationSummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class WidgetContentTest {

    private fun summary(id: Int, favorite: Boolean, level: AirQualityLevel?) = StationSummary(
        Station(id, "C$id", "Station $id", "City", null, null, null, null, GeoPoint(0.0, 0.0)),
        isFavorite = favorite,
        index = level?.let { AirQualityIndex(id, it, Instant.DISTANT_PAST, emptyMap(), null) },
    )

    @Test
    fun onlyFavouritesWithKnownIndexesFirstAndCapped() {
        val stations = listOf(
            summary(1, favorite = true, level = null),
            summary(2, favorite = false, level = AirQualityLevel.BAD),
            summary(3, favorite = true, level = AirQualityLevel.GOOD),
            summary(4, favorite = true, level = AirQualityLevel.MODERATE),
        )

        assertEquals(listOf(3, 4), widgetStations(stations, max = 2).map { it.id })
        assertEquals(listOf(3, 4, 1), widgetStations(stations, max = 3).map { it.id })
        assertEquals(AirQualityLevel.NO_DATA, widgetStations(stations, max = 3).last().level)
    }

    @Test
    fun noFavouritesMeansAnEmptyWidget() {
        assertEquals(emptyList(), widgetStations(listOf(summary(1, favorite = false, level = AirQualityLevel.GOOD)), max = 3))
    }
}
