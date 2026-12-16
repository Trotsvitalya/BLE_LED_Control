package com.govee.withoutapp

import kotlin.math.floor
import kotlin.math.roundToInt

/** Public plaintext packet facts: docs/PROTOCOL_SOURCES.md. Unsupported dialects fail closed. */
object GoveePackets {
    const val GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    const val GOVEE_WRITE_UUID = "00010203-0405-0607-0809-0a0b0c0d2b11"
    const val GOVEE_NOTIFY_UUID = "00010203-0405-0607-0809-0a0b0c0d2b10"
    const val CCCD_UUID = "00002902-0000-1000-8000-00805f9b34fb"
    const val FFE0_SERVICE_UUID = "0000ffe0-0000-1000-8000-00805f9b34fb"
    const val FFE1_WRITE_UUID = "0000ffe1-0000-1000-8000-00805f9b34fb"

    fun buildFrame(header: Int, cmd: Int, vararg payload: Int): ByteArray {
        require(header in 0..255 && cmd in 0..255 && payload.size <= 17 && payload.all { it in 0..255 })
        val frame = ByteArray(20)
        frame[0] = header.toByte(); frame[1] = cmd.toByte()
        payload.forEachIndexed { index, value -> frame[index + 2] = value.toByte() }
        frame[19] = frame.take(19).fold(0) { xor, b -> xor xor (b.toInt() and 255) }.toByte()
        return frame
    }
    fun buildPacket(cmd: Int, vararg payload: Int) = buildFrame(0x33, cmd, *payload)
    private fun supported(spec: GoveeModelSpec) = require(spec.scheme in setOf("legacy_02", "h60a6"))
    fun power(on: Boolean) = buildPacket(1, if (on) 1 else 0)
    fun power(on: Boolean, spec: GoveeModelSpec): ByteArray { supported(spec); return power(on) }
    fun brightness(percent: Int, spec: GoveeModelSpec): ByteArray {
        supported(spec)
        val value = (percent.coerceIn(1, 100) * spec.brightnessMax / 100.0).roundToInt().coerceIn(1, spec.brightnessMax)
        return buildPacket(4, value)
    }
    fun colorFramesForSpec(r: Int, g: Int, b: Int, spec: GoveeModelSpec): List<ByteArray> {
        supported(spec)
        val rgb = intArrayOf(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        return listOf(if (spec.scheme == "legacy_02") buildPacket(5, 2, *rgb, 0)
        else buildPacket(5, 0x15, 1, *rgb, 0, 0, 0, 0, 0, 0xFF, 0x7F))
    }
    fun colorForSpec(r: Int, g: Int, b: Int, spec: GoveeModelSpec) = colorFramesForSpec(r, g, b, spec).single()
    fun hsvToRgb(h: Float, s: Float, v: Float): Triple<Int, Int, Int> {
        require(h.isFinite() && s.isFinite() && v.isFinite())
        val hue = ((h % 360 + 360) % 360) / 60
        val saturation = s.coerceIn(0f, 1f); val value = v.coerceIn(0f, 1f)
        val chroma = value * saturation
        val x = chroma * (1 - kotlin.math.abs(hue % 2 - 1)); val m = value - chroma
        val components = when (floor(hue.toDouble()).toInt()) {
            0 -> floatArrayOf(chroma, x, 0f); 1 -> floatArrayOf(x, chroma, 0f)
            2 -> floatArrayOf(0f, chroma, x); 3 -> floatArrayOf(0f, x, chroma)
            4 -> floatArrayOf(x, 0f, chroma); else -> floatArrayOf(chroma, 0f, x)
        }.map { ((it + m) * 255).roundToInt().coerceIn(0, 255) }
        return Triple(components[0], components[1], components[2])
    }
}
