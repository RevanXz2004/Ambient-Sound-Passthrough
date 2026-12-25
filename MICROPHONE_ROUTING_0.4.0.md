# AmbientSense 0.4.0 — Microphone routing

## Implemented in source
- Added a microphone source selector in the Compose UI.
- `Automatic (Android default input)` passes device ID `-1` to native Oboe.
- Manual selection passes the selected `AudioDeviceInfo.id` through Kotlin -> JNI -> Oboe `AudioStreamBuilder.setDeviceId()`.
- The selected source is disabled while the stream is running to avoid unsafe live reconfiguration.
- Input open attempts are bounded: stereo/exclusive, stereo/shared, mono/exclusive, mono/shared.
- When a specific device is selected, fallback attempts retain that same device ID; they do not silently switch to another microphone.
- Diagnostics report actual input device ID and requested device ID.

## Important limitations
- Automatic currently means Android's default input route. It does not yet score microphones by measured noise, SNR, or loudness.
- `AudioDeviceInfo.id` availability and Oboe device routing can vary by Android/OEM. The actual stream ID must be checked on hardware.
- This stage does not mix two microphones simultaneously.
- This stage does not add AI/RNNoise yet.
- Current app still stops audio in `MainActivity.onStop()` and has no foreground service.
- Existing output route and output-stream fallback behavior are unchanged.

## Validation status
- Source modifications completed.
- Gradle/NDK build and physical-device routing tests have NOT been run in this environment.
- Verify on device by selecting internal microphone, then wired headset microphone, and comparing requested vs actual IDs in diagnostics.
