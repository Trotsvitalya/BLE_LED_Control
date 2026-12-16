package com.govee.withoutapp

/** Local, bounded diagnostics. Callers pass protocol metadata, never names, addresses or keys. */
class BleDiagnostics(private val capacity: Int = 200) {
    data class Event(val timestampMs: Long, val device: String, val kind: String, val detail: String)
    private val aliases = linkedMapOf<String, String>()
    private val events = ArrayDeque<Event>()
    private val counts = mutableMapOf<String, Int>()
    init { require(capacity > 0) }
    fun record(address: String, kind: String, detail: String = "") {
        // All session identifiers are ephemeral; no stable hash leaks the radio address.
        val alias = aliases[address] ?: if (aliases.size < 256) "device-${aliases.size + 1}".also { aliases[address] = it } else "device-other"
        if (events.size == capacity) events.removeFirst()
        events.addLast(Event(System.currentTimeMillis(), alias, kind, detail.take(2000)))
        counts[kind] = (counts[kind] ?: 0) + 1
    }
    fun packet(address: String, direction: String, plain: ByteArray) {
        val publicFrame = plain.size == 20 && (plain[0].toInt() and 255) in setOf(0x33, 0xA3, 0xAA, 0xEE) &&
            (plain[1].toInt() and 255) in setOf(1, 4, 5, 0x20)
        val detail = if (publicFrame) plain.joinToString("") { "%02x".format(it.toInt() and 255) } else "payload-redacted"
        record(address, direction, detail)
    }
    fun snapshot(): List<Event> = events.toList()
    fun counters(): Map<String, Int> = counts.toMap()
}
