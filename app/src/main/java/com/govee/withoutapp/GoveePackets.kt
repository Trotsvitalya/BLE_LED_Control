package com.govee.withoutapp

import kotlin.math.abs
import kotlin.math.roundToInt

object GoveePackets {
    const val GOVEE_SERVICE_UUID    = "00010203-0405-0607-0809-0a0b0c0d1910"
    const val GOVEE_WRITE_UUID      = "00010203-0405-0607-0809-0a0b0c0d2b11"
    const val GOVEE_NOTIFY_UUID     = "00010203-0405-0607-0809-0a0b0c0d2b10"
    const val CCCD_UUID             = "00002902-0000-1000-8000-00805f9b34fb"

    const val FFE0_SERVICE_UUID     = "0000ffe0-0000-1000-8000-00805f9b34fb"
    const val E0FF_SERVICE_UUID     = "0000e0ff-0000-1000-8000-00805f9b34fb"
    const val FFE1_WRITE_UUID       = "0000ffe1-0000-1000-8000-00805f9b34fb"

    const val MOHUAN_SERVICE_UUID   = "0000eea0-0000-1000-8000-00805f9b34fb"
    const val MOHUAN_WRITE_UUID     = "0000ee01-0000-1000-8000-00805f9b34fb"

    const val LOTUS_SERVICE_UUID    = "0000fff0-0000-1000-8000-00805f9b34fb"
    const val LOTUS_WRITE_UUID      = "0000fff3-0000-1000-8000-00805f9b34fb"
    const val LOTUS_NOTIFY_UUID     = "0000fff4-0000-1000-8000-00805f9b34fb"

    const val PLAYBULB_SERVICE_UUID = "0000ff02-0000-1000-8000-00805f9b34fb"
    const val PLAYBULB_WRITE_UUID   = "0000fffc-0000-1000-8000-00805f9b34fb"
    const val PLAYBULB_EFFECT_UUID  = "0000fffb-0000-1000-8000-00805f9b34fb"

    val TRIONES_SERVICE_UUIDS = listOf(
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    )

    val TRIONES_WRITE_UUIDS = listOf(
        "0000ffd9-0000-1000-8000-00805f9b34fb",
        "0000ffe9-0000-1000-8000-00805f9b34fb",
        "0000ff01-0000-1000-8000-00805f9b34fb",
        "0000ffd5-0000-1000-8000-00805f9b34fb",
        "0000ffe5-0000-1000-8000-00805f9b34fb"
    )

    // Official Govee 2000K..9000K (100K step) RGB tint lookup table (Constant.getTemColorByKelvin)
    private val KELVIN_TINTS = intArrayOf(
        0xFF8D0B, 0xFF921D, 0xFF9829, 0xFF9D33, 0xFFA23C, 0xFFA645, 0xFFAA4D, 0xFFAE54,
        0xFFB25B, 0xFFB662, 0xFFB969, 0xFFBD6F, 0xFFC076, 0xFFC37C, 0xFFC682, 0xFFC987,
        0xFFCB8D, 0xFFCE92, 0xFFD097, 0xFFD39C, 0xFFD5A1, 0xFFD7A6, 0xFFD9AB, 0xFFDBAF,
        0xFFDDB4, 0xFFDFB8, 0xFFE1BC, 0xFFE2C0, 0xFFE4C4, 0xFFE5C8, 0xFFE7CC, 0xFFE8D0,
        0xFFEAD3, 0xFFEBD7, 0xFFEDDA, 0xFFEEDE, 0xFFEFE1, 0xFFF0E4, 0xFFF1E7, 0xFFF3EA,
        0xFFF4ED, 0xFFF5F0, 0xFFF6F3, 0xFFF7F7, 0xFFF8F8, 0xFFF9FB, 0xFFF9FD, 0xFEFAFF,
        0xFCF8FF, 0xFAF7FF, 0xF7F5FF, 0xF5F4FF, 0xF3F3FF, 0xF1F1FF, 0xEFF0FF, 0xEEEFFF,
        0xECEEFF, 0xEAEDFF, 0xE9ECFF, 0xE7EAFF, 0xE5E9FF, 0xE4E9FF, 0xE3E8FF, 0xE1E7FF,
        0xE0E6FF, 0xDFE5FF, 0xDDE4FF, 0xDCE3FF, 0xDBE2FF, 0xDAE2FF, 0xD9E1FF
    )

