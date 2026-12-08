package com.govee.withoutapp

import android.graphics.Color

object GoveePackets {
    val GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    val GOVEE_WRITE_UUID   = "00010203-0405-0607-0809-0a0b0c0d2b11"
    val GOVEE_NOTIFY_UUID  = "00010203-0405-0607-0809-0a0b0c0d2b10"
    val CCCD_UUID          = "00002902-0000-1000-8000-00805f9b34fb"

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

    fun brightness(percent: Int, spec: GoveeModelSpec): ByteArray {
        val p = percent.coerceIn(1, 100)
        val raw = if (spec.brightnessMax <= 100) p else (p * spec.brightnessMax / 100)
        return buildPacket(0x04, raw)
    }

    fun colorStandard(r: Int, g: Int, b: Int): ByteArray =
        buildPacket(0x05, 0x02, r, g, b)

    fun colorRgbicMask(r: Int, g: Int, b: Int, mask: Int): ByteArray =
        buildPacket(
            0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            mask and 0xFF,
            (mask shr 8) and 0xFF,
            (mask shr 16) and 0xFF
        )

    fun colorRgbic0b(r: Int, g: Int, b: Int, mask: Int): ByteArray =
        buildPacket(
            0x05, 0x0B,
            r, g, b,
            mask and 0xFF,
            (mask shr 8) and 0xFF
        )

    fun colorForSpec(r: Int, g: Int, b: Int, spec: GoveeModelSpec, maskOverride: Int? = null): ByteArray {
        val segs = if (spec.segments > 0) spec.segments else 10
        val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
        val mask = maskOverride ?: fullMask
        return when (spec.scheme) {
            "h60a6", "h3010", "h6061" -> colorRgbicMask(r, g, b, mask)
            "h61a8" -> colorRgbic0b(r, g, b, mask)
            else -> colorStandard(r, g, b)
        }
    }

    fun rainbowForSpec(spec: GoveeModelSpec): List<ByteArray> {
        if (spec.segments <= 1 || spec.scheme !in setOf("h60a6", "h61a8", "h3010", "h6061")) {
            return listOf(sceneLegacy(0x11))
        }
        val n = spec.segments.coerceAtMost(24)
        val out = ArrayList<ByteArray>(n)
        for (idx in 0 until n) {
            val hsv = floatArrayOf((idx * 360f / n), 1.0f, 1.0f)
            val c = Color.HSVToColor(hsv)
            val pkt = if (spec.scheme == "h61a8") {
                colorRgbic0b(Color.red(c), Color.green(c), Color.blue(c), 1 shl idx)
            } else {
                colorRgbicMask(Color.red(c), Color.green(c), Color.blue(c), 1 shl idx)
            }
            out.add(pkt)
        }
        return out
    }

    fun colorTempForSpec(kelvin: Int, spec: GoveeModelSpec): ByteArray {
        val k = kelvin.coerceIn(2000, 9000)
        val kHi = (k shr 8) and 0xFF
        val kLo = k and 0xFF
        val segs = if (spec.segments > 0) spec.segments else 10
        val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
        return if (spec.scheme in setOf("h60a6", "h61a8", "h3010", "h6061")) {
            buildPacket(
                0x05, 0x15, 0x01,
                0xFF, 0xFF, 0xFF,
                kHi, kLo,
                0x00, 0x00, 0x00,
                fullMask and 0xFF,
                (fullMask shr 8) and 0xFF,
                (fullMask shr 16) and 0xFF
            )
        } else {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            buildPacket(0x05, 0x02, r, g, b, 0x01, r, g, b)
        }
    }

    fun sceneLegacy(sceneId: Int): ByteArray = buildPacket(0x05, 0x04, sceneId)
}
