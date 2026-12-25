package com.example.miles.tiles

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.miles.data.model.ActivityType
import com.example.miles.engine.TrackingState
import com.example.miles.engine.SmartTrackingEngine
import com.example.miles.engine.TrackingForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Quick Settings tile: starts / pauses / resumes the workout (issue feature:
 * QS tiles). The engine is a process-wide singleton, so the tile toggles the
 * same tracking session the app UI shows.
 */
class WorkoutTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var statsJob: Job? = null

    private val engine by lazy { SmartTrackingEngine.getInstance(applicationContext) }
    private val preferences by lazy { com.example.miles.data.local.MilesPreferences(applicationContext) }

    override fun onStartListening() {
        super.onStartListening()
        // Keep the tile live while it is on screen (state + distance subtitle).
        statsJob = scope.launch {
            engine.liveStats.collect { updateTile(it.state, it.distanceMeters) }
        }
    }

    override fun onStopListening() {
        statsJob?.cancel()
        statsJob = null
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val prefs = preferences.userPreferences.value
        if (!prefs.hasCompletedSetup) {
            openApp()
            return
        }
        if (!hasTrackingPermissions()) {
            openApp()
            return
        }
        when (engine.liveStats.value.state) {
            TrackingState.RECORDING -> engine.pauseTracking()
            TrackingState.PAUSED -> engine.resumeTracking()
            TrackingState.IDLE -> {
                engine.startTracking(prefs.primarySport.primarySportAsActivityType(), source = "Quick Settings tile")
                TrackingForegroundService.start(this)
            }
        }
        updateTile(engine.liveStats.value.state, engine.liveStats.value.distanceMeters)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun hasTrackingPermissions(): Boolean {
        val activityOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        val locationOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return activityOk && locationOk
    }

    private fun openApp() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    private fun updateTile(state: TrackingState, distanceMeters: Double) {
        val tile = qsTile ?: return
        when (state) {
            TrackingState.RECORDING -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "MILES — recording"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = String.format(java.util.Locale.US, "%.2f km — tap to pause", distanceMeters / 1000.0)
                }
            }
            TrackingState.PAUSED -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "MILES — paused"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = String.format(java.util.Locale.US, "%.2f km — tap to resume", distanceMeters / 1000.0)
                }
            }
            TrackingState.IDLE -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "MILES workout"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Tap to start"
                }
            }
        }
        tile.updateTile()
    }
}

/** Maps the user's primary discipline to the tracking activity type. */
fun String.primarySportAsActivityType(): ActivityType = when (uppercase()) {
    "CYCLING" -> ActivityType.CYCLING
    "WALKING" -> ActivityType.WALKING
    else -> ActivityType.RUNNING
}
