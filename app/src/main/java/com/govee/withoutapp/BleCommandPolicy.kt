package com.govee.withoutapp

/** Confined to the BLE manager's main looper. Only pending commands may be replaced. */
class PendingCommands<T>(private val capacity: Int = 64) {
    private data class Entry<T>(val address: String, val key: String?, val value: T)
    private val entries = mutableListOf<Entry<T>>()
    init { require(capacity > 0) }
    val size: Int get() = entries.size
    fun offer(address: String, key: String?, value: T): Boolean {
        if (key != null) {
            // Append the replacement at its actual request time, preserving intervening commands.
            entries.removeAll { it.address == address && it.key == key }
        }
        if (entries.size >= capacity) return false
        entries.add(Entry(address, key, value))
        return true
    }
    fun poll(): T? = if (entries.isEmpty()) null else entries.removeAt(0).value
    fun remove(address: String): List<T> {
        val removed = entries.filter { it.address == address }.map { it.value }
        entries.removeAll { it.address == address }
        return removed
    }
    fun drain(): List<T> = entries.map { it.value }.also { entries.clear() }
    fun clear() { entries.clear() }
}

object BleRetryPolicy {
    fun canRetry(attempt: Int, applicationWrites: Int): Boolean = attempt < 3 && applicationWrites == 0
    fun delayMs(attempt: Int): Long = 1150L * (1L shl (attempt - 1).coerceIn(0, 2))
}

enum class CommandStatus { UNKNOWN, REQUESTED, PENDING, SENT, UNVERIFIED, CONFIRMED, FAILED }

/** Only fields actually present in a validated model-qualified reply. */
data class GoveeObservation(
    val power: Boolean? = null, val brightnessRaw: Int? = null,
    val rgb: Triple<Int, Int, Int>? = null, val mode: Int? = null,
    val firmware: String? = null, val colorReported: Boolean = false
)

object GoveeReadback {
    fun validFrame(frame: ByteArray): Boolean = frame.size == 20 &&
        frame.fold(0) { xor, b -> xor xor (b.toInt() and 255) } == 0
    fun queries(model: String?): List<ByteArray> = if (model == "H6159") listOf(
        GoveePackets.buildFrame(0xAA, 1), GoveePackets.buildFrame(0xAA, 4),
        GoveePackets.buildFrame(0xAA, 5, 1), GoveePackets.buildFrame(0xAA, 6)
    ) else emptyList()
    fun decode(model: String?, frame: ByteArray, powerReadValidated: Boolean = false): GoveeObservation? {
        if (model != "H6159" || !validFrame(frame) || frame[0] != 0xAA.toByte()) return null
        val command = frame[1].toInt() and 255
        val value = frame[2].toInt() and 255
        if (queries(model).any { it.contentEquals(frame) } && !(command == 1 && powerReadValidated)) return null
        return when (command) {
            1 -> if (value == 1 || (value == 0 && powerReadValidated)) GoveeObservation(power = value == 1) else null
            4 -> if (value in 1..255) GoveeObservation(brightnessRaw = value) else null
            5 -> {
                if (value == 2 && frame[6].toInt() !in 0..1) return null
                val rgb = if (value == 2 && frame[6] == 0.toByte()) Triple(frame[3].toInt() and 255, frame[4].toInt() and 255, frame[5].toInt() and 255) else null
                GoveeObservation(rgb = rgb, mode = value, colorReported = true)
            }
            6 -> {
                val bytes = frame.sliceArray(2..18).takeWhile { it != 0.toByte() }
                if (bytes.isEmpty() || bytes.any { (it.toInt() and 255) !in 32..126 }) null
                else GoveeObservation(firmware = bytes.toByteArray().toString(Charsets.US_ASCII))
            }
            else -> null // EE20, scene geometry and temperature are not universal.
        }
    }
}

class ReadbackSession(private val model: String?) {
    private var powerReadValidated = false
    fun accept(frame: ByteArray): GoveeObservation? {
        val result = GoveeReadback.decode(model, frame, powerReadValidated) ?: return null
        if (result.power == true) powerReadValidated = true
        return result
    }
}

fun GoveeObservation.merge(update: GoveeObservation) = GoveeObservation(
    update.power ?: power, update.brightnessRaw ?: brightnessRaw,
    if (update.colorReported) update.rgb else rgb, update.mode ?: mode,
    update.firmware ?: firmware, update.colorReported || colorReported
)

/** Used by the real GATT callback and deterministic fake transports. */
class GattWriteGate {
    var inFlight = false; private set
    var submittedControls = 0; private set
    private var closed = false
    fun begin(): Boolean {
        if (closed || inFlight) return false
        inFlight = true
        return true
    }
    fun submitted(control: Boolean) { check(inFlight && !closed); if (control) submittedControls++ }
    fun complete(): Boolean {
        if (closed || !inFlight) return false
        inFlight = false
        return true
    }
    fun close() { closed = true; inFlight = false }
    fun retryAllowed(attempt: Int) = BleRetryPolicy.canRetry(attempt, submittedControls)
}
