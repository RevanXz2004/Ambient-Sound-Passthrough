# AmbientSense 0.5.0 — Rust DSP analysis foundation

## Scope
- Adds a small, allocation-free Rust crate for PCM peak/RMS measurement and a quiet-interval noise-floor estimate.
- Includes a C ABI entry point for later native integration.
- Does not yet connect Rust to the Oboe callback or Android UI.
- Does not perform noise suppression, SNR classification, or AI inference.

## Why this is staged
The Oboe callback must remain bounded and must not allocate, lock, log, or run AI. The analyzer should eventually run on a dedicated worker using preallocated frame buffers. This crate is first validated independently before Android/NDK linking is introduced.

## Measurement protocol
For each input ID (20, 21, 339):
1. Keep phone placement and acoustic conditions fixed.
2. Record at gain 1.0x.
3. Capture a quiet interval and a speech interval separately.
4. Compute noise floor only from the quiet interval.
5. Compute speech RMS/peak separately; estimate SNR only when the intervals are comparable and stable.

A noise-floor estimate alone is not SNR. Do not rank microphones from peak level alone.

## Build and test
From this directory:
    cargo test --release

Android integration is intentionally deferred until the Rust crate passes tests and the Android NDK/ABI toolchain is configured in CI.
