package com.wenubey.oddech

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.wenubey.oddech.core.data.SettingsRepository
import com.wenubey.oddech.core.designsystem.OddechTheme
import com.wenubey.oddech.core.model.ThemeMode
import com.wenubey.oddech.feature.map.MapRoute
import com.wenubey.oddech.feature.settings.SettingsRoute
import com.wenubey.oddech.feature.station.StationRoute
import com.wenubey.oddech.feature.stations.StationsRoute
import com.wenubey.oddech.shared.generated.resources.Res
import com.wenubey.oddech.shared.generated.resources.nav_map
import com.wenubey.oddech.shared.generated.resources.nav_settings
import com.wenubey.oddech.shared.generated.resources.nav_stations
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.reflect.KClass

@Serializable data object StationsDestination
@Serializable data object MapDestination
@Serializable data object SettingsDestination
@Serializable data class StationDestination(val stationId: Int)

private class Tab(val destination: Any, val route: KClass<*>, val label: StringResource, val icon: ImageVector)

private val tabs = listOf(
    Tab(StationsDestination, StationsDestination::class, Res.string.nav_stations, Icons.AutoMirrored.Filled.List),
    Tab(MapDestination, MapDestination::class, Res.string.nav_map, Icons.Filled.Place),
    Tab(SettingsDestination, SettingsDestination::class, Res.string.nav_settings, Icons.Filled.Settings),
)

/**
 * The whole app UI, shared by Android, iOS and desktop. Koin must be started first (initKoin).
 * [onDarkTheme] tells the platform which theme is showing (Android tints its system bars with it).
 */
@Composable
fun App(startStationId: Int? = null, onDarkTheme: (Boolean) -> Unit = {}) {
    val settingsRepository = koinInject<SettingsRepository>()
    val settings by remember(settingsRepository) { settingsRepository.observeSettings() }.collectAsState(initial = null)
    // Wait for the stored choices (one local read) so the wrong theme or language never flashes.
    val current = settings ?: return

    val dark = when (current.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchedEffect(dark) { onDarkTheme(dark) }

    // Outside key(): changing the language redraws every string but keeps the back stack.
    val navController = rememberNavController()
    CompositionLocalProvider(LocalAppLocale provides current.language.tag) {
        key(current.language) {
            OddechTheme(darkTheme = dark) { AppScaffold(navController) }
        }
    }
    // Opening the app from the widget jumps straight to that station.
    if (startStationId != null) {
        LaunchedEffect(startStationId) { navController.navigate(StationDestination(startStationId)) }
    }
}

@Composable
private fun AppScaffold(navController: NavHostController) {
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val onTab = tabs.any { tab -> destination?.hasRoute(tab.route) == true }

    Scaffold(
        bottomBar = {
            if (onTab) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hasRoute(tab.route) == true,
                            onClick = {
                                navController.navigate(tab.destination) {
                                    // One copy of each tab; switching keeps each tab's state.
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        val openStation: (Int) -> Unit = { id -> navController.navigate(StationDestination(id)) }
        NavHost(
            navController,
            startDestination = StationsDestination,
            // Screens have their own Scaffold; they must not add the insets this one already applied.
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable<StationsDestination> { StationsRoute(onOpenStation = openStation) }
            composable<MapDestination> { MapRoute(onOpenStation = openStation) }
            composable<SettingsDestination> { SettingsRoute() }
            composable<StationDestination> { entry ->
                StationRoute(stationId = entry.toRoute<StationDestination>().stationId, onBack = { navController.popBackStack() })
            }
        }
    }
}
