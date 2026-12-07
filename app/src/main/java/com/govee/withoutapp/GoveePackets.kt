package com.govee.withoutapp

import android.graphics.Color

object GoveePackets {
    val GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    val GOVEE_WRITE_UUID   = "00010203-0405-0607-0809-0a0b0c0d2b11"

    val FFE0_SERVICE_UUID  = "0000ffe0-0000-1000-8000-00805f9b34fb"
    val FFE1_WRITE_UUID    = "0000ffe1-0000-1000-8000-00805f9b34fb"

    val LEGACY_SCENES = listOf(
        "Схід сонця" to 0x00,
        "Захід сонця" to 0x01,
        "Кіно" to 0x04,
        "Романтика" to 0x07,
        "Мерехтіння" to 0x08,
        "Свічка" to 0x09,
        "Сніжинка" to 0x0F,
        "Веселка" to 0x11
    )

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

    fun colorRgbic(r: Int, g: Int, b: Int, segmentMask: Int = 0x03FF): ByteArray =
        buildPacket(
            0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            segmentMask and 0xFF,
            (segmentMask shr 8) and 0xFF
        )

    fun rainbow10Segments(): List<ByteArray> {
        val out = ArrayList<ByteArray>(10)
        for (idx in 0 until 10) {
            val hsv = floatArrayOf((idx * 36f), 1.0f, 1.0f)
            val c = Color.HSVToColor(hsv)
            val mask = 1 shl idx
            out.add(colorRgbic(Color.red(c), Color.green(c), Color.blue(c), mask))
        }
        return out
    }

    fun colorTemp(kelvin: Int, isH70D2: Boolean): ByteArray {
        val k = kelvin.coerceIn(2000, 9000)
        val kHi = (k shr 8) and 0xFF
        val kLo = k and 0xFF
        return if (isH70D2) {
            // h60a6 white-slot CCT frame
            buildPacket(
                0x05, 0x15, 0x01,
                0xFF, 0xFF, 0xFF,
                kHi, kLo,
                0x00, 0x00, 0x00,
                0xFF, 0x03
            )
        } else {
            // Standard white mode with warm-to-cool RGB fallback
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            buildPacket(0x05, 0x02, r, g, b, 0x01, r, g, b)
        }
    }

    fun sceneLegacy(sceneId: Int): ByteArray = buildPacket(0x05, 0x04, sceneId)
}
