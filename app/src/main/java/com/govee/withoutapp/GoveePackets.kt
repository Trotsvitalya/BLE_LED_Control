package com.govee.withoutapp

import android.graphics.Color

object GoveePackets {
    val GOVEE_SERVICE_UUID = "00010203-0405-0607-0809-0a0b0c0d1910"
    val GOVEE_WRITE_UUID   = "00010203-0405-0607-0809-0a0b0c0d2b11"
    val GOVEE_NOTIFY_UUID  = "00010203-0405-0607-0809-0a0b0c0d2b10"
    val CCCD_UUID          = "00002902-0000-1000-8000-00805f9b34fb"

    val FFE0_SERVICE_UUID   = "0000ffe0-0000-1000-8000-00805f9b34fb"
    val FFE1_WRITE_UUID     = "0000ffe1-0000-1000-8000-00805f9b34fb"

    val MOHUAN_SERVICE_UUID = "0000eea0-0000-1000-8000-00805f9b34fb"
    val MOHUAN_WRITE_UUID   = "0000ee01-0000-1000-8000-00805f9b34fb"

    val LOTUS_SERVICE_UUID  = "0000fff0-0000-1000-8000-00805f9b34fb"
    val LOTUS_WRITE_UUID    = "0000fff3-0000-1000-8000-00805f9b34fb"
    val LOTUS_NOTIFY_UUID   = "0000fff4-0000-1000-8000-00805f9b34fb"
    val PLAYBULB_WRITE_UUID = "0000fffc-0000-1000-8000-00805f9b34fb"

