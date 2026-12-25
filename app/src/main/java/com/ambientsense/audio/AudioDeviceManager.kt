package com.ambientsense.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper

class AudioDeviceManager(context: Context) {
    private val am = context.getSystemService(AudioManager::class.java)
    private var callback: AudioDeviceCallback? = null

    fun start(onChange: (List<AudioPort>) -> Unit) {
        stop()
        val cb = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = onChange(read())
            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = onChange(read())
        }
        callback = cb
        am.registerAudioDeviceCallback(cb, Handler(Looper.getMainLooper()))
        onChange(read())
    }

    fun stop() {
        callback?.let { am.unregisterAudioDeviceCallback(it) }
        callback = null
    }

    private fun read(): List<AudioPort> =
        am.getDevices(AudioManager.GET_DEVICES_INPUTS or AudioManager.GET_DEVICES_OUTPUTS).map {
            AudioPort(
                it.id, it.productName.toString(), it.type, it.isSource,
                it.channelCounts.toList(), it.sampleRates.toList()
            )
        }
}
