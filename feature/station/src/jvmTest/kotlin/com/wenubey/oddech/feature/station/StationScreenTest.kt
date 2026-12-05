package com.wenubey.oddech.feature.station

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.wenubey.oddech.core.designsystem.OddechTheme
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

@OptIn(ExperimentalTestApi::class)
class StationScreenTest {

    private val state = StationUiState(
        name = "Kraków, Bujaka",
        subtitle = "ul. Bujaka, Kraków",
        level = AirQualityLevel.BAD,
        updatedAt = "20:20",
        pollutants = listOf(Pollutant.PM25 to AirQualityLevel.BAD, Pollutant.NO2 to AirQualityLevel.GOOD),
        sensors = listOf(SensorUi(3, "PM2.5", "pył"), SensorUi(1, "NO2", "dwutlenek azotu")),
        selectedSensorId = 3,
        readings = listOf(
            Measurement(Instant.parse("2026-12-05T17:00:00Z"), 40.0),
            Measurement(Instant.parse("2026-12-05T18:00:00Z"), 55.0),
        ),
    )

    @Test
    fun heroPollutantsAndLatestReadingAreShown() = runComposeUiTest {
        setContent { OddechTheme { StationScreen(state, {}, {}, {}, {}) } }

        onNodeWithText("Air quality index · updated 20:20").assertIsDisplayed()
        onAllNodesWithText("PM2.5").assertCountEquals(2) // the pollutant row and the sensor chip
        onNodeWithTag("LatestValue").assertIsDisplayed()
        onNodeWithText("Now 55 µg/m³").assertIsDisplayed()
        onNodeWithContentDescription("PM2.5 over the last 24 hours, from 40 to 55 µg/m³, latest 55").assertExists()
    }

    @Test
    fun sensorChipUsesThePollutantLabelOfTheLocale() {
        val default = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("pl-PL"))
        try {
            runComposeUiTest {
                setContent { OddechTheme { StationScreen(state, {}, {}, {}, {}) } }
                onAllNodesWithText("PM2,5").assertCountEquals(2) // row and chip agree on the Polish decimal comma
            }
        } finally {
            Locale.setDefault(default)
        }
    }

    @Test
    fun choosingAnotherPollutant() = runComposeUiTest {
        var selected: Int? = null
        setContent { OddechTheme { StationScreen(state, {}, {}, {}, { selected = it }) } }

        onNodeWithTag("Sensor-NO2").performClick()
        assertEquals(1, selected)
    }

    @Test
    fun stationWithoutIndexSaysSo() = runComposeUiTest {
        setContent { OddechTheme { StationScreen(state.copy(level = AirQualityLevel.NO_DATA), {}, {}, {}, {}) } }
        onNodeWithText("No index from this station right now").assertIsDisplayed()
    }

    @Test
    fun favouriteAndBackActions() = runComposeUiTest {
        var back = false
        var fav = false
        setContent { OddechTheme { StationScreen(state, onBack = { back = true }, onToggleFavorite = { fav = true }, onRefresh = {}, onSelectSensor = {}) } }

        onNodeWithContentDescription("Add to your stations").performClick()
        onNodeWithContentDescription("Back").performClick()
        assertEquals(true, fav)
        assertEquals(true, back)
    }
}
