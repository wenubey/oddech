package com.wenubey.oddech.feature.stations

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.location.LocationProvider
import com.wenubey.oddech.core.location.LocationResult
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StationRowUi(
    val id: Int,
    val name: String,
    val city: String,
    val region: String?,
    val isFavorite: Boolean,
    /** Known only for stations whose index has been fetched (favourites). */
    val level: AirQualityLevel?,
    val distanceKm: Double?,
)

enum class LocationStatus { Unsupported, Idle, Locating, Found, Denied, Unavailable }

data class StationsUiState(
    val query: String = "",
    val favorites: List<StationRowUi> = emptyList(),
    val nearby: List<StationRowUi> = emptyList(),
    /** Every station matching [query]; all of them when the query is blank. */
    val results: List<StationRowUi> = emptyList(),
    val totalStations: Int = 0,
    val isRefreshing: Boolean = false,
    /** A refresh failed; whatever is cached is still shown. */
    val showOffline: Boolean = false,
    val location: LocationStatus = LocationStatus.Unsupported,
) {
    val isFirstLoad: Boolean get() = totalStations == 0 && isRefreshing
    val firstLoadFailed: Boolean get() = totalStations == 0 && showOffline && !isRefreshing
}

private data class Controls(
    val query: String = "",
    val isRefreshing: Boolean = false,
    val showOffline: Boolean = false,
    val location: LocationStatus,
    val userLocation: GeoPoint? = null,
)

class StationsViewModel(
    private val stations: StationRepository,
    private val locationProvider: LocationProvider,
    /** Filtering and sorting run here on every keystroke; off the main thread keeps typing smooth. */
    computation: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val controls = MutableStateFlow(
        Controls(location = if (locationProvider.isSupported) LocationStatus.Idle else LocationStatus.Unsupported),
    )

    val uiState: StateFlow<StationsUiState> = combine(stations.observeStations(), controls) { all, c ->
        val rows = all.map { it.toRow(c.userLocation) }
        StationsUiState(
            query = c.query,
            favorites = rows.filter { it.isFavorite },
            nearby = if (c.userLocation == null) emptyList() else rows.filter { it.distanceKm != null }.sortedBy { it.distanceKm }.take(NEARBY_COUNT),
            results = if (c.query.isBlank()) rows else rows.filter { it.matches(c.query) },
            totalStations = rows.size,
            isRefreshing = c.isRefreshing,
            showOffline = c.showOffline,
            location = c.location,
        )
    }.flowOn(computation).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StationsUiState())

    init {
        refresh(force = false)
    }

    /**
     * The search text as Compose state, set synchronously on every keystroke. The text field must not
     * read it back from [uiState], which is computed off the main thread: a late value moves the cursor
     * and reorders fast typing ("war" became "awr").
     */
    var query by mutableStateOf("")
        private set

    fun onQueryChange(query: String) {
        this.query = query
        controls.update { it.copy(query = query) }
    }

    fun onToggleFavorite(stationId: Int, favorite: Boolean) {
        viewModelScope.launch {
            stations.setFavorite(stationId, favorite)
            if (favorite) stations.refreshFavoriteIndexes()
        }
    }

    fun onRefresh() = refresh(force = true)

    fun onNearMe() {
        if (!locationProvider.isSupported) return
        controls.update { it.copy(location = LocationStatus.Locating) }
        viewModelScope.launch {
            val result = locationProvider.currentLocation()
            controls.update {
                when (result) {
                    is LocationResult.Found -> it.copy(location = LocationStatus.Found, userLocation = result.point)
                    LocationResult.PermissionDenied -> it.copy(location = LocationStatus.Denied)
                    LocationResult.Unavailable -> it.copy(location = LocationStatus.Unavailable)
                }
            }
        }
    }

    private fun refresh(force: Boolean) {
        controls.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val list = stations.refreshStations(force)
            val indexes = stations.refreshFavoriteIndexes(force)
            controls.update { it.copy(isRefreshing = false, showOffline = list.isFailure || indexes.isFailure) }
        }
    }

    private companion object {
        const val NEARBY_COUNT = 5
    }
}

private fun StationSummary.toRow(userLocation: GeoPoint?) = StationRowUi(
    id = station.id,
    name = station.name,
    city = station.city,
    region = station.voivodeship,
    isFavorite = isFavorite,
    level = index?.overall,
    distanceKm = userLocation?.distanceKmTo(station.location),
)

private fun StationRowUi.matches(query: String): Boolean {
    val q = query.foldForSearch()
    return name.foldForSearch().contains(q) || city.foldForSearch().contains(q) || region?.foldForSearch()?.contains(q) == true
}

/** Case- and diacritic-insensitive form, so "lodz" finds "Łódź". */
internal fun String.foldForSearch(): String = trim().lowercase().map { c ->
    when (c) {
        'ą' -> 'a'; 'ć' -> 'c'; 'ę' -> 'e'; 'ł' -> 'l'; 'ń' -> 'n'
        'ó' -> 'o'; 'ś' -> 's'; 'ź', 'ż' -> 'z'
        else -> c
    }
}.joinToString("")
