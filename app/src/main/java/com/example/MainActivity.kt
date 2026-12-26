package com.example

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.example.miles.data.local.MilesDatabase
import com.example.miles.data.local.MilesPreferences
import com.example.miles.data.model.ActivityEntity
import com.example.miles.data.model.ActivityType
import com.example.miles.ui.map.mapLayerToTileSource
import com.example.miles.data.repository.MilesRepository
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import com.example.miles.engine.DeviceHeartRateSensor
import com.example.miles.engine.DeviceManager
import com.example.miles.engine.MediaIntegration
import com.example.miles.engine.MoveReminderManager
import com.example.miles.engine.PedometerManager
import com.example.miles.engine.SmartTrackingEngine
import com.example.BuildConfig
import com.example.miles.engine.TrackingForegroundService
import com.example.miles.health.HealthConnectConnectionState
import com.example.miles.health.HealthConnectAvailability
import com.example.miles.health.HealthConnectManager
import com.example.miles.engine.TrackingState
import com.example.miles.engine.heartRatePermission
import com.example.miles.ui.dashboard.DashboardScreen
import com.example.miles.ui.devices.DevicesScreen
import com.example.miles.ui.history.ActivityDetailScreen
import com.example.miles.ui.journal.JournalScreen
import com.example.miles.ui.routes.RouteBuilderScreen
import com.example.miles.ui.settings.SettingsScreen
import com.example.miles.ui.setup.OnboardingSetupScreen
import com.example.miles.ui.studio.DistanceCalculatorScreen
import com.example.miles.ui.studio.MilesStudioScreen
import com.example.miles.ui.theme.MilesTheme
import com.example.miles.ui.tools.ToolsDiagnosticsScreen
import com.example.miles.ui.training.ProgressiveTrainingScreen
import com.example.miles.ui.workout.WorkoutHudScreen
import com.example.miles.wear.WearCompanionManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class MilesNavigationTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home), TRAINING("Training", Icons.Default.FitnessCenter), JOURNAL("Journal", Icons.AutoMirrored.Filled.List), ROUTES("Routes", Icons.Default.Map), PROFILE("Profile", Icons.Default.Person)
}

enum class MilesSubScreen { NONE, SETUP, ACTIVITY_DETAIL, WORKOUT_HUD, DEVICES, STUDIO, DISTANCE_CALCULATOR, TOOLS }

class MainActivity : ComponentActivity() {
    private lateinit var database: MilesDatabase
    private lateinit var repository: MilesRepository
    private lateinit var preferences: MilesPreferences
    private lateinit var smartEngine: SmartTrackingEngine
    private lateinit var wearCompanion: WearCompanionManager
    private lateinit var deviceManager: DeviceManager
    private lateinit var mediaIntegration: MediaIntegration
    private lateinit var locationTracker: com.example.miles.engine.LocationTracker
    private lateinit var pedometerManager: PedometerManager
    private lateinit var moveReminderManager: MoveReminderManager
    private lateinit var healthConnectManager: HealthConnectManager
    private lateinit var deviceHeartRate: DeviceHeartRateSensor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.miles.engine.CrashJournal.install(this)
        enableEdgeToEdge()
        database = MilesDatabase.getInstance(this)
        repository = MilesRepository(database.activityDao(), database.savedRouteDao(), database.privacyZoneDao(), database.goalDao())
        preferences = MilesPreferences(this)
        smartEngine = SmartTrackingEngine.getInstance(this, repository)
        wearCompanion = WearCompanionManager(this)
        deviceManager = DeviceManager(this)
        mediaIntegration = MediaIntegration(this)
        locationTracker = com.example.miles.engine.LocationTracker(this)
        pedometerManager = PedometerManager(this, preferences)
        moveReminderManager = MoveReminderManager(this, preferences)
        healthConnectManager = HealthConnectManager(this)
        deviceHeartRate = DeviceHeartRateSensor(this)
        moveReminderManager.scheduleNextReminder()
        com.example.miles.widget.MilesWidgetSyncReceiver.schedulePeriodicSync(this)
        com.example.miles.widget.MilesWidgetSyncReceiver.syncWidgetsNow(this)

