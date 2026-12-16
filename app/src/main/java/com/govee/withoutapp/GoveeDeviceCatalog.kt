package com.govee.withoutapp

data class GoveeModelSpec(val scheme: String, val segments: Int, val brightnessMax: Int)

/** Curated public profiles; the unpublished inherited bulk table is not compatibility evidence. */
object GoveeDeviceCatalog {
    val specs = mapOf(
        "H6104" to GoveeModelSpec("legacy_02", 0, 255),
        "H6127" to GoveeModelSpec("legacy_02", 0, 255),
        "H6159" to GoveeModelSpec("legacy_02", 0, 255),
        "H617A" to GoveeModelSpec("h60a6", 15, 100),
        "H6199" to GoveeModelSpec("h60a6", 15, 100)
    )
    fun extractSku(name: String): String? {
        val up = name.uppercase()
        // Preserve the user's boundary/digit restriction exactly.
        val m = Regex("(?:^|[^A-Z0-9])([BHR][0-9][0-9A-Z]{2,4})(?=$|[^A-Z0-9])").find(up)
        return m?.groupValues?.getOrNull(1)
    }
    fun specFor(name: String) = specs[extractSku(name)] ?: GoveeModelSpec("unknown", 0, 100)
}
