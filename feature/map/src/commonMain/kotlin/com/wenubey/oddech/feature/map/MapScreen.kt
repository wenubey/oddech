package com.wenubey.oddech.feature.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wenubey.oddech.core.designsystem.LevelBadge
import com.wenubey.oddech.core.designsystem.OfflineBanner
import com.wenubey.oddech.core.designsystem.colors
import com.wenubey.oddech.core.designsystem.label
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.feature.map.generated.resources.Res
import com.wenubey.oddech.feature.map.generated.resources.map_close
import com.wenubey.oddech.feature.map.generated.resources.map_description
import com.wenubey.oddech.feature.map.generated.resources.map_details
import com.wenubey.oddech.feature.map.generated.resources.map_loading
import com.wenubey.oddech.feature.map.generated.resources.map_refresh
import com.wenubey.oddech.feature.map.generated.resources.map_region_note
import com.wenubey.oddech.feature.map.generated.resources.map_region_stations
import com.wenubey.oddech.feature.map.generated.resources.map_reset
import com.wenubey.oddech.feature.map.generated.resources.map_title
import com.wenubey.oddech.feature.map.generated.resources.map_updated
import com.wenubey.oddech.feature.map.generated.resources.map_zoom_in
import com.wenubey.oddech.feature.map.generated.resources.map_zoom_out
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MapRoute(onOpenStation: (Int) -> Unit, viewModel: MapViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MapScreen(
        state = state,
        onSelectStation = viewModel::onSelectStation,
        onSelectRegion = viewModel::onSelectRegion,
        onDismissSelection = viewModel::onDismissSelection,
        onRefresh = viewModel::onRefresh,
        onOpenStation = onOpenStation,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    state: MapUiState,
    onSelectStation: (Int) -> Unit,
    onSelectRegion: (String) -> Unit,
    onDismissSelection: () -> Unit,
    onRefresh: () -> Unit,
    onOpenStation: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.map_title)) },
                actions = {
                    IconButton(onClick = onRefresh, enabled = state.progress == null) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(Res.string.map_refresh))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            state.progress?.let { (done, total) ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    LinearProgressIndicator(
                        progress = { if (total == 0) 0f else done / total.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        stringResource(Res.string.map_loading, done, total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            if (state.showOffline) OfflineBanner(onRetry = onRefresh, modifier = Modifier.padding(horizontal = 16.dp))
            PolandMap(
                state = state,
                onSelectStation = onSelectStation,
                onSelectRegion = onSelectRegion,
                onDismissSelection = onDismissSelection,
                onOpenStation = onOpenStation,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Legend(Modifier.fillMaxWidth().padding(16.dp))
        }
    }
}

@Composable
private fun PolandMap(
    state: MapUiState,
    onSelectStation: (Int) -> Unit,
    onSelectRegion: (String) -> Unit,
    onDismissSelection: () -> Unit,
    onOpenStation: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.regions.isEmpty()) {
        Box(modifier)
        return
    }
    val density = LocalDensity.current
    val bounds = remember(state.regions) { PlaneBounds.of(state.regions.map { it.region }) }

    BoxWithConstraints(modifier.clipToBounds()) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val padding = with(density) { 16.dp.toPx() }
        // Zoom and pan are view-only state: they belong to this composable, not to the view model.
        var viewport by remember(width, height, bounds) { mutableStateOf(MapViewport(bounds, width, height, padding)) }

        val currentState by rememberUpdatedState(state)
        val hitRadius = with(density) { 22.dp.toPx() }
        val surface = MaterialTheme.colorScheme.surface
        val outline = MaterialTheme.colorScheme.onSurface
        val noData = MaterialTheme.colorScheme.surfaceVariant
        val dot = with(density) { 5.dp.toPx() }
        val selectedDot = with(density) { 8.dp.toPx() }
        val thin = with(density) { 1.5.dp.toPx() }
        val thick = with(density) { 2.5.dp.toPx() }
        val description = stringResource(Res.string.map_description, state.stations.size)

        Canvas(
            Modifier
                .fillMaxSize()
                .testTag("PolandMap")
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        viewport = viewport.zoomedBy(zoom, centroid).pannedBy(pan)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { viewport = viewport.zoomedBy(2f, it) },
                        onTap = { tap ->
                            val s = currentState
                            val nearest = s.stations.minByOrNull { (viewport.toScreen(it.location) - tap).getDistance() }
                            when {
                                nearest != null && (viewport.toScreen(nearest.location) - tap).getDistance() <= hitRadius ->
                                    onSelectStation(nearest.id)
                                else -> {
                                    val geo = viewport.toGeo(tap)
                                    s.regions.firstOrNull { it.region.contains(geo) }
                                        ?.let { onSelectRegion(it.region.name) } ?: onDismissSelection()
                                }
                            }
                        },
                    )
                }
                .pointerInput(Unit) {
                    // Mouse wheel / trackpad scroll zooms on desktop.
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val change = event.changes.first()
                                viewport = viewport.zoomedBy(if (change.scrollDelta.y < 0) 1.2f else 1 / 1.2f, change.position)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                },
        ) {
            val selectedRegion = (state.selection as? MapSelection.Area)?.name
            state.regions.forEach { r ->
                val path = r.region.toPath(viewport)
                val fill = if (r.level == AirQualityLevel.NO_DATA) noData else r.level.colors().fill.copy(alpha = 0.6f)
                drawPath(path, fill)
                drawPath(path, surface, style = Stroke(width = thin))
            }
            state.regions.firstOrNull { it.region.name == selectedRegion }?.let {
                drawPath(it.region.toPath(viewport), outline, style = Stroke(width = thick))
            }
            // Stations without data first, so coloured ones stay on top.
            state.stations.sortedBy { it.level != AirQualityLevel.NO_DATA }.forEach { s ->
                val center = viewport.toScreen(s.location)
                drawCircle(s.level.colors().fill, radius = dot, center = center)
                drawCircle(surface, radius = dot, center = center, style = Stroke(width = thin))
            }
            state.selectedStation?.let { s ->
                val center = viewport.toScreen(s.location)
                drawCircle(s.level.colors().fill, radius = selectedDot, center = center)
                drawCircle(outline, radius = selectedDot, center = center, style = Stroke(width = thick))
            }
        }
        ZoomButtons(
            onZoomIn = { viewport = viewport.zoomedBy(1.5f, Offset(width / 2, height / 2)) },
            onZoomOut = { viewport = viewport.zoomedBy(1 / 1.5f, Offset(width / 2, height / 2)) },
            onReset = { viewport = MapViewport(bounds, width, height, padding) },
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )

        state.selectedStation?.let { station ->
            AnchoredCard(anchor = viewport.toScreen(station.location)) {
                StationCard(station, onOpen = { onOpenStation(station.id) }, onClose = onDismissSelection)
            }
        }
        state.selectedRegion?.let { region ->
            AnchoredCard(anchor = viewport.toScreen(region.region.center())) {
                RegionCard(region, onClose = onDismissSelection)
            }
        }
    }
}

