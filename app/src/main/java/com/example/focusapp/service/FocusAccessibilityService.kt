package com.example.focusapp.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.example.focusapp.data.FocusDataStore
import com.example.focusapp.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class FocusAccessibilityService : AccessibilityService() {

    companion object {
        // Packages that should never be blocked
        val ESSENTIAL_PACKAGES = setOf(
            "com.android.systemui",
            "com.android.launcher",
            "com.android.launcher2",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.android.phone",
            "com.android.dialer",
            "com.google.android.dialer",
            "com.samsung.android.incallui",
            "android",
            "com.android.settings"
        )

        @Volatile
        var instance: FocusAccessibilityService? = null
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var dataStore: FocusDataStore
    private val mainHandler = Handler(Looper.getMainLooper())

    private var isFocusActive = false
    private var sessionEndTimestamp = 0L
    private var whitelistedApps: Set<String> = emptySet()
    private var ownPackageName = ""

    private var lastBlockedPackage: String? = null
    private var lastBlockTime: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        dataStore = FocusDataStore(applicationContext)
        ownPackageName = packageName

        // Set event types dynamically
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
        }

        // Start observing focus state
        scope.launch {
            dataStore.focusPrefs.collect { prefs ->
                isFocusActive = prefs.isFocusActive
                sessionEndTimestamp = prefs.sessionEndTimestamp
                whitelistedApps = prefs.whitelistedApps
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        if (!isFocusActive) return

        // Check if session expired
        if (System.currentTimeMillis() > sessionEndTimestamp && sessionEndTimestamp != 0L) {
            scope.launch {
                dataStore.endFocusSession()
            }
            isFocusActive = false
            return
        }

        // Skip essential and whitelisted apps
        if (packageName == ownPackageName) return
        if (ESSENTIAL_PACKAGES.any { packageName.startsWith(it) }) return
        if (whitelistedApps.contains(packageName)) return

        // Rate-limit blocking same package (avoid spam)
        val now = System.currentTimeMillis()
        if (packageName == lastBlockedPackage && now - lastBlockTime < 2000) return
        lastBlockedPackage = packageName
        lastBlockTime = now

        blockApp(packageName)
    }

    private fun blockApp(blockedPackage: String) {
        // Option 1: Go Home
        performGlobalAction(GLOBAL_ACTION_HOME)

        // Option 2: Bring Focus App back to foreground (overlay)
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("BLOCKED_PACKAGE", blockedPackage)
            putExtra("IS_STANDBY", true)
        }
        applicationContext.startActivity(intent)

        // Show toast on main thread
        mainHandler.post {
            val remaining = sessionEndTimestamp - System.currentTimeMillis()
            val mins = (remaining / 1000 / 60).coerceAtLeast(0)
            val secs = ((remaining / 1000) % 60).coerceAtLeast(0)
            val timeStr = if (remaining >= 3600_000) {
                val hrs = remaining / 3600_000
                "%dh %02dm left".format(hrs, mins)
            } else {
                "%02d:%02d left".format(mins, secs)
            }
            Toast.makeText(
                applicationContext,
                "Focus Mode Active — $timeStr. Stay on track!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        scope.cancel()
    }
}
