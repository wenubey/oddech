package com.wenubey.oddech

import android.Manifest
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.wenubey.oddech.widget.OddechWidget
import kotlinx.coroutines.launch
import com.wenubey.oddech.core.location.LocationPermissionBridge
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val locationPermission: LocationPermissionBridge by inject()

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        locationPermission.onResult(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        locationPermission.attach { permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
        val startStationId = intent.getIntExtra(EXTRA_STATION_ID, -1).takeIf { it >= 0 }
        setContent {
            // The in-app theme can differ from the system's: tint the system bar icons to match it.
            App(startStationId = startStationId, onDarkTheme = { dark ->
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            })
        }
    }

    /** Favourites may have changed while the app was open; redraw the widgets as the user leaves. */
    override fun onStop() {
        super.onStop()
        lifecycleScope.launch { OddechWidget().updateAll(applicationContext) }
    }

    override fun onDestroy() {
        locationPermission.detach()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_STATION_ID = "stationId"
    }
}
