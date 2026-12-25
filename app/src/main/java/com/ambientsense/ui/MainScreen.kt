package com.ambientsense.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ambientsense.audio.AudioDeviceManager
import com.ambientsense.audio.AudioPort
import com.ambientsense.audio.DeviceClassifier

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
        LazyColumn(
            Modifier.safeDrawingPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AmbientSense", style = MaterialTheme.typography.headlineMedium)
                    Text("Engine audio: belum diimplementasikan (belum ada suara)")
                    Text("Native: $nativeInfo")
                    Text(if (micGranted) "Izin mikrofon: diberikan" else "Izin mikrofon: belum diberikan")
                    if (!micGranted) Button(onClick = onRequestMic) { Text("Izinkan mikrofon") }
                    if (DeviceClassifier.feedbackRisk(ports)) {
                        Text("Tidak ada headset terdeteksi: output ke speaker berisiko feedback.")
                    }
                    Text("Daftar perangkat yang tersedia menurut Android, bukan route aktif.")
                }
            }
            for ((title, isInput) in listOf("Input" to true, "Output" to false)) {
                item { Text(title, style = MaterialTheme.typography.titleLarge) }
                items(ports.filter { it.isInput == isInput }, key = { "$isInput-${it.id}" }) {
                    PortCard(it)
                }
            }
            item { Text("Bukan alat bantu dengar medis atau perangkat keselamatan.") }
        }
    }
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
