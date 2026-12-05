package com.wenubey.oddech.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.wenubey.oddech.core.designsystem.generated.resources.Res
import com.wenubey.oddech.core.designsystem.generated.resources.level_bad
import com.wenubey.oddech.core.designsystem.generated.resources.level_good
import com.wenubey.oddech.core.designsystem.generated.resources.level_moderate
import com.wenubey.oddech.core.designsystem.generated.resources.level_no_data
import com.wenubey.oddech.core.designsystem.generated.resources.level_sufficient
import com.wenubey.oddech.core.designsystem.generated.resources.level_very_bad
import com.wenubey.oddech.core.designsystem.generated.resources.level_very_good
import com.wenubey.oddech.core.designsystem.generated.resources.pollutant_no2
import com.wenubey.oddech.core.designsystem.generated.resources.pollutant_o3
import com.wenubey.oddech.core.designsystem.generated.resources.pollutant_pm10
import com.wenubey.oddech.core.designsystem.generated.resources.pollutant_pm25
import com.wenubey.oddech.core.designsystem.generated.resources.pollutant_so2
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Pollutant
import org.jetbrains.compose.resources.stringResource

/** A level's fill colour and the text colour that stays readable on it (≥ 4.5:1). */
@Immutable
data class LevelColors(val fill: Color, val onFill: Color)

private val DarkText = Color(0xFF1B1B1B)

/**
 * The official GIOŚ index colours, so the scale reads the same as on government sites.
 * Colour is never the only signal: every badge also shows the level's name.
 */
fun AirQualityLevel.colors(): LevelColors = when (this) {
    AirQualityLevel.VERY_GOOD -> LevelColors(Color(0xFF57B108), DarkText)
    AirQualityLevel.GOOD -> LevelColors(Color(0xFFB0DD10), DarkText)
    AirQualityLevel.MODERATE -> LevelColors(Color(0xFFFFD911), DarkText)
    AirQualityLevel.SUFFICIENT -> LevelColors(Color(0xFFE58100), DarkText)
    AirQualityLevel.BAD -> LevelColors(Color(0xFFE50000), Color.White)
    AirQualityLevel.VERY_BAD -> LevelColors(Color(0xFF990000), Color.White)
    AirQualityLevel.NO_DATA -> LevelColors(Color(0xFFB8C1C9), DarkText)
}

@Composable
fun AirQualityLevel.label(): String = stringResource(
    when (this) {
        AirQualityLevel.VERY_GOOD -> Res.string.level_very_good
        AirQualityLevel.GOOD -> Res.string.level_good
        AirQualityLevel.MODERATE -> Res.string.level_moderate
        AirQualityLevel.SUFFICIENT -> Res.string.level_sufficient
        AirQualityLevel.BAD -> Res.string.level_bad
        AirQualityLevel.VERY_BAD -> Res.string.level_very_bad
        AirQualityLevel.NO_DATA -> Res.string.level_no_data
    },
)

@Composable
fun Pollutant.label(): String = stringResource(
    when (this) {
        Pollutant.PM10 -> Res.string.pollutant_pm10
        Pollutant.PM25 -> Res.string.pollutant_pm25
        Pollutant.NO2 -> Res.string.pollutant_no2
        Pollutant.O3 -> Res.string.pollutant_o3
        Pollutant.SO2 -> Res.string.pollutant_so2
    },
)
