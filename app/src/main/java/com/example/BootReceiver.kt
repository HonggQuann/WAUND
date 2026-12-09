package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.settings.ClockSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Optionally launches Lunar Clock after device startup when enabled by the user.
 * Note: Android 10+ restricts background Activity starts without explicit OEM autostart
 * authorization, so startup failures are caught safely without crashing.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val shouldLaunch = ClockSettingsRepository(appContext).isLaunchOnBootEnabled()
                if (shouldLaunch) {
                    val launchIntent = Intent(appContext, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    appContext.startActivity(launchIntent)
                }
            } catch (e: Exception) {
                Log.w("BootReceiver", "Startup launch blocked or unavailable on this OS level", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
