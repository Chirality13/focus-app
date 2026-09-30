package com.example.focusapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.focusapp.data.FocusDataStore
import com.example.focusapp.service.FocusForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            val dataStore = FocusDataStore(context)
            val prefs = dataStore.focusPrefs.first()

            if (prefs.isFocusActive) {
                val remaining = prefs.sessionEndTimestamp - System.currentTimeMillis()
                if (remaining > 0) {
                    // Resume the foreground service
                    val serviceIntent = Intent(context, FocusForegroundService::class.java).apply {
                        action = FocusForegroundService.ACTION_START
                        putExtra(FocusForegroundService.EXTRA_END_TIME, prefs.sessionEndTimestamp)
                    }
                    context.startForegroundService(serviceIntent)
                } else {
                    // Session expired during reboot
                    dataStore.endFocusSession()
                }
            }
        }
    }
}
