package com.wenubey.oddech.feature.station

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val stationModule = module {
    viewModel { params -> StationViewModel(stationId = params.get(), stations = get(), airQuality = get(), clock = get()) }
}
