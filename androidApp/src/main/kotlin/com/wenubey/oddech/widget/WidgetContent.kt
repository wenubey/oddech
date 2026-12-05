package com.wenubey.oddech.widget

import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.StationSummary

data class WidgetStation(val id: Int, val name: String, val level: AirQualityLevel)

/** What the widget shows: favourites with a known index first, at most [max] of them. */
fun widgetStations(stations: List<StationSummary>, max: Int): List<WidgetStation> =
    stations.filter { it.isFavorite }
        .sortedBy { if (it.index == null) 1 else 0 }
        .take(max)
        .map { WidgetStation(it.station.id, it.station.name, it.index?.overall ?: AirQualityLevel.NO_DATA) }
