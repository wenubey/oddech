package com.wenubey.oddech.feature.stations

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val stationsModule = module {
    // Explicit call: viewModelOf would try to resolve the default `computation` dispatcher from Koin.
    viewModel { StationsViewModel(get(), get()) }
}
