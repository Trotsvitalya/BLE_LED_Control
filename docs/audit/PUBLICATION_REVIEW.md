# Publication review and exclusions

Explicit user authorization covers commits/pushes to Trotsvitalya/BLE_LED_Control. No stable release or version tag is authorized. Initial local `main` and fetched `origin/main` both point to `9a40c70`; synchronization uses normal fetch/fast-forward pushes without history rewriting.

## Preserved user work

A complete pre-publication working-source snapshot is at `%USERPROFILE%/.codex/local-quarantine/ble-led-control-20261216-231704`, outside this Git repository. It includes the original two Kotlin/Swift SKU regex edits and every excluded working file/table. Those exact boundary regexes remain in the new curated catalogs. No parent RACE toolkit files or proprietary APKs were imported.

## Excluded material

| Affected path / section | Publication decision and reason |
|---|---|
| `app/.../GoveeCrypto.kt`, `ios/.../BLE/GoveeCrypto.swift` | Removed from current tree after preservation. Unidentified crypto port, embedded manufacturer protocol constant and decompilation references lack verified provenance. New `GoveeEncryptionPolicy` only rejects encryption requirements; it contains no cipher/key/handshake. |
| Both `GoveeDeviceCatalog.kt` / `DeviceCatalog.swift` inherited bulk tables | Replaced by five independently entered public profiles; do not republish the unverified vendor-attributed 392-row data. User boundary detection fixes preserved. |
| Both `GoveePackets.kt` / `LedPackets.swift` Kelvin/scene/effect/advanced/vendor builders | Excluded. Retained plaintext builders are newly composed from cited public facts; no inherited vendor lookup/effect tables remain. No claim that rewriting establishes legal clearance. |
| `ScenesSheet.swift` and corresponding Android advanced scene logic | Removed alongside unavailable controls and effect definitions; no fake supported UI. |
| Crypto/decompiled-table test vectors and old all-392 tests | Preserved privately, replaced with tests for published functionality. Exclusion is intentional product/provenance scope, not a disabled test workaround. |
| Historical `CHANGELOG.md` protocol constant quote | Removed in follow-up commit; publication guard now also scans documentation for quoted protocol-secret assignments. Existing history is unchanged. |
| Full row reproduction in `docs/audit/CATALOG_REVIEW.md` and vendor-derived protocol tables | Replaced by findings/scope documentation; no secret values or withheld datasets reproduced. |
| APK/IPA/build output, diagnostics, private keys, decompiled APKs, local snapshot | Not staged/published. `.gitignore` and scripts/check_publication.py guard obvious artifacts/credentials and known excluded source paths. |

The preserved MIT license and public source citations do not establish rights to unknown historical material. Existing Git history, tags and prior releases are untouched; older public objects may still contain excluded content. The task explicitly forbids rewriting history. Any separate historical/legal remediation requires maintainer review.

Generic project artwork already present in Git is retained; no manufacturer-branded asset was imported. Its original authorship is not independently certified. No new application dependency, cloud service, account, API key, analytics or telemetry was added. Current source, manifests, tests and staged tree must pass review before the authorized push.
