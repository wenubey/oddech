package com.wenubey.oddech.core.data

import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/** How long each kind of data stays fresh before a refresh goes to the network again. */
internal object CachePolicy {
    val stations: Duration = 1.days
    val sensors: Duration = 7.days
    val index: Duration = 30.minutes
    val measurements: Duration = 30.minutes
    /** Readings older than this are deleted. */
    val measurementRetention: Duration = 7.days
}

internal object SyncKeys {
    const val STATIONS = "stations"
    fun index(stationId: Int) = "index:$stationId"
    fun sensors(stationId: Int) = "sensors:$stationId"
    fun measurements(sensorId: Int) = "measurements:$sensorId"
}

/** Like runCatching, but never swallows coroutine cancellation. */
internal suspend fun <T> suspendRunCatching(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}
