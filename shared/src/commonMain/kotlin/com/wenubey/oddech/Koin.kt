package com.wenubey.oddech

import com.wenubey.oddech.core.data.dataModule
import com.wenubey.oddech.feature.map.mapModule
import com.wenubey.oddech.feature.settings.settingsModule
import com.wenubey.oddech.feature.station.stationModule
import com.wenubey.oddech.feature.stations.stationsModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

/**
 * Starts dependency injection. [platformModule] provides what only the platform can build:
 * the database driver factory and the location provider.
 */
fun initKoin(platformModule: Module, extra: KoinApplication.() -> Unit = {}): KoinApplication = startKoin {
    extra()
    modules(platformModule, dataModule, stationsModule, stationModule, mapModule, settingsModule)
}
