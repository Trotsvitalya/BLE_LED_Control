# Final development and publication audit

Audit date: 2026-12-16. Baseline: `9a40c70`, branch `main`, repository [BLE_LED_Control](https://github.com/Trotsvitalya/BLE_LED_Control). This is a reviewed development snapshot, not a stable release or hardware certification. No tag or release is authorized. Publication is explicitly authorized by the current request; remote commit verification is recorded separately in [PUBLICATION_RESULT.md](PUBLICATION_RESULT.md).

## Independent verification of previous work

The previous working tree was rebuilt before phase 2: debug/release assembly, both JVM test variants (17 tests each), and both lint tasks passed, with 47 warnings per variant. Both merged manifests had no Internet/network-state permissions. This reproduced the earlier result, but did not validate physical behavior or source provenance. The original bounded model-extraction regex changes are preserved in both Kotlin and Swift. A complete private pre-phase-2 source snapshot preserves all earlier uncommitted work; see [publication review](PUBLICATION_REVIEW.md).

## Corrections and current behavior

- Replaced the unqualified 392-model catalog and vendor-attributed encoders/tables with five independently entered public plaintext profiles. H6159 uses legacy `02` RGB and raw brightness 255; H6104/H6127 share this profile, while H617A/H6199 use the qualified 15-mask RGB form and percentage brightness. These are **Protocol Verified**, not project Hardware Tested. Firmware restrictions and conflicting evidence are in the [matrix](../SUPPORTED_DEVICES.md).
- Excluded encrypted implementation, embedded vendor protocol constant, Kelvin/effect tables, advanced scenes and unqualified vendor builders pending provenance review. Metadata may identify an encryption requirement, but no secret or cryptographic session is negotiated. Encrypted/unknown requirements stop rather than downgrade. No upstream or proprietary source was imported.
- Found that a query-equal `AA01` packet could falsely confirm OFF. Readback now rejects echoes; OFF requires prior non-echo power evidence within that connection. A new connection resets this evidence. Zero-brightness query echoes stay unknown.
- Added Android H6159-only read-only refresh, `AA05 01` legacy explicit-RGB/raw-mode parsing and `AA06` printable firmware parsing, alongside `AA01/04`. White mode clears stale RGB rather than inventing Kelvin. Partial observations merge without replacing unrelated known fields. Invalid lengths/XOR/model/header/values are ignored. `EE20` and RGBIC segment pages remain unsupported because their layouts are model/firmware-specific.
- Kept request/transport status separate from device observations. GATT completion does not prove execution. The app closes bounded sessions; it does not continuously synchronize physical-button changes or disconnected state. Notifications during the session can update qualified observations; causal command acknowledgements are not implemented.
- Retained explicit per-device authorization, scoped endpoints, CCCD sequencing, bounded serialized writes/coalescing, lifecycle/revocation cleanup and retries only before any control frame is submitted. The same write gate is exercised by deterministic fake transports. H6104 alone may use the documented FFE1 alternate endpoint. Queries are separate from control commands.
- Retained local favorites, RGB presets, groups, strict bounded configuration backup/restore and explicit redacted diagnostics on Android. Imports never authorize devices or send commands. Fixed duplicate backup keys, invalid UTF-8 rejection and atomic invalid restore coverage.
- Replaced full-list RecyclerView notifications with immutable ListAdapter/DiffUtil rows; localized UI formatting; removed duplicate background painting and unused resources; added monochrome adaptive icons. Preserved Ukrainian documentation and all existing language bundles. See every initial warning disposition in [LINT_REVIEW.md](LINT_REVIEW.md).

## Validation

Final command (JDK 17, SDK 34/build-tools 34.0.0, Gradle 8.7):

```powershell
.\gradlew.bat test assembleDebug assembleRelease lintDebug lintRelease --no-daemon --console=plain
python -X utf8 scripts/check_project.py --manifest app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml
python -X utf8 scripts/check_project.py --manifest app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml
python -X utf8 scripts/check_release.py v1.5.0
python -X utf8 scripts/check_publication.py --staged
git diff --cached --check
```

The positional `v1.5.0` argument checks existing version metadata; it creates no tag. Exact current test/lint counts, artifact hashes and sizes are in [validation/RESULTS.json](validation/RESULTS.json). Final JVM coverage is 21 tests per variant (4 protocol, 9 safety/readback, 5 local-profile, 3 simulated GATT), zero failures/errors/skips. Lint fell from **47 to 5 warnings per variant**, with zero errors and no new suppressions/baseline. Retained: one API-31-only permission flag ignored on older OS versions, and four dependency-update availability notices. Dependencies remain pinned pending coordinated toolchain testing.

Tests cover both retained packet layouts and full vectors, XOR corruption, malformed frames, boundary RGB/brightness/HSV, detection/capability gating, encryption metadata rejection, readback echoes/mode/RGB/firmware/merging, queue ordering/revocation/cross-device isolation, timeout/retry/no-replay write gate behavior, backup roundtrip/strictness/atomicity and diagnostic redaction. CRC-based protocols were excluded, so CRC tests would not validate current functionality. Fake transports exercise shared policy code, not Android BluetoothGatt or radio integration. There is no executed device integration suite.

Source/resource gates check matching five-profile Kotlin/Swift catalogs, all translated keys, XML/plists, six packet fixtures and merged-manifest permission/backup rules. Workflow/issue YAML is parsed separately. The 62-coordinate resolved runtime dependency inventory and OSV lookup had zero advisory matches; this is a point-in-time database result, not proof of vulnerability absence. No app dependency was added/upgraded. Source/dependency behavior inspection identified no cloud, analytics, ads, account or upload implementation. Both final merged manifests exclude INTERNET and ACCESS_NETWORK_STATE.

Generated local artifacts (ignored, not committed):

- `app/build/outputs/apk/debug/app-debug.apk` (developer debug signature).
- `app/build/outputs/apk/release/app-release-unsigned.apk` (unsigned; maintainer signing required).
- `app/build/reports/lint-results-debug.html` and `lint-results-release.html`.
- `app/build/test-results/testDebugUnitTest/` and `testReleaseUnitTest/`.

## Remaining blockers and limits

No physical Android/BLE device was available. No Xcode/macOS build ran locally; Swift XCTest and simulator CI are configured, and the iOS app remains experimental without Android readback/local-data parity. No hardware promotion is justified. Follow [HARDWARE_TESTING.md](../HARDWARE_TESTING.md) and submit the structured GitHub hardware report.

CCT, effects/scenes/music/video, interactive RGBIC segment controls/readback, universal `EE20`, encrypted sessions, H1270, H6072 and non-Govee protocols are unsupported in the published tree. Broad compatibility was deliberately reduced to evidence-backed controls. Manufacturer detection is not authenticated identity; shared UUIDs and names are insufficient. Long-lived bidirectional synchronization, observed-state freshness and causal execution acknowledgements remain unfinished.

Inherited provenance remains a human-review blocker: existing Git history still contains older material and was not rewritten. Removed working-tree functionality is preserved privately, not licensed for redistribution by this audit. Generic project assets were retained without independent authorship certification. Public protocol facts, independent rewriting and AI assistance do not establish clean-room status or legal clearance. See [sources](../PROTOCOL_SOURCES.md), [interoperability](../INTEROPERABILITY.md), [third-party notices](../../THIRD_PARTY_NOTICES.md) and [publication exclusions](PUBLICATION_REVIEW.md).
