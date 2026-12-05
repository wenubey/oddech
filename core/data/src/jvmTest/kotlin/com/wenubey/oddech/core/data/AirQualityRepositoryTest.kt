package com.wenubey.oddech.core.data

import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class AirQualityRepositoryTest {
    private val api = FakeGiosApi()
    private val clock = TestClock()
    private val repo = OfflineFirstAirQualityRepository(inMemoryDatabase(), api, clock, Dispatchers.Unconfined)

    @Test
    fun indexIsStoredWithItsPollutantLevels() = runTest {
        api.indexes[7] = index(7, AirQualityLevel.BAD)

        repo.refreshIndex(7)

        val stored = repo.observeIndex(7).first()!!
        assertEquals(AirQualityLevel.BAD, stored.overall)
        assertEquals(AirQualityLevel.BAD, stored.pollutants[Pollutant.PM10])
        assertEquals(AirQualityLevel.VERY_GOOD, stored.pollutants[Pollutant.NO2])
        assertEquals("PYL", stored.criticalPollutant)
    }

    @Test
    fun aStationWithoutIndexIsStoredAsNoData() = runTest {
        api.indexes[7] = null

        repo.refreshIndex(7)

        assertEquals(AirQualityLevel.NO_DATA, repo.observeIndex(7).first()!!.overall)
    }

    @Test
    fun nothingCachedMeansNoIndex() = runTest {
        assertNull(repo.observeIndex(99).first())
    }

    @Test
    fun aNewIndexReplacesOldPollutantLevels() = runTest {
        api.indexes[7] = index(7, AirQualityLevel.BAD)
        repo.refreshIndex(7)
        api.indexes[7] = index(7, AirQualityLevel.GOOD).copy(pollutants = mapOf(Pollutant.O3 to AirQualityLevel.GOOD))

        repo.refreshIndex(7, force = true)

        assertEquals(setOf(Pollutant.O3), repo.observeIndex(7).first()!!.pollutants.keys)
    }

    @Test
    fun sensorsAreCachedForAWeek() = runTest {
        api.sensors[7] = listOf(Sensor(70, 7, "PM10", "pył zawieszony PM10"), Sensor(71, 7, "NO2", "dwutlenek azotu"))

        repo.refreshSensors(7)
        clock.advance(6.days)
        repo.refreshSensors(7)

        assertEquals(listOf("NO2", "PM10"), repo.observeSensors(7).first().map { it.code })
        assertEquals(1, api.calls.count { it == "sensors:7" })
    }

    @Test
    fun measurementsAreFilteredBySinceAndOldOnesArePruned() = runTest {
        val now = clock.now
        api.measurements[70] = listOf(
            Measurement(now - 1.hours, 30.0),
            Measurement(now - 3.hours, 20.0),
            Measurement(now - 10.days, 99.0), // beyond retention
        )

        repo.refreshMeasurements(70)

        val lastDay = repo.observeMeasurements(70, since = now - 1.days).first()
        assertEquals(listOf(20.0, 30.0), lastDay.map { it.value }) // oldest first
        val everything = repo.observeMeasurements(70, since = Instant.DISTANT_PAST).first()
        assertTrue(everything.none { it.value == 99.0 })
    }
}
