package com.wenubey.oddech.core.network

import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.Station
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Instant

/** GIOŚ timestamps are Polish local time without an offset, e.g. "2026-12-05 18:00:00". */
private val PolishTime = TimeZone.of("Europe/Warsaw")

internal fun parseGiosTime(text: String): Instant =
    LocalDateTime.parse(text.trim().replace(' ', 'T')).toInstant(PolishTime)

internal fun StationDto.toModel() = Station(
    id = id,
    code = code,
    name = name.trim(),
    city = city?.trim().orEmpty().ifEmpty { name.trim() },
    commune = commune,
    district = district,
    voivodeship = voivodeship?.lowercase()?.replaceFirstChar { it.uppercase() },
    street = street?.trim()?.ifEmpty { null },
    location = GeoPoint(latitude.toDouble(), longitude.toDouble()),
)

internal fun SensorDto.toModel() = Sensor(id = id, stationId = stationId, code = code, name = name)

/** Drops readings that are still missing; newest first, as GIOŚ returns them. */
internal fun List<MeasurementDto>.toModels(): List<Measurement> =
    mapNotNull { dto -> dto.value?.let { Measurement(parseGiosTime(dto.date), it) } }

internal fun AqIndexDto.toModel(): AirQualityIndex {
    val perPollutant = buildMap {
        so2?.let { put(Pollutant.SO2, AirQualityLevel.fromValue(it)) }
        no2?.let { put(Pollutant.NO2, AirQualityLevel.fromValue(it)) }
        pm10?.let { put(Pollutant.PM10, AirQualityLevel.fromValue(it)) }
        pm25?.let { put(Pollutant.PM25, AirQualityLevel.fromValue(it)) }
        o3?.let { put(Pollutant.O3, AirQualityLevel.fromValue(it)) }
    }
    return AirQualityIndex(
        stationId = stationId,
        overall = AirQualityLevel.fromValue(value),
        calculatedAt = parseGiosTime(calculatedAt),
        pollutants = perPollutant,
        criticalPollutant = criticalPollutant,
    )
}
