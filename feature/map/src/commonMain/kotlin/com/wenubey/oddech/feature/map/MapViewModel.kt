package com.wenubey.oddech.feature.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class MapStation(
    val id: Int,
    val name: String,
    val city: String,
    val location: GeoPoint,
    val level: AirQualityLevel,
    /** Pollutants with their own level, in the same order as the station screen. */
    val pollutants: List<Pair<Pollutant, AirQualityLevel>>,
    /** Local "HH:mm" of the index, null when none is cached. */
    val updatedAt: String?,
)

data class MapRegion(val region: Region, val level: AirQualityLevel, val stations: Int, val stationsWithData: Int)

sealed interface MapSelection {
    data class Station(val id: Int) : MapSelection
    data class Area(val name: String) : MapSelection
}

data class MapUiState(
    val regions: List<MapRegion> = emptyList(),
    val stations: List<MapStation> = emptyList(),
    val selection: MapSelection? = null,
    /** (done, total) while station indexes are being fetched. */
    val progress: Pair<Int, Int>? = null,
    val showOffline: Boolean = false,
) {
    val selectedStation: MapStation? get() = (selection as? MapSelection.Station)?.let { s -> stations.firstOrNull { it.id == s.id } }
    val selectedRegion: MapRegion? get() = (selection as? MapSelection.Area)?.let { s -> regions.firstOrNull { it.region.name == s.name } }
}

private data class Controls(
    val selection: MapSelection? = null,
    val progress: Pair<Int, Int>? = null,
    val showOffline: Boolean = false,
)

class MapViewModel(
    private val stations: StationRepository,
    loadRegions: suspend () -> List<Region> = ::loadVoivodeships,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
    /** Region assignment and levels run here; the map recomputes as each station's index arrives. */
    computation: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val controls = MutableStateFlow(Controls())
    private val regions = flow { emit(loadRegions()) }.shareIn(viewModelScope, SharingStarted.Lazily, replay = 1)

    /** Station id → region name. Stations do not move, so each is located once (only touched on [computation]). */
    private val regionOfStation = mutableMapOf<Int, String?>()

    val uiState: StateFlow<MapUiState> = combine(regions, stations.observeStations().conflate(), controls) { regions, all, c ->
        val mapStations = all.map { it.toMapStation() }
        val byRegion = all.groupBy { s -> regionOfStation.getOrPut(s.station.id) { regions.firstOrNull { it.contains(s.station.location) }?.name } }
        MapUiState(
            regions = regions.map { region ->
                val members = byRegion[region.name].orEmpty().map { it.index?.overall ?: AirQualityLevel.NO_DATA }
                MapRegion(region, regionLevel(members), members.size, members.count { it != AirQualityLevel.NO_DATA })
            },
            stations = mapStations,
            selection = c.selection,
            progress = c.progress,
            showOffline = c.showOffline,
        )
    }.flowOn(computation).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState())

    init {
        refresh(force = false)
    }

    fun onSelectStation(id: Int) = controls.update { it.copy(selection = MapSelection.Station(id)) }

    fun onSelectRegion(name: String) = controls.update { it.copy(selection = MapSelection.Area(name)) }

    fun onDismissSelection() = controls.update { it.copy(selection = null) }

    fun onRefresh() = refresh(force = true)

    private fun refresh(force: Boolean) {
        if (controls.value.progress != null) return
        viewModelScope.launch {
            val result = stations.refreshAllIndexes(force) { done, total ->
                controls.update { it.copy(progress = done to total) }
            }
            controls.update { it.copy(progress = null, showOffline = result.isFailure) }
        }
    }

    private fun StationSummary.toMapStation() = MapStation(
        id = station.id,
        name = station.name,
        city = station.city,
        location = station.location,
        level = index?.overall ?: AirQualityLevel.NO_DATA,
        pollutants = index?.pollutants.orEmpty().toList().sortedBy { (p, _) -> POLLUTANT_ORDER.indexOf(p) },
        updatedAt = index?.calculatedAt?.toLocalDateTime(timeZone)?.let {
            "${it.hour.toString().padStart(2, '0')}:${it.minute.toString().padStart(2, '0')}"
        },
    )

    private companion object {
        val POLLUTANT_ORDER = listOf(Pollutant.PM25, Pollutant.PM10, Pollutant.NO2, Pollutant.O3, Pollutant.SO2)
    }
}
