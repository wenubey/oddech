package com.wenubey.oddech.core.model

import kotlin.time.Instant

/** The Polish air-quality index scale (GIOŚ): 0 is the best, 5 the worst. */
enum class AirQualityLevel(val value: Int) {
    VERY_GOOD(0),
    GOOD(1),
    MODERATE(2),
    SUFFICIENT(3),
    BAD(4),
    VERY_BAD(5),

    /** The station has no index right now (sensor outage, not enough data). */
    NO_DATA(-1),
    ;

    companion object {
        fun fromValue(value: Int?): AirQualityLevel =
            entries.firstOrNull { it.value == value } ?: NO_DATA
    }
}

/** Pollutants that have their own index level. */
enum class Pollutant(val code: String) {
    PM10("PM10"),
    PM25("PM2.5"),
    NO2("NO2"),
    O3("O3"),
    SO2("SO2"),
    ;

    companion object {
        fun fromCode(code: String): Pollutant? = entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

data class AirQualityIndex(
    val stationId: Int,
    val overall: AirQualityLevel,
    val calculatedAt: Instant,
    val pollutants: Map<Pollutant, AirQualityLevel>,
    /** GIOŚ code of the pollutant that decided the overall level, e.g. "PYL" for particulate matter. */
    val criticalPollutant: String?,
)

/** One measuring position of a station, e.g. its PM10 sensor. */
data class Sensor(
    val id: Int,
    val stationId: Int,
    /** Formula code such as "PM10", "PM2.5", "NO2", "O3", "SO2", "CO", "C6H6". */
    val code: String,
    /** Polish name from GIOŚ, e.g. "pył zawieszony PM10". */
    val name: String,
)

data class Measurement(
    val measuredAt: Instant,
    /** µg/m³ (mg/m³ for CO). */
    val value: Double,
)
