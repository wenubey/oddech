package com.wenubey.oddech.core.location

import kotlinx.coroutines.CompletableDeferred

/**
 * Lets non-UI code ask for the location permission. The Activity registers a launcher
 * (ActivityResultContracts.RequestPermission) and forwards its result here.
 */
class LocationPermissionBridge {
    private var launch: (() -> Unit)? = null
    private var pending: CompletableDeferred<Boolean>? = null

    /** Called by the Activity in onCreate with a function that launches the permission request. */
    fun attach(launchRequest: () -> Unit) { launch = launchRequest }

    fun detach() {
        launch = null
        pending?.complete(false)
        pending = null
    }

    /** Called by the Activity with the user's answer. */
    fun onResult(granted: Boolean) {
        pending?.complete(granted)
        pending = null
    }

    suspend fun request(): Boolean {
        val start = launch ?: return false
        val answer = CompletableDeferred<Boolean>().also { pending = it }
        start()
        return answer.await()
    }
}
