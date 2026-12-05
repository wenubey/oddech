package com.wenubey.oddech.core.location

import com.wenubey.oddech.core.model.GeoPoint
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyKilometer
import platform.Foundation.NSError
import platform.darwin.NSObject

/** One-shot, kilometre-accuracy location via CoreLocation ("When In Use" permission). */
class IosLocationProvider : LocationProvider {

    override val isSupported: Boolean = true

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun currentLocation(): LocationResult = withContext(Dispatchers.Main) {
        val manager = CLLocationManager()
        val delegate = Delegate()
        manager.delegate = delegate
        manager.desiredAccuracy = kCLLocationAccuracyKilometer

        if (manager.authorizationStatus == kCLAuthorizationStatusNotDetermined) {
            delegate.authorization = CompletableDeferred()
            manager.requestWhenInUseAuthorization()
            delegate.authorization?.await()
        }
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted -> return@withContext LocationResult.PermissionDenied
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> Unit
            else -> return@withContext LocationResult.Unavailable
        }

        manager.requestLocation()
        val location = withTimeoutOrNull(15_000) { delegate.location.await() }
        manager.delegate = null
        location?.coordinate?.useContents { LocationResult.Found(GeoPoint(latitude, longitude)) } ?: LocationResult.Unavailable
    }

    private class Delegate : NSObject(), CLLocationManagerDelegateProtocol {
        var authorization: CompletableDeferred<Unit>? = null
        val location = CompletableDeferred<CLLocation?>()

        override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
            if (manager.authorizationStatus != kCLAuthorizationStatusNotDetermined) authorization?.complete(Unit)
        }

        override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
            location.complete(didUpdateLocations.lastOrNull() as? CLLocation)
        }

        override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
            location.complete(null)
        }
    }
}
