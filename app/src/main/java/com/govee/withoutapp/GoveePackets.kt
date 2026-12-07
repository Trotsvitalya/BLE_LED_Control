package com.govee.withoutapp

object GoveePackets {
    val GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    val GOVEE_WRITE_UUID   = "00010203-0405-0607-0809-0a0b0c0d2b11"

    val FFE0_SERVICE_UUID  = "0000ffe0-0000-1000-8000-00805f9b34fb"
    val FFE1_WRITE_UUID    = "0000ffe1-0000-1000-8000-00805f9b34fb"

    fun buildPacket(cmd: Int, vararg payload: Int): ByteArray {
        val buf = ByteArray(20)
        buf[0] = 0x33.toByte()
        buf[1] = (cmd and 0xFF).toByte()
        for (i in payload.indices) {
            if (2 + i >= 19) break
            buf[2 + i] = (payload[i] and 0xFF).toByte()
        }
        var xor = 0
        for (i in 0 until 19) {
            xor = xor xor (buf[i].toInt() and 0xFF)
        }
        buf[19] = (xor and 0xFF).toByte()
        return buf
    }

    fun power(on: Boolean): ByteArray = buildPacket(0x01, if (on) 0x01 else 0x00)

    fun brightness(percent: Int, isH70D2: Boolean): ByteArray {
        val p = percent.coerceIn(1, 100)
        val raw = if (isH70D2) p else (p * 255 / 100)
        return buildPacket(0x04, raw)
    }

    fun colorStandard(r: Int, g: Int, b: Int): ByteArray =
        buildPacket(0x05, 0x02, r, g, b)

    fun colorRgbic10(r: Int, g: Int, b: Int): ByteArray =
        buildPacket(
            0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            0xFF, 0x03
        )
}
