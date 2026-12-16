# Catalog review and publication boundary

The initial working tree contained 392 inherited Govee records. Structural review found 44 entries with more segments than the assigned mask could address. None of those counts established physical support. The vendor-attributed bulk table and this audit’s row-for-row reproduction were excluded from publication because their provenance was not established.

The original working tree, including both user SKU-boundary fixes and every removed table, is preserved outside Git in `%USERPROFILE%/.codex/local-quarantine/ble-led-control-20261216-231704`. Git history is not rewritten: historical objects may still contain the original material.

The current source has five independently entered public protocol profiles, compared field-for-field across Kotlin/Swift by scripts/check_project.py. See [SUPPORTED_DEVICES.md](../SUPPORTED_DEVICES.md) for manufacturer, family, features, firmware limits, sources and status. Unknown profiles have no capabilities. H1270/H6072 and non-Govee protocols remain unsupported in this publication; no catalog count or advertisement grants control.

Only whole-strip RGB framing is exposed for H617A/H6199. No per-segment editor, scene/temperature/music/video control or geometry beyond the documented common 15-segment mask is advertised. Exact firmware and physical verification remain required.
