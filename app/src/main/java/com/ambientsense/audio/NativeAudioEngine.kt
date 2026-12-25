package com.ambientsense.audio

/** Jembatan JNI. Tahap 1: hanya membuktikan library native bisa dimuat. */
object NativeAudioEngine {
    init { System.loadLibrary("ambientsense") }

    fun info(): String = nativeInfo()

    private external fun nativeInfo(): String
}
