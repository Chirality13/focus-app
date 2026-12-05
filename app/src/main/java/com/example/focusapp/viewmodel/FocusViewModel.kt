package com.example.focusapp.viewmodel

import android.app.Application
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focusapp.data.AppInfo
import com.example.focusapp.data.AppRepository
import com.example.focusapp.data.FocusDataStore
import com.example.focusapp.data.FocusPrefs
import com.example.focusapp.service.FocusForegroundService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PermissionsState(
    val accessibilityEnabled: Boolean = false,
    val overlayEnabled: Boolean = false,
    val usageAccessEnabled: Boolean = false,
    val dndAccessEnabled: Boolean = false,
    val batteryOptIgnored: Boolean = false,
    val notificationsEnabled: Boolean = false
) {
    val canStartSession: Boolean get() = accessibilityEnabled && overlayEnabled
    val allGranted: Boolean get() = accessibilityEnabled && overlayEnabled &&
            usageAccessEnabled && dndAccessEnabled && batteryOptIgnored && notificationsEnabled
}

data class FocusUiState(
    val isFocusActive: Boolean = false,
    val remainingMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val sessionEndTimestamp: Long = 0L,
    val selectedDurationMs: Long = 25 * 60 * 1000L, // 25 min default (Pomodoro)
    val whitelistedApps: Set<String> = emptySet(),
    val installedApps: List<AppInfo> = emptyList(),
    val isInStandByMode: Boolean = false,
    val permissionsState: PermissionsState = PermissionsState(),
    val sessionStartTimestamp: Long = 0L,
    val relapseCount: Int = 0,
    val showRoast: Boolean = false,
    val blockedAppName: String = "",
    val isStintComplete: Boolean = false
)

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = FocusDataStore(application)
    private val appRepo = AppRepository(application)

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    init {
        // Observe persisted focus prefs
        viewModelScope.launch {
            dataStore.focusPrefs.collect { prefs ->
                handlePersistedPrefs(prefs)
            }
        }

        // Load installed apps in background
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val apps = appRepo.getInstalledApps()
            _uiState.update { it.copy(installedApps = apps) }
        }
    }

    private fun handlePersistedPrefs(prefs: FocusPrefs) {
        if (prefs.isFocusActive) {
            val remaining = prefs.sessionEndTimestamp - System.currentTimeMillis()
            if (remaining > 0) {
                _uiState.update {
                    it.copy(
                        isFocusActive = true,
                        sessionEndTimestamp = prefs.sessionEndTimestamp,
                        totalDurationMs = prefs.sessionDurationMs,
                        remainingMs = remaining,
                        whitelistedApps = prefs.whitelistedApps,
                        sessionStartTimestamp = prefs.sessionStartTimestamp,
                        relapseCount = prefs.relapseCount
                    )
                }
                startCountdown(prefs.sessionEndTimestamp)
            } else {
                // Session expired while app was closed
                viewModelScope.launch { dataStore.endFocusSession() }
            }
        } else {
            _uiState.update {
                it.copy(
                    isFocusActive = false,
                    remainingMs = 0L,
                    whitelistedApps = prefs.whitelistedApps
                )
            }
        }
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        val perms = PermissionsState(
            accessibilityEnabled = isAccessibilityServiceEnabled(ctx),
            overlayEnabled = Settings.canDrawOverlays(ctx),
            usageAccessEnabled = isUsageAccessGranted(ctx),
            dndAccessEnabled = isDndAccessGranted(ctx),
            batteryOptIgnored = isBatteryOptimizationIgnored(ctx),
            notificationsEnabled = areNotificationsEnabled(ctx)
        )
        _uiState.update { it.copy(permissionsState = perms) }
    }

    fun setSelectedDuration(ms: Long) {
        _uiState.update { it.copy(selectedDurationMs = ms) }
    }

    fun toggleAppWhitelist(packageName: String) {
        val current = _uiState.value.whitelistedApps.toMutableSet()
        if (current.contains(packageName)) current.remove(packageName)
        else current.add(packageName)
        _uiState.update { it.copy(whitelistedApps = current) }
        viewModelScope.launch {
            dataStore.updateWhitelistedApps(current)
        }
    }

    fun startFocusSession() {
        val duration = _uiState.value.selectedDurationMs
        val whitelist = _uiState.value.whitelistedApps
        viewModelScope.launch {
            dataStore.startFocusSession(duration, whitelist)
        }

        val startTime = System.currentTimeMillis()
        val endTime = startTime + duration
        _uiState.update {
            it.copy(
                isFocusActive = true,
                sessionStartTimestamp = startTime,
                sessionEndTimestamp = endTime,
                totalDurationMs = duration,
                remainingMs = duration,
                isInStandByMode = true,
                relapseCount = 0
            )
        }
        startCountdown(endTime)

        // Start the foreground service
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, FocusForegroundService::class.java).apply {
            action = FocusForegroundService.ACTION_START
            putExtra(FocusForegroundService.EXTRA_END_TIME, endTime)
        }
        ctx.startForegroundService(intent)

        // Enable DND if permission granted
        enableDnd(ctx)
    }

    fun endFocusSession() {
        countdownJob?.cancel()
        countdownJob = null

        val ctx = getApplication<Application>()
        val intent = Intent(ctx, FocusForegroundService::class.java).apply {
            action = FocusForegroundService.ACTION_STOP
        }
        ctx.startService(intent)

        // Disable DND
        disableDnd(ctx)

        _uiState.update {
            it.copy(
                isFocusActive = false,
                remainingMs = 0L,
                isInStandByMode = false,
                showRoast = false
            )
        }

        viewModelScope.launch {
            dataStore.endFocusSession()
        }
    }

    fun setStandByMode(enabled: Boolean) {
        _uiState.update { it.copy(isInStandByMode = enabled) }
    }

    fun triggerRoast(appName: String) {
        _uiState.update { it.copy(showRoast = true, blockedAppName = appName) }
    }

    fun dismissRoast() {
        _uiState.update { it.copy(showRoast = false) }
    }

    private fun startCountdown(endTimestamp: Long) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                val remaining = endTimestamp - System.currentTimeMillis()
                if (remaining <= 0) {
                    _uiState.update { it.copy(remainingMs = 0, isStintComplete = true) }
                    delay(8000L)
                    endFocusSession()
                    break
                }
                _uiState.update { it.copy(remainingMs = remaining) }
                delay(500L)
            }
        }
    }

    // --- Permission checks ---

    private fun isAccessibilityServiceEnabled(ctx: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            ctx.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expectedComponentName = android.content.ComponentName(ctx, com.example.focusapp.service.FocusAccessibilityService::class.java).flattenToString()
        return enabledServices.split(":").any { it.equals(expectedComponentName, ignoreCase = true) }
    }

    private fun isUsageAccessGranted(ctx: Context): Boolean {
        return try {
            val ops = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            @Suppress("DEPRECATION")
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ops.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    ctx.packageName
                )
            } else {
                ops.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    ctx.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (e: Exception) { false }
    }

    private fun isDndAccessGranted(ctx: Context): Boolean {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.isNotificationPolicyAccessGranted
    }

    private fun isBatteryOptimizationIgnored(ctx: Context): Boolean {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(ctx.packageName)
    }

    private fun areNotificationsEnabled(ctx: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.areNotificationsEnabled()
        } else true
    }

    private fun enableDnd(ctx: Context) {
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            }
        } catch (e: Exception) { /* ignore */ }
    }

    private fun disableDnd(ctx: Context) {
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
            }
        } catch (e: Exception) { /* ignore */ }
    }

    // --- Helper ---

    fun formatRemaining(ms: Long): String {
        val totalSecs = (ms / 1000).coerceAtLeast(0)
        val hours = totalSecs / 3600
        val minutes = (totalSecs % 3600) / 60
        val seconds = totalSecs % 60
        return if (hours > 0) {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}
