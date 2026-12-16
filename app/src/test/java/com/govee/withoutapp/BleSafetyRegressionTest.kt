package com.govee.withoutapp

import org.junit.Assert.*
import org.junit.Test

class BleSafetyRegressionTest {
    @Test fun unknownAndExcludedProfilesHaveNoCapabilities() {
        for (name in listOf("UnknownLamp", "Govee_H9999_ABCD", "SP108E", "SP611E", "H5080", "BJ_LED", "H1270", "H6072")) {
            assertFalse(name, DeviceSupport.forName(name).controllable)
            assertTrue(name, DeviceSupport.forName(name).capabilities.isEmpty())
        }
        assertNull(GoveeDeviceCatalog.extractSku("BRIGHTLIGHT"))
        assertNull(GoveeDeviceCatalog.extractSku("H617AXYZ"))
        assertEquals("H617A", GoveeDeviceCatalog.extractSku("Govee_H617A_ABCD"))
    }
    @Test fun encryptionRequirementsNeverFallBackToPlaintext() {
        for (value in listOf<ByteArray?>(null, byteArrayOf(), byteArrayOf(1), byteArrayOf(0,0), byteArrayOf(3,0), byteArrayOf(1,1), byteArrayOf(2,2), byteArrayOf(1,127)))
            assertFalse(GoveeEncryptionPolicy.permitsPlaintext(value))
        assertTrue(GoveeEncryptionPolicy.permitsPlaintext(byteArrayOf(1,0)))
        assertTrue(GoveeEncryptionPolicy.isEncryptedManufacturerId(0x8842))
        assertFalse(GoveeEncryptionPolicy.isEncryptedManufacturerId(0x8802))
    }
    @Test fun readbackRejectsEchoesCorruptPacketsAndUnknownModels() {
        val session = ReadbackSession("H6159")
        for (query in GoveeReadback.queries("H6159")) assertNull(session.accept(query))
        for (size in 0..40) if (size != 20) assertFalse(GoveeReadback.validFrame(ByteArray(size)))
        assertNull(session.accept(GoveePackets.power(true)))
        assertNull(session.accept(GoveePackets.buildFrame(0xEE,0x20,100)))
        assertNull(ReadbackSession("H617A").accept(GoveePackets.buildFrame(0xAA,1,1)))
        val corrupt = GoveePackets.buildFrame(0xAA,1,1); corrupt[19] = 0
        assertNull(session.accept(corrupt))
    }
    @Test fun powerOffNeedsNonEchoEvidenceWithinCurrentConnection() {
        val on = GoveePackets.buildFrame(0xAA,1,1); val off = GoveePackets.buildFrame(0xAA,1,0)
        val session = ReadbackSession("H6159")
        assertNull(session.accept(off))
        assertEquals(true, session.accept(on)?.power)
        assertEquals(false, session.accept(off)?.power)
        assertNull(ReadbackSession("H6159").accept(off))
        assertNull(session.accept(GoveePackets.buildFrame(0xAA,1,2)))
    }
    @Test fun rgbModeAndFirmwareArePartialObservationsWithoutInventedKelvin() {
        val session = ReadbackSession("H6159")
        val color = session.accept(GoveePackets.buildFrame(0xAA,5,2,12,34,56,0))!!
        assertEquals(Triple(12,34,56), color.rgb); assertEquals(2, color.mode); assertNull(color.power)
        val white = session.accept(GoveePackets.buildFrame(0xAA,5,2,255,255,255,1,120,100,60))!!
        assertNull(white.rgb)
        val version = session.accept(GoveePackets.buildFrame(0xAA,6,*"1.02.03".map { it.code }.toIntArray()))!!
        assertEquals("1.02.03", version.firmware)
        assertNull(session.accept(GoveePackets.buildFrame(0xAA,6,1,2,3)))
        assertNull(session.accept(GoveePackets.buildFrame(0xAA,5,2,0,0,0,2)))
    }
    @Test fun modeChangesClearColorWhileUnrelatedRepliesPreserveIt() {
        val state = GoveeObservation(rgb=Triple(1,2,3), mode=2)
        assertEquals(state.rgb, state.merge(GoveeObservation(power=true)).rgb)
        assertNull(state.merge(GoveeObservation(mode=4,colorReported=true)).rgb)
        assertEquals(4, state.merge(GoveeObservation(mode=4,colorReported=true)).mode)
    }
    @Test fun coalescingKeepsDevicesAndIndependentCommandsInRequestOrder() {
        val queue = PendingCommands<String>(3)
        assertTrue(queue.offer("a","brightness","old")); queue.offer("b","brightness","other")
        queue.offer("a",null,"independent"); assertTrue(queue.offer("a","brightness","latest"))
        assertFalse(queue.offer("c",null,"overflow"))
        assertEquals(listOf("other","independent","latest"), queue.drain())
        assertNull(queue.poll())
    }
    @Test fun revocationAndDrainRemoveOnlyExpectedPendingWork() {
        val queue = PendingCommands<String>(); queue.offer("a",null,"one"); queue.offer("b",null,"two")
        assertEquals(listOf("one"),queue.remove("a")); assertEquals(listOf("two"),queue.drain())
        assertEquals(0,queue.size)
    }
    @Test fun diagnosticsBoundLogsAndRedactUnrecognizedOrSecretFamilies() {
        val log = BleDiagnostics(2)
        log.packet("AA:BB:CC:DD:EE:FF","rx",ByteArray(20){0xE7.toByte()})
        assertEquals("payload-redacted",log.snapshot().single().detail)
        log.packet("AA:BB:CC:DD:EE:FF","tx",GoveePackets.power(true)); log.record("11:22:33:44:55:66","timeout")
        assertEquals(2,log.snapshot().size); assertFalse(log.snapshot().toString().contains("AA:BB"))
        assertEquals("device-1",log.snapshot()[0].device); assertEquals(1,log.counters()["rx"])
    }
}
