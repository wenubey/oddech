package com.wenubey.oddech.core.network

import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Pollutant
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Instant

class GiosApiTest {

    private val requested = mutableListOf<String>()

    private fun api(body: String, status: HttpStatusCode = HttpStatusCode.OK) = createGiosApi(
        createGiosHttpClient(
            MockEngine { request ->
                requested += request.url.toString()
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/ld+json;charset=utf-8"))
            },
        ),
    )

    @Test
    fun stationsAreParsedFromPolishFieldNames() = runTest {
        val stations = api(STATIONS_JSON).stations()

        assertEquals(2, stations.size)
        val first = stations.first()
        assertEquals(11, first.id)
        assertEquals("Czerniawa", first.name)
        assertEquals("Czerniawa", first.city)
        assertEquals("Dolnośląskie", first.voivodeship)
        assertEquals(50.912475, first.location.latitude, 1e-6)
        assertEquals(15.312190, first.location.longitude, 1e-6)
        assertEquals("https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500", requested.single())
    }

    @Test
    fun sensorsKeepTheirFormulaCode() = runTest {
        val sensors = api(SENSORS_JSON).sensors(11)

        assertEquals(listOf("NO", "NO2", "NOx"), sensors.map { it.code })
        assertEquals(11, sensors.first().stationId)
    }

    @Test
    fun measurementsUsePolishLocalTimeAndSkipMissingValues() = runTest {
        val values = api(MEASUREMENTS_JSON).measurements(sensorId = 49, hours = 3)

        assertEquals(2, values.size) // the second reading is null in the fixture
        // "2026-12-05 18:00:00" in Warsaw (UTC+1 in December) is 17:00 UTC.
        assertEquals(Instant.parse("2026-12-05T17:00:00Z"), values.first().measuredAt)
        assertEquals(1.0, values.first().value)
        assertEquals("https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=3", requested.single())
    }

    @Test
    fun indexMapsOverallAndPerPollutantLevels() = runTest {
        val index = api(INDEX_JSON).airQualityIndex(11)!!

        assertEquals(AirQualityLevel.GOOD, index.overall)
        assertEquals(AirQualityLevel.VERY_GOOD, index.pollutants[Pollutant.NO2])
        assertEquals(AirQualityLevel.GOOD, index.pollutants[Pollutant.O3])
        assertNull(index.pollutants[Pollutant.PM25]) // not measured at this station
        assertEquals("PYL", index.criticalPollutant)
        assertEquals(Instant.parse("2026-12-05T17:20:19Z"), index.calculatedAt)
    }

    @Test
    fun missingIndexBlockMeansNoIndex() = runTest {
        assertNull(api("""{"AqIndex": null}""").airQualityIndex(1))
    }

    @Test
    fun httpErrorsSurfaceAsExceptions() = runTest {
        assertFailsWith<ClientRequestException> { api("{}", HttpStatusCode.NotFound).stations() }
    }

    @Test
    fun summerTimeIsHandled() {
        // July is UTC+2 in Poland.
        assertEquals(Instant.parse("2026-07-01T10:00:00Z"), parseGiosTime("2026-07-01 12:00:00"))
    }
}
