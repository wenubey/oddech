package com.wenubey.oddech.core.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.wenubey.oddech.core.database.OddechDatabase
import com.wenubey.oddech.core.database.OddechQueries
import com.wenubey.oddech.core.model.AirQualityIndex
import com.wenubey.oddech.core.model.AirQualityLevel
import com.wenubey.oddech.core.model.GeoPoint
import com.wenubey.oddech.core.model.Measurement
import com.wenubey.oddech.core.model.Pollutant
import com.wenubey.oddech.core.model.Sensor
import com.wenubey.oddech.core.model.Station
import com.wenubey.oddech.core.model.StationSummary
import com.wenubey.oddech.core.network.GiosApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import com.wenubey.oddech.core.database.Air_index as IndexRow
import com.wenubey.oddech.core.database.Pollutant_index as PollutantRow
import com.wenubey.oddech.core.database.Station as StationRow

internal class OfflineFirstStationRepository(
    database: OddechDatabase,
    private val api: GiosApi,
    private val airQuality: AirQualityRepository,
    private val clock: Clock,
    private val io: CoroutineDispatcher,
) : StationRepository {

    private val queries = database.oddechQueries

    override fun observeStations(): Flow<List<StationSummary>> = combine(
        queries.selectStations().asFlow().mapToList(io),
        queries.selectFavoriteIds().asFlow().mapToList(io),
        queries.selectAllIndexes().asFlow().mapToList(io),
        queries.selectAllPollutantIndexes().asFlow().mapToList(io),
    ) { stations, favorites, indexes, pollutants ->
        val favoriteSet = favorites.map { it.toInt() }.toSet()
        val indexByStation = indexes.associateBy { it.station_id.toInt() }
        val pollutantsByStation = pollutants.groupBy { it.station_id.toInt() }
        stations.map { row ->
            val id = row.id.toInt()
            StationSummary(
                station = row.toModel(),
                isFavorite = id in favoriteSet,
                index = indexByStation[id]?.toModel(pollutantsByStation[id].orEmpty()),
            )
        }
    }

    override fun observeStation(stationId: Int): Flow<StationSummary?> =
        observeStations().map { all -> all.firstOrNull { it.station.id == stationId } }

    override suspend fun refreshStations(force: Boolean): Result<Unit> = suspendRunCatching {
        if (!force && queries.isFresh(SyncKeys.STATIONS, CachePolicy.stations, clock, io)) return@suspendRunCatching
        val stations = api.stations()
        if (stations.isEmpty()) return@suspendRunCatching // never wipe the cache with an empty answer
        withContext(io) {
            queries.transaction {
                stations.forEach { s ->
                    queries.upsertStation(
                        s.id.toLong(), s.code, s.name, s.city, s.commune, s.district, s.voivodeship, s.street,
                        s.location.latitude, s.location.longitude,
                    )
                }
                queries.deleteStationsNotIn(stations.map { it.id.toLong() })
                queries.upsertSyncedAt(SyncKeys.STATIONS, clock.now().toEpochMilliseconds())
            }
        }
    }

    override suspend fun setFavorite(stationId: Int, favorite: Boolean) {
        withContext(io) {
            if (favorite) {
                queries.insertFavorite(stationId.toLong(), clock.now().toEpochMilliseconds())
            } else {
                queries.deleteFavorite(stationId.toLong())
            }
        }
    }

    override suspend fun refreshFavoriteIndexes(force: Boolean): Result<Unit> = suspendRunCatching {
        val favorites = withContext(io) { queries.selectFavoriteIds().executeAsList() }
        // Refresh each favourite; report the first failure but still try the others.
        favorites.map { airQuality.refreshIndex(it.toInt(), force) }
            .firstOrNull { it.isFailure }?.getOrThrow()
    }

    override suspend fun refreshAllIndexes(force: Boolean, onProgress: (done: Int, total: Int) -> Unit): Result<Unit> =
        suspendRunCatching {
            val ids = withContext(io) { queries.selectStationIds().executeAsList() }
            val permits = Semaphore(MAX_PARALLEL_INDEX_REQUESTS)
            val progress = Mutex()
            var done = 0
            onProgress(0, ids.size)
            val results = coroutineScope {
                ids.map { id ->
                    async {
                        permits.withPermit { airQuality.refreshIndex(id.toInt(), force) }
                            .also { progress.withLock { onProgress(++done, ids.size) } }
                    }
                }.awaitAll()
            }
            // Partial data is still useful on the map; report a failure only when nothing came back.
            if (results.isNotEmpty() && results.all { it.isFailure }) results.first().getOrThrow()
        }

    private companion object {
        /** Keeps the burst polite towards GIOŚ while finishing 280+ stations in a few seconds. */
        const val MAX_PARALLEL_INDEX_REQUESTS = 6
    }
}