    fun tintForKelvin(kelvin: Int): Triple<Int, Int, Int> {
        val snapped = (((kelvin.coerceIn(2000, 9000) + 50) / 100) * 100).coerceIn(2000, 9000)
        val idx = (snapped - 2000) / 100
        val rgb = KELVIN_TINTS[idx]
        return Triple((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
    }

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

    // SP110E presets (1..120 via opcode 0x2C; -1 = Auto-Cycle all effects via opcode 0x06)
    val SP110E_SCENES = listOf(
        "Auto-Cycle (All Effects)" to -1,
        "Rainbow" to 0x01,
        "Rainbow Wave" to 0x02,
        "7-Color Flow" to 0x07,
        "Chasing" to 0x0A,
        "Meteor" to 0x14,
        "Breathing" to 0x1E,
        "Comet Trail" to 0x32,
        "Starlight" to 0x4B,
        "Aurora" to 0x64
    )

    val BANLANX_SCENES = listOf(
        "Rainbow" to 0x01,
        "Rainbow Meteor" to 0x02,
        "Rainbow Stars" to 0x03,
        "Rainbow Spin" to 0x04,
        "Fire Red-Yellow" to 0x05,
        "Fire Green-Yellow" to 0x07,
        "Fire Blue-Purple" to 0x09,
        "Comet Red" to 0x0B,
        "Comet Green" to 0x0C,
        "Comet Blue" to 0x0D,
        "Meteor Red" to 0x12,
        "Wave Red" to 0x2E,
        "Music / Sound Reactive" to 0xC9
    )

    val PLAYBULB_SCENES = listOf(
        "Rainbow Fade" to 0x03,
        "Rainbow Jump" to 0x02,
        "Candle Flicker" to 0x04,
        "Color Pulse" to 0x01,
        "Color Flash" to 0x00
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

    // Complete 22 built-in BJ_LED / MohuanLED modes (0x00..0x15)
    val MOHUAN_SCENES = listOf(
        "Color Loop" to 0x00,
        "Red Fade" to 0x01,
        "Green Fade" to 0x02,
        "Blue Fade" to 0x03,
        "Yellow Fade" to 0x04,
        "Cyan Fade" to 0x05,
        "Magenta Fade" to 0x06,
        "White Fade" to 0x07,
        "Red-Green Cross Fade" to 0x08,
        "Red-Blue Cross Fade" to 0x09,
        "Green-Blue Cross Fade" to 0x0A,
        "Rainbow Fade" to 0x0B,
        "7-Color Strobe" to 0x0C,
        "Red Strobe" to 0x0D,
        "Green Strobe" to 0x0E,
        "Blue Strobe" to 0x0F,
        "Yellow Strobe" to 0x10,
        "Cyan Strobe" to 0x11,
        "Magenta Strobe" to 0x12,
        "White Strobe" to 0x13,
        "7-Color Jump" to 0x14,
        "RGB Jump" to 0x15
    )

    val LEGACY_SCENES = listOf(
        "Sunrise" to 0x00,
        "Sunset" to 0x01,
        "Movie" to 0x04,
        "Romantic" to 0x07,
        "Twinkle" to 0x08,
        "Candlelight" to 0x09,
        "Snowflake" to 0x0F,
        "Rainbow" to 0x11
    )

    fun buildFrame(header: Int, cmd: Int, vararg payload: Int): ByteArray {
        val buf = ByteArray(20)
        buf[0] = (header and 0xFF).toByte()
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

    fun buildPacket(cmd: Int, vararg payload: Int): ByteArray = buildFrame(0x33, cmd, *payload)

    fun power(on: Boolean): ByteArray = buildPacket(0x01, if (on) 0x01 else 0x00)

    fun power(on: Boolean, spec: GoveeModelSpec): ByteArray {
        return when (spec.scheme) {
            "mohuan" -> byteArrayOf(0x69, 0x96.toByte(), 0x02, 0x01, if (on) 0x01 else 0x00)
            "mohuan_m" -> if (on) {
                byteArrayOf(0x69, 0x96.toByte(), 0x06, 0x01, 0x01)
            } else {
                byteArrayOf(0x69, 0x96.toByte(), 0x02, 0x01, 0x00)
            }
            "lotus", "lotus_wct", "melk" -> if (on) {
                lotusPacket(0x07, 0x04, 0xFF, 0x00, 0x01, 0x02, 0x01)
            } else {
                lotusPacket(0x07, 0x04, 0x00, 0x00, 0x00, 0x02, 0x01)
            }
            "triones" -> byteArrayOf(0xCC.toByte(), if (on) 0x23 else 0x24, 0x33)
            "sp110e" -> byteArrayOf(0x00, 0x00, 0x00, if (on) 0xAA.toByte() else 0xAB.toByte())
            "banlanx" -> byteArrayOf(0xA0.toByte(), 0x62, 0x01, if (on) 0x01 else 0x00)
            "banlanx601" -> byteArrayOf(0xAA.toByte(), 0x22, 0x02, 0x01, if (on) 0x01 else 0x00)
            "banlanx60x" -> byteArrayOf(0x88.toByte(), 0x82.toByte(), 0x02, 0xFF.toByte(), if (on) 0x01 else 0x00)
            "banlanx630" -> banlanx630Packet(0x50, if (on) 0x01 else 0x00)
            "playbulb" -> if (on) {
                byteArrayOf(0xFF.toByte(), 0x00, 0x00, 0x00)
            } else {
                byteArrayOf(0x00, 0x00, 0x00, 0x00)
            }
            else -> when (spec.powerMode) {
                "relay_outlet0" -> buildPacket(0x01, if (on) 0x11 else 0x10)
                "relay_all" -> buildPacket(0x01, if (on) 0xFF else 0xF0)
                "total_switch" -> buildPacket(0x02, if (on) 0x01 else 0x00)
                "light_switch" -> buildPacket(0x30, if (on) 0x01 else 0x00)
                else -> power(on)
            }
        }
    }

    fun banlanx630Packet(cmd: Int, vararg payload: Int): ByteArray {
        val out = ByteArray(6 + payload.size)
        out[0] = 0x53
        out[1] = (cmd and 0xFF).toByte()
        out[2] = 0x00
        out[3] = 0x01
        out[4] = 0x00
        out[5] = (payload.size and 0xFF).toByte()
        for (i in payload.indices) {
            out[6 + i] = (payload[i] and 0xFF).toByte()
        }
        return out
    }

    fun banlanxScene(effectId: Int, spec: GoveeModelSpec): ByteArray {
        val fx = effectId.coerceIn(0, 255).toByte()
        return when (spec.scheme) {
            "banlanx601" -> byteArrayOf(0xAA.toByte(), 0x23, 0x02, 0x01, fx)
            "banlanx60x" -> byteArrayOf(0x88.toByte(), 0x83.toByte(), 0x02, 0xFF.toByte(), fx)
            "banlanx630" -> banlanx630Packet(0x53, effectId and 0xFF)
            else -> byteArrayOf(0xA0.toByte(), 0x63, 0x01, fx)
        }
    }

    fun supportsSpeed(spec: GoveeModelSpec): Boolean =
        spec.scheme in setOf(
            "mohuan", "mohuan_m", "lotus", "lotus_wct", "melk",
            "triones", "sp110e", "playbulb", "banlanx", "banlanx601", "banlanx60x"
        )

    fun speedForSpec(
        percent: Int,
        spec: GoveeModelSpec,
        lastMode: Int? = null,
        lastRgb: Triple<Int, Int, Int> = Triple(255, 0, 0)
    ): ByteArray? {
        val p = percent.coerceIn(1, 100)
        return when (spec.scheme) {
            "lotus", "lotus_wct", "melk" -> lotusPacket(0x07, 0x02, p, 0xFF, 0xFF, 0xFF, 0x00)
            "sp110e" -> byteArrayOf((p * 255 / 100).coerceIn(1, 255).toByte(), 0x00, 0x00, 0x03)
            "mohuan", "mohuan_m" -> mohuanScene(lastMode ?: 0x0B, (10 - (p * 9 / 100)).coerceIn(1, 10))
            "triones" -> trionesScene(lastMode ?: 0x25, (31 - (p * 30 / 100)).coerceIn(1, 31))
            "banlanx" -> byteArrayOf(0xA0.toByte(), 0x67, 0x01, ((p * 9 / 100) + 1).coerceIn(1, 10).toByte())
            "banlanx601" -> byteArrayOf(0xAA.toByte(), 0x26, 0x02, 0x01, ((p * 9 / 100) + 1).coerceIn(1, 10).toByte())
            "banlanx60x" -> byteArrayOf(0x88.toByte(), 0x86.toByte(), 0x02, 0xFF.toByte(), ((p * 9 / 100) + 1).coerceIn(1, 10).toByte())
            "playbulb" -> playbulbEffect(
                lastRgb.first,
                lastRgb.second,
                lastRgb.third,
                lastMode ?: 0x03,
                (100 - p).coerceIn(1, 100)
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

    fun playbulbColor(r: Int, g: Int, b: Int, w: Int = 0): ByteArray =
        byteArrayOf(
            w.coerceIn(0, 255).toByte(),
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte()
        )

    fun playbulbEffect(r: Int, g: Int, b: Int, effect: Int = 0x03, speed: Int = 0x0A): ByteArray =
        byteArrayOf(
            0x00,
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte(),
            effect.coerceIn(0, 4).toByte(),
            0x00,
            speed.coerceIn(1, 255).toByte(),
            0x00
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

    fun sp110eAutoMode(): ByteArray =
        byteArrayOf(0x00, 0x00, 0x00, 0x06)

    fun sp110eScene(modeId: Int): ByteArray =
        if (modeId < 0) sp110eAutoMode()
        else byteArrayOf(modeId.coerceIn(1, 120).toByte(), 0x00, 0x00, 0x2C)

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

    fun lotusWarmCold(warm: Int, cold: Int): ByteArray =
        lotusPacket(0x07, 0x05, 0x02, warm.coerceIn(0, 100), cold.coerceIn(0, 100), 0x02, 0x01)

    fun lotusScene(modeId: Int): ByteArray =
        lotusPacket(0x07, 0x03, modeId, 0x03, 0xFF, 0xFF, 0x00)

    fun melkMode(modeId: Int): ByteArray =
        lotusPacket(0x07, 0x03, modeId, 0x06, 0xFF, 0xFF, 0x00)

    fun melkScene(sceneId: Int): ByteArray =
        lotusPacket(0x07, 0x31, sceneId, 0x07, 0xFF, 0xFF, 0x00)

    // Verified 7-byte BJ_LED / MohuanLED RGB command: 69 96 05 02 R G B
    fun mohuanColor(r: Int, g: Int, b: Int): ByteArray =
        byteArrayOf(
            0x69,
            0x96.toByte(),
            0x05,
            0x02,
            r.coerceIn(0, 255).toByte(),
            g.coerceIn(0, 255).toByte(),
            b.coerceIn(0, 255).toByte()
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
        val bri255 = (p * 255 / 100).coerceIn(1, 255)
        return when (spec.scheme) {
            "banlanx" -> byteArrayOf(0xA0.toByte(), 0x66, 0x01, bri255.toByte())
            "banlanx601" -> byteArrayOf(0xAA.toByte(), 0x25, 0x02, 0x01, bri255.toByte())
            "banlanx60x" -> byteArrayOf(0x88.toByte(), 0x85.toByte(), 0x02, 0xFF.toByte(), bri255.toByte())
            "banlanx630" -> banlanx630Packet(0x51, 0x00, bri255)
            "playbulb" -> {
                val scale = p / 100f
                playbulbColor(
                    (lastRgb.first * scale).toInt(),
                    (lastRgb.second * scale).toInt(),
                    (lastRgb.third * scale).toInt()
                )
            }
            "sp110e" -> byteArrayOf(bri255.toByte(), 0x00, 0x00, 0x2A)
            "triones" -> {
                val scale = p / 100f
                trionesColor(
                    (lastRgb.first * scale).toInt(),
                    (lastRgb.second * scale).toInt(),
                    (lastRgb.third * scale).toInt()
                )
            }
            "lotus", "lotus_wct", "melk" -> lotusPacket(0x04, 0x01, p, 0xFF, 0xFF, 0xFF, 0x00)
            "mohuan", "mohuan_m" -> {
                val scale = p / 100f
                mohuanColor(
                    (lastRgb.first * scale).toInt(),
                    (lastRgb.second * scale).toInt(),
                    (lastRgb.third * scale).toInt()
                )
            }
            else -> {
                val raw = when {
                    spec.brightnessMin == 1 && spec.brightnessMax <= 100 -> p
                    spec.brightnessMin > 1 -> {
                        val step = ((spec.brightnessMax - spec.brightnessMin) + 3) / 100.0f
                        (spec.brightnessMin + ((p - 1) * step)).toInt().coerceIn(spec.brightnessMin, spec.brightnessMax)
                    }
                    else -> (p * spec.brightnessMax / 100).coerceIn(1, spec.brightnessMax)
                }
                buildPacket(0x04, raw)
            }
        }
    }

    fun colorStandard(r: Int, g: Int, b: Int): ByteArray =
        buildPacket(0x05, 0x02, r, g, b)

    fun colorBulb0d(r: Int, g: Int, b: Int): ByteArray =
        buildPacket(0x05, 0x0D, r, g, b)

    fun colorRgbicMask(r: Int, g: Int, b: Int, mask: Int): ByteArray =
        buildPacket(
            0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            mask and 0xFF,
            (mask shr 8) and 0xFF,
            (mask shr 16) and 0xFF
        )

    fun colorH6061Mask(r: Int, g: Int, b: Int, mask: Long): ByteArray =
        buildPacket(
            0x05, 0x15, 0x01,
            r, g, b,
            0x00, 0x00,
            (mask and 0xFF).toInt(),
            ((mask shr 8) and 0xFF).toInt(),
            ((mask shr 16) and 0xFF).toInt(),
            ((mask shr 24) and 0xFF).toInt()
        )

    fun colorRgbic0b(r: Int, g: Int, b: Int, mask: Int): ByteArray =
        buildPacket(
            0x05, 0x0B,
            r, g, b,
            mask and 0xFF,
            (mask shr 8) and 0xFF
        )

    fun colorH3010Frames(r: Int, g: Int, b: Int, mask: Int): List<ByteArray> = listOf(
        buildFrame(
            0xA3, 0x00, 0x01, 0x02, 0x6E, 0x01,
            r, g, b,
            0x00, 0x00, 0x00, 0x00, 0x00,
            mask and 0xFF,
            (mask shr 8) and 0xFF,
            (mask shr 16) and 0xFF
        ),
        buildFrame(0xA3, 0xFF),
        buildPacket(0x05, 0x15, 0x00)
    )

    fun colorFramesForSpec(r: Int, g: Int, b: Int, spec: GoveeModelSpec, maskOverride: Int? = null): List<ByteArray> {
        require(maskOverride == null || SegmentPolicy.validMask(spec, maskOverride))
        val rc = r.coerceIn(0, 255)
        val gc = g.coerceIn(0, 255)
        val bc = b.coerceIn(0, 255)
        return when (spec.scheme) {
            "banlanx" -> listOf(byteArrayOf(0xA0.toByte(), 0x69, 0x04, rc.toByte(), gc.toByte(), bc.toByte(), 0xFF.toByte()))
            "banlanx601" -> listOf(byteArrayOf(0xAA.toByte(), 0x29, 0x05, 0x01, rc.toByte(), gc.toByte(), bc.toByte(), 0xFF.toByte()))
            "banlanx60x" -> listOf(byteArrayOf(0x88.toByte(), 0x89.toByte(), 0x05, 0xFF.toByte(), rc.toByte(), gc.toByte(), bc.toByte(), 0xFF.toByte()))
            "banlanx630" -> listOf(banlanx630Packet(0x52, rc, gc, bc, 0xFF))
            "playbulb" -> listOf(playbulbColor(rc, gc, bc))
            "sp110e" -> listOf(sp110eColor(rc, gc, bc))
            "triones" -> listOf(trionesColor(rc, gc, bc))
            "lotus", "lotus_wct", "melk" -> listOf(lotusColor(rc, gc, bc))
            "mohuan", "mohuan_m" -> listOf(mohuanColor(rc, gc, bc))
            "h6006", "h6188" -> listOf(colorBulb0d(rc, gc, bc))
            "kelvin_v9" -> {
                val approxK = (((5500 + (bc - rc) * 14).coerceIn(2000, 9000) + 50) / 100) * 100
                colorTempFramesForSpec(approxK, spec)
            }
            "h6061" -> {
                val segs = if (spec.segments > 0) spec.segments.coerceAtMost(32) else 20
                val fullMask = if (segs >= 32) 0xFFFFFFFFL else ((1L shl segs) - 1L)
                val mask = maskOverride?.toLong()?.and(0xFFFFFFFFL) ?: fullMask
                listOf(colorH6061Mask(rc, gc, bc, mask))
            }
            "h3010" -> {
                val segs = if (spec.segments > 0) spec.segments else 15
                val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
                val mask = maskOverride ?: fullMask
                colorH3010Frames(rc, gc, bc, mask)
            }
            "h60a6" -> {
                val segs = if (spec.segments > 0) spec.segments else 10
                val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
                val mask = maskOverride ?: fullMask
                listOf(colorRgbicMask(rc, gc, bc, mask))
            }
            "h61a8" -> {
                val segs = if (spec.segments > 0) spec.segments else 15
                val fullMask = if (segs >= 16) 0xFFFF else ((1 shl segs) - 1)
                val mask = maskOverride ?: fullMask
                listOf(colorRgbic0b(rc, gc, bc, mask))
            }
            else -> listOf(colorStandard(rc, gc, bc))
        }
    }

    fun colorForSpec(r: Int, g: Int, b: Int, spec: GoveeModelSpec, maskOverride: Int? = null): ByteArray =
        colorFramesForSpec(r, g, b, spec, maskOverride).first()

    fun hsvToRgb(h: Float, s: Float, v: Float): Triple<Int, Int, Int> {
        val hue = ((h % 360f) + 360f) % 360f
        val sat = s.coerceIn(0f, 1f)
        val value = v.coerceIn(0f, 1f)
        val c = value * sat
        val x = c * (1f - abs((hue / 60f) % 2f - 1f))
        val m = value - c
        val (rp, gp, bp) = when {
            hue < 60f -> Triple(c, x, 0f)
            hue < 120f -> Triple(x, c, 0f)
            hue < 180f -> Triple(0f, c, x)
            hue < 240f -> Triple(0f, x, c)
            hue < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Triple(
            ((rp + m) * 255f).roundToInt().coerceIn(0, 255),
            ((gp + m) * 255f).roundToInt().coerceIn(0, 255),
            ((bp + m) * 255f).roundToInt().coerceIn(0, 255)
        )
    }

    fun rainbowForSpec(spec: GoveeModelSpec): List<ByteArray> {
        return when (spec.scheme) {
            "playbulb" -> listOf(playbulbEffect(255, 0, 0, 0x03, 0x0A))
            "sp110e" -> listOf(sp110eScene(0x01))
            "triones" -> listOf(trionesScene(0x25, 0x08))
            "banlanx", "banlanx601", "banlanx60x", "banlanx630" -> listOf(banlanxScene(0x01, spec))
            "melk" -> listOf(melkMode(1))
            "lotus", "lotus_wct" -> listOf(lotusScene(0x8A))
            "mohuan", "mohuan_m" -> listOf(mohuanScene(0x0B, 0x04))
            "kelvin_v9" -> colorTempFramesForSpec(3000, spec)
            else -> {
                if (spec.segments <= 1 || spec.scheme !in setOf("h60a6", "h61a8", "h3010", "h6061")) {
                    return listOf(sceneLegacy(0x11))
                }
                if (!SegmentPolicy.addressable(spec)) return emptyList()
                val n = spec.segments
                val out = ArrayList<ByteArray>(n * 3)
                for (idx in 0 until n) {
                    val (r, g, b) = hsvToRgb(idx * 360f / n, 1.0f, 1.0f)
                    out.addAll(colorFramesForSpec(r, g, b, spec, 1 shl idx))
                }
                out
            }
        }
    }

    fun colorTempFramesForSpec(kelvin: Int, spec: GoveeModelSpec): List<ByteArray> {
        val k = (((kelvin.coerceIn(2000, 9000) + 50) / 100) * 100).coerceIn(2000, 9000)
        val (tr, tg, tb) = tintForKelvin(k)
        val kHi = (k shr 8) and 0xFF
        val kLo = k and 0xFF

        return when (spec.scheme) {
            "lotus_wct" -> {
                val cold = ((k - 2000) * 100 / 7000).coerceIn(0, 100)
                val warm = 100 - cold
                listOf(lotusWarmCold(warm, cold))
            }
            "banlanx", "banlanx601", "banlanx60x", "banlanx630",
            "playbulb", "sp110e", "triones", "lotus", "melk", "mohuan", "mohuan_m" ->
                colorFramesForSpec(tr, tg, tb, spec)
            "h60a6" -> {
                val segs = if (spec.segments > 0) spec.segments else 10
                val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
                listOf(
                    buildPacket(
                        0x05, 0x15, 0x01,
                        0xFF, 0xFF, 0xFF,
                        kHi, kLo,
                        tr, tg, tb,
                        fullMask and 0xFF,
                        (fullMask shr 8) and 0xFF,
                        (fullMask shr 16) and 0xFF
                    )
                )
            }
            "h6061" -> {
                val segs = if (spec.segments > 0) spec.segments.coerceAtMost(32) else 20
                val fullMask = if (segs >= 32) 0xFFFFFFFFL else ((1L shl segs) - 1L)
                listOf(
                    buildPacket(
                        0x05, 0x15, 0x01,
                        tr, tg, tb,
                        kHi, kLo,
                        (fullMask and 0xFF).toInt(),
                        ((fullMask shr 8) and 0xFF).toInt(),
                        ((fullMask shr 16) and 0xFF).toInt(),
                        ((fullMask shr 24) and 0xFF).toInt()
                    )
                )
            }
            "h3010" -> {
                val segs = if (spec.segments > 0) spec.segments else 15
                val fullMask = if (segs >= 24) 0xFFFFFF else ((1 shl segs) - 1)
                listOf(
                    buildFrame(
                        0xA3, 0x00, 0x01, 0x02, 0x6E, 0x01,
                        0xFF, 0xFF, 0xFF,
                        kHi, kLo,
                        tr, tg, tb,
                        fullMask and 0xFF,
                        (fullMask shr 8) and 0xFF,
                        (fullMask shr 16) and 0xFF
                    ),
                    buildFrame(0xA3, 0xFF),
                    buildPacket(0x05, 0x15, 0x00)
                )
            }
            "h6006" -> listOf(buildPacket(0x05, 0x0D, tr, tg, tb, kHi, kLo, tr, tg, tb))
            "h6188" -> listOf(buildPacket(0x05, 0x0D, 0xFF, 0xFF, 0xFF, kHi, kLo, tr, tg, tb))
            "kelvin_v9" -> listOf(buildPacket(0x05, 0x15, 0x04, kHi, kLo))
            "h61a8" -> colorFramesForSpec(tr, tg, tb, spec)
            else -> listOf(buildPacket(0x05, 0x02, 0xFF, 0xFF, 0xFF, 0x01, tr, tg, tb))
        }
    }

    fun colorTempForSpec(kelvin: Int, spec: GoveeModelSpec): ByteArray =
        colorTempFramesForSpec(kelvin, spec).first()

    fun sceneLegacy(sceneId: Int): ByteArray = buildPacket(0x05, 0x04, sceneId)

    fun goveeVideoMode(game: Boolean = false, part: Boolean = false): ByteArray =
        buildPacket(0x05, 0x00, if (game) 0x01 else 0x00, if (part) 0x01 else 0x00)

    fun goveeMusicClassic(mode: Int = 0x01): ByteArray = buildPacket(0x05, 0x01, mode)

    fun goveeMusicMic(mode: Int = 0x01, sens: Int = 0x50): ByteArray = buildPacket(0x05, 0x05, mode, sens)

    fun goveeMusicNew(mode: Int = 0x01, sens: Int = 0x50): ByteArray = buildPacket(0x05, 0x13, mode, sens)
}
