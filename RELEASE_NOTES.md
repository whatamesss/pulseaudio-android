# PulseServer for Android 1.0.5

Makes 24-bit streams audible and removes the pause when switching sources.

## Fixes

- **24-bit audio at full level** — PulseAudio's S24_32 formats keep the
  24-bit sample in the *least* significant 24 bits of each 32-bit word. The
  1.0.4 conversion read the top bits instead, so 24-bit streams opened but
  played almost silently. The conversion now shifts by 8 bits, and the
  regression test uses samples whose top and bottom halves differ so the
  mistake cannot return unnoticed.
- **Source switching resumes immediately** — write credit is now granted
  from the free space in the playback queue rather than from bytes that
  merely arrived on the socket. A burst of audio can no longer overfill the
  queue while libpulse believes it still has room.
- **Flush no longer starves the client** — `FLUSH_PLAYBACK_STREAM` now sends
  a fresh `REQUEST` after the reply. Previously the server reset its own
  credit counter, but libpulse had already zeroed `requested_bytes`, so the
  client waited forever (the "one second of audio, long pause" pattern).
- **Draining and teardown do not block reads** — `DRAIN_PLAYBACK_STREAM` is
  acknowledged from a background coroutine, and deleting a stream no longer
  waits for `AudioTrack.write` on the protocol thread. While that thread was
  blocked the client could not send audio or receive a reply.
- **Stale audio is dropped quickly** — writes are split into 4 KiB chunks,
  and a flush invalidates the in-flight chunk and flushes the `AudioTrack`
  itself, so discarded audio stops within milliseconds instead of playing
  out the old buffer.
- **Server-push frames use the right tag** — `REQUEST` frames now carry
  `PA_INVALID_INDEX` as their tag, matching PulseAudio's native server.

## Kept from 1.0.4

- S24LE, S24BE, S24_32LE and S24_32BE streams are accepted, and float32 and
  everything up to 96 kHz are converted and played at the stream's own rate.
- A rejected stream reports `PA_ERR_NOTSUPPORTED` (19) instead of
  `PA_ERR_MODINIT` (14).
- The status line and notification show the real stream format, e.g.
  `Playing s24_32le 48000Hz 2ch`.
- The advertised sink uses the device's native output rate.

## Known limits

- Audio is played back through a 16-bit `AudioTrack`; float32 and 24-bit
  input are converted, not passed through bit-exact.
- `adb reboot` and power loss bypass the Android framework, so the shutdown
  receiver never runs. MPD is cleaned up on the next app start instead.
- **Start at boot** needs the TV firmware to deliver `BOOT_COMPLETED`. Some
  Hisense/Android TV builds suppress it for sideloaded apps; PulseServer must
  also be allowed in the TV's auto-start/startup manager.

## Install

Download `pulseserver-1.0.5-release.apk` and sideload it. The app requires
Android 8.0 (API 26) or later.