internal class OfflineFirstAirQualityRepository(
    database: OddechDatabase,
    private val api: GiosApi,
    private val clock: Clock,
    private val io: CoroutineDispatcher,
) : AirQualityRepository {

    private val queries = database.oddechQueries

    override fun observeIndex(stationId: Int): Flow<AirQualityIndex?> = combine(
        queries.selectIndex(stationId.toLong()).asFlow().mapToOneOrNull(io),
        queries.selectPollutantIndexes(stationId.toLong()).asFlow().mapToList(io),
    ) { index, pollutants -> index?.toModel(pollutants) }

    override suspend fun refreshIndex(stationId: Int, force: Boolean): Result<Unit> = suspendRunCatching {
        val key = SyncKeys.index(stationId)
        if (!force && queries.isFresh(key, CachePolicy.index, clock, io)) return@suspendRunCatching
        val now = clock.now()
        val index = api.airQualityIndex(stationId)
            ?: AirQualityIndex(stationId, AirQualityLevel.NO_DATA, now, emptyMap(), null)
        withContext(io) {
            queries.transaction {
                queries.upsertIndex(
                    stationId.toLong(), index.overall.value.toLong(), index.calculatedAt.toEpochMilliseconds(),
                    index.criticalPollutant, now.toEpochMilliseconds(),
                )
                queries.deletePollutantIndexes(stationId.toLong())
                index.pollutants.forEach { (pollutant, level) ->
                    queries.insertPollutantIndex(stationId.toLong(), pollutant.code, level.value.toLong())
                }
                queries.upsertSyncedAt(key, now.toEpochMilliseconds())
            }
        }
    }

    override fun observeSensors(stationId: Int): Flow<List<Sensor>> =
        queries.selectSensors(stationId.toLong()).asFlow().mapToList(io).map { rows ->
            rows.map { Sensor(it.id.toInt(), it.station_id.toInt(), it.pollutant_code, it.pollutant_name) }
        }

    override suspend fun refreshSensors(stationId: Int, force: Boolean): Result<Unit> = suspendRunCatching {
        val key = SyncKeys.sensors(stationId)
        if (!force && queries.isFresh(key, CachePolicy.sensors, clock, io)) return@suspendRunCatching
        val sensors = api.sensors(stationId)
        withContext(io) {
            queries.transaction {
                queries.deleteSensors(stationId.toLong())
                sensors.forEach { queries.insertSensor(it.id.toLong(), it.stationId.toLong(), it.code, it.name) }
                queries.upsertSyncedAt(key, clock.now().toEpochMilliseconds())
            }
        }
    }

    override fun observeMeasurements(sensorId: Int, since: Instant): Flow<List<Measurement>> =
        queries.selectMeasurements(sensorId.toLong(), since.toEpochMilliseconds()).asFlow().mapToList(io).map { rows ->
            rows.map { Measurement(Instant.fromEpochMilliseconds(it.measured_at), it.value_) }
        }

    override suspend fun refreshMeasurements(sensorId: Int, force: Boolean): Result<Unit> = suspendRunCatching {
        val key = SyncKeys.measurements(sensorId)
        if (!force && queries.isFresh(key, CachePolicy.measurements, clock, io)) return@suspendRunCatching
        val readings = api.measurements(sensorId)
        val now = clock.now()
        withContext(io) {
            queries.transaction {
                readings.forEach { queries.insertMeasurement(sensorId.toLong(), it.measuredAt.toEpochMilliseconds(), it.value) }
                queries.deleteMeasurementsBefore((now - CachePolicy.measurementRetention).toEpochMilliseconds())
                queries.upsertSyncedAt(key, now.toEpochMilliseconds())
            }
        }
    }
}

private suspend fun OddechQueries.isFresh(key: String, maxAge: Duration, clock: Clock, io: CoroutineDispatcher): Boolean {
    val syncedAt = withContext(io) { selectSyncedAt(key).executeAsOneOrNull() } ?: return false
    return clock.now() - Instant.fromEpochMilliseconds(syncedAt) < maxAge
}

private fun StationRow.toModel() = Station(
    id = id.toInt(),
    code = code,
    name = name,
    city = city,
    commune = commune,
    district = district,
    voivodeship = voivodeship,
    street = street,
    location = GeoPoint(latitude, longitude),
)

private fun IndexRow.toModel(pollutants: List<PollutantRow>) = AirQualityIndex(
    stationId = station_id.toInt(),
    overall = AirQualityLevel.fromValue(level.toInt()),
    calculatedAt = Instant.fromEpochMilliseconds(calculated_at),
    pollutants = pollutants.mapNotNull { row ->
        Pollutant.fromCode(row.pollutant)?.let { it to AirQualityLevel.fromValue(row.level.toInt()) }
    }.toMap(),
    criticalPollutant = critical_pollutant,
)
