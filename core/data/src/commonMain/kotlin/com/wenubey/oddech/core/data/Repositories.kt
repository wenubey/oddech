package com.wenubey.oddech.core.data

import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.StationSummary
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * Stations, favourites and their latest index. Reads always come from the local cache;
 * `refresh…` calls update the cache from GIOŚ when it is stale (or when forced) and report
 * failures without clearing what is already cached, so the app keeps working offline.
 */
interface StationRepository {
    fun observeStations(): Flow<List<StationSummary>>
    fun observeStation(stationId: Int): Flow<StationSummary?>
    suspend fun refreshStations(force: Boolean = false): Result<Unit>
    suspend fun setFavorite(stationId: Int, favorite: Boolean)
    /** Refreshes the index of every favourite station (used by the list and the widget). */
    suspend fun refreshFavoriteIndexes(force: Boolean = false): Result<Unit>
}

interface AirQualityRepository {
    fun observeIndex(stationId: Int): Flow<AirQualityIndex?>
    suspend fun refreshIndex(stationId: Int, force: Boolean = false): Result<Unit>
    fun observeSensors(stationId: Int): Flow<List<Sensor>>
    suspend fun refreshSensors(stationId: Int, force: Boolean = false): Result<Unit>
    /** Readings since [since], oldest first. */
    fun observeMeasurements(sensorId: Int, since: Instant): Flow<List<Measurement>>
    suspend fun refreshMeasurements(sensorId: Int, force: Boolean = false): Result<Unit>
}
