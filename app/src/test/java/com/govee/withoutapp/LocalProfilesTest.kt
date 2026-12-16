package com.govee.withoutapp

import org.junit.Assert.*
import org.junit.Test

class LocalProfilesTest {
    private val address = "AA:BB:CC:DD:EE:FF"
    @Test fun unicodeConfigurationRoundTripsWithoutAuthorizationOrCommands() {
        val config = LocalProfiles(setOf(address), listOf(ColorPreset("Вечір 🌙", 1, 128, 255)), mapOf("Desk" to setOf(address)))
        assertEquals(config, LocalProfiles.decode(config.encode()))
        assertEquals(LocalProfiles(), LocalProfiles.decode(LocalProfiles().encode()))
    }
    @Test fun malformedAndOversizedImportsAreRejected() {
        val valid = LocalProfiles().encode().toString(Charsets.UTF_8)
        for (text in listOf(valid.replace("schema=1", "schema=2"), valid + "\ncommand=powerOn", valid.replace("presets=0", "presets=999999"))) {
            assertThrows(IllegalArgumentException::class.java) { LocalProfiles.decode(text.toByteArray()) }
        }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles.readBounded(ByteArray(65537).inputStream()) }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles.decode(ByteArray(65537)) }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(presets = listOf(ColorPreset("bad", -1, 0, 0))).encode() }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(groups = mapOf("bad" to setOf("neighbor"))).encode() }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(favorites = setOf("../../private")).encode() }
    }
    @Test fun missingFieldsDuplicateKeysAndInvalidUtf8AreRejected() {
        val valid = LocalProfiles().encode().toString(Charsets.UTF_8)
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles.decode(valid.replace("favorites=", "unused=").toByteArray()) }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles.decode((valid + "\nschema=1").toByteArray()) }
        assertThrows(java.nio.charset.CharacterCodingException::class.java) { LocalProfiles.decode(byteArrayOf(0xC3.toByte(),0x28)) }
    }
    @Test fun invalidRestoreCannotReplaceExistingConfiguration() {
        var current = LocalProfiles(groups=mapOf("Owned" to setOf(address)))
        val before = current
        try { current = LocalProfiles.decode("schema=99".toByteArray()) } catch (_: IllegalArgumentException) { }
        assertEquals(before,current)
        current = LocalProfiles.decode(LocalProfiles(presets=listOf(ColorPreset("New",10,20,30))).encode())
        assertEquals("New",current.presets.single().name)
        assertTrue(current.groups.isEmpty())
    }
    @Test fun groupAndPresetLimitsRejectAmbiguousOrUnboundedDefinitions() {
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(groups=mapOf("empty" to emptySet())).validate() }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(presets=listOf(ColorPreset("same",1,2,3),ColorPreset("same",4,5,6))).validate() }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(presets=(1..33).map { ColorPreset("$it",1,2,3) }).validate() }
        assertThrows(IllegalArgumentException::class.java) { LocalProfiles(groups=mapOf("bad\nname" to setOf(address))).validate() }
    }
}
