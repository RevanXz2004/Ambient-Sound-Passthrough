package com.ambientsense

import com.ambientsense.audio.AudioPort
import com.ambientsense.audio.DeviceClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceClassifierTest {
    private fun port(type: Int, input: Boolean) =
        AudioPort(1, "x", type, input, emptyList(), emptyList())

    @Test fun channelLabels() {
        assertEquals("tidak dilaporkan", DeviceClassifier.channelLabel(emptyList()))
        assertEquals("dilaporkan mono", DeviceClassifier.channelLabel(listOf(1)))
        assertTrue(DeviceClassifier.channelLabel(listOf(1, 2)).contains("belum diverifikasi"))
    }

    @Test fun feedbackRisk() {
        assertTrue(DeviceClassifier.feedbackRisk(listOf(port(2, false))))
        assertFalse(DeviceClassifier.feedbackRisk(listOf(port(2, false), port(3, false))))
        assertTrue(DeviceClassifier.feedbackRisk(listOf(port(3, true))))
    }
}
