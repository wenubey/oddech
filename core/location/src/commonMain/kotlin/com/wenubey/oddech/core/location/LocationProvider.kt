package com.wenubey.oddech.core.location

import com.wenubey.oddech.core.model.GeoPoint

/** Approximate device location, used only on the device to sort stations by distance. */
interface LocationProvider {
    /** False where the platform has no location (desktop). The UI hides "near me" then. */
    val isSupported: Boolean

    /** Asks for permission if needed, then returns a coarse fix; null if denied or unavailable. */
    suspend fun currentLocation(): LocationResult
}

sealed interface LocationResult {
    data class Found(val point: GeoPoint) : LocationResult
    data object PermissionDenied : LocationResult
    data object Unavailable : LocationResult
}

/** For platforms without location services. */
object NoLocationProvider : LocationProvider {
    override val isSupported = false
    override suspend fun currentLocation(): LocationResult = LocationResult.Unavailable
}
