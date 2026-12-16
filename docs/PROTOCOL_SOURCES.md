# Protocol sources and provenance

Publication review: 2026-12-16. Exact inspected commits and function-level comparisons are in [UPSTREAM_COMPARISON.md](audit/UPSTREAM_COMPARISON.md). All eight requested checkouts were fetched again; inspected heads were unchanged. No cloud integration, vendor SDK or new application dependency is introduced.

## Published implementation

- `GoveePackets.kt` / `LedPackets.swift`: independently composed plaintext 20-byte XOR framing and basic power/brightness/RGB builders from public protocol facts. Source: Mezzle/govee-bluetooth `fe954d3ba6914750febf7d363e4cb2d4ac829339`, `protocol.py` functions `build_frame`, `power_frame`, `brightness_frame`, `rgb_frame`; MIT license checked. Beshelmek’s `GoveeBluetoothLight._prepareSinglePacketData` provides an additional MIT framing cross-check. No lookup/effect tables copied.
- Five catalog entries: independently entered H6104/H6127/H6159 legacy 02/255 and H617A/H6199 common segmented 15/100 profiles from Mezzle `models.py`. Hardware/firmware qualifiers remain unknown unless separately recorded. Protocol Verified is a software-evidence tier, not local hardware verification.
- H6159 AA01/AA04/AA05/AA06 parsing: independently implemented from Mezzle `protocol.py` (`_parse_reply`, `_parse_mode`) and `readback.py.resolve`. Report only power, nonzero brightness, explicit legacy RGB, raw mode and printable version fields. A white flag never becomes an invented Kelvin value.
- Echo rejection: lasswellt/govee-homeassistant `1bc6e2faf31da8b8fc8edb40083ee9e881a82919`, `api/ble_status.py.decode_h6104_status` documents the AA01 request/OFF ambiguity. The app conservatively rejects query-equal replies and permits OFF only after non-echo ON evidence in the same H6159 connection. A new connection resets that evidence.
- H6104 alternate FFE1 endpoint and encryption metadata: lasswellt `api/ble.py`; only model-scoped endpoint use. `GoveeEncryptionPolicy` is metadata-only: unknown/required encryption stops control. No session handshake, cipher or manufacturer credential remains in the current source tree.

Public protocol observations informed new code; no upstream implementation files were copied or linked. Attribution does not assert that rewriting automatically resolves all rights questions. Human review remains appropriate for protocol interoperability and historical material; this is not a substantiated clean-room project.

## Excluded from publication

The prior Kotlin/Swift crypto port, embedded protocol constant, crypto vectors, 392-entry vendor-attributed catalog, Kelvin tint table, vendor-attributed effect/scene tables and unqualified advanced/multi-vendor builders were removed from the proposed source tree after preservation outside Git. Their exact original source/revision/license chain could not be established. The historical Brady-Woods repository cited upstream remained inaccessible. No manufacturer application/decompiled file, firmware, private signing key or credentials were imported.

See [PUBLICATION_REVIEW.md](audit/PUBLICATION_REVIEW.md) for exact affected paths and local preservation. Existing Git history is retained; excluding current material does not erase historical public objects or settle their legal status. The MIT LICENSE is preserved and does not retrospectively clear unidentified external material.
