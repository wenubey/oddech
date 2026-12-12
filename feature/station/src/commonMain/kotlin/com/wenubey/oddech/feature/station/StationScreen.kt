package com.wenubey.oddech.feature.station

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wenubey.oddech.core.designsystem.ChartPoint
import com.wenubey.oddech.core.designsystem.DataSourceNote
import com.wenubey.oddech.core.designsystem.IndexHero
import com.wenubey.oddech.core.designsystem.LevelBadge
import com.wenubey.oddech.core.designsystem.LineChart
import com.wenubey.oddech.core.designsystem.OfflineBanner
import com.wenubey.oddech.core.designsystem.SectionHeader
import com.wenubey.oddech.core.designsystem.label
import com.wenubey.oddech.core.designsystem.tabular
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.feature.station.generated.resources.Res
import com.wenubey.oddech.feature.station.generated.resources.add_favorite
import com.wenubey.oddech.feature.station.generated.resources.back
import com.wenubey.oddech.feature.station.generated.resources.chart_description
import com.wenubey.oddech.feature.station.generated.resources.chart_max
import com.wenubey.oddech.feature.station.generated.resources.chart_min
import com.wenubey.oddech.feature.station.generated.resources.index_missing
import com.wenubey.oddech.feature.station.generated.resources.index_updated
import com.wenubey.oddech.feature.station.generated.resources.latest_value
import com.wenubey.oddech.feature.station.generated.resources.no_measurements
import com.wenubey.oddech.feature.station.generated.resources.remove_favorite
import com.wenubey.oddech.feature.station.generated.resources.section_measurements
import com.wenubey.oddech.feature.station.generated.resources.section_pollutants
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

@Composable
fun StationRoute(
    stationId: Int,
    onBack: () -> Unit,
    viewModel: StationViewModel = koinViewModel(key = "station-$stationId") { parametersOf(stationId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StationScreen(state, onBack, viewModel::onToggleFavorite, viewModel::onRefresh, viewModel::onSelectSensor)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationScreen(
    state: StationUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    onSelectSensor: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back)) }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("FavoriteToggle")) {
                        Icon(
                            if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(if (state.isFavorite) Res.string.remove_favorite else Res.string.add_favorite),
                            tint = if (state.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("StationDetail"),
                ) {
                    if (state.showOffline) item { OfflineBanner(onRetry = onRefresh) }
                    if (state.subtitle.isNotEmpty()) {
                        item { Text(state.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    item { Hero(state) }
                    if (state.pollutants.isNotEmpty()) {
                        item { SectionHeader(stringResource(Res.string.section_pollutants)) }
                        items(state.pollutants, key = { it.first.name }) { (pollutant, level) ->
                            PollutantRow(pollutant.label(), level)
                        }
                    }
                    if (state.sensors.isNotEmpty()) {
                        item { SectionHeader(stringResource(Res.string.section_measurements)) }
                        item { SensorChips(state, onSelectSensor) }
                        item { Readings(state) }
                    }
                    item { DataSourceNote(Modifier.padding(top = 8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun Hero(state: StationUiState) {
    val level = state.level
    if (level == null || level == AirQualityLevel.NO_DATA) {
        IndexHero(AirQualityLevel.NO_DATA, stringResource(Res.string.index_missing), Modifier.testTag("IndexHero"))
    } else {
        IndexHero(level, stringResource(Res.string.index_updated, state.updatedAt.orEmpty()), Modifier.testTag("IndexHero"))
    }
}

@Composable
private fun PollutantRow(name: String, level: AirQualityLevel) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            LevelBadge(level)
        }
    }
}

@Composable
private fun SensorChips(state: StationUiState, onSelectSensor: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        state.sensors.forEach { sensor ->
            FilterChip(
                selected = sensor.id == state.selectedSensorId,
                onClick = { onSelectSensor(sensor.id) },
                label = { Text(sensorName(sensor.code)) },
                modifier = Modifier.testTag("Sensor-${sensor.code}"),
            )
        }
    }
}

@Composable
private fun Readings(state: StationUiState) {
    val readings = state.readings
    val sensor = state.selectedSensor ?: return
    if (readings.isEmpty()) {
        Text(stringResource(Res.string.no_measurements), color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val latest = readings.last().value
    val min = readings.minOf { it.value }
    val max = readings.maxOf { it.value }
    val name = sensorName(sensor.code)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.latest_value, formatValue(latest), state.unit),
            style = MaterialTheme.typography.headlineSmall.tabular(),
            modifier = Modifier.testTag("LatestValue"),
        )
        LineChart(
            points = readings.map { ChartPoint(it.measuredAt.epochSeconds / 3600.0, it.value) },
            description = stringResource(Res.string.chart_description, name, formatValue(min), formatValue(max), state.unit, formatValue(latest)),
            minLabel = stringResource(Res.string.chart_min, formatValue(min)),
            maxLabel = stringResource(Res.string.chart_max, formatValue(max)),
            modifier = Modifier.fillMaxWidth(),
            startLabel = clockTime(readings.first().measuredAt),
            endLabel = clockTime(readings.last().measuredAt),
        )
    }
}

/** Index pollutants use the same translated label as their rows ("PM2,5" in Polish); other sensors their code. */
@Composable
private fun sensorName(code: String): String = Pollutant.fromCode(code)?.label() ?: prettyCode(code)

/** "PM2.5" → "PM2.5", "NO2" → "NO₂", "C6H6" → "C₆H₆". */
internal fun prettyCode(code: String): String = code.map { c ->
    if (c.isDigit() && !code.startsWith("PM")) "₀₁₂₃₄₅₆₇₈₉"[c - '0'] else c
}.joinToString("")

/** Local wall-clock time, e.g. "21:00". */
internal fun clockTime(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String =
    instant.toLocalDateTime(timeZone).let { "${it.hour.toString().padStart(2, '0')}:${it.minute.toString().padStart(2, '0')}" }

/** One decimal under 10, whole numbers above. */
internal fun formatValue(value: Double): String =
    if (value < 10) ((value * 10).toLong() / 10.0).toString() else value.toLong().toString()
