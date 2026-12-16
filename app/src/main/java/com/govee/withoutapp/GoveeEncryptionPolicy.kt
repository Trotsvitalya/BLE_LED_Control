package com.govee.withoutapp

/** Metadata policy only. No cipher, session secret, credentials or authorization bypass. */
object GoveeEncryptionPolicy {
    const val BGC_INFO_UUID = "00010203-0405-0607-0809-0a0b0c0d2b12"
    fun isEncryptedManufacturerId(id: Int) = (id shr 8) == 0x88 && (id and 0x40) != 0
    fun permitsPlaintext(data: ByteArray?): Boolean = data != null && data.size >= 2 &&
        (data[0].toInt() and 255) in 1..2 && data[1] == 0.toByte()
}
