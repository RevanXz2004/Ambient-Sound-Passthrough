package com.ambientsense

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ambientsense.audio.NativeAudioEngine
import com.ambientsense.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var granted by remember {
                mutableStateOf(
                    checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                )
            }
            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted = it }

            MaterialTheme(colorScheme = darkColorScheme()) {
                MainScreen(
                    micGranted = granted,
                    nativeInfo = NativeAudioEngine.info(),
                    onRequestMic = { launcher.launch(Manifest.permission.RECORD_AUDIO) }
                )
            }
        }
    }

    // Tanpa foreground service (Tahap 7): audio berhenti saat app tidak terlihat.
    override fun onStop() {
        NativeAudioEngine.stop()
        super.onStop()
    }
}
