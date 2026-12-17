package com.govee.withoutapp

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

/**
 * Govee BLE frame encryption (port of govee_ble_local crypto.py / com.govee.encryp.ble.Safe).
 *
 * Cipher over a 20-byte frame: AES-ECB (no padding) on every whole 16-byte block,
 * then RC4 (keyed with the same key, fresh state) on the trailing remainder.
 *
 * Session setup ("e7 handshake", Controller4Aes):
 *   1. host -> enc_psk(e7 01 <17 random> bcc); device replies enc_psk(e7 01 <16-byte session key> ...)
 *   2. host -> enc_psk(e7 02 <17 random> bcc); device acks with e7 02
 * After that every application frame is encrypted with the session key.
 *
 * Test vector (PSK): 33051501ff0000000000000000ff030000000021 -> df1e6245a95b139c37d54413e6a61bb068ee407e
 */
object GoveeCrypto {
    val PSK: ByteArray = "MakingLifeSmarte".toByteArray(Charsets.US_ASCII)
    const val BGC_INFO_UUID = "00010203-0405-0607-0809-0a0b0c0d2b12"

    private val rnd = SecureRandom()

    private fun aesBlock(key: ByteArray, block: ByteArray, encrypt: Boolean): ByteArray {
        val c = Cipher.getInstance("AES/ECB/NoPadding")
        c.init(if (encrypt) Cipher.ENCRYPT_MODE else Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"))
        return c.doFinal(block)
    }

    private fun rc4(key: ByteArray, data: ByteArray): ByteArray {
        val s = IntArray(256) { it }
        var j = 0
        for (i in 0 until 256) {
            j = (j + s[i] + (key[i % key.size].toInt() and 0xFF)) and 0xFF
            val t = s[i]; s[i] = s[j]; s[j] = t
        }
        val out = ByteArray(data.size)
        var i = 0
        j = 0
        for (k in data.indices) {
            i = (i + 1) and 0xFF
            j = (j + s[i]) and 0xFF
            val t = s[i]; s[i] = s[j]; s[j] = t
            out[k] = ((data[k].toInt() and 0xFF) xor s[(s[i] + s[j]) and 0xFF]).toByte()
        }
        return out
    }

    private fun transform(data: ByteArray, key: ByteArray, encrypt: Boolean): ByteArray {
        val blocks = data.size / 16
        val rem = data.size % 16
        val out = java.io.ByteArrayOutputStream(data.size)
        for (b in 0 until blocks) {
            out.write(aesBlock(key, data.copyOfRange(b * 16, b * 16 + 16), encrypt))
        }
        if (rem > 0) {
            out.write(rc4(key, data.copyOfRange(blocks * 16, data.size)))
        }
        return out.toByteArray()
    }

    fun encrypt(plain: ByteArray, key: ByteArray): ByteArray = transform(plain, key, true)
    fun decrypt(cipher: ByteArray, key: ByteArray): ByteArray = transform(cipher, key, false)

    private fun handshakePlain(step: Int): ByteArray {
        val f = ByteArray(20)
        f[0] = 0xE7.toByte()
        f[1] = step.toByte()
        val fill = ByteArray(17)
        rnd.nextBytes(fill)
        System.arraycopy(fill, 0, f, 2, 17)
        var x = 0
        for (i in 0 until 19) x = x xor (f[i].toInt() and 0xFF)
        f[19] = x.toByte()
        return f
    }

    fun handshakeStep1(): ByteArray = encrypt(handshakePlain(0x01), PSK)
    fun handshakeStep2(): ByteArray = encrypt(handshakePlain(0x02), PSK)

    /** Returns the 16-byte session key from an e7 01 reply, or null. */
    fun parseSessionKey(reply: ByteArray): ByteArray? {
        if (reply.size < 18) return null
        val p = decrypt(reply, PSK)
        if ((p[0].toInt() and 0xFF) != 0xE7 || p[1].toInt() != 0x01) return null
        return p.copyOfRange(2, 18)
    }

    fun isStep2Ack(reply: ByteArray): Boolean {
        if (reply.size < 2) return false
        val p = decrypt(reply, PSK)
        return (p[0].toInt() and 0xFF) == 0xE7 && p[1].toInt() == 0x02
    }

    /** BGC-info (2b12) value -> encryptVersion: 0 none/unknown, 1 AES-RC4-PSK, 2 AES-GCM. */
    fun bgcEncryptVersion(data: ByteArray?): Int {
        if (data == null || data.size < 2) return 0
        val format = data[0].toInt() and 0xFF
        return if (format == 1 || format == 2) (data[1].toInt() and 0xFF) else 0
    }

    /** Advertised encrypt flag: Govee manufacturer id 0x88xx with bit 0x40 in the header byte. */
    fun isEncryptedManufacturerId(id: Int): Boolean =
        (id shr 8) == 0x88 && (id and 0x40) != 0
}
