package com.govee.withoutapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class SavedDevice(val address: String, val advertisedName: String, val nickname: String)

class SavedDevices(context: Context) {
    private val prefs = context.getSharedPreferences("saved_devices", Context.MODE_PRIVATE)
    private val rows = linkedMapOf<String, SavedDevice>()
    private val addressPattern = Regex("[0-9A-Fa-f]{2}(:[0-9A-Fa-f]{2}){5}")

    init {
        try {
            val json = JSONArray(prefs.getString("devices", "[]"))
            for (i in 0 until minOf(json.length(), 256)) {
                val item = json.optJSONObject(i) ?: continue
                val row =
                    SavedDevice(
                        item.optString("address"),
                        item.optString("name"),
                        item.optString("nickname"),
                    )
                if (valid(row)) rows[row.address] = row
            }
        } catch (_: JSONException) {
            // Corrupt local storage must not block opening the app.
        }
    }

    fun all() = rows.values.toList()

    fun get(address: String) = rows[address]

    fun save(row: SavedDevice) {
        require(valid(row))
        require(rows.size < 256 || row.address in rows)
        rows[row.address] = row
        persist()
    }

    fun remove(address: String) {
        rows.remove(address)
        persist()
    }

    private fun valid(row: SavedDevice) =
        addressPattern.matches(row.address) &&
            row.nickname.isNotBlank() &&
            row.nickname.length <= 40 &&
            row.nickname.none { it.isISOControl() } &&
            row.advertisedName.length <= 248

    private fun persist() {
        val data = JSONArray()
        rows.values.forEach { row ->
            data.put(
                JSONObject()
                    .put("address", row.address)
                    .put("name", row.advertisedName)
                    .put("nickname", row.nickname)
            )
        }
        prefs.edit().putString("devices", data.toString()).apply()
    }
}
