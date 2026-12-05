package com.wenubey.oddech

import androidx.compose.ui.window.ComposeUIViewController
import com.wenubey.oddech.core.database.DatabaseDriverFactory
import com.wenubey.oddech.core.location.LocationProvider
import com.wenubey.oddech.core.location.NoLocationProvider
import org.koin.dsl.module

private val koin by lazy {
    initKoin(
        module {
            single { DatabaseDriverFactory() }
            single<LocationProvider> { NoLocationProvider }
        },
    )
}

fun MainViewController() = ComposeUIViewController {
    koin
    App()
}
