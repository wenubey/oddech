package com.wenubey.oddech.feature.stations

import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.location.LocationProvider
import com.wenubey.oddech.core.location.LocationResult
import com.wenubey.oddech.core.location.NoLocationProvider
import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

private fun station(id: Int, name: String, city: String, lat: Double = 52.0, lon: Double = 21.0) =
    Station(id, "C$id", name, city, null, null, "Mazowieckie", null, GeoPoint(lat, lon))

class FakeStationRepository(initial: List<StationSummary>) : StationRepository {
    val state = MutableStateFlow(initial)
    var failRefresh = false
    val favoriteCalls = mutableListOf<Pair<Int, Boolean>>()

    override fun observeStations(): Flow<List<StationSummary>> = state
    override fun observeStation(stationId: Int) = state.map { list -> list.firstOrNull { it.station.id == stationId } }
    override suspend fun refreshStations(force: Boolean) =
        if (failRefresh) Result.failure(IllegalStateException("offline")) else Result.success(Unit)
    override suspend fun setFavorite(stationId: Int, favorite: Boolean) {
        favoriteCalls += stationId to favorite
        state.value = state.value.map { if (it.station.id == stationId) it.copy(isFavorite = favorite) else it }
    }
    override suspend fun refreshFavoriteIndexes(force: Boolean) = Result.success(Unit)
    override suspend fun refreshAllIndexes(force: Boolean, onProgress: (Int, Int) -> Unit) = Result.success(Unit)
}

private class FakeLocation(private val result: LocationResult) : LocationProvider {
    override val isSupported = true
    override suspend fun currentLocation() = result
}

@OptIn(ExperimentalCoroutinesApi::class)
class StationsViewModelTest {

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private val lodz = station(1, "Łódź, ul. Czernika", "Łódź", 51.76, 19.46)
    private val krakow = station(2, "Kraków, Aleja Krasińskiego", "Kraków", 50.06, 19.93)
    private val warsaw = station(3, "Warszawa, Marszałkowska", "Warszawa", 52.23, 21.01)

    private fun repo(vararg favorites: Int) = FakeStationRepository(
        listOf(lodz, krakow, warsaw).map { s ->
            StationSummary(
                s,
                isFavorite = s.id in favorites,
                index = if (s.id in favorites) AirQualityIndex(s.id, AirQualityLevel.MODERATE, Instant.DISTANT_PAST, emptyMap(), null) else null,
            )
        },
    )

    private suspend fun StationsViewModel.loaded() = uiState.first { it.totalStations > 0 }

    @Test
    fun queryIsUpdatedSynchronouslyForTheTextField() = runTest {
        val vm = StationsViewModel(repo(), NoLocationProvider)
        "war".forEachIndexed { i, _ -> vm.onQueryChange("war".take(i + 1)) }
        assertEquals("war", vm.query) // read straight back, before any state is recomputed
        assertEquals(listOf("Warszawa, Marszałkowska"), vm.uiState.first { it.query == "war" }.results.map { it.name })
    }

    @Test
    fun searchIgnoresCaseAndPolishLetters() = runTest {
        val vm = StationsViewModel(repo(), NoLocationProvider)
        vm.onQueryChange("LODZ")
        assertEquals(listOf("Łódź, ul. Czernika"), vm.uiState.first { it.query == "LODZ" }.results.map { it.name })

        vm.onQueryChange("krak")
        assertEquals(listOf(2), vm.uiState.first { it.query == "krak" }.results.map { it.id })
    }

    @Test
    fun favouritesAreListedWithTheirLevel() = runTest {
        val state = StationsViewModel(repo(3), NoLocationProvider).loaded()

        assertEquals(listOf(3), state.favorites.map { it.id })
        assertEquals(AirQualityLevel.MODERATE, state.favorites.single().level)
        assertEquals(3, state.results.size)
    }

    @Test
    fun togglingAFavouriteGoesToTheRepository() = runTest {
        val repository = repo()
        val vm = StationsViewModel(repository, NoLocationProvider)

        vm.onToggleFavorite(1, true)

        assertEquals(listOf(1 to true), repository.favoriteCalls)
        assertEquals(listOf(1), vm.uiState.first { it.favorites.isNotEmpty() }.favorites.map { it.id })
    }

    @Test
    fun aFailedRefreshShowsTheOfflineBannerButKeepsTheList() = runTest {
        val repository = repo().apply { failRefresh = true }

        val state = StationsViewModel(repository, NoLocationProvider).loaded()

        assertTrue(state.showOffline)
        assertEquals(3, state.results.size)
    }

    @Test
    fun withoutLocationSupportNearMeIsHidden() = runTest {
        assertEquals(LocationStatus.Unsupported, StationsViewModel(repo(), NoLocationProvider).loaded().location)
    }

    @Test
    fun nearMeSortsByDistance() = runTest {
        // A point in Kraków's old town: Kraków first, then Łódź, then Warsaw.
        val vm = StationsViewModel(repo(), FakeLocation(LocationResult.Found(GeoPoint(50.06, 19.94))))
        assertEquals(LocationStatus.Idle, vm.loaded().location)

        vm.onNearMe()

        val state = vm.uiState.first { it.location == LocationStatus.Found }
        assertEquals(listOf(2, 1, 3), state.nearby.map { it.id })
        assertTrue(state.nearby.first().distanceKm!! < 2.0)
    }

    @Test
    fun deniedLocationIsReported() = runTest {
        val vm = StationsViewModel(repo(), FakeLocation(LocationResult.PermissionDenied))
        vm.onNearMe()
        assertEquals(LocationStatus.Denied, vm.uiState.first { it.location == LocationStatus.Denied }.location)
    }

    @Test
    fun kilometresAreRoundedForReading() {
        assertEquals("3.4", formatKm(3.47))
        assertEquals("27", formatKm(27.8))
    }
}
