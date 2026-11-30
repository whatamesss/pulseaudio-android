# PulseServer for Android 1.0.3

Makes the server survive reboots and Android TV energy management, and keeps
MPD in sync with the server.

## Highlights

- **Start at boot** — a new checkbox starts the server automatically after a
  reboot (requires a full reboot; some TV firmware also needs PulseServer
  allowed in its own auto-start/startup manager).
- **Background survival** — a partial CPU wake lock and sticky service restart
  keep the server listening with the screen off and after the system reclaims
  the process. The wake lock never turns the screen on and does not touch
  Wi-Fi or radios.
- **MPD stays in sync** — the output is enabled only once the server socket is
  listening, with retries for up to five minutes because the network and MPD
  host are often not ready right after a boot. The output is disabled again
  whenever the server stops listening: Stop, a server error, or the service
  being destroyed.
- **Remote-friendly launch** — the Start/Stop button is focused at launch, so
  a TV remote can start the server with OK.
- **Compact TV layout and dark mode** — a denser single-screen layout with
  larger status text and a Dark switch.
- **Buffer slider in 10 ms steps** — finer control over the playback queue.

## Install

Download `pulseserver-1.0.3-release.apk` and sideload it. The app requires
Android 8.0 (API 26) or later.
