package us.foxtek.pulseserver.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import us.foxtek.pulseserver.ui.PortPreferences
import us.foxtek.pulseserver.ui.StartupPreferences

private const val TAG = "BootReceiver"

/**
 * Starts the server after a reboot when the user enabled "Start at boot".
 *
 * ACTION_BOOT_COMPLETED is one of the broadcasts that may start a foreground
 * service from the background on Android 12 and later.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!StartupPreferences.isEnabled(context)) return

        val start = Intent(context, PulseAudioService::class.java)
            .setAction(PulseAudioService.ACTION_START)
            .putExtra(PulseAudioService.EXTRA_PORT, PortPreferences.load(context))

        runCatching { ContextCompat.startForegroundService(context, start) }
            .onFailure { Log.w(TAG, "Could not start the server at boot", it) }
    }
}
