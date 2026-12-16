package com.govee.withoutapp

import org.junit.Assert.*
import org.junit.Test

class LedProtocolVerificationTest {
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it.toInt() and 255) }
    @Test fun publicLegacyWireVectors() {
        val spec = GoveeDeviceCatalog.specFor("H6159")
        assertEquals("3301010000000000000000000000000000000033", hex(GoveePackets.power(true, spec)))
        assertEquals("3301000000000000000000000000000000000032", hex(GoveePackets.power(false, spec)))
        assertEquals("330502ff000000000000000000000000000000cb", hex(GoveePackets.colorForSpec(255, 0, 0, spec)))
        assertEquals("3304ff00000000000000000000000000000000c8", hex(GoveePackets.brightness(100, spec)))
    }
    @Test fun allPublishedProfilesHaveValidBoundedFrames() {
        assertEquals(5, GoveeDeviceCatalog.specs.size)
        for (spec in GoveeDeviceCatalog.specs.values) {
            for (p in listOf(Int.MIN_VALUE, 0, 1, 50, 100, Int.MAX_VALUE)) {
                val frame = GoveePackets.brightness(p, spec)
                assertTrue(GoveeReadback.validFrame(frame))
                assertTrue((frame[2].toInt() and 255) in 1..spec.brightnessMax)
            }
            for (frame in GoveePackets.colorFramesForSpec(-100, 128, 999, spec)) assertTrue(GoveeReadback.validFrame(frame))
        }
        val segmented = GoveePackets.colorForSpec(255, 0, 0, GoveeDeviceCatalog.specFor("H617A"))
        assertEquals(0x15, segmented[2].toInt() and 255)
        assertEquals(255, segmented[12].toInt() and 255)
        assertEquals(127, segmented[13].toInt() and 255)
    }
    @Test fun invalidFramingAndUnknownDialectsCannotBecomeCommands() {
        assertThrows(IllegalArgumentException::class.java) { GoveePackets.buildFrame(0x33, 5, *IntArray(18)) }
        assertThrows(IllegalArgumentException::class.java) { GoveePackets.buildFrame(0x33, 256) }
        assertThrows(IllegalArgumentException::class.java) { GoveePackets.buildFrame(0x33, 1, -1) }
        assertThrows(IllegalArgumentException::class.java) { GoveePackets.power(true, GoveeDeviceCatalog.specFor("Unknown")) }
    }
    @Test fun hsvBoundariesWrapAndInvalidValuesAreRejected() {
        assertEquals(Triple(255,0,0), GoveePackets.hsvToRgb(0f,1f,1f))
        assertEquals(Triple(0,255,0), GoveePackets.hsvToRgb(120f,1f,1f))
        assertEquals(Triple(0,0,255), GoveePackets.hsvToRgb(-120f,1f,1f))
        assertEquals(Triple(255,0,0), GoveePackets.hsvToRgb(720f,1f,1f))
        assertEquals(Triple(255,255,255), GoveePackets.hsvToRgb(35f,0f,1f))
        assertThrows(IllegalArgumentException::class.java) { GoveePackets.hsvToRgb(Float.NaN,1f,1f) }
    }
}
