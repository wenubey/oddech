package com.wenubey.oddech

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.wenubey.oddech.core.designsystem.OddechTheme
import com.wenubey.oddech.feature.station.StationRoute
import com.wenubey.oddech.feature.stations.StationsRoute
import kotlinx.serialization.Serializable

@Serializable data object StationsDestination
@Serializable data class StationDestination(val stationId: Int)

/** The whole app UI, shared by Android, iOS and desktop. Koin must be started first (initKoin). */
@Composable
fun App(startStationId: Int? = null) {
    OddechTheme {
        val navController = rememberNavController()
        NavHost(navController, startDestination = StationsDestination) {
            composable<StationsDestination> {
                StationsRoute(onOpenStation = { id -> navController.navigate(StationDestination(id)) })
            }
            composable<StationDestination> { entry ->
                StationRoute(stationId = entry.toRoute<StationDestination>().stationId, onBack = { navController.popBackStack() })
            }
        }
        // Opening the app from the widget jumps straight to that station.
        if (startStationId != null) {
            androidx.compose.runtime.LaunchedEffect(startStationId) { navController.navigate(StationDestination(startStationId)) }
        }
    }
}
