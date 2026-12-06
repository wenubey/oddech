package com.wenubey.oddech.feature.map

import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

private class FakeStations(initial: List<StationSummary>) : StationRepository {
    val state = MutableStateFlow(initial)
    var fail = false
    /** Completes the pending refreshAllIndexes call; until then the VM shows progress. */
    var gate: CompletableDeferred<Unit>? = null

    override fun observeStations() = state
    override fun observeStation(stationId: Int) = state.map { list -> list.firstOrNull { it.station.id == stationId } }
    override suspend fun refreshStations(force: Boolean) = Result.success(Unit)
    override suspend fun setFavorite(stationId: Int, favorite: Boolean) = Unit
    override suspend fun refreshFavoriteIndexes(force: Boolean) = Result.success(Unit)
    override suspend fun refreshAllIndexes(force: Boolean, onProgress: (Int, Int) -> Unit): Result<Unit> {
        onProgress(1, 3)
        gate?.await()
        return if (fail) Result.failure(IllegalStateException("offline")) else Result.success(Unit)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    // Two side-by-side 1°×1° regions: west (lon 0..1) and east (lon 1..2), latitudes 0..1.
    private val west = Region("west", doubleArrayOf(0.0, 0.0, 1.0, 0.0, 1.0, 1.0, 0.0, 1.0, 0.0, 0.0))
    private val east = Region("east", doubleArrayOf(1.0, 0.0, 2.0, 0.0, 2.0, 1.0, 1.0, 1.0, 1.0, 0.0))

    private fun summary(id: Int, lon: Double, level: AirQualityLevel?) = StationSummary(
        station = Station(id, "C$id", "Station $id", "City $id", null, null, null, null, GeoPoint(0.5, lon)),
        isFavorite = false,
        index = level?.let {
            AirQualityIndex(id, it, Instant.parse("2026-12-06T13:20:00Z"), mapOf(Pollutant.NO2 to it, Pollutant.PM25 to it), null)
        },
    )

    private fun vm(repo: FakeStations) = MapViewModel(repo, loadRegions = { listOf(west, east) }, timeZone = TimeZone.UTC)

    private val repo = FakeStations(
        listOf(
            summary(1, 0.2, AirQualityLevel.GOOD),
            summary(2, 0.4, AirQualityLevel.GOOD),
            summary(3, 0.6, AirQualityLevel.VERY_BAD),
            summary(4, 1.5, null),
        ),
    )

    @Test
    fun regionsAreColouredByTheirStations() = runTest {
        val state = vm(repo).uiState.first { it.regions.isNotEmpty() }

        val byName = state.regions.associateBy { it.region.name }
        assertEquals(AirQualityLevel.GOOD, byName.getValue("west").level)
        assertEquals(3, byName.getValue("west").stationsWithData)
        assertEquals(AirQualityLevel.NO_DATA, byName.getValue("east").level) // its only station has no index yet
        assertEquals(1, byName.getValue("east").stations)
    }

    @Test
    fun stationsCarryLevelPollutantsInOrderAndTime() = runTest {
        val station = vm(repo).uiState.first { it.stations.isNotEmpty() }.stations.first { it.id == 3 }

        assertEquals(AirQualityLevel.VERY_BAD, station.level)
        assertEquals(listOf(Pollutant.PM25, Pollutant.NO2), station.pollutants.map { it.first })
        assertEquals("13:20", station.updatedAt)
    }

    @Test
    fun selectingAStationThenARegion() = runTest {
        val vm = vm(repo)
        vm.onSelectStation(3)
        assertEquals("Station 3", vm.uiState.first { it.selectedStation != null }.selectedStation?.name)

        vm.onSelectRegion("east")
        val state = vm.uiState.first { it.selectedRegion != null }
        assertEquals("east", state.selectedRegion?.region?.name)
        assertNull(state.selectedStation)

        vm.onDismissSelection()
        assertNull(vm.uiState.first { it.selection == null }.selectedRegion)
    }

    @Test
    fun progressWhileLoadingThenOfflineOnFailure() = runTest {
        repo.gate = CompletableDeferred()
        repo.fail = true
        val vm = vm(repo)
        assertEquals(1 to 3, vm.uiState.first { it.progress != null }.progress)

        repo.gate!!.complete(Unit)
        val done = vm.uiState.first { it.progress == null && it.regions.isNotEmpty() }
        assertTrue(done.showOffline)
    }
}
