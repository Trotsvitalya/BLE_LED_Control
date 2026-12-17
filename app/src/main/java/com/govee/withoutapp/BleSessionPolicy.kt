package com.govee.withoutapp

/** An intervening operation on the same device preserves command order. */
class CommandQueue<T>(private val capacity: Int = 64) {
    private data class Entry<T>(val device: String, val key: String?, val value: T)

    private val entries = mutableListOf<Entry<T>>()

    fun offer(device: String, key: String?, value: T): Boolean {
        val last = entries.indexOfLast { it.device == device }
        if (key != null && last >= 0 && entries[last].key == key) entries.removeAt(last)
        if (entries.size >= capacity) return false
        entries.add(Entry(device, key, value))
        return true
    }

    fun poll(): T? = if (entries.isEmpty()) null else entries.removeAt(0).value

    fun drain(): List<T> = entries.map { it.value }.also { entries.clear() }
}

class WriteSession {
    var submittedControls = 0
        private set

    var inFlight = false
        private set

    private var closed = false

    fun begin(): Boolean {
        if (closed || inFlight) return false
        inFlight = true
        return true
    }

    fun accepted(control: Boolean) {
        check(inFlight && !closed)
        if (control) submittedControls++
    }

    fun complete(): Boolean {
        if (closed || !inFlight) return false
        inFlight = false
        return true
    }

    fun close() {
        closed = true
        inFlight = false
    }

    fun canRetry(attempt: Int) = submittedControls == 0 && attempt < 3

    fun failureStatus() =
        if (submittedControls > 0) R.string.state_uncertain else R.string.state_failed
}

/** Model-qualified public plaintext observations. See docs/protocols/govee.md. */
data class LightObservation(
    val power: Boolean? = null,
    val brightness: Int? = null,
    val rgb: Triple<Int, Int, Int>? = null,
    val mode: Int? = null,
    val firmware: String? = null,
    val colorReported: Boolean = false,
    val observedAt: Long,
) {
    fun merge(update: LightObservation) =
        LightObservation(
            power = update.power ?: power,
            brightness = update.brightness ?: brightness,
            rgb = if (update.colorReported) update.rgb else rgb,
            mode = update.mode ?: mode,
            firmware = update.firmware ?: firmware,
            colorReported = colorReported || update.colorReported,
            observedAt = update.observedAt,
        )
}

class StateReadback(model: String?) {
    private val requests = queries(model)
    private var powerEvidence = false

    companion object {
        fun supports(model: String?) = model == "H6159"

        fun queries(model: String?): List<ByteArray> =
            if (supports(model))
                listOf(
                    GoveePackets.buildFrame(0xAA, 1),
                    GoveePackets.buildFrame(0xAA, 4),
                    GoveePackets.buildFrame(0xAA, 5, 1),
                    GoveePackets.buildFrame(0xAA, 6),
                )
            else emptyList()
    }

    fun accept(data: ByteArray, now: Long = System.currentTimeMillis()): LightObservation? {
        if (requests.isEmpty() || data.size != 20 || data[0] != 0xAA.toByte()) return null
        if (data.fold(0) { checksum, byte -> checksum xor (byte.toInt() and 255) } != 0) return null
        val command = data[1].toInt() and 255
        val value = data[2].toInt() and 255
        if (requests.any { it.contentEquals(data) } && !(command == 1 && powerEvidence)) return null

        return when (command) {
            1 -> {
                if (value != 1 && !(value == 0 && powerEvidence)) return null
                if (value == 1) powerEvidence = true
                LightObservation(power = value == 1, observedAt = now)
            }
            4 -> if (value > 0) LightObservation(brightness = value, observedAt = now) else null
            5 -> {
                if (value == 2 && data[6].toInt() !in 0..1) return null
                val rgb =
                    if (value == 2 && data[6] == 0.toByte())
                        Triple(
                            data[3].toInt() and 255,
                            data[4].toInt() and 255,
                            data[5].toInt() and 255,
                        )
                    else null
                LightObservation(rgb = rgb, mode = value, colorReported = true, observedAt = now)
            }
            6 -> {
                val bytes = data.sliceArray(2..18).takeWhile { it != 0.toByte() }
                if (bytes.isEmpty() || bytes.any { (it.toInt() and 255) !in 32..126 }) return null
                LightObservation(
                    firmware = bytes.toByteArray().toString(Charsets.US_ASCII),
                    observedAt = now,
                )
            }
            else -> null
        }
    }
}

object SegmentPolicy {
    fun width(scheme: String) =
        when (scheme) {
            "h61a8" -> 16
            "h60a6",
            "h3010" -> 24
            "h6061" -> 32
            else -> 0
        }

    fun addressable(spec: GoveeModelSpec) = spec.segments > 0 && spec.segments <= width(spec.scheme)

    fun full(count: Int): Long {
        require(count in 1..32)
        return (1L shl count) - 1
    }

    fun validMask(spec: GoveeModelSpec, mask: Int): Boolean {
        if (!addressable(spec)) return false
        val unsigned = mask.toLong() and 0xFFFFFFFFL
        return unsigned != 0L && unsigned and full(spec.segments).inv() == 0L
    }
}