        setContent {
            val userPrefs by preferences.userPreferences.collectAsState()
            val activities by repository.activities.collectAsState(initial = emptyList())
            val liveStats by smartEngine.liveStats.collectAsState()
            LaunchedEffect(userPrefs) { smartEngine.applyTargetAlertPreferences(userPrefs); smartEngine.applyAudioCoachPreferences(userPrefs) }
            // Update check: opt-in, throttled to 24h, links-only (never installs).
            LaunchedEffect(userPrefs.updateCheckEnabled) {
                if (!userPrefs.updateCheckEnabled) return@LaunchedEffect
                val now = System.currentTimeMillis()
                if (now - preferences.lastUpdateCheckMs() < 24 * 60 * 60 * 1000L) return@LaunchedEffect
                preferences.setLastUpdateCheckMs(now)
                val info = com.example.miles.engine.UpdateChecker.fetchLatestRelease()
                if (info != null && com.example.miles.engine.UpdateChecker.shouldShowUpdate(
                        latestVersionCode = parseVersionCodeFromTag(info.tagName),
                        currentVersionCode = BuildConfig.VERSION_CODE
                    )
                ) {
                    preferences.setPendingUpdateTag(info.tagName)
                }
            }
            val powerManager = remember { getSystemService(Context.POWER_SERVICE) as? PowerManager }
            // Shown once unless the user hasn't granted the exemption yet; "Not Now" is persisted
            // so the dialog doesn't come back on every cold start and rotation.
            var showBatteryOptDialog by remember {
                mutableStateOf(
                    powerManager != null &&
                        !powerManager.isIgnoringBatteryOptimizations(packageName) &&
                        !userPrefs.batteryPromptDeclined
                )
            }

            var healthConnectState by remember { mutableStateOf(HealthConnectConnectionState.UNAVAILABLE) }
            var requestHealthConnectAfterSystem by remember { mutableStateOf(false) }
            val healthConnectPermissionsLauncher = rememberLauncherForActivityResult(
                androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
            ) { grantedPermissions ->
                healthConnectState = if (grantedPermissions.containsAll(healthConnectManager.permissions)) {
                    HealthConnectConnectionState.CONNECTED
                } else {
                    HealthConnectConnectionState.AVAILABLE_NOT_PERMITTED
                }
            }
            val requestHealthConnectPermissions = {
                if (healthConnectManager.availability == HealthConnectAvailability.AVAILABLE) {
                    healthConnectPermissionsLauncher.launch(healthConnectManager.permissions)
                }
            }
            val openHealthConnectSettings: () -> Unit = {
                healthConnectManager.manageDataIntent()?.let { settingsIntent ->
                    runCatching { startActivity(settingsIntent) }
                }
                Unit
            }
            LaunchedEffect(Unit) {
                healthConnectState = healthConnectManager.connectionState()
            }
            val allPermissionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                val activityGranted = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q || permissions[Manifest.permission.ACTIVITY_RECOGNITION] == true
                if (activityGranted) TrackingForegroundService.start(this@MainActivity)
                // The heart-rate sensor registers only once its permission is granted, and the
                // first attempt runs before this dialog has been answered — try again now.
                if (userPrefs.heartRateSensorEnabled) deviceHeartRate.recheckPermission()
                if (locationGranted) {
                    locationTracker.startTracking(intervalMs = userPrefs.sensorRefreshRateMs, gpsEnabled = userPrefs.gpsSensorEnabled) { point ->
                        if (smartEngine.liveStats.value.state == TrackingState.RECORDING) smartEngine.processLocation(point)
                    }
                }
                // Health Connect is optional. Request it after the system permission dialog finishes,
                // never in the same click handler, so two ActivityResultLaunchers are never launched together.
                val shouldRequestHealthConnect = requestHealthConnectAfterSystem || !userPrefs.healthConnectFirstBootHandled
                requestHealthConnectAfterSystem = false
                if (shouldRequestHealthConnect) {
                    when (healthConnectManager.availability) {
                        HealthConnectAvailability.AVAILABLE -> requestHealthConnectPermissions()
                        HealthConnectAvailability.UNAVAILABLE -> Toast.makeText(
                            this@MainActivity,
                            "Health Connect is unavailable. MILES works fully without it.",
                            Toast.LENGTH_LONG
                        ).show()
                        HealthConnectAvailability.PROVIDER_UPDATE_REQUIRED -> Toast.makeText(
                            this@MainActivity,
                            "Health Connect needs an update. MILES works fully without it.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    if (!userPrefs.healthConnectFirstBootHandled) preferences.markHealthConnectFirstBootHandled()
                }
            }
            val requiredPermissions = remember {
                buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION); add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) add(Manifest.permission.ACTIVITY_RECOGNITION)
                    // Body sensors are only asked for when this device actually has a
                    // heart-rate sensor to read, so the permission is never dead weight.
                    // Android 16 wants the granular health permission instead of BODY_SENSORS.
                    if (deviceHeartRate.hasHardware()) add(heartRatePermission())
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) { add(Manifest.permission.BLUETOOTH_SCAN); add(Manifest.permission.BLUETOOTH_CONNECT) }
                    // Android 17 (target SDK 37) blocks local-network access by default, so the
                    // opt-in Wear OS LAN pairing needs ACCESS_LOCAL_NETWORK requested at runtime.
                    // Same NEARBY_DEVICES group as the Bluetooth prompts above.
                    if (android.os.Build.VERSION.SDK_INT >= 37) add(Manifest.permission.ACCESS_LOCAL_NETWORK)
                }.toTypedArray()
            }
            // Real permission flow: fires the actual Android system permission dialog, and the
            // real Health Connect sheet. On first launch the launcher callback requests Health
            // Connect (so HC only appears once); on later manual requests both are launched here.
            val requestSystemHealthPermissions = {
                requestHealthConnectAfterSystem = true
                allPermissionsLauncher.launch(requiredPermissions)
            }
            val permissionPromptVisible = !userPrefs.permissionPromptShown

            LaunchedEffect(Unit) {
                repository.purgePreloadedSeedData()
            }

            LaunchedEffect(userPrefs.hasCompletedSetup, userPrefs.stepSensorHardwareEnabled) {
                val activityGranted = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q || checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (activityGranted && userPrefs.hasCompletedSetup) TrackingForegroundService.start(this@MainActivity)
                if (userPrefs.stepSensorHardwareEnabled) pedometerManager.startTracking() else pedometerManager.stopTracking()
            }

            LaunchedEffect(userPrefs.sensorRefreshRateMs, userPrefs.gpsSensorEnabled) {
                if (locationTracker.hasLocationPermission()) locationTracker.startTracking(userPrefs.sensorRefreshRateMs, userPrefs.gpsSensorEnabled) { point ->
                    if (smartEngine.liveStats.value.state == TrackingState.RECORDING) smartEngine.processLocation(point)
                }
            }

            // Real heart rate: the phone's own optical sensor plus any BLE strap or
            // watch reading, fed into the workout when one is actually streaming.
            LaunchedEffect(userPrefs.heartRateSensorEnabled) {
                if (userPrefs.heartRateSensorEnabled) deviceHeartRate.start() else deviceHeartRate.stop()
            }
            // What the heart-rate sensor situation is, so the HUD can tell "this phone
            // has no sensor" apart from "permission still missing".
            LaunchedEffect(Unit) {
                combine(
                    deviceHeartRate.supported,
                    deviceHeartRate.permissionGranted,
                    preferences.userPreferences
                ) { supported, granted, prefs ->
                    Triple(supported, granted, prefs.heartRateSensorEnabled)
                }.collect { (supported, granted, enabled) ->
                    smartEngine.setHeartRateSensorState(
                        watching = enabled && supported,
                        permissionGranted = granted
                    )
                }
            }
            LaunchedEffect(Unit) {
                launch {
                    deviceHeartRate.readingBpm.collect { bpm -> if (bpm != null) smartEngine.recordHeartRate(bpm) }
                }
                launch {
                    deviceManager.heartRateBpm.collect { bpm -> if (bpm != null) smartEngine.recordHeartRate(bpm) }
                }
            }

            MilesTheme(themeOption = userPrefs.theme, liquidGlassEnabled = userPrefs.liquidGlassEnabled, accessibility = userPrefs.accessibility) {
                var currentTab by remember { mutableStateOf(MilesNavigationTab.HOME) }
                var tabBackStack by remember { mutableStateOf(listOf(MilesNavigationTab.HOME)) }
                var subScreen by remember { mutableStateOf(MilesSubScreen.NONE) }
                var selectedActivity by remember { mutableStateOf<ActivityEntity?>(null) }
                var lastBackPressTime by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
                val mainScope = rememberCoroutineScope()

                LaunchedEffect(intent) {
                    val quickSport = intent?.getStringExtra(com.example.miles.widget.MilesQuickWorkoutWidgetProvider.EXTRA_START_SPORT)
                    if (!quickSport.isNullOrBlank()) {
                        val sportType = ActivityType.fromString(quickSport)
                        smartEngine.counterIntervalMs = userPrefs.counterIntervalMs
                        smartEngine.telemetryIntervalMs = userPrefs.telemetryIntervalMs
                        smartEngine.startTracking(sportType)
                        subScreen = MilesSubScreen.WORKOUT_HUD
                        intent.removeExtra(com.example.miles.widget.MilesQuickWorkoutWidgetProvider.EXTRA_START_SPORT)
                    }
                }

                BackHandler(enabled = true) {
                    when {
                        subScreen == MilesSubScreen.DISTANCE_CALCULATOR -> subScreen = MilesSubScreen.STUDIO
                        subScreen == MilesSubScreen.ACTIVITY_DETAIL -> subScreen = MilesSubScreen.NONE
                        subScreen == MilesSubScreen.STUDIO -> subScreen = MilesSubScreen.NONE
                        subScreen == MilesSubScreen.DEVICES -> subScreen = MilesSubScreen.NONE
                        subScreen == MilesSubScreen.WORKOUT_HUD -> { subScreen = MilesSubScreen.NONE; Toast.makeText(this@MainActivity, "Workout running in background. Tap card on Home to resume.", Toast.LENGTH_SHORT).show() }
                        subScreen == MilesSubScreen.SETUP -> if (userPrefs.hasCompletedSetup) subScreen = MilesSubScreen.NONE
                        tabBackStack.size > 1 -> { val popped = tabBackStack.dropLast(1); tabBackStack = popped; currentTab = popped.last() }
                        currentTab != MilesNavigationTab.HOME -> { currentTab = MilesNavigationTab.HOME; tabBackStack = listOf(MilesNavigationTab.HOME) }
                        else -> { val now = System.currentTimeMillis(); if (now - lastBackPressTime < 2000L) moveTaskToBack(true) else { lastBackPressTime = now; Toast.makeText(this@MainActivity, "Swipe back again to exit MILES", Toast.LENGTH_SHORT).show() } }
                    }
                }

                if (showBatteryOptDialog && !permissionPromptVisible) {
                    AlertDialog(
                        onDismissRequest = { showBatteryOptDialog = false },
                        icon = { Icon(Icons.Default.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        title = { Text("Unrestricted Background Battery", style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) },
                        text = { Text("MILES uses background tracking for real steps and active GPS routes. Android may stop tracking if battery restrictions remain enabled.", style = MaterialTheme.typography.bodyMedium) },
                        confirmButton = { Button(onClick = { showBatteryOptDialog = false; runCatching { startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply { data = Uri.parse("package:$packageName") }) }.onFailure { runCatching { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } } }) { Text("Allow Exemption") } },
                        dismissButton = { TextButton(onClick = { showBatteryOptDialog = false; preferences.markBatteryPromptDeclined() }) { Text("Not Now") } }
                    )
                }

                if (permissionPromptVisible) {
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("MILES needs your health data", style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) },
                        text = { Text("MILES reads your phone's real sensors: location for GPS routes, activity recognition for steps, body sensors for heart rate, and — only if Health Connect is available — your step count and exercise sessions, which stay on this device. Android will show you each permission — you can grant or deny any of them, and change them later in MILES privacy settings.", style = MaterialTheme.typography.bodyMedium) },
                        confirmButton = {
                            Button(onClick = {
                                preferences.markPermissionPromptShown()
                                requestSystemHealthPermissions()
                            }) { Text("Continue") }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                preferences.markPermissionPromptShown()
                                preferences.markHealthConnectFirstBootHandled()
                            }) { Text("Maybe Later") }
                        }
                    )
                } else if (!userPrefs.hasCompletedSetup || subScreen == MilesSubScreen.SETUP) {
                    OnboardingSetupScreen(preferences = preferences, onSetupComplete = { subScreen = MilesSubScreen.NONE })
                } else {
                    val configuration = LocalConfiguration.current
                    val isExpanded = configuration.screenWidthDp >= 600
                    val isWorkoutActive = liveStats.state != TrackingState.IDLE
                    Scaffold(modifier = Modifier.fillMaxSize(), bottomBar = {
                        if (!isExpanded && subScreen == MilesSubScreen.NONE) NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                            MilesNavigationTab.entries.forEach { tab -> NavigationBarItem(selected = currentTab == tab, onClick = { if (currentTab != tab) { tabBackStack = tabBackStack + tab; currentTab = tab }; subScreen = MilesSubScreen.NONE }, icon = { if (tab == MilesNavigationTab.HOME && isWorkoutActive) BadgedBox(badge = { Badge() }) { Icon(tab.icon, contentDescription = tab.label) } else Icon(tab.icon, contentDescription = tab.label) }, label = { Text(tab.label) }) }
                        }
                    }) { innerPadding ->
                        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (isExpanded && subScreen == MilesSubScreen.NONE) NavigationRail(modifier = Modifier.fillMaxHeight(), containerColor = MaterialTheme.colorScheme.surface) {
                                MilesNavigationTab.entries.forEach { tab -> NavigationRailItem(selected = currentTab == tab, onClick = { if (currentTab != tab) { tabBackStack = tabBackStack + tab; currentTab = tab }; subScreen = MilesSubScreen.NONE }, icon = { Icon(tab.icon, contentDescription = tab.label) }, label = { Text(tab.label) }) }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                when (subScreen) {
                                    MilesSubScreen.WORKOUT_HUD -> WorkoutHudScreen(smartEngine = smartEngine, onFinishWorkout = { saved -> selectedActivity = saved; subScreen = MilesSubScreen.ACTIVITY_DETAIL }, onDiscardWorkout = { subScreen = MilesSubScreen.NONE }, onBack = { subScreen = MilesSubScreen.NONE }, initialTileSource = mapLayerToTileSource(userPrefs.defaultMapLayer), mapAutoFollow = userPrefs.mapAutoFollow, mapKeepScreenOn = userPrefs.mapKeepScreenOn, polylineColorMode = userPrefs.mapPolylineColorMode, headingRotationMode = userPrefs.mapHeadingRotationMode, paceAlertEnabled = userPrefs.paceAlertEnabled, onPaceAlertEnabledChange = { enabled -> preferences.updatePreferences { it.copy(paceAlertEnabled = enabled) } })
                                    MilesSubScreen.ACTIVITY_DETAIL -> selectedActivity?.let { act -> ActivityDetailScreen(activity = act, repository = repository, unit = userPrefs.unit, initialTileSource = mapLayerToTileSource(userPrefs.defaultMapLayer), polylineColorMode = userPrefs.mapPolylineColorMode, onBack = { subScreen = MilesSubScreen.NONE }, onSetAsGhostReference = { ghost -> smartEngine.setGhostModeActivity(ghost) }, onDeleted = { subScreen = MilesSubScreen.NONE }) } ?: run { subScreen = MilesSubScreen.NONE }
                                    MilesSubScreen.DEVICES -> DevicesScreen(deviceManager = deviceManager, wearCompanion = wearCompanion, preferences = preferences, moveReminderManager = moveReminderManager)
                                    MilesSubScreen.STUDIO -> MilesStudioScreen(repository = repository, smartEngine = smartEngine, wearCompanion = wearCompanion, preferences = preferences, onBack = { subScreen = MilesSubScreen.NONE }, onOpenDistanceCalculator = { subScreen = MilesSubScreen.DISTANCE_CALCULATOR })
                                    MilesSubScreen.DISTANCE_CALCULATOR -> DistanceCalculatorScreen(onBack = { subScreen = MilesSubScreen.STUDIO })
                                    MilesSubScreen.TOOLS -> ToolsDiagnosticsScreen(onBack = { subScreen = MilesSubScreen.NONE })
                                    MilesSubScreen.SETUP -> Unit
                                    MilesSubScreen.NONE -> when (currentTab) {
                                        MilesNavigationTab.HOME -> DashboardScreen(
                                            smartEngine = smartEngine,
                                            mediaIntegration = mediaIntegration,
                                            deviceManager = deviceManager,
                                            activities = activities,
                                            userPreferences = userPrefs,
                                            preferences = preferences,
                                            pedometerManager = pedometerManager,
                                            wearCompanion = wearCompanion,
                                            onStartActivity = { type ->
                                                smartEngine.counterIntervalMs = userPrefs.counterIntervalMs
                                                smartEngine.telemetryIntervalMs = userPrefs.telemetryIntervalMs
                                                smartEngine.startTracking(type)
                                                subScreen = MilesSubScreen.WORKOUT_HUD
                                            },
                                            onNavigateToHud = { subScreen = MilesSubScreen.WORKOUT_HUD },
                                            onSelectActivity = { act ->
                                                selectedActivity = act
                                                subScreen = MilesSubScreen.ACTIVITY_DETAIL
                                            },
                                            onOpenStudio = { subScreen = MilesSubScreen.STUDIO },
                                            onOpenTools = { subScreen = MilesSubScreen.TOOLS },
                                            onOpenPermissionsPrompt = requestSystemHealthPermissions,
                                            onOpenRoutes = { currentTab = MilesNavigationTab.ROUTES },
                                            onOpenStats = { currentTab = MilesNavigationTab.JOURNAL }
                                        )
                                        MilesNavigationTab.JOURNAL -> JournalScreen(
                                            activities = activities,
                                            repository = repository,
                                            preferences = preferences,
                                            unit = userPrefs.unit,
                                            onSelectActivity = { act -> selectedActivity = act; subScreen = MilesSubScreen.ACTIVITY_DETAIL },
                                            onToggleFavorite = { act -> mainScope.launch { repository.toggleActivityFavorite(act.id) } }
                                        )
                                        MilesNavigationTab.TRAINING -> ProgressiveTrainingScreen(preferences = preferences, onStartWorkout = { title, intervals, type -> smartEngine.counterIntervalMs = userPrefs.counterIntervalMs; smartEngine.telemetryIntervalMs = userPrefs.telemetryIntervalMs; smartEngine.startIntervalWorkout(title, intervals, type); subScreen = MilesSubScreen.WORKOUT_HUD })
                                        MilesNavigationTab.ROUTES -> RouteBuilderScreen(repository = repository, liveStats = liveStats, defaultTileSource = mapLayerToTileSource(userPrefs.defaultMapLayer), polylineColorMode = userPrefs.mapPolylineColorMode, headingRotationMode = userPrefs.mapHeadingRotationMode, onStartNavigation = { route -> smartEngine.setNavigationRoute(route); if (smartEngine.liveStats.value.state != TrackingState.RECORDING) smartEngine.startTracking(ActivityType.RUNNING); subScreen = MilesSubScreen.WORKOUT_HUD })
                                        MilesNavigationTab.PROFILE -> SettingsScreen(
                                            preferences = preferences,
                                            repository = repository,
                                            onOpenStudio = { subScreen = MilesSubScreen.STUDIO },
                                            onOpenDevices = { subScreen = MilesSubScreen.DEVICES },
                                            onRerunSetup = { subScreen = MilesSubScreen.SETUP },
                                            onOpenPermissionsPrompt = requestSystemHealthPermissions,
                                            onOpenTools = { subScreen = MilesSubScreen.TOOLS },
                                            healthConnectState = healthConnectState,
                                            onRequestHealthConnectPermissions = requestHealthConnectPermissions,
                                            onOpenHealthConnectSettings = openHealthConnectSettings,
                                            canOpenHealthConnectSettings = healthConnectManager.manageDataIntent() != null
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::pedometerManager.isInitialized) pedometerManager.stopTracking()
        if (::locationTracker.isInitialized) locationTracker.stopTracking()
        if (::deviceHeartRate.isInitialized) deviceHeartRate.stop()
    }
    private fun parseVersionCodeFromTag(tag: String): Int =
        tag.removePrefix("v").split('.').firstOrNull()?.toIntOrNull() ?: 0
}
