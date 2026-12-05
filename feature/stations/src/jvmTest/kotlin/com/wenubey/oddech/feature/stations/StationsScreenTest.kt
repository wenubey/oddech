package com.wenubey.oddech.feature.stations

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.wenubey.oddech.core.designsystem.OddechTheme
import com.wenubey.oddech.core.model.AirQualityLevel
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class StationsScreenTest {

    private val warsaw = StationRowUi(3, "Warszawa, Marszałkowska", "Warszawa", "Mazowieckie", isFavorite = true, level = AirQualityLevel.MODERATE, distanceKm = null)
    private val krakow = StationRowUi(2, "Kraków, Bujaka", "Kraków", "Małopolskie", isFavorite = false, level = null, distanceKm = null)
    private val loaded = StationsUiState(favorites = listOf(warsaw), results = listOf(krakow, warsaw), totalStations = 2)

    @Test
    fun favouritesShowTheirLevelAndTheListCanBeSearched() = runComposeUiTest {
        var query = ""
        setContent {
            OddechTheme {
                StationsScreen(loaded, onQueryChange = { query = it }, onToggleFavorite = { _, _ -> }, onRefresh = {}, onNearMe = {}, onOpenStation = {})
            }
        }

        onNodeWithTag("Favorite-3").assertIsDisplayed()
        onNodeWithText("Moderate").assertIsDisplayed()
        onNodeWithText("All stations (2)").assertIsDisplayed()
        onNodeWithTag("SearchField").performTextInput("krak")
        assertEquals("krak", query)
    }

    @Test
    fun heartsAreLabelledAndToggle() = runComposeUiTest {
        var toggled: Pair<Int, Boolean>? = null
        setContent {
            OddechTheme {
                StationsScreen(loaded, onQueryChange = {}, onToggleFavorite = { id, fav -> toggled = id to fav }, onRefresh = {}, onNearMe = {}, onOpenStation = {})
            }
        }

        onNodeWithContentDescription("Add Kraków, Bujaka to your stations").performClick()
        assertEquals(2 to true, toggled)
    }

    @Test
    fun openingAStation() = runComposeUiTest {
        var opened: Int? = null
        setContent {
            OddechTheme {
                StationsScreen(loaded, onQueryChange = {}, onToggleFavorite = { _, _ -> }, onRefresh = {}, onNearMe = {}, onOpenStation = { opened = it })
            }
        }

        onNodeWithTag("Station-2").performClick()
        assertEquals(2, opened)
    }

    @Test
    fun firstLoadFailureExplainsWhatHappened() = runComposeUiTest {
        setContent {
            OddechTheme {
                StationsScreen(StationsUiState(showOffline = true), {}, { _, _ -> }, {}, {}, {})
            }
        }
        onNodeWithText("Couldn't download the station list. Check your connection.").assertIsDisplayed()
    }

    @Test
    fun nearMeButtonAppearsWhenLocationIsSupported() = runComposeUiTest {
        var asked = false
        setContent {
            OddechTheme {
                StationsScreen(loaded.copy(location = LocationStatus.Idle), {}, { _, _ -> }, {}, onNearMe = { asked = true }, onOpenStation = {})
            }
        }
        onNodeWithTag("NearMe").performClick()
        assertEquals(true, asked)
    }
}
