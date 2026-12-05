package com.wenubey.oddech.core.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.wenubey.oddech.core.database.OddechDatabase
import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.network.GiosApi
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

class TestClock(var now: Instant = Instant.parse("2026-12-05T12:00:00Z")) : Clock {
    override fun now(): Instant = now
    fun advance(by: Duration) { now += by }
}

fun inMemoryDatabase(): OddechDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    OddechDatabase.Schema.create(driver)
    return OddechDatabase(driver)
}

fun station(id: Int, name: String = "Station $id", city: String = "City $id") =
    Station(id, "CODE$id", name, city, null, null, "Mazowieckie", null, GeoPoint(52.0 + id / 100.0, 21.0))

class FakeGiosApi : GiosApi {
    var stations = listOf(station(1, city = "Warszawa"), station(2, city = "Kraków"))
    var indexes = mutableMapOf<Int, AirQualityIndex?>()
    var sensors = mutableMapOf<Int, List<Sensor>>()
    var measurements = mutableMapOf<Int, List<Measurement>>()
    var failWith: Throwable? = null
    val calls = mutableListOf<String>()

    private fun record(call: String) {
        calls += call
        failWith?.let { throw it }
    }

    override suspend fun stations(): List<Station> { record("stations"); return stations }
    override suspend fun sensors(stationId: Int): List<Sensor> { record("sensors:$stationId"); return sensors[stationId].orEmpty() }
    override suspend fun measurements(sensorId: Int, hours: Int): List<Measurement> {
        record("measurements:$sensorId"); return measurements[sensorId].orEmpty()
    }
    override suspend fun airQualityIndex(stationId: Int): AirQualityIndex? { record("index:$stationId"); return indexes[stationId] }
}

fun index(stationId: Int, level: AirQualityLevel, at: Instant = Instant.parse("2026-12-05T11:20:00Z")) = AirQualityIndex(
    stationId = stationId,
    overall = level,
    calculatedAt = at,
    pollutants = mapOf(Pollutant.PM10 to level, Pollutant.NO2 to AirQualityLevel.VERY_GOOD),
    criticalPollutant = "PYL",
)
