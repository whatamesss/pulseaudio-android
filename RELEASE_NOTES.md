# PulseServer for Android 1.0.4

Plays 24-bit and float32 streams, and everything up to 96 kHz.

## Highlights

- **24-bit formats are no longer rejected** — S24LE, S24BE, S24_32LE and
  S24_32BE streams are accepted and converted to the 16-bit track Android
  plays. High-resolution FLAC (the usual 48 kHz and 96 kHz material) uses one
  of these containers, which is why 44.1 kHz 16-bit played but 48 kHz did not.
- **Correct error code** — a rejected stream was reported as PulseAudio error
  14, which is `PA_ERR_MODINIT` ("Module initialization failed"). It now
  reports `PA_ERR_NOTSUPPORTED` (19), so a real rejection is no longer
  disguised as a module failure on the MPD side.
- **Float32 and 96 kHz** — float32 is converted per frame instead of being
  fed to the track raw, and the stream rate is passed to `AudioTrack`
  unchanged, so 48 kHz and 96 kHz are played at their own rate. Android
  resamples to the device mixer only when it has to.
- **The stream's real format is visible** — the status line and notification
  now show `Playing s24_32le 48000Hz 2ch`, and a rejection shows
  `Rejected stream: ...`, so a format problem is identifiable without
  `logcat`.
- **Native sink rate** — the advertised sink still uses the device's native
  output rate (`PROPERTY_OUTPUT_SAMPLE_RATE`, fallback 48 kHz), so a tunnel
  client does not pin the sink to 44.1 kHz.

## Known limits

- Audio is played back through a 16-bit `AudioTrack`; float32 and 24-bit
  input are converted, not passed through bit-exact.
- `adb reboot` and power loss bypass the Android framework, so the shutdown
  receiver never runs. MPD is cleaned up on the next app start instead.
- **Start at boot** needs the TV firmware to deliver `BOOT_COMPLETED`. Some
  Hisense/Android TV builds suppress it for sideloaded apps; PulseServer must
  also be allowed in the TV's auto-start/startup manager.

## Install

Download `pulseserver-1.0.4-release.apk` and sideload it. The app requires
Android 8.0 (API 26) or later.
