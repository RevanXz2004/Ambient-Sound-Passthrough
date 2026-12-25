package com.ambientsense.audio

object NativeAudioEngine {
    init { System.loadLibrary("ambientsense") }

    fun info() = nativeInfo()
    fun start(inputDeviceId: Int = -1): String = nativeStart(inputDeviceId)
    fun stop() = nativeStop()
    fun setGain(value: Float) = nativeSetGain(value)
    val running: Boolean get() = nativeRunning()
    val failed: Boolean get() = nativeFailed()
    fun stats(): String = nativeStats()

    private external fun nativeInfo(): String
    private external fun nativeStart(inputDeviceId: Int): String
    private external fun nativeStop()
    private external fun nativeSetGain(value: Float)
    private external fun nativeRunning(): Boolean
    private external fun nativeFailed(): Boolean
    private external fun nativeStats(): String
}
