package com.wenubey.oddech.core.model

/** A GIOŚ air-quality monitoring station. */
data class Station(
    val id: Int,
    val code: String,
    val name: String,
    val city: String,
    val commune: String?,
    val district: String?,
    val voivodeship: String?,
    val street: String?,
    val location: GeoPoint,
)

/** A station as the station list shows it. [index] is only known for stations whose index was fetched. */
data class StationSummary(
    val station: Station,
    val isFavorite: Boolean,
    val index: AirQualityIndex?,
    /** Distance from the user, when their location is known. */
    val distanceKm: Double? = null,
)
