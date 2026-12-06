package com.wenubey.oddech.feature.map

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mapModule = module {
    // Explicit call: viewModelOf would try to resolve the defaulted parameters from Koin.
    viewModel { MapViewModel(get()) }
}
