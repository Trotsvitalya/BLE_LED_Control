# Third-party notices and unresolved provenance

Project license: MIT, copyright 2026 Trotsvitalya; the original LICENSE and Git history are preserved.

## Android dependencies

| Component | Declared version | License |
|---|---|---|
| AndroidX core-ktx | 1.13.1 | Apache-2.0 |
| AndroidX appcompat | 1.7.0 | Apache-2.0 |
| AndroidX recyclerview | 1.3.2 | Apache-2.0 |
| Google Material Components | 1.12.0 | Apache-2.0 |
| Kotlin standard library | 1.9.24 | Apache-2.0 |
| JUnit (test only) | 4.13.2 | EPL-1.0 |
| Hamcrest (JUnit test transitive) | Resolved dependency graph | BSD-3-Clause |

Dependency POMs and upstream license notices govern their respective components. See `docs/licenses/Apache-2.0.txt` for the Apache license text. Preserve applicable embedded copyright/NOTICE material when packaging; this direct-dependency table is not a completed transitive license clearance. See [the resolved 62-coordinate runtime inventory](docs/audit/DEPENDENCY_INVENTORY.md) for transitive POM license declarations and the point-in-time OSV lookup. Build tools (Gradle, AGP, JDK, Android SDK, Xcode/XcodeGen) have their own licenses and are not application cloud services. iOS uses system SwiftUI and CoreBluetooth; no third-party package dependency is declared.

## Research acknowledgements

The eight projects and their exact checked licenses are listed in [UPSTREAM_COMPARISON.md](docs/audit/UPSTREAM_COMPARISON.md): lasswellt/govee-homeassistant, Mezzle/govee-bluetooth, Jaano/govee_lights, Beshelmek/govee_ble_lights, homebridge-govee and wez/govee2mqtt are MIT at the inspected snapshots; Bluetooth-Devices/led-ble and govee-ble have Apache-2.0 root licenses. govee-ble/parser.py additionally credits an MIT-origin bleparser implementation. No source from these repositories was imported during this audit. Public packet facts informed independently written fixes; this does not establish the provenance of inherited code.

## Excluded inherited material and remaining review

The published working tree excludes the former GoveeCrypto Kotlin/Swift implementation and vendor protocol constant, 392-row vendor-attributed catalog, Kelvin/effect tables and unqualified non-Govee/advanced encoders. Both catalogs now contain five independently entered public plaintext profiles. The private preservation copy is outside Git; older Git history is intact and still contains earlier material. See [publication review](docs/audit/PUBLICATION_REVIEW.md).

Additional research-only comparison: [beville/flux_led](https://github.com/beville/flux_led/tree/c75db8ad5de5aef0eb17b4187e0b08b09904c96a), LGPL-3.0, demonstrated incompatible model-specific LEDENET layouts. No flux_led source/library was imported or linked. These research repositories are not application dependencies.

Generic project artwork was retained, but its original authorship was not independently certified. AI assistance, independent rewriting, public availability and the project MIT label do not settle third-party rights. No clean-room or definitive legal-compliance claim is made. Human review of inherited history/assets remains required. No APK, decompiled source, proprietary authentication secret or private signing key was imported into this publication.
