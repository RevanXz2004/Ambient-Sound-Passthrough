# AmbientSense

Android ambient sound passthrough. **Status: Tahap 1 (skeleton), APK sudah jalan di HP (25 Des 2026). Tahap 3 (passthrough Oboe 1.9.3) ditulis, belum di-build.**
Bukan alat bantu dengar medis atau perangkat keselamatan.

## Versi
AGP 8.13.0, Gradle 8.13, Kotlin 2.2.20, JDK 17, compileSdk/targetSdk 36, minSdk 26,
NDK 28.2.13676358, CMake 3.22.1, Compose BOM 2025.09.00, activity-compose 1.11.0.
Daftar versi di atas berasal dari skeleton awal.
Oboe 1.9.3 (prefab).

## Build
- GitHub Actions: push ke repo, buka tab Actions, unduh artifact `AmbientSense-debug`.
- Lokal (PC): `gradle :app:assembleDebug` (Gradle wrapper belum disertakan).

## Struktur (app/src/main)
- `AndroidManifest.xml`: izin mikrofon
- `java/com/ambientsense/MainActivity.kt`: permintaan izin
- `java/com/ambientsense/ui/MainScreen.kt`: layar utama
- `java/com/ambientsense/audio/NativeAudioEngine.kt`: jembatan JNI
- `cpp/`: CMake dan stub native

Izin foreground service ditambahkan bersama service-nya di Tahap 7.


## Revisi 0.3.1 — gain passthrough
- Slider penguatan diubah menjadi 0×–4×, default 1×.
- Ditambahkan stereo-linked peak limiter untuk membatasi peak output.
- Peak input ditampilkan lebih presisi dalam persen desimal dan dBFS.
- Source revisi belum dikompilasi atau diuji pada perangkat. Lihat `GAIN_FIX_NOTES.md`.


## Version 0.4.0 — Microphone routing
Adds manual input-device selection and Android-default automatic input routing. The selected `AudioDeviceInfo.id` is passed through JNI to Oboe. See `MICROPHONE_ROUTING_0.4.0.md` for limitations and validation steps. Source changes have not yet been built or tested on a physical device.
