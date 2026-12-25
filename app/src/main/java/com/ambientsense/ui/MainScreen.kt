package com.ambientsense.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(micGranted: Boolean, nativeInfo: String, onRequestMic: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("AmbientSense", style = MaterialTheme.typography.headlineMedium)
            Text("Engine audio: belum diimplementasikan")
            Text("Native: $nativeInfo")
            Text(if (micGranted) "Izin mikrofon: diberikan" else "Izin mikrofon: belum diberikan")
            if (!micGranted) {
                Text("Mikrofon dipakai untuk meneruskan suara sekitar ke headset.")
                Button(onClick = onRequestMic) { Text("Izinkan mikrofon") }
            }
            Text("Bukan alat bantu dengar medis atau perangkat keselamatan.")
        }
    }
}
