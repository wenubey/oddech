package com.wenubey.oddech.core.data

import com.wenubey.oddech.core.database.DatabaseDriverFactory
import com.wenubey.oddech.core.database.createDatabase
import com.wenubey.oddech.core.network.createGiosApi
import com.wenubey.oddech.core.network.createGiosHttpClient
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module
import kotlin.time.Clock

/**
 * Network, cache and repositories. The platform supplies a [DatabaseDriverFactory]
 * (Android needs a Context; desktop and iOS build their own).
 */
val dataModule = module {
    single { createGiosHttpClient() }
    single { createGiosApi(get()) }
    single { createDatabase(get<DatabaseDriverFactory>().create()) }
    single<Clock> { Clock.System }
    single<AirQualityRepository> { OfflineFirstAirQualityRepository(get(), get(), get(), Dispatchers.Default) }
    single<StationRepository> { OfflineFirstStationRepository(get(), get(), get(), get(), Dispatchers.Default) }
    single<SettingsRepository> { LocalSettingsRepository(get(), Dispatchers.Default) }
}
