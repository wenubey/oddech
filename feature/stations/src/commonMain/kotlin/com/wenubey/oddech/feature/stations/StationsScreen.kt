package com.wenubey.oddech.feature.stations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wenubey.oddech.core.designsystem.LevelBadge
import com.wenubey.oddech.core.designsystem.OfflineBanner
import com.wenubey.oddech.core.designsystem.SectionHeader
import com.wenubey.oddech.feature.stations.generated.resources.Res
import com.wenubey.oddech.feature.stations.generated.resources.add_favorite
import com.wenubey.oddech.feature.stations.generated.resources.app_name
import com.wenubey.oddech.feature.stations.generated.resources.clear_search
import com.wenubey.oddech.feature.stations.generated.resources.distance_km
import com.wenubey.oddech.feature.stations.generated.resources.favorites_empty
import com.wenubey.oddech.feature.stations.generated.resources.first_load_failed
import com.wenubey.oddech.feature.stations.generated.resources.loading_first_time
import com.wenubey.oddech.feature.stations.generated.resources.location_denied
import com.wenubey.oddech.feature.stations.generated.resources.location_unavailable
import com.wenubey.oddech.feature.stations.generated.resources.near_me
import com.wenubey.oddech.feature.stations.generated.resources.no_results
import com.wenubey.oddech.feature.stations.generated.resources.remove_favorite
import com.wenubey.oddech.feature.stations.generated.resources.search_hint
import com.wenubey.oddech.feature.stations.generated.resources.section_all
import com.wenubey.oddech.feature.stations.generated.resources.section_favorites
import com.wenubey.oddech.feature.stations.generated.resources.section_nearby
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StationsRoute(onOpenStation: (Int) -> Unit, viewModel: StationsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StationsScreen(
        // The field shows the synchronous query; the lists come from the (possibly a frame later) state.
        state = state.copy(query = viewModel.query),
        onQueryChange = viewModel::onQueryChange,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRefresh = viewModel::onRefresh,
        onNearMe = viewModel::onNearMe,
        onOpenStation = onOpenStation,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationsScreen(
    state: StationsUiState,
    onQueryChange: (String) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit,
    onRefresh: () -> Unit,
    onNearMe: () -> Unit,
    onOpenStation: (Int) -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(Res.string.app_name)) }) }) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing && !state.isFirstLoad,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            when {
                state.isFirstLoad -> CenteredMessage(stringResource(Res.string.loading_first_time), progress = true)
                state.firstLoadFailed -> CenteredMessage(stringResource(Res.string.first_load_failed))
                else -> StationsList(state, onQueryChange, onToggleFavorite, onRefresh, onNearMe, onOpenStation)
            }
        }
    }
}

@Composable
private fun StationsList(
    state: StationsUiState,
    onQueryChange: (String) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit,
    onRefresh: () -> Unit,
    onNearMe: () -> Unit,
    onOpenStation: (Int) -> Unit,
) {
    // Centered and width-limited so the list reads well on desktop and tablets too.
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("StationsList"),
        ) {
            item(key = "search") { SearchField(state.query, onQueryChange) }
            if (state.showOffline) item(key = "offline") { OfflineBanner(onRetry = onRefresh) }

            if (state.query.isBlank()) {
                item(key = "fav-header") { SectionHeader(stringResource(Res.string.section_favorites)) }
                if (state.favorites.isEmpty()) {
                    item(key = "fav-empty") { HintText(stringResource(Res.string.favorites_empty)) }
                } else {
                    items(state.favorites, key = { "fav-${it.id}" }) { FavoriteCard(it, onOpenStation, onToggleFavorite) }
                }

                if (state.location != LocationStatus.Unsupported) {
                    item(key = "near-header") { SectionHeader(stringResource(Res.string.section_nearby)) }
                    when (state.location) {
                        LocationStatus.Found -> items(state.nearby, key = { "near-${it.id}" }) { StationRow(it, onOpenStation, onToggleFavorite, showDistance = true) }
                        LocationStatus.Locating -> item(key = "near-loading") { CircularProgressIndicator(Modifier.padding(8.dp)) }
                        else -> item(key = "near-button") { NearMe(state.location, onNearMe) }
                    }
                }
            }

            item(key = "all-header") { SectionHeader(stringResource(Res.string.section_all, state.results.size)) }
            if (state.results.isEmpty()) {
                item(key = "no-results") { HintText(stringResource(Res.string.no_results, state.query)) }
            }
            items(state.results, key = { "all-${it.id}" }) { StationRow(it, onOpenStation, onToggleFavorite) }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(Res.string.search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(Res.string.clear_search))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("SearchField"),
    )
}

@Composable
private fun FavoriteCard(row: StationRowUi, onOpen: (Int) -> Unit, onToggleFavorite: (Int, Boolean) -> Unit) {
    Surface(
        onClick = { onOpen(row.id) },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().testTag("Favorite-${row.id}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StationTitle(row)
                row.level?.let { LevelBadge(it) }
            }
            FavoriteButton(row, onToggleFavorite)
        }
    }
}

@Composable
private fun StationRow(
    row: StationRowUi,
    onOpen: (Int) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit,
    /** Only the "near you" list shows distances; in the alphabetical list they'd just be noise. */
    showDistance: Boolean = false,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(row.id) }
            .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
            .testTag("Station-${row.id}"),
    ) {
        Column(Modifier.weight(1f)) { StationTitle(row) }
        row.distanceKm?.takeIf { showDistance }?.let {
            Text(
                stringResource(Res.string.distance_km, formatKm(it)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FavoriteButton(row, onToggleFavorite)
    }
}

@Composable
private fun StationTitle(row: StationRowUi) {
    Text(row.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text(
        listOfNotNull(row.city.takeIf { it != row.name }, row.region).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun FavoriteButton(row: StationRowUi, onToggleFavorite: (Int, Boolean) -> Unit) {
    val label = stringResource(if (row.isFavorite) Res.string.remove_favorite else Res.string.add_favorite, row.name)
    IconButton(onClick = { onToggleFavorite(row.id, !row.isFavorite) }, modifier = Modifier.testTag("FavoriteToggle-${row.id}")) {
        Icon(
            if (row.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = label,
            tint = if (row.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NearMe(status: LocationStatus, onNearMe: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FilledTonalButton(onClick = onNearMe, modifier = Modifier.testTag("NearMe")) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(Res.string.near_me))
        }
        when (status) {
            LocationStatus.Denied -> HintText(stringResource(Res.string.location_denied))
            LocationStatus.Unavailable -> HintText(stringResource(Res.string.location_unavailable))
            else -> Unit
        }
    }
}

@Composable
private fun HintText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
}

@Composable
private fun CenteredMessage(text: String, progress: Boolean = false) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (progress) CircularProgressIndicator(Modifier.padding(bottom = 16.dp))
        Text(text, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
    }
}

/** "3.4" under 10 km, "27" above — enough precision to pick a station. */
internal fun formatKm(km: Double): String =
    if (km < 10) ((km * 10).toLong() / 10.0).toString() else km.toLong().toString()
