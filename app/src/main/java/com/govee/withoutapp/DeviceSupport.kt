package com.govee.withoutapp

enum class CompatibilityStatus {
    HARDWARE_TESTED, COMMUNITY_VERIFIED, PROTOCOL_VERIFIED, EXPERIMENTAL, CATALOG_ONLY, UNSUPPORTED
}

enum class Capability { POWER, BRIGHTNESS, RGB, TEMPERATURE, SCENES, SPEED, SEGMENTS, READBACK }

/** Evidence is deliberately separate from the inherited encoder catalog. */
data class DeviceSupport(
    val manufacturer: String,
    val model: String?,
    val family: String,
    val status: CompatibilityStatus,
    val capabilities: Set<Capability>,
    val sources: List<String> = emptyList(),
    val limitations: String = "Firmware and hardware revision unqualified; no project hardware test report.",
    val hardwareRevision: String? = null,
    val firmwareRestriction: String? = null
) {
    val controllable: Boolean get() = Capability.POWER in capabilities

    companion object {
        private val basic = setOf(Capability.POWER, Capability.BRIGHTNESS, Capability.RGB)
        private const val goveeSource = "https://github.com/Mezzle/govee-bluetooth/blob/fe954d3ba6914750febf7d363e4cb2d4ac829339/custom_components/govee_bluetooth/models.py"

        fun forName(name: String): DeviceSupport {
            val sku = GoveeDeviceCatalog.extractSku(name)
            val spec = GoveeDeviceCatalog.specFor(name)
            val caps = when (sku) {
                "H6159" -> basic + Capability.READBACK
                "H6104", "H6127", "H617A", "H6199" -> basic
                else -> emptySet()
            }
            if (caps.isNotEmpty()) return DeviceSupport("Govee", sku, spec.scheme,
                CompatibilityStatus.PROTOCOL_VERIFIED, caps, listOf(goveeSource))

            return DeviceSupport(if (sku in GoveeDeviceCatalog.specs) "Govee" else "Unknown", sku,
                spec.scheme, if (sku in GoveeDeviceCatalog.specs) CompatibilityStatus.CATALOG_ONLY
                else CompatibilityStatus.UNSUPPORTED, emptySet(),
                limitations = "No qualified control profile. Model name and shared service UUID do not establish compatibility.")
        }
    }
}
