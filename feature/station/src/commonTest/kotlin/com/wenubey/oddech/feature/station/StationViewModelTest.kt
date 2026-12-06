package com.wenubey.oddech.feature.station

import com.wenubey.oddech.core.data.AirQualityRepository
import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private val NOW = Instant.parse("2026-12-05T19:30:00Z") // 20:30 in Warsaw

private class FixedClock : Clock { override fun now() = NOW }

private class FakeStations : StationRepository {
    val station = Station(7, "C7", "Kraków, Bujaka", "Kraków", null, null, "Małopolskie", "ul. Bujaka", GeoPoint(50.0, 19.9))
    val state = MutableStateFlow(listOf(StationSummary(station, isFavorite = false, index = null)))
    override fun observeStations(): Flow<List<StationSummary>> = state
    override fun observeStation(stationId: Int) = state.map { it.firstOrNull() }
    override suspend fun refreshStations(force: Boolean) = Result.success(Unit)
    override suspend fun setFavorite(stationId: Int, favorite: Boolean) {
        state.value = state.value.map { it.copy(isFavorite = favorite) }
    }
    override suspend fun refreshFavoriteIndexes(force: Boolean) = Result.success(Unit)
    override suspend fun refreshAllIndexes(force: Boolean, onProgress: (Int, Int) -> Unit) = Result.success(Unit)
}

private class FakeAirQuality(sensors: List<Sensor>) : AirQualityRepository {
    val index = MutableStateFlow<AirQualityIndex?>(null)
    val sensorFlow = MutableStateFlow(sensors)
    val readings = mutableMapOf<Int, List<Measurement>>()
    val measurementRefreshes = mutableListOf<Int>()
    var failIndex = false

    override fun observeIndex(stationId: Int) = index
    override suspend fun refreshIndex(stationId: Int, force: Boolean): Result<Unit> {
        if (failIndex) return Result.failure(IllegalStateException("offline"))
        index.value = AirQualityIndex(stationId, AirQualityLevel.BAD, Instant.parse("2026-12-05T19:20:00Z"),
            mapOf(Pollutant.NO2 to AirQualityLevel.GOOD, Pollutant.PM10 to AirQualityLevel.BAD, Pollutant.PM25 to AirQualityLevel.BAD), "PYL")
        return Result.success(Unit)
    }
    override fun observeSensors(stationId: Int) = sensorFlow
    override suspend fun refreshSensors(stationId: Int, force: Boolean) = Result.success(Unit)
    override fun observeMeasurements(sensorId: Int, since: Instant) = flowOf(readings[sensorId].orEmpty().filter { it.measuredAt >= since })
    override suspend fun refreshMeasurements(sensorId: Int, force: Boolean): Result<Unit> {
        measurementRefreshes += sensorId
        return Result.success(Unit)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class StationViewModelTest {

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private val sensors = listOf(Sensor(1, 7, "NO2", "dwutlenek azotu"), Sensor(2, 7, "PM10", "pył PM10"), Sensor(3, 7, "PM2.5", "pył PM2.5"), Sensor(4, 7, "CO", "tlenek węgla"))
    private val stations = FakeStations()
    private val airQuality = FakeAirQuality(sensors).apply {
        readings[3] = listOf(Measurement(NOW - 30.hours, 99.0), Measurement(NOW - 2.hours, 40.0), Measurement(NOW - 1.hours, 55.0))
    }

    private fun vm() = StationViewModel(7, stations, airQuality, FixedClock(), TimeZone.of("Europe/Warsaw"))

    @Test
    fun showsTheIndexWithLocalTimeAndPollutantsInHealthOrder() = runTest {
        val state = vm().uiState.first { it.level != null }

        assertEquals(AirQualityLevel.BAD, state.level)
        assertEquals("20:20", state.updatedAt)
        assertEquals(listOf(Pollutant.PM25, Pollutant.PM10, Pollutant.NO2), state.pollutants.map { it.first })
        assertEquals("ul. Bujaka, Kraków", state.subtitle)
    }

    @Test
    fun pm25IsSelectedFirstAndOnlyTheLast24HoursAreShown() = runTest {
        val state = vm().uiState.first { it.readings.isNotEmpty() }

        assertEquals(3, state.selectedSensorId)
        assertEquals(listOf("PM2.5", "PM10", "NO2", "CO"), state.sensors.map { it.code })
        assertEquals(listOf(40.0, 55.0), state.readings.map { it.value })
        assertEquals(listOf(3), airQuality.measurementRefreshes)
    }

    @Test
    fun selectingASensorRefreshesItAndCarbonMonoxideUsesMilligrams() = runTest {
        val vm = vm()
        vm.uiState.first { it.selectedSensorId == 3 }

        vm.onSelectSensor(4)

        val state = vm.uiState.first { it.selectedSensorId == 4 }
        assertEquals("mg/m³", state.unit)
        assertEquals(listOf(3, 4), airQuality.measurementRefreshes)
    }

    @Test
    fun aFailedRefreshShowsOffline() = runTest {
        airQuality.failIndex = true
        assertTrue(vm().uiState.first { !it.isRefreshing }.showOffline)
    }

    @Test
    fun favouriteToggles() = runTest {
        val vm = vm()
        vm.uiState.first { it.name.isNotEmpty() }
        vm.onToggleFavorite()
        assertTrue(vm.uiState.first { it.isFavorite }.isFavorite)
    }

    @Test
    fun codesAndValuesAreFormattedForReading() {
        assertEquals("NO₂", prettyCode("NO2"))
        assertEquals("PM2.5", prettyCode("PM2.5"))
        assertEquals("C₆H₆", prettyCode("C6H6"))
        assertEquals("4.5", formatValue(4.56))
        assertEquals("120", formatValue(120.7))
        assertEquals("20:00", clockTime(Instant.parse("2026-12-05T19:00:00Z"), TimeZone.of("Europe/Warsaw")))
    }
}
