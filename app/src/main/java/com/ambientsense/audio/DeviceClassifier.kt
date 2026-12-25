package com.ambientsense.audio

/** Data yang DILAPORKAN Android, bukan konfigurasi stream aktual. */
data class AudioPort(
    val id: Int,
    val name: String,
    val type: Int,
    val isInput: Boolean,
    val channelCounts: List<Int>,
    val sampleRates: List<Int>
)

/** Logika murni (tanpa framework) agar bisa diuji di JVM. Angka = AudioDeviceInfo.TYPE_*. */
object DeviceClassifier {
    fun typeName(type: Int): String = when (type) {
        1 -> "Earpiece"
        2 -> "Speaker"
        3 -> "Headset kabel (dengan mic)"
        4 -> "Headphone kabel (tanpa mic)"
        7 -> "Bluetooth SCO"
        8 -> "Bluetooth A2DP"
        11 -> "USB device"
        15 -> "Mic internal"
        16 -> "FM tuner"
        25 -> "Remote submix (internal sistem)"
        18 -> "Telephony"
        22 -> "USB headset"
        26 -> "BLE headset"
        27 -> "BLE speaker"
        else -> "Tipe lain ($type)"
    }

    fun channelLabel(counts: List<Int>): String {
        val max = counts.maxOrNull() ?: return "tidak dilaporkan"
        return if (max >= 2) "dilaporkan hingga $max kanal (belum diverifikasi)"
        else "dilaporkan mono"
    }

    fun feedbackRisk(ports: List<AudioPort>): Boolean =
        ports.none { !it.isInput && it.type in setOf(3, 4, 7, 8, 22, 26) }
}
