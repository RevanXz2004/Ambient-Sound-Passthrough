package com.ambientsense.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card\nimport androidx.compose.material3.DropdownMenu\nimport androidx.compose.material3.DropdownMenuItem\nimport androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Slider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ambientsense.audio.AudioDeviceManager
import com.ambientsense.audio.AudioPort
import com.ambientsense.audio.DeviceClassifier
import com.ambientsense.audio.NativeAudioEngine
import kotlinx.coroutines.delay
import kotlin.math.log10

@Composable
fun MainScreen(micGranted: Boolean, nativeInfo: String, onRequestMic: () -> Unit) {
    val context = LocalContext.current
    var ports by remember { mutableStateOf(emptyList<AudioPort>()) }
    DisposableEffect(context) {
        val manager = AudioDeviceManager(context.applicationContext)
        manager.start { ports = it }
        onDispose { manager.stop() }
    }

    Surface(Modifier.fillMaxSize()) {
        // Bukan LazyColumn: kontrol audio tidak boleh dibuang saat discroll.
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AmbientSense", style = MaterialTheme.typography.headlineMedium)
                    Text("Native: $nativeInfo")
                    Text(if (micGranted) "Izin mikrofon: diberikan" else "Izin mikrofon: belum diberikan")
                    if (!micGranted) Button(onClick = onRequestMic) { Text("Izinkan mikrofon") }
                    AudioControls(micGranted, DeviceClassifier.feedbackRisk(ports), ports.filter { it.isInput })
                    if (DeviceClassifier.feedbackRisk(ports)) {
                        Text("Tidak ada headset terdeteksi: output ke speaker berisiko feedback.")
                    }
                    Text("Daftar perangkat yang tersedia menurut Android, bukan route aktif.")
                }
            for ((title, isInput) in listOf("Input" to true, "Output" to false)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                ports.filter { it.isInput == isInput }.forEach { PortCard(it) }
            }
            Text("Bukan alat bantu dengar medis atau perangkat keselamatan.")
        }
    }
}

@Composable
private fun AudioControls(micGranted: Boolean, noHeadset: Boolean, inputPorts: List<AudioPort>) {
    var running by remember { mutableStateOf(false) }
    // -1 = automatic: gunakan input default yang dipilih Android.
    var selectedInputId by remember { mutableStateOf(-1) }
    var inputMenuExpanded by remember { mutableStateOf(false) }
    var gain by remember { mutableFloatStateOf(1.0f) }
    var stats by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(noHeadset) {
        while (true) {
            if (NativeAudioEngine.running && (NativeAudioEngine.failed || noHeadset)) {
                NativeAudioEngine.stop()
                error = "Dihentikan: perangkat berubah. Tekan Start lagi."
            }
            running = NativeAudioEngine.running
            stats = NativeAudioEngine.stats()
            delay(300)
        }
    }

    Text("Sumber mikrofon")
    TextButton(
        enabled = !running,
        onClick = { inputMenuExpanded = true }
    ) {
        val selected = inputPorts.firstOrNull { it.id == selectedInputId }
        Text(if (selectedInputId == -1) "Otomatis (input default Android)"
             else selected?.let { "${DeviceClassifier.typeName(it.type)} · ${it.name} · id ${it.id}" }
                 ?: "Perangkat tidak tersedia · id $selectedInputId")
    }
    DropdownMenu(
        expanded = inputMenuExpanded,
        onDismissRequest = { inputMenuExpanded = false }
    ) {
        DropdownMenuItem(
            text = { Text("Otomatis (input default Android)") },
            onClick = { selectedInputId = -1; inputMenuExpanded = false }
        )
        inputPorts.forEach { port ->
            DropdownMenuItem(
                text = { Text("${DeviceClassifier.typeName(port.type)} · ${port.name} · id ${port.id}") },
                onClick = { selectedInputId = port.id; inputMenuExpanded = false }
            )
        }
    }
    Text("Pemilihan manual dikunci saat audio berjalan. Otomatis memakai route input default Android; belum melakukan penilaian kualitas AI.")

    Button(
        enabled = running || (micGranted && !noHeadset),
        onClick = {
            if (running) {
                NativeAudioEngine.stop()
            } else {
                NativeAudioEngine.setGain(gain)
                error = NativeAudioEngine.start(selectedInputId)
            }
            running = NativeAudioEngine.running
        }
    ) { Text(if (running) "Stop" else "Start") }
    val gainDb = if (gain > 0f) 20f * log10(gain) else Float.NEGATIVE_INFINITY
    Text("Penguatan passthrough: ${"%.2f".format(java.util.Locale.US, gain)}×")
    Text(if (gain > 0f) "Gain: ${"%+.1f".format(java.util.Locale.US, gainDb)} dB" else "Gain: mute")
    Slider(
        value = gain,
        onValueChange = { gain = it; NativeAudioEngine.setGain(it) },
        valueRange = 0f..4f
    )
    Text("Rentang 0×–4×. Mulai dari 1×, lalu naikkan perlahan. Limiter aktif untuk membatasi peak.")
    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
    Text(if (running) stats else "Engine audio: berhenti")
}

@Composable
private fun PortCard(port: AudioPort) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(DeviceClassifier.typeName(port.type), style = MaterialTheme.typography.titleMedium)
            Text("${port.name} · id ${port.id}")
            Text("Kanal: ${DeviceClassifier.channelLabel(port.channelCounts)}")
            Text("Sample rate: ${port.sampleRates.joinToString().ifEmpty { "tidak dilaporkan" }}")
        }
    }
}
