package com.wenubey.oddech.feature.station

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wenubey.oddech.core.data.AirQualityRepository
import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

data class SensorUi(val id: Int, val code: String, val name: String)

data class StationUiState(
    val name: String = "",
    val subtitle: String = "",
    val isFavorite: Boolean = false,
    val level: AirQualityLevel? = null,
    /** "14:20", or "5 Dec 14:20" when not from today. Null until an index is cached. */
    val updatedAt: String? = null,
    val criticalPollutant: String? = null,
    /** Pollutants with their own level, in a fixed health-first order. */
    val pollutants: List<Pair<Pollutant, AirQualityLevel>> = emptyList(),
    val sensors: List<SensorUi> = emptyList(),
    val selectedSensorId: Int? = null,
    /** Oldest first. */
    val readings: List<Measurement> = emptyList(),
    val unit: String = "µg/m³",
    val isRefreshing: Boolean = false,
    val showOffline: Boolean = false,
) {
    val selectedSensor: SensorUi? get() = sensors.firstOrNull { it.id == selectedSensorId }
}

private data class Controls(val selectedSensorId: Int? = null, val isRefreshing: Boolean = false, val showOffline: Boolean = false)

@OptIn(ExperimentalCoroutinesApi::class)
class StationViewModel(
    private val stationId: Int,
    private val stations: StationRepository,
    private val airQuality: AirQualityRepository,
    private val clock: Clock,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) : ViewModel() {

    private val controls = MutableStateFlow(Controls())

    private val sensors = airQuality.observeSensors(stationId).map { list -> list.sortedWith(sensorOrder) }

    private val readings = combine(controls, sensors) { c, list -> c.selectedSensorId ?: defaultSensor(list)?.id }
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else airQuality.observeMeasurements(id, since = clock.now() - 24.hours)
        }

    val uiState: StateFlow<StationUiState> = combine(
        stations.observeStation(stationId),
        airQuality.observeIndex(stationId),
        sensors,
        readings,
        controls,
    ) { summary, index, sensorList, values, c ->
        val selected = c.selectedSensorId ?: defaultSensor(sensorList)?.id
        StationUiState(
            name = summary?.station?.name.orEmpty(),
            subtitle = listOfNotNull(summary?.station?.street, summary?.station?.city).distinct().joinToString(", "),
            isFavorite = summary?.isFavorite == true,
            level = index?.overall,
            updatedAt = index?.calculatedAt?.let(::formatTime),
            criticalPollutant = index?.criticalPollutant,
            pollutants = index?.pollutants.orEmpty().entries.sortedBy { pollutantOrder.indexOf(it.key) }.map { it.key to it.value },
            sensors = sensorList.map { SensorUi(it.id, it.code, it.name) },
            selectedSensorId = selected,
            readings = values,
            unit = if (sensorList.firstOrNull { it.id == selected }?.code == "CO") "mg/m³" else "µg/m³",
            isRefreshing = c.isRefreshing,
            showOffline = c.showOffline,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StationUiState(isRefreshing = true))

    init {
        refresh(force = false)
    }

    fun onSelectSensor(sensorId: Int) {
        controls.update { it.copy(selectedSensorId = sensorId) }
        viewModelScope.launch { report(airQuality.refreshMeasurements(sensorId)) }
    }

    fun onToggleFavorite() {
        viewModelScope.launch { stations.setFavorite(stationId, !uiState.value.isFavorite) }
    }

    fun onRefresh() = refresh(force = true)

    private fun refresh(force: Boolean) {
        controls.update { it.copy(isRefreshing = true, showOffline = false) }
        viewModelScope.launch {
            val index = airQuality.refreshIndex(stationId, force)
            val sensorsResult = airQuality.refreshSensors(stationId, force)
            val sensorId = controls.value.selectedSensorId ?: defaultSensor(sensors.first())?.id
            val values = sensorId?.let { airQuality.refreshMeasurements(it, force) } ?: Result.success(Unit)
            controls.update {
                it.copy(isRefreshing = false, showOffline = listOf(index, sensorsResult, values).any { r -> r.isFailure })
            }
        }
    }

    private fun report(result: Result<Unit>) {
        if (result.isFailure) controls.update { it.copy(showOffline = true) }
    }

    private fun formatTime(instant: Instant): String {
        val local = instant.toLocalDateTime(timeZone)
        val today = clock.now().toLocalDateTime(timeZone).date
        val time = "${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}"
        return if (local.date == today) time else "${local.day}.${local.month.ordinal + 1} $time"
    }

    private companion object {
        val pollutantOrder = listOf(Pollutant.PM25, Pollutant.PM10, Pollutant.NO2, Pollutant.O3, Pollutant.SO2)
        val sensorPriority = listOf("PM2.5", "PM10", "NO2", "O3", "SO2")
        val sensorOrder = compareBy<Sensor>({ sensorPriority.indexOf(it.code).let { i -> if (i < 0) Int.MAX_VALUE else i } }, { it.code })

        /** Particulate matter first: it's what most people check. */
        fun defaultSensor(sensors: List<Sensor>): Sensor? = sensors.sortedWith(sensorOrder).firstOrNull()
    }
}
