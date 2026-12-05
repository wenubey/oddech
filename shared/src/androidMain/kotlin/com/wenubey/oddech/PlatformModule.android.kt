package com.wenubey.oddech

import android.content.Context
import com.wenubey.oddech.core.database.DatabaseDriverFactory
import com.wenubey.oddech.core.location.LocationProvider
import com.wenubey.oddech.core.location.NoLocationProvider
import org.koin.dsl.module

fun androidPlatformModule(context: Context) = module {
    single { DatabaseDriverFactory(context.applicationContext) }
    single<LocationProvider> { NoLocationProvider }
}
