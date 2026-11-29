package us.foxtek.pulseserver.mpd

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps the configured MPD output in sync with the server lifecycle: enabled
 * while the PulseAudio server runs, disabled once it stops.
 *
 * Commands run on a private IO scope instead of the service lifecycle, so a
 * slow or unreachable MPD host cannot block the Stop button or cancel the
 * disable when the service shuts down.
 */
class MpdOutputController(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var active = false

    fun enable() {
        val config = MpdPreferences.load(context)
        if (!config.isConfigured) return
        active = true
        apply(config, true)
    }

    fun disable() {
        if (!active) return
        active = false
        val config = MpdPreferences.load(context)
        if (!config.isConfigured) return
        apply(config, false)
    }

    private fun apply(config: MpdPreferences.Config, enabled: Boolean) {
        scope.launch {
            mutex.withLock {
                MpdClient.setOutputEnabled(config, enabled)
                    .onFailure {
                        val action = if (enabled) "enable" else "disable"
                        Log.w(
                            TAG,
                            "MPD $action failed for '${config.outputName}'",
                            it
                        )
                    }
            }
        }
    }

    private companion object {
        const val TAG = "MpdOutput"
    }
}
