package com.wenubey.oddech.core.data

import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.StationSummary
import com.wenubey.oddech.core.model.ThemeMode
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
    /**
     * Refreshes the index of every station (the map). GIOŚ has no bulk endpoint, so this is one request
     * per station, a few at a time; each still respects the index cache window. [onProgress] receives
     * (done, total) as stations finish.
     */
    suspend fun refreshAllIndexes(force: Boolean = false, onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }): Result<Unit>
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

/** The user's choices, stored on the device. Unknown or missing values fall back to the defaults. */
interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setTheme(theme: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
}
