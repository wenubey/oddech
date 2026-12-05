package com.wenubey.oddech

import com.wenubey.oddech.core.database.DatabaseDriverFactory
import com.wenubey.oddech.core.location.LocationProvider
import com.wenubey.oddech.core.location.NoLocationProvider
import org.koin.dsl.module

/** Desktop has no location services; "near me" stays hidden. */
fun desktopPlatformModule() = module {
    single { DatabaseDriverFactory() }
    single<LocationProvider> { NoLocationProvider }
}
