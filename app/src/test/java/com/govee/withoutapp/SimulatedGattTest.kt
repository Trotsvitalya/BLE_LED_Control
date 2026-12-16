package com.govee.withoutapp

import org.junit.Assert.*
import org.junit.Test

/** Deterministic fake callback transport around the same write gate used by Android. No radio. */
class SimulatedGattTest {
    private class FakeGatt {
        val gate = GattWriteGate()
        val writes = mutableListOf<String>()
        fun write(value: String, control: Boolean): Boolean {
            if (!gate.begin()) return false
            writes += value; gate.submitted(control); return true
        }
        fun callback() = gate.complete()
        fun disconnect() = gate.close()
    }
    @Test fun callbacksSerializeCommandsAndLateCallbacksCannotRestartClosedSession() {
        val transport = FakeGatt()
        assertTrue(transport.write("power",true)); assertFalse(transport.write("red",true))
        assertTrue(transport.callback()); assertFalse(transport.callback())
        assertTrue(transport.write("red",true)); transport.disconnect()
        assertFalse(transport.callback()); assertFalse(transport.write("stale",true))
        assertEquals(listOf("power","red"),transport.writes)
    }
    @Test fun timeoutBeforeControlMayRetryButPartialControlMustNeverReplay() {
        val transport = FakeGatt()
        assertTrue(transport.gate.retryAllowed(1))
        transport.write("query",false); transport.callback()
        assertTrue(transport.gate.retryAllowed(2))
        assertFalse(transport.gate.retryAllowed(3))
        transport.write("power",true); transport.disconnect()
        assertFalse(transport.gate.retryAllowed(1))
        assertEquals(1150L,BleRetryPolicy.delayMs(1)); assertEquals(2300L,BleRetryPolicy.delayMs(2))
    }
    @Test fun separateDevicesCannotCorruptEachOthersWriteState() {
        val first = FakeGatt(); val second = FakeGatt()
        first.write("first",true); second.write("second",false)
        first.disconnect(); assertTrue(second.callback())
        assertFalse(first.callback()); assertTrue(second.write("next",false))
    }
}
