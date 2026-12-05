package com.wenubey.oddech.feature.stations

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val stationsModule = module {
    viewModelOf(::StationsViewModel)
}