    val TRIONES_WRITE_UUIDS = listOf(
        "0000ff01-0000-1000-8000-00805f9b34fb",
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffd9-0000-1000-8000-00805f9b34fb",
        "0000ffe9-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    )

    val TRIONES_SCENES = listOf(
        "7-Color Cross Fade" to 0x25,
        "Red Gradual" to 0x26,
        "Green Gradual" to 0x27,
        "Blue Gradual" to 0x28,
        "Yellow Gradual" to 0x29,
        "Cyan Gradual" to 0x2A,
        "Purple Gradual" to 0x2B,
        "White Gradual" to 0x2C,
        "Red-Green Cross Fade" to 0x2D,
        "Red-Blue Cross Fade" to 0x2E,
        "Green-Blue Cross Fade" to 0x2F,
        "7-Color Strobe" to 0x30,
        "Red Strobe" to 0x31,
        "Green Strobe" to 0x32,
        "Blue Strobe" to 0x33,
        "Yellow Strobe" to 0x34,
        "Cyan Strobe" to 0x35,
        "Purple Strobe" to 0x36,
        "White Strobe" to 0x37,
        "7-Color Jump" to 0x38
    )

    val SP110E_SCENES = listOf(
        "Автоцикл (всі ефекти)" to 0xFC,
        "Веселка" to 0x01,
        "Хвиля веселки" to 0x02,
        "Перелив 7 кольорів" to 0x07,
        "Вогник" to 0x0A,
        "Метеор" to 0x14,
        "Дихання" to 0x1E
    )

    val MELK_MODES = listOf(
        "Magic Forward" to 1,
        "Magic Back" to 2,
        "7-Color Transition Forward" to 3,
        "7-Color Transition Back" to 4,
        "RGB Light & Shade" to 5,
        "Colorful Tail Forward" to 23,
        "Colorful Tail Back" to 24,
        "Colorful Water Forward" to 39,
        "Colorful Water Back" to 40,
        "Colorful Closing" to 57,
        "Colorful Curtain" to 58,
        "Colorful Pursuit" to 77,
        "Fluttering in Colors" to 83,
        "Running in 7 Colors" to 103,
        "White-Blue-White Flow" to 147,
        "Red-White-Red Flow" to 155,
        "Colorful Brush" to 181,
        "Colorful Painting Closing" to 187,
        "RGB Salad Screen" to 190,
        "7-Color Gradient" to 199,
        "Colorful Energy" to 212
    )

    val MELK_SCENES = listOf(
        "Scene: Sunrise" to 1,
        "Scene: Sunset" to 2,
        "Scene: Fireworks" to 5,
        "Scene: Party" to 6,
        "Scene: Starry Sky" to 8,
        "Scene: Disco" to 10,
        "Scene: Rainbow" to 11,
        "Scene: Christmas" to 13,
        "Scene: Ocean" to 16,
        "Scene: Fire" to 24,
        "Scene: Lightning" to 25,
        "Scene: Meteor" to 154
    )

    val LOTUS_SCENES = listOf(
        "7-Color Gradient" to 0x8A,
        "3-Color Gradient" to 0x89,
        "7-Color Jump" to 0x88,
        "3-Color Jump" to 0x87,
        "7-Color Breathe" to 0xA2,
        "7-Color Strobe" to 0x95,
        "3-Color Strobe" to 0xA1,
        "Red Gradient" to 0x8B,
        "Green Gradient" to 0x8C,
        "Blue Gradient" to 0x8D,
        "Yellow Gradient" to 0x8E,
        "Cyan Gradient" to 0x8F,
        "Purple Gradient" to 0x90,
        "White Gradient" to 0x91,
        "Red-Green Gradient" to 0x92,
        "Red-Blue Gradient" to 0x93,
        "Green-Blue Gradient" to 0x94,
        "Red Strobe" to 0x96,
        "Green Strobe" to 0x97,
        "Blue Strobe" to 0x98,
        "Yellow Strobe" to 0x99,
        "Cyan Strobe" to 0x9A,
        "Purple Strobe" to 0x9B,
        "White Strobe" to 0x9C,
        "Sunrise Effect" to 0x9D,
        "Sunset Effect" to 0x9E,
        "Current Color Gradient" to 0xAD,
        "Current Color Strobe" to 0x9F,
        "Random Rhythm" to 0xAF,
        "Working" to 0xE1,
        "Reading" to 0xE2,
        "Cool & Warm Gradient" to 0xE3,
        "Cool & Warm Jump" to 0xE4
    )

    val MOHUAN_SCENES = listOf(
        "Плавний перелив (7 кольорів)" to 0x00,
        "Пульсація (RGB)" to 0x01,
        "Стробоскоп (7 кольорів)" to 0x02,
        "Плавне згасання" to 0x03,
        "Різка веселка" to 0x04,
        "Плавна веселка" to 0x05,
        "Червоний строб" to 0x06,
        "Зелений строб" to 0x07,
        "Синій строб" to 0x08
    )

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

    fun power(on: Boolean, spec: GoveeModelSpec): ByteArray {
        if (spec.scheme == "mohuan") {
            return if (on) {
                byteArrayOf(0x69, 0x96.toByte(), 0x06, 0x01, 0x01)
            } else {
                byteArrayOf(0x69, 0x96.toByte(), 0x02, 0x01, 0x00)
            }
        }
        if (spec.scheme == "lotus" || spec.scheme == "melk") {
            return lotusPacket(0x07, 0x04, if (on) 0x01 else 0x00, 0xFF, 0xFF, 0xFF, 0x00)
        }
        if (spec.scheme == "triones") {
            return byteArrayOf(0xCC.toByte(), if (on) 0x23 else 0x24, 0x33)
        }
        if (spec.scheme == "sp110e") {
            return byteArrayOf(0x00, 0x00, 0x00, if (on) 0xAA.toByte() else 0xAB.toByte())
        }
        if (spec.scheme == "banlanx") {
            return banlanxPacket(0x11, 0x04, if (on) 0x01 else 0x00)
        }
        if (spec.scheme == "playbulb") {
            return if (on) {
                byteArrayOf(0xFF.toByte(), 0x00, 0x00, 0x00)
            } else {
                byteArrayOf(0x00, 0x00, 0x00, 0x00)
            }
        }
        return power(on)
    }

    fun banlanxPacket(cmd: Int, len: Int, vararg payload: Int): ByteArray {
        val raw = ByteArray(3 + payload.size)
        raw[0] = 0xA0.toByte()
        raw[1] = (cmd and 0xFF).toByte()
        raw[2] = (len and 0xFF).toByte()
        for (i in payload.indices) {
            raw[3 + i] = (payload[i] and 0xFF).toByte()
        }
        var crc = 0xFFFF
        for (b in raw) {
            crc = crc xor (b.toInt() and 0xFF)
            for (bit in 0 until 8) {
                crc = if ((crc and 1) != 0) (crc ushr 1) xor 0xA001 else (crc ushr 1)
            }
        }
        return raw + byteArrayOf((crc and 0xFF).toByte(), ((crc ushr 8) and 0xFF).toByte())
    }

    fun supportsSpeed(spec: GoveeModelSpec): Boolean =
        spec.scheme in setOf("mohuan", "lotus", "melk", "triones", "sp110e", "playbulb")

    fun speedForSpec(
        percent: Int,
        spec: GoveeModelSpec,
        lastMode: Int? = null,
        lastRgb: Triple<Int, Int, Int> = Triple(255, 0, 0)
    ): ByteArray? {
        val p = percent.coerceIn(1, 100)
        return when (spec.scheme) {
            "lotus", "melk" -> lotusPacket(0x04, 0x02, p, 0xFF, 0xFF, 0xFF, 0x00)
            "sp110e" -> byteArrayOf((p * 255 / 100).coerceIn(1, 255).toByte(), 0x00, 0x00, 0x03)
            "mohuan" -> mohuanScene(lastMode ?: 0x05, (10 - (p * 9 / 100)).coerceIn(1, 10))
            "triones" -> trionesScene(lastMode ?: 0x25, (31 - (p * 30 / 100)).coerceIn(1, 31))
            "playbulb" -> byteArrayOf(
                0x00,
                lastRgb.first.toByte(),
                lastRgb.second.toByte(),
                lastRgb.third.toByte(),
                0x03, 0x00,
                (100 - p).coerceIn(1, 100).toByte(),
                0x00
            )
            else -> null
        }
    }

    fun tvCameraPickerMode(): ByteArray =
        byteArrayOf(0x7E, 0x05, 0x31, 0x01, 0x07, 0xFF.toByte(), 0xFF.toByte(), 0x01, 0xEF.toByte())

    fun tvCameraRequestSync(): ByteArray =
        byteArrayOf(
            0xAA.toByte(), 0xBB.toByte(), 0x01, 0x00, 0x00, 0x01, 0x00, 0x00,
            0x01, 0x00, 0x00, 0xFF.toByte(), 0xFF.toByte(), 0xCC.toByte(), 0xDD.toByte()
        )

    fun tvLedDirection(clockwise: Boolean): ByteArray =
        byteArrayOf(
            0x7E, 0x04, 0xC0.toByte(), if (clockwise) 0x00 else 0x01,
            0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xEF.toByte()
        )

    fun playbulbColor(r: Int, g: Int, b: Int): ByteArray =
        byteArrayOf(
            0x00,
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte()
        )

    fun trionesColor(r: Int, g: Int, b: Int): ByteArray =
        byteArrayOf(
            0x56,
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte(),
            0x00,
            0xF0.toByte(),
            0xAA.toByte()
        )

    fun trionesScene(modeId: Int, speed: Int = 0x08): ByteArray =
        byteArrayOf(
            0xBB.toByte(),
            modeId.coerceIn(0, 255).toByte(),
            speed.coerceIn(1, 31).toByte(),
            0x44
        )

    fun sp110eColor(r: Int, g: Int, b: Int): ByteArray =
        byteArrayOf(
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte(),
            0x1E
        )

    fun sp110eScene(modeId: Int): ByteArray =
        byteArrayOf(modeId.coerceIn(1, 255).toByte(), 0x00, 0x00, 0x2C)

    fun lotusPacket(
        len: Int,
        cmd: Int,
        b3: Int = 0xFF,
        b4: Int = 0xFF,
        b5: Int = 0xFF,
        b6: Int = 0xFF,
        b7: Int = 0x00
    ): ByteArray = byteArrayOf(
        0x7E,
        (len and 0xFF).toByte(),
        (cmd and 0xFF).toByte(),
        (b3 and 0xFF).toByte(),
        (b4 and 0xFF).toByte(),
        (b5 and 0xFF).toByte(),
        (b6 and 0xFF).toByte(),
        (b7 and 0xFF).toByte(),
        0xEF.toByte()
    )

    fun lotusColor(r: Int, g: Int, b: Int): ByteArray =
        lotusPacket(0x07, 0x05, 0x03, r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255), 0x10)

