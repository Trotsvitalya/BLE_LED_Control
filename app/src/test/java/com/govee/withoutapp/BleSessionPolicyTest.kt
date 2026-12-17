package com.govee.withoutapp

import org.junit.Assert.*
import org.junit.Test

class BleSessionPolicyTest {
    @Test
    fun coalescesOnlyPendingValuesForTheSameDeviceAndParameter() {
        val queue = CommandQueue<String>(4)
        assertTrue(queue.offer("A", "color", "old red"))
        assertTrue(queue.offer("B", "color", "blue"))
        assertTrue(queue.offer("A", "color", "green"))
        assertTrue(queue.offer("A", null, "off"))
        assertTrue(queue.offer("A", "color", "orange"))
        assertFalse(queue.offer("B", "brightness", "10%"))
        assertEquals(listOf("blue", "green", "off", "orange"), queue.drain())
    }

    @Test
    fun setupCanRetryButSubmittingEvenOneControlPreventsReplay() {
        val session = WriteSession()
        assertTrue(session.begin())
        session.accepted(control = false)
        assertFalse(session.begin())
        assertTrue(session.complete())
        assertFalse(session.complete())
        assertTrue(session.canRetry(2))
        assertFalse(session.canRetry(3))
        assertTrue(session.begin())
        session.accepted(control = true)
        session.close()
        assertFalse(session.canRetry(1))
        assertFalse(session.complete())
        assertEquals(R.string.state_uncertain, session.failureStatus())
    }

    @Test
    fun readbackRejectsEchoesCorruptPacketsAndUnqualifiedModels() {
        val session = StateReadback("H6159")
        val off = GoveePackets.buildFrame(0xAA, 1)
        assertNull(session.accept(off))
        assertNull(session.accept(GoveePackets.buildFrame(0xAA, 4)))
        assertNull(session.accept(GoveePackets.buildFrame(0xAA, 5, 1)))
        val on = GoveePackets.buildFrame(0xAA, 1, 1)
        assertNull(StateReadback("H6199").accept(on))
        assertNull(session.accept(on.copyOf().apply { this[19] = 0 }))
        assertEquals(true, session.accept(on, 100)?.power)
        assertEquals(false, session.accept(off, 101)?.power)
        assertNull(StateReadback("H6159").accept(off))
    }

    @Test
    fun readbackReportsObservationTimeAndClearsStaleRgbInWhiteMode() {
        val session = StateReadback("H6159")
        val rgb = session.accept(GoveePackets.buildFrame(0xAA, 5, 2, 1, 2, 3, 0), 100)!!
        assertEquals(Triple(1, 2, 3), rgb.rgb)
        assertEquals(100L, rgb.observedAt)
        val white = session.accept(GoveePackets.buildFrame(0xAA, 5, 2, 1, 2, 3, 1), 200)!!
        assertNull(rgb.merge(white).rgb)
        assertEquals(200L, rgb.merge(white).observedAt)
    }

    @Test
    fun segmentMasksRejectOutOfRangeAndKeepTheHighest32BitZone() {
        val spec = GoveeModelSpec("h6061", 32, 100)
        assertTrue(SegmentPolicy.validMask(spec, Int.MIN_VALUE))
        assertEquals(
            0x80.toByte(),
            GoveePackets.colorFramesForSpec(0, 0, 255, spec, Int.MIN_VALUE).single()[12],
        )
        assertEquals(32, GoveePackets.rainbowForSpec(spec).size)
        val tooWide = GoveeModelSpec("h60a6", 25, 100)
        assertFalse(SegmentPolicy.addressable(tooWide))
        assertTrue(GoveePackets.rainbowForSpec(tooWide).isEmpty())
        assertFalse(SegmentPolicy.validMask(GoveeModelSpec("h61a8", 16, 100), 1 shl 16))
    }
}
