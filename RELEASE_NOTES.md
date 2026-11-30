# PulseServer for Android 1.0.4

Stops MPD when the device shuts down, and cleans up an output that a killed
process left enabled.

## Highlights

- **MPD is disabled during shutdown** — the service now listens for
  `ACTION_SHUTDOWN` and `ACTION_REBOOT` (they are only delivered to registered
  receivers) and disables the MPD output while the process and its network
  connection still exist. `adb reboot` and the TV's power-off path no longer
  leave MPD writing into a dead tunnel.
- **Stale output cleanup** — the app durably records that it enabled the MPD
  output. If a process is killed or a shutdown never reaches it, the next
  service start disables that output before it starts listening again.
- **Server resumes after an update** — an app update kills the process; the
  app now restarts the server afterwards when it was running before the
  update, instead of leaving it stopped.
- **Durable start-at-boot setting** — the checkbox and the run flag are written
  synchronously, so a reboot right after toggling it cannot lose the setting.
- **Boot diagnostics** — `BootReceiver` logs whether `BOOT_COMPLETED` arrived,
  whether start at boot was enabled, and whether the foreground service was
  accepted. Use `adb logcat -s BootReceiver` after a reboot.

## Still required on some TVs

- **Start at boot** needs the TV firmware to deliver `BOOT_COMPLETED`. Some
  Hisense/Android TV builds suppress it for sideloaded apps; PulseServer must
  also be allowed in the TV's auto-start/startup manager. A full reboot is
  required — fast-boot/standby modes may not send the broadcast.
- If the process is killed before shutdown begins, or Wi-Fi is dropped first,
  the app cannot reach MPD. In that case the cleanup on the next app start
  disables the output; a Linux-side watchdog (`mpc disable`) is the only
  guaranteed fallback during the dead window.

## Install

Download `pulseserver-1.0.4-release.apk` and sideload it. The app requires
Android 8.0 (API 26) or later.