private fun Region.toPath(viewport: MapViewport) = Path().apply {
    for (i in ring.indices step 2) {
        val p = viewport.toScreen(ring[i], ring[i + 1])
        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

/** Average of the outline's points: inside for Poland's fairly compact voivodeships. */
private fun Region.center(): GeoPoint {
    var lon = 0.0; var lat = 0.0
    val n = ring.size / 2
    for (i in ring.indices step 2) { lon += ring[i]; lat += ring[i + 1] }
    return GeoPoint(latitude = lat / n, longitude = lon / n)
}

@Composable
private fun ZoomButtons(onZoomIn: () -> Unit, onZoomOut: () -> Unit, onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FilledTonalIconButton(onClick = onZoomIn) { Icon(Icons.Filled.Add, stringResource(Res.string.map_zoom_in)) }
        // The core icon set has no minus sign: a text glyph, with the button's name set explicitly.
        val zoomOut = stringResource(Res.string.map_zoom_out)
        FilledTonalIconButton(onClick = onZoomOut, modifier = Modifier.clearAndSetSemantics { contentDescription = zoomOut; role = Role.Button }) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        FilledTonalIconButton(onClick = onReset) { Icon(Icons.Filled.Home, stringResource(Res.string.map_reset)) }
    }
}

/** Places its content above [anchor] (or below when there is no room), clamped inside the map. */
@Composable
private fun AnchoredCard(anchor: Offset, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    Layout(content = content, modifier = Modifier.fillMaxSize()) { measurables, constraints ->
        val margin = with(density) { 8.dp.roundToPx() }
        val gap = with(density) { 14.dp.roundToPx() }
        val placeable = measurables.single().measure(
            constraints.copy(minWidth = 0, minHeight = 0, maxWidth = (constraints.maxWidth - 2 * margin).coerceAtLeast(0)),
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            val x = (anchor.x.toInt() - placeable.width / 2)
                .coerceIn(margin, (constraints.maxWidth - placeable.width - margin).coerceAtLeast(margin))
            val above = anchor.y.toInt() - gap - placeable.height
            val y = if (above >= margin) above
            else (anchor.y.toInt() + gap).coerceAtMost((constraints.maxHeight - placeable.height - margin).coerceAtLeast(margin))
            placeable.place(x, y)
        }
    }
}

@Composable
private fun PopupSurface(onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.widthIn(max = 320.dp).testTag("MapPopup"),
    ) {
        Box {
            Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 40.dp, bottom = 8.dp)) { content() }
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Filled.Close, stringResource(Res.string.map_close))
            }
        }
    }
}

@Composable
private fun StationCard(station: MapStation, onOpen: () -> Unit, onClose: () -> Unit) {
    PopupSurface(onClose) {
        Text(station.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(station.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LevelBadge(station.level)
            station.updatedAt?.let {
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.map_updated, it), style = MaterialTheme.typography.bodySmall)
            }
        }
        station.pollutants.forEach { (pollutant, level) ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(pollutant.label(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                LevelBadge(level)
            }
        }
        TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.End)) { Text(stringResource(Res.string.map_details)) }
    }
}

@Composable
private fun RegionCard(region: MapRegion, onClose: () -> Unit) {
    PopupSurface(onClose) {
        Text(
            region.region.name.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.size(8.dp))
        LevelBadge(region.level)
        Text(
            stringResource(Res.string.map_region_stations, region.stations, region.stationsWithData),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            stringResource(Res.string.map_region_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
        )
    }
}

/** Colour key: every level with its name, so colour is never the only cue. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AirQualityLevel.entries.sortedBy { if (it == AirQualityLevel.NO_DATA) Int.MAX_VALUE else it.value }.forEach { level ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).background(level.colors().fill, RoundedCornerShape(3.dp)))
                Spacer(Modifier.width(4.dp))
                Text(level.label(), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
