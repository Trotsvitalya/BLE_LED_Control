package com.govee.withoutapp

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedProtocolVerificationTest {

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.replace(" ", "")
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    private fun assertValid20ByteXorFrame(frame: ByteArray, context: String) {
        assertEquals("$context must be 20 bytes", 20, frame.size)
        val header = frame[0].toInt() and 0xFF
        assertTrue("$context invalid header 0x${"%02x".format(header)}", header in setOf(0x33, 0xA3, 0xE7))
        var xor = 0
        for (i in 0 until 19) {
            xor = xor xor (frame[i].toInt() and 0xFF)
        }
        assertEquals("$context bad XOR checksum: ${frame.toHex()}", xor, frame[19].toInt() and 0xFF)
    }

    @Test
    fun verifyGoveeCryptoOfficialTestVectorAndHandshake() {
        val plain = hexToBytes("33051501ff0000000000000000ff030000000021")
        assertValid20ByteXorFrame(plain, "H70D2 Red test vector")
        val encrypted = GoveeCrypto.encrypt(plain, GoveeCrypto.PSK)
        assertEquals("df1e6245a95b139c37d54413e6a61bb068ee407e", encrypted.toHex())
        assertArrayEquals(plain, GoveeCrypto.decrypt(encrypted, GoveeCrypto.PSK))

        val step1 = GoveeCrypto.handshakeStep1()
        assertEquals(20, step1.size)
        val step1Plain = GoveeCrypto.decrypt(step1, GoveeCrypto.PSK)
        assertValid20ByteXorFrame(step1Plain, "Handshake step 1")
        assertEquals(0xE7, step1Plain[0].toInt() and 0xFF)
        assertEquals(0x01, step1Plain[1].toInt() and 0xFF)

        // Simulate device e7 01 reply carrying a 16-byte session key
        val expectedKey = ByteArray(16) { (it * 11 + 3).toByte() }
        val devReplyPlain = ByteArray(20)
        devReplyPlain[0] = 0xE7.toByte()
        devReplyPlain[1] = 0x01
        System.arraycopy(expectedKey, 0, devReplyPlain, 2, 16)
        var xor = 0
        for (i in 0 until 19) xor = xor xor (devReplyPlain[i].toInt() and 0xFF)
        devReplyPlain[19] = xor.toByte()
        val devReplyEnc = GoveeCrypto.encrypt(devReplyPlain, GoveeCrypto.PSK)

        val parsedKey = GoveeCrypto.parseSessionKey(devReplyEnc)
        assertNotNull(parsedKey)
        assertArrayEquals(expectedKey, parsedKey)

        val step2 = GoveeCrypto.handshakeStep2()
        assertTrue(GoveeCrypto.isStep2Ack(step2))
        assertFalse(GoveeCrypto.isStep2Ack(step1))

        assertEquals(1, GoveeCrypto.bgcEncryptVersion(byteArrayOf(0x01, 0x01, 0x00)))
        assertEquals(2, GoveeCrypto.bgcEncryptVersion(byteArrayOf(0x02, 0x02)))
        assertEquals(0, GoveeCrypto.bgcEncryptVersion(byteArrayOf(0x00, 0x01)))
        assertTrue(GoveeCrypto.isEncryptedManufacturerId(0x8842))
        assertFalse(GoveeCrypto.isEncryptedManufacturerId(0x8802))
    }

    @Test
    fun verifyAll392GoveeCatalogSkusProduceValidFrames() {
        assertEquals(392, GoveeDeviceCatalog.specs.size)

        assertEquals("H70D2", GoveeDeviceCatalog.extractSku("Govee_H70D2_7F0D"))
        assertEquals("H6104", GoveeDeviceCatalog.extractSku("ihoment_H6104_6968"))
        assertEquals("B7080", GoveeDeviceCatalog.extractSku("Govee_B7080_1020"))
        assertEquals("R617G", GoveeDeviceCatalog.extractSku("Govee_R617G_ABCD"))
        assertEquals("ELK-BLEDOM", GoveeDeviceCatalog.extractSku("ELK-BLEDOM"))
        assertNull(GoveeDeviceCatalog.extractSku("UnknownLamp"))
        assertNull(GoveeDeviceCatalog.extractSku("BRIGHTLIGHT"))
        assertNull(GoveeDeviceCatalog.extractSku("prefixH6104suffix"))
        assertEquals("H6104", GoveeDeviceCatalog.extractSku("ihoment-H6104"))

        for ((sku, spec) in GoveeDeviceCatalog.specs) {
            assertValid20ByteXorFrame(GoveePackets.power(true, spec), "$sku power ON")
            assertValid20ByteXorFrame(GoveePackets.power(false, spec), "$sku power OFF")
            for (bri in listOf(1, 50, 100)) {
                assertValid20ByteXorFrame(GoveePackets.brightness(bri, spec), "$sku brightness $bri")
            }
            val colorFrames = GoveePackets.colorFramesForSpec(255, 64, 128, spec)
            assertTrue("$sku colorFrames empty", colorFrames.isNotEmpty())
            if (spec.scheme == "h3010") {
                assertEquals("$sku h3010 must emit 3 frames", 3, colorFrames.size)
            }
            colorFrames.forEachIndexed { idx, frame ->
                assertValid20ByteXorFrame(frame, "$sku colorFrame[$idx]")
            }
            for (kelvin in listOf(2000, 4500, 9000)) {
                val cctFrames = GoveePackets.colorTempFramesForSpec(kelvin, spec)
                assertTrue("$sku cctFrames empty", cctFrames.isNotEmpty())
                cctFrames.forEachIndexed { idx, frame ->
                    assertValid20ByteXorFrame(frame, "$sku cct($kelvin)[$idx]")
                }
            }
            val rainbowFrames = GoveePackets.rainbowForSpec(spec)
            if (spec.segments > 1 && SegmentPolicy.width(spec.scheme) > 0 && !SegmentPolicy.addressable(spec)) {
                assertTrue("$sku must not advertise partially addressable rainbow", rainbowFrames.isEmpty())
            } else {
                assertTrue("$sku rainbow empty", rainbowFrames.isNotEmpty())
            }
            rainbowFrames.forEachIndexed { idx, frame ->
                assertValid20ByteXorFrame(frame, "$sku rainbow[$idx]")
            }
        }
    }

    @Test
    fun verifyGoveeSchemesExactWireBytes() {
        // H70D2 (h60a6, 10 segments -> mask 0x03FF -> ff 03 00)
        val h70d2 = GoveeDeviceCatalog.specFor("Govee_H70D2_7F0D")
        assertEquals("h60a6", h70d2.scheme)
        assertEquals(10, h70d2.segments)
        assertEquals(
            "33051501ff00000000000000ff03000000000021",
            GoveePackets.colorForSpec(255, 0, 0, h70d2).toHex()
        )

        // H6104 (legacy_02, 1..255 brightness) & H6105 (legacy_02, 20..254 brightness)
        val h6104 = GoveeDeviceCatalog.specFor("ihoment_H6104_6968")
        assertEquals("legacy_02", h6104.scheme)
        assertEquals(
            "330502ff000000000000000000000000000000cb",
            GoveePackets.colorForSpec(255, 0, 0, h6104).toHex()
        )
        val h6104Cct = GoveePackets.colorTempForSpec(2000, h6104)
        assertEquals(0x01, h6104Cct[6].toInt() and 0xFF)
        assertEquals(0xFF, h6104Cct[7].toInt() and 0xFF)
        assertEquals(0x8D, h6104Cct[8].toInt() and 0xFF)
        assertEquals(0x0B, h6104Cct[9].toInt() and 0xFF)
        assertEquals(255, GoveePackets.brightness(100, h6104)[2].toInt() and 0xFF)

        val h6105 = GoveeDeviceCatalog.specFor("Govee_H6105_1234")
        val briMin = GoveePackets.brightness(1, h6105)
        val briMax = GoveePackets.brightness(100, h6105)
        assertEquals(20, briMin[2].toInt() and 0xFF)
        assertEquals(254, briMax[2].toInt() and 0xFF)

        // h6006 & h6188 (0x05 0x0D)
        val h6006 = GoveeModelSpec("h6006", 0, 254, 20)
        assertEquals(0x0D, GoveePackets.colorForSpec(10, 20, 30, h6006)[2].toInt() and 0xFF)
        val h6006Cct = GoveePackets.colorTempForSpec(2000, h6006)
        assertEquals(0x0D, h6006Cct[2].toInt() and 0xFF)
        assertEquals(0xFF, h6006Cct[3].toInt() and 0xFF)
        assertEquals(0x8D, h6006Cct[4].toInt() and 0xFF)
        assertEquals(0x0B, h6006Cct[5].toInt() and 0xFF)

        val h6188 = GoveeModelSpec("h6188", 0, 100, 1)
        val h6188Cct = GoveePackets.colorTempForSpec(2000, h6188)
        assertEquals(0x0D, h6188Cct[2].toInt() and 0xFF)
        assertEquals(0xFF, h6188Cct[3].toInt() and 0xFF)
        assertEquals(0xFF, h6188Cct[4].toInt() and 0xFF)
        assertEquals(0xFF, h6188Cct[5].toInt() and 0xFF)

        // h6061 (mask at bytes 9..12, supports up to 32 panels)
        val h6061 = GoveeModelSpec("h6061", 20, 100, 1)
        val h6061Pkt = GoveePackets.colorForSpec(255, 0, 0, h6061)
        assertEquals(0xFF, h6061Pkt[9].toInt() and 0xFF)
        assertEquals(0xFF, h6061Pkt[10].toInt() and 0xFF)
        assertEquals(0x0F, h6061Pkt[11].toInt() and 0xFF)
        assertEquals(0x00, h6061Pkt[12].toInt() and 0xFF)

        // h3010 (3-frame 0xA3 + 0xA3 FF + 0x33 05 15 00)
        val h3010 = GoveeModelSpec("h3010", 15, 100, 1)
        val h3010Frames = GoveePackets.colorFramesForSpec(0, 255, 0, h3010)
        assertEquals(3, h3010Frames.size)
        assertEquals(0xA3, h3010Frames[0][0].toInt() and 0xFF)
        assertEquals(0xA3, h3010Frames[1][0].toInt() and 0xFF)
        assertEquals(0xFF, h3010Frames[1][1].toInt() and 0xFF)
        assertEquals("3305150000000000000000000000000000000023", h3010Frames[2].toHex())

        // kelvin_v9 (0x05 0x15 0x04 kHi kLo)
        val kv9 = GoveeModelSpec("kelvin_v9", 0, 100, 1)
        val kv9Pkt = GoveePackets.colorTempForSpec(3000, kv9)
        assertEquals(0x15, kv9Pkt[2].toInt() and 0xFF)
        assertEquals(0x04, kv9Pkt[3].toInt() and 0xFF)
        assertEquals((3000 shr 8) and 0xFF, kv9Pkt[4].toInt() and 0xFF)
        assertEquals(3000 and 0xFF, kv9Pkt[5].toInt() and 0xFF)

        // Special power modes
        assertEquals(0x11, GoveePackets.power(true, GoveeModelSpec("legacy_02", 0, 100, powerMode = "relay_outlet0"))[2].toInt() and 0xFF)
        assertEquals(0xF0, GoveePackets.power(false, GoveeModelSpec("legacy_02", 0, 100, powerMode = "relay_all"))[2].toInt() and 0xFF)
        assertEquals(0x02, GoveePackets.power(true, GoveeModelSpec("legacy_02", 0, 100, powerMode = "total_switch"))[1].toInt() and 0xFF)
        assertEquals(0x30, GoveePackets.power(true, GoveeModelSpec("legacy_02", 0, 100, powerMode = "light_switch"))[1].toInt() and 0xFF)
    }

    @Test
    fun verifyNonGoveeEcosystemProtocols() {
        // MohuanLED & BJ_LED_M
        val mohuan = GoveeDeviceCatalog.specFor("BJ_LED")
        val mohuanM = GoveeDeviceCatalog.specFor("BJ_LED_M_01")
        assertEquals("mohuan", mohuan.scheme)
        assertEquals("mohuan_m", mohuanM.scheme)
        assertEquals("6996020101", GoveePackets.power(true, mohuan).toHex())
        assertEquals("6996060101", GoveePackets.power(true, mohuanM).toHex())
        assertEquals("6996020100", GoveePackets.power(false, mohuanM).toHex())
        assertEquals("69960502ff0080", GoveePackets.colorForSpec(255, 0, 128, mohuan).toHex())
        assertEquals(22, GoveePackets.MOHUAN_SCENES.size)

        // LotusLamp X, BLEDWCT & MELK Symphony
        val lotus = GoveeDeviceCatalog.specFor("ELK-BLEDOM")
        val lotusWct = GoveeDeviceCatalog.specFor("ELK-BLEDWCT")
        val melk = GoveeDeviceCatalog.specFor("MELK-OA10")
        assertEquals("lotus", lotus.scheme)
        assertEquals("lotus_wct", lotusWct.scheme)
        assertEquals("melk", melk.scheme)
        assertEquals("7e0704ff00010201ef", GoveePackets.power(true, lotus).toHex())
        assertEquals("7e07040000000201ef", GoveePackets.power(false, lotus).toHex())
        assertEquals("7e070503ff800010ef", GoveePackets.colorForSpec(255, 128, 0, lotus).toHex())
        assertEquals("7e070232ffffff00ef", GoveePackets.speedForSpec(50, lotus)!!.toHex())
        assertEquals("7e07050264000201ef", GoveePackets.colorTempForSpec(2000, lotusWct).toHex())
        assertEquals("7e07030106ffff00ef", GoveePackets.melkMode(1).toHex())

        // Triones / HappyLighting
        val triones = GoveeDeviceCatalog.specFor("Triones-AABB")
        assertEquals("triones", triones.scheme)
        assertEquals("cc2333", GoveePackets.power(true, triones).toHex())
        assertEquals("cc2433", GoveePackets.power(false, triones).toHex())
        assertEquals("5600ff0000f0aa", GoveePackets.colorForSpec(0, 255, 0, triones).toHex())
        assertEquals("bb250844", GoveePackets.trionesScene(0x25, 0x08).toHex())

        // SP110E
        val sp110e = GoveeDeviceCatalog.specFor("SP110E")
        assertEquals("sp110e", sp110e.scheme)
        assertEquals("000000aa", GoveePackets.power(true, sp110e).toHex())
        assertEquals("000000ab", GoveePackets.power(false, sp110e).toHex())
        assertEquals("ff00001e", GoveePackets.colorForSpec(255, 0, 0, sp110e).toHex())
        assertEquals("00000006", GoveePackets.sp110eScene(-1).toHex())
        assertEquals("7800002c", GoveePackets.sp110eScene(200).toHex())

        // BanlanX variants
        val sp611e = GoveeDeviceCatalog.specFor("SP611E")
        val sp601e = GoveeDeviceCatalog.specFor("SP601E")
        val sp608e = GoveeDeviceCatalog.specFor("SP608E")
        val sp630e = GoveeDeviceCatalog.specFor("SP630E")
        assertEquals("banlanx", sp611e.scheme)
        assertEquals("banlanx601", sp601e.scheme)
        assertEquals("banlanx60x", sp608e.scheme)
        assertEquals("banlanx630", sp630e.scheme)
        assertEquals("a0620101", GoveePackets.power(true, sp611e).toHex())
        assertEquals("a06904ff0000ff", GoveePackets.colorForSpec(255, 0, 0, sp611e).toHex())
        assertEquals("aa22020101", GoveePackets.power(true, sp601e).toHex())
        assertEquals("888202ff00", GoveePackets.power(false, sp608e).toHex())
        assertEquals("53500001000101", GoveePackets.power(true, sp630e).toHex())

        // Playbulb (4-byte solid color vs 8-byte effect)
        val playbulb = GoveeDeviceCatalog.specFor("MIPOW PLAYBULB")
        assertEquals("playbulb", playbulb.scheme)
        assertEquals(4, GoveePackets.colorForSpec(255, 0, 0, playbulb).size)
        assertEquals("00ff0000", GoveePackets.colorForSpec(255, 0, 0, playbulb).toHex())
        val pbRainbow = GoveePackets.rainbowForSpec(playbulb).single()
        assertEquals(8, pbRainbow.size)
        assertEquals("00ff000003000a00", pbRainbow.toHex())
    }
}
