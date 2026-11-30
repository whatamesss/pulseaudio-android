# PulseServer for Android 1.0.3

Advertises the TV's real output rate (so 48 kHz and above work), and stops MPD
whenever the server stops listening.

## Highlights

- **48 kHz and above now play** — the app used to advertise a fixed 44.1 kHz
  sink, which forced every client through a resampler and made the tunnel fail
  when a 48 kHz stream arrived. The sink now advertises
  `AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE` (fallback 48 kHz), and the
  playback buffer attributes are derived from that rate. The TV still resamples
  if its mixer differs; that is expected and handled.
- **MPD is disabled whenever the server stops listening** — all stop paths
  (user stop, accept-loop exit, handler error, `onDestroy`, and the shutdown
  receiver) disable the MPD output, so it never keeps writing into a tunnel
  that is gone. A later start re-enables it.
- **Shutdown receiver** — `ACTION_SHUTDOWN` and `ACTION_REBOOT` are only
  delivered to a registered runtime receiver, so the service registers one and
  disables MPD while the process and its network connection still exist.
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

## Known limits

- `adb reboot` and power loss bypass the Android framework, so no app code runs
  and the shutdown receiver never fires. MPD cannot be disabled from the app in
  that case; the stale-output cleanup handles it on the next app start, and a
  Linux-side watchdog (`mpc disable` when the TV is unreachable) is the only
  way to cover the dead window.
- **Start at boot** needs the TV firmware to deliver `BOOT_COMPLETED`. Some
  Hisense/Android TV builds suppress it for sideloaded apps; PulseServer must
  also be allowed in the TV's auto-start/startup manager. A full reboot is
  required — fast-boot/standby modes may not send the broadcast.

## Install

Download `pulseserver-1.0.3-release.apk` and sideload it. The app requires
Android 8.0 (API 26) or later.
