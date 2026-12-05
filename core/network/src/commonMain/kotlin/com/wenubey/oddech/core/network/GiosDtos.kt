package com.wenubey.oddech.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// GIOŚ "pjp-api/v1" responses. Field names are Polish (with the API's own typos, e.g. "wskażnika"),
// so every property maps its key explicitly.

@Serializable
internal data class StationListResponse(
    @SerialName("Lista stacji pomiarowych") val stations: List<StationDto> = emptyList(),
    @SerialName("totalPages") val totalPages: Int = 1,
)

@Serializable
internal data class StationDto(
    @SerialName("Identyfikator stacji") val id: Int,
    @SerialName("Kod stacji") val code: String,
    @SerialName("Nazwa stacji") val name: String,
    @SerialName("WGS84 φ N") val latitude: String,
    @SerialName("WGS84 λ E") val longitude: String,
    @SerialName("Nazwa miasta") val city: String? = null,
    @SerialName("Gmina") val commune: String? = null,
    @SerialName("Powiat") val district: String? = null,
    @SerialName("Województwo") val voivodeship: String? = null,
    @SerialName("Ulica") val street: String? = null,
)

@Serializable
internal data class SensorListResponse(
    @SerialName("Lista stanowisk pomiarowych dla podanej stacji") val sensors: List<SensorDto> = emptyList(),
)

@Serializable
internal data class SensorDto(
    @SerialName("Identyfikator stanowiska") val id: Int,
    @SerialName("Identyfikator stacji") val stationId: Int,
    @SerialName("Wskaźnik") val name: String,
    @SerialName("Wskaźnik - kod") val code: String,
)

@Serializable
internal data class MeasurementListResponse(
    @SerialName("Lista danych pomiarowych") val values: List<MeasurementDto> = emptyList(),
)

@Serializable
internal data class MeasurementDto(
    @SerialName("Data") val date: String,
    /** null while a reading is missing or not yet validated. */
    @SerialName("Wartość") val value: Double? = null,
)

@Serializable
internal data class AqIndexResponse(
    @SerialName("AqIndex") val index: AqIndexDto? = null,
)

@Serializable
internal data class AqIndexDto(
    @SerialName("Identyfikator stacji pomiarowej") val stationId: Int,
    @SerialName("Data wykonania obliczeń indeksu") val calculatedAt: String,
    @SerialName("Wartość indeksu") val value: Int? = null,
    @SerialName("Kod zanieczyszczenia krytycznego") val criticalPollutant: String? = null,
    @SerialName("Wartość indeksu dla wskaźnika SO2") val so2: Int? = null,
    @SerialName("Wartość indeksu dla wskaźnika NO2") val no2: Int? = null,
    @SerialName("Wartość indeksu dla wskaźnika PM10") val pm10: Int? = null,
    @SerialName("Wartość indeksu dla wskaźnika PM2.5") val pm25: Int? = null,
    @SerialName("Wartość indeksu dla wskaźnika O3") val o3: Int? = null,
)