    fun lotusScene(modeId: Int): ByteArray =
        lotusPacket(0x07, 0x03, modeId, 0x03, 0xFF, 0xFF, 0x00)

    fun melkMode(modeId: Int): ByteArray =
        lotusPacket(0x07, 0x03, modeId, 0x06, 0xFF, 0xFF, 0x00)

    fun melkScene(sceneId: Int): ByteArray =
        lotusPacket(0x07, 0x31, sceneId, 0x07, 0xFF, 0xFF, 0x00)

    fun mohuanColor(r: Int, g: Int, b: Int): ByteArray =
        byteArrayOf(
            0x69,
            0x96.toByte(),
            0x05,
            0x02,
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte(),
            0x7F
        )

    fun mohuanScene(modeId: Int, speed: Int = 0x04): ByteArray =
        byteArrayOf(
            0x69,
            0x96.toByte(),
            0x03,
            0x03,
            modeId.coerceIn(0, 255).toByte(),
            speed.coerceIn(1, 10).toByte()
        )

    fun brightness(
        percent: Int,
        spec: GoveeModelSpec,
        lastRgb: Triple<Int, Int, Int> = Triple(255, 255, 255)
    ): ByteArray {
        val p = percent.coerceIn(1, 100)
        if (spec.scheme == "banlanx") {
            return banlanxPacket(0x13, 0x04, p)
        }
        if (spec.scheme == "playbulb") {
            val scale = p / 100f
            return playbulbColor(
                (lastRgb.first * scale).toInt(),
                (lastRgb.second * scale).toInt(),
                (lastRgb.third * scale).toInt()
            )
        }
        if (spec.scheme == "sp110e") {
            val bri = (p * 255 / 100).coerceIn(1, 255)
            return byteArrayOf(bri.toByte(), 0x00, 0x00, 0x2A)
        }
        if (spec.scheme == "triones") {
            val scale = p / 100f
            return trionesColor(
                (lastRgb.first * scale).toInt(),
                (lastRgb.second * scale).toInt(),
                (lastRgb.third * scale).toInt()
            )
        }
        if (spec.scheme == "lotus" || spec.scheme == "melk") {
            return lotusPacket(0x04, 0x01, p, 0xFF, 0xFF, 0xFF, 0x00)
        }
        if (spec.scheme == "mohuan") {
            val scale = p / 100f
            return mohuanColor(
                (lastRgb.first * scale).toInt(),
                (lastRgb.second * scale).toInt(),
                (lastRgb.third * scale).toInt()
            )
        }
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
        if (spec.scheme == "banlanx") {
            return banlanxPacket(0x15, 0x06, r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        }
        if (spec.scheme == "playbulb") {
            return playbulbColor(r, g, b)
        }
        if (spec.scheme == "sp110e") {
            return sp110eColor(r, g, b)
        }
        if (spec.scheme == "triones") {
            return trionesColor(r, g, b)
        }
        if (spec.scheme == "lotus" || spec.scheme == "melk") {
            return lotusColor(r, g, b)
        }
        if (spec.scheme == "mohuan") {
            return mohuanColor(r, g, b)
        }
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
        if (spec.scheme == "playbulb") {
            return listOf(byteArrayOf(0x00, 0xFF.toByte(), 0x00, 0x00, 0x03, 0x00, 0x0A, 0x00))
        }
        if (spec.scheme == "sp110e") {
            return listOf(sp110eScene(0x01))
        }
        if (spec.scheme == "triones") {
            return listOf(trionesScene(0x25, 0x08))
        }
        if (spec.scheme == "melk") {
            return listOf(melkMode(1))
        }
        if (spec.scheme == "lotus") {
            return listOf(lotusScene(0x8A))
        }
        if (spec.scheme == "mohuan") {
            return listOf(mohuanScene(0x05, 0x04))
        }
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
        if (spec.scheme == "banlanx") {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            return banlanxPacket(0x15, 0x06, r, g, b)
        }
        if (spec.scheme == "playbulb") {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            return playbulbColor(r, g, b)
        }
        if (spec.scheme == "sp110e" || spec.scheme == "triones") {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            return if (spec.scheme == "sp110e") sp110eColor(r, g, b) else trionesColor(r, g, b)
        }
        if (spec.scheme == "lotus" || spec.scheme == "melk") {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            return lotusColor(r, g, b)
        }
        if (spec.scheme == "mohuan") {
            val ratio = (k - 2000) / 7000f
            val r = 255
            val g = (140 + (115 * ratio)).toInt().coerceIn(0, 255)
            val b = (40 + (215 * ratio)).toInt().coerceIn(0, 255)
            return mohuanColor(r, g, b)
        }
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
            colorStandard(r, g, b)
        }
    }

    fun sceneLegacy(sceneId: Int): ByteArray = buildPacket(0x05, 0x04, sceneId)

    fun goveeVideoMode(game: Boolean = false, part: Boolean = false): ByteArray =
        buildPacket(0x05, 0x00, if (game) 0x01 else 0x00, if (part) 0x01 else 0x00)

    fun goveeMusicClassic(mode: Int = 0x01): ByteArray = buildPacket(0x05, 0x01, mode)

    fun goveeMusicMic(mode: Int = 0x01, sens: Int = 0x50): ByteArray = buildPacket(0x05, 0x05, mode, sens)

    fun goveeMusicNew(mode: Int = 0x01, sens: Int = 0x50): ByteArray = buildPacket(0x05, 0x13, mode, sens)
}
