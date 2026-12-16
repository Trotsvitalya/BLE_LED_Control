package com.govee.withoutapp

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class ColorPreset(val name: String, val r: Int, val g: Int, val b: Int)
data class LocalProfiles(
    val favorites: Set<String> = emptySet(),
    val presets: List<ColorPreset> = emptyList(),
    val groups: Map<String, Set<String>> = emptyMap()
) {
    fun validate(): LocalProfiles {
        require(favorites.size <= 256 && presets.size <= 32 && groups.size <= 32)
        fun validName(name: String) = name.isNotBlank() && name.length <= 40 && name.none { it.isISOControl() }
        fun validAddress(address: String) = Regex("[0-9A-F]{2}(:[0-9A-F]{2}){5}").matches(address)
        require(favorites.all(::validAddress))
        require(presets.map { it.name }.distinct().size == presets.size)
        require(presets.all { validName(it.name) && it.r in 0..255 && it.g in 0..255 && it.b in 0..255 })
        require(groups.all { (name, members) -> validName(name) && members.size in 1..32 && members.all(::validAddress) })
        return this
    }

    /** Bounded text format, no executable content, no external paths and no automatic authorization. */
    fun encode(): ByteArray {
        validate()
        val props = Properties()
        props["schema"] = "1"
        props["favorites"] = favorites.sorted().joinToString(",")
        props["presets"] = presets.size.toString()
        presets.forEachIndexed { index, p ->
            props["preset.$index.name"] = p.name
            props["preset.$index.rgb"] = "${p.r},${p.g},${p.b}"
        }
        props["groups"] = groups.size.toString()
        groups.entries.forEachIndexed { index, (name, members) ->
            props["group.$index.name"] = name
            props["group.$index.members"] = members.sorted().joinToString(",")
        }
        val writer = StringWriter()
        props.store(writer, "BLE LED Control local configuration; device authorization is never restored")
        return writer.toString().toByteArray(Charsets.UTF_8).also { require(it.size <= MAX_BYTES) }
    }

    companion object {
        const val MAX_BYTES = 65536
        fun readBounded(input: InputStream): ByteArray {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= MAX_BYTES) { "Configuration exceeds size limit" }
                output.write(buffer, 0, count)
            }
            return output.toByteArray()
        }
        fun decode(bytes: ByteArray): LocalProfiles {
            require(bytes.size <= MAX_BYTES)
            val text = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
            val props = object : Properties() {
                override fun put(key: Any, value: Any): Any? {
                    require(!containsKey(key)) { "Duplicate configuration key" }
                    return super.put(key, value)
                }
            }.apply { load(StringReader(text)) }
            require(props.getProperty("schema") == "1")
            fun get(key: String) = requireNotNull(props.getProperty(key))
            val expected = mutableSetOf("schema", "favorites", "presets", "groups")
            val presetCount = get("presets").toInt().also { require(it in 0..32) }
            val groupCount = get("groups").toInt().also { require(it in 0..32) }
            val presets = (0 until presetCount).map { index ->
                expected += listOf("preset.$index.name", "preset.$index.rgb")
                val rgb = get("preset.$index.rgb").split(",").map(String::toInt)
                require(rgb.size == 3)
                ColorPreset(get("preset.$index.name"), rgb[0], rgb[1], rgb[2])
            }
            val groups = (0 until groupCount).map { index ->
                expected += listOf("group.$index.name", "group.$index.members")
                get("group.$index.name") to get("group.$index.members").split(",").toSet()
            }
            require(groups.map { it.first }.distinct().size == groupCount)
            require(props.stringPropertyNames() == expected)
            val favorites = get("favorites").split(",").filter(String::isNotEmpty).toSet()
            return LocalProfiles(favorites, presets, groups.toMap()).validate()
        }
    }
}
