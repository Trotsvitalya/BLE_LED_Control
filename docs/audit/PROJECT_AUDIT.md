# Project audit — phase 2

2026-12-16; baseline `9a40c70`. The previous 17-test/47-warning result was reproduced before editing. [Final report](FINAL_REPORT.md) records current scope and exact validation. No project hardware verification is claimed.

| Area | Finding / resulting implementation | Remaining evidence needed |
|---|---|---|
| Authorization | Explicit device selection; groups/imports never grant selection; lifecycle/revocation cancels work | Physical spoofing/race tests; legacy addresses are not authenticated |
| Transport | Scoped Govee endpoints; H6104-only UART; notification/CCCD sequencing; bounded serialized queue; stale-generation guards | Android callback/radio and CoreBluetooth disconnect-race integration |
| Retry | At most three pre-control attempts; no automatic replay after accepted control submission | Real adapter and device fault injection |
| Protocol | Five public plaintext profiles, independently composed frames, strict boundaries/XOR | Exact firmware/unit qualification; brightness 254-vs-255 discrepancy |
| Bidirectional state | H6159 AA01/04/05/06 only, echo defense, per-connection evidence, partial observation merge | Continuous connection, physical button behavior, freshness, causal ACK |
| RGBIC / CCT / effects | Interactive segments, temperature, effect/scene/music/video tables excluded | Licensed source and model/firmware captures before enabling |
| Encryption | Only public metadata rejection; cipher/constant/handshake implementation excluded | Provenance and maintainer review; no secrets are to be extracted |
| Catalog | Five Protocol Verified entries; H1270/H6072/other brands unsupported | Independent hardware reports per capability |
| Local state | Favorites/presets/groups and strict bounded backup import/export; atomic invalid restore; duplicate/UTF-8 validation | Device/UI/file-provider lifecycle testing |
| Diagnostics | Explicit bounded redacted export; no automatic upload | Manual review of exports and concurrent UI lifecycle |
| UI | Capability-gated controls, ListAdapter rows, localization, themed icon, removed inactive controls | TalkBack/VoiceOver, visual/font-scale and real permission flows |
| Offline | Both merged manifests lack Internet/network-state permission; no cloud/ads/analytics implementation found | Airplane-mode hardware procedure |
| Dependencies | 62 resolved runtime coordinates; point-in-time OSV zero matches; no dependency changes | Ongoing advisory and transitive notice review |
| Testing | 21 JVM tests each variant; deterministic shared write-gate fake, vectors and invalid input | Device integration and macOS simulator/CoreBluetooth |
| Lint | 47 -> 5 warnings; all originals individually dispositioned | Coordinated dependency/toolchain upgrade, older API UI checks |
| Licensing | Questionable encrypted/catalog/table/vendor implementations excluded; licenses and history preserved | Human provenance/asset review; history still contains earlier material |
| Release | Debug/release assembly validated; unsigned release APK only; no tag/release | Physical evidence, iOS validation, provenance and maintainer signing |

## Original requirements still partial

Multiple-brand mission is unfinished; discovery is not broad functional support. No hardware-tested entry exists. No universal color-temperature, scene/music/video or segment control remains enabled. Firmware identification is H6159-readback-only and absent when unreported. RSSI is scan evidence; negotiated MTU is unknown. A control transport status is not execution confirmation. Persistent external-state/button synchronization and causal acknowledgements are not implemented. iOS lacks Android local backup/group/preset/readback/diagnostics parity. Source/UI gates and mocks do not substitute for physical radio, lifecycle, accessibility or integration tests.

## Preservation and publication

All pre-phase-2 working sources, including original user regex edits and excluded functionality, were copied outside the repo before removal to `%USERPROFILE%/.codex/local-quarantine/ble-led-control-20261216-231704`. Nothing in that directory is staged. Both original regex edits remain in the current Kotlin/Swift curated catalogs. No parent-workspace proprietary APK/decompiled content or unrelated files were used. No force-push/history rewrite, tag or stable release is permitted. Publication checks inspect index bytes; they cannot prove absence of all secrets or establish legal compliance.
