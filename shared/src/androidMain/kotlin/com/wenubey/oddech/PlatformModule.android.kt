package com.wenubey.oddech

import android.content.Context
import com.wenubey.oddech.core.database.DatabaseDriverFactory
import com.wenubey.oddech.core.location.AndroidLocationProvider
import com.wenubey.oddech.core.location.LocationPermissionBridge
import com.wenubey.oddech.core.location.LocationProvider
import org.koin.dsl.module

fun androidPlatformModule(context: Context) = module {
    single { DatabaseDriverFactory(context.applicationContext) }
    single { LocationPermissionBridge() }
    single<LocationProvider> { AndroidLocationProvider(context.applicationContext, get<LocationPermissionBridge>()::request) }
}
