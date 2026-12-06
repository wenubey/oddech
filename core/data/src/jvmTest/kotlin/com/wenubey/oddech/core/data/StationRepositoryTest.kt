package com.wenubey.oddech.core.data

import app.cash.turbine.test
import com.wenubey.oddech.core.model.AirQualityLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class StationRepositoryTest {
    private val api = FakeGiosApi()
    private val clock = TestClock()
    private val db = inMemoryDatabase()
    private val airQuality = OfflineFirstAirQualityRepository(db, api, clock, Dispatchers.Unconfined)
    private val repo = OfflineFirstStationRepository(db, api, airQuality, clock, Dispatchers.Unconfined)

    @Test
    fun refreshStoresStationsSortedByCity() = runTest {
        assertTrue(repo.refreshStations().isSuccess)

        assertEquals(listOf("Kraków", "Warszawa"), repo.observeStations().first().map { it.station.city })
    }

    @Test
    fun stationsAreOnlyRefetchedOnceADayUnlessForced() = runTest {
        repo.refreshStations()
        repo.refreshStations()
        clock.advance(23.hours)
        repo.refreshStations()
        assertEquals(1, api.calls.count { it == "stations" })

        repo.refreshStations(force = true)
        clock.advance(25.hours)
        repo.refreshStations()
        assertEquals(3, api.calls.count { it == "stations" })
    }

    @Test
    fun stationsThatDisappearFromGiosAreRemoved() = runTest {
        repo.refreshStations()
        api.stations = listOf(station(2, city = "Kraków"), station(3, city = "Gdańsk"))

        repo.refreshStations(force = true)

        assertEquals(listOf(3, 2), repo.observeStations().first().map { it.station.id })
    }

    @Test
    fun aFailedRefreshKeepsTheCacheAndReportsTheError() = runTest {
        repo.refreshStations()
        api.failWith = IllegalStateException("offline")

        val result = repo.refreshStations(force = true)

        assertTrue(result.isFailure)
        assertEquals(2, repo.observeStations().first().size)
    }

    @Test
    fun anEmptyAnswerNeverWipesTheCache() = runTest {
        repo.refreshStations()
        api.stations = emptyList()

        repo.refreshStations(force = true)

        assertEquals(2, repo.observeStations().first().size)
    }

    @Test
    fun favouritesAndTheirIndexesShowUpInTheList() = runTest {
        repo.refreshStations()
        api.indexes[1] = index(1, AirQualityLevel.MODERATE)

        repo.observeStations().test {
            assertTrue(awaitItem().none { it.isFavorite })
            repo.setFavorite(1, true)
            assertTrue(awaitItem().single { it.station.id == 1 }.isFavorite)

            assertTrue(repo.refreshFavoriteIndexes().isSuccess)
            var latest = awaitItem()
            while (latest.single { it.station.id == 1 }.index?.overall != AirQualityLevel.MODERATE) latest = awaitItem()
            assertEquals(listOf("index:1"), api.calls.filter { it.startsWith("index") }) // only the favourite
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun removingAFavourite() = runTest {
        repo.refreshStations()
        repo.setFavorite(2, true)
        repo.setFavorite(2, false)

        assertFalse(repo.observeStation(2).first()!!.isFavorite)
    }

    @Test
    fun favouriteIndexesRespectTheCacheWindow() = runTest {
        repo.refreshStations()
        repo.setFavorite(1, true)
        repo.refreshFavoriteIndexes()
        clock.advance(10.minutes)
        repo.refreshFavoriteIndexes()
        assertEquals(1, api.calls.count { it == "index:1" })

        clock.advance(25.minutes)
        repo.refreshFavoriteIndexes()
        assertEquals(2, api.calls.count { it == "index:1" })
    }

    @Test
    fun allIndexesAreFetchedWithProgress() = runTest {
        repo.refreshStations()
        api.indexes[1] = index(1, AirQualityLevel.BAD)
        api.indexes[2] = index(2, AirQualityLevel.GOOD)
        val progress = mutableListOf<Pair<Int, Int>>()

        assertTrue(repo.refreshAllIndexes { done, total -> progress += done to total }.isSuccess)

        assertEquals(listOf(0 to 2, 1 to 2, 2 to 2), progress)
        val levels = repo.observeStations().first().associate { it.station.id to it.index?.overall }
        assertEquals(mapOf(1 to AirQualityLevel.BAD, 2 to AirQualityLevel.GOOD), levels)
    }

    @Test
    fun allIndexesReportFailureOnlyWhenNothingCameBack() = runTest {
        repo.refreshStations()
        api.failWith = IllegalStateException("offline")

        assertTrue(repo.refreshAllIndexes().isFailure)
    }
}
