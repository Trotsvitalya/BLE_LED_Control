# Architecture

Android: XML/AppCompat UI → explicit authorization + DeviceSupport → PendingCommands → one active connect/discover transaction → scoped GATT endpoint → metadata-only encryption rejection → CCCD setup → paced serialized writes → qualified partial readback → disconnect. CoreBluetooth follows the same selection/plaintext boundary, with incomplete Android feature parity.

- Catalogs contain five public profiles, not the excluded inherited bulk table. Unknown devices have no capabilities. Application ID and API 24 minimum remain unchanged.
- GoveePackets/LedPackets contain independently composed basic plaintext framing. No vendor lookup/scene tables, credential reads or cipher remain.
- GoveeEncryptionPolicy validates metadata only; unsupported/unknown encryption requirements stop before lighting commands. No fallback or handshake is synthesized.
- PendingCommands coalesces pending properties per device and preserves intervening request order. GattWriteGate is used by real callbacks and deterministic fake transports; it rejects concurrent/duplicate/stale write progress. Retry backoff is bounded to three attempts and never replays a submitted control. Query-only refreshes may retry because they do not change state.
- Android session mutation runs on the main looper. Generation guards invalidate stale scheduled connections; background/destruction/revocation cancels work. Async ListAdapter row snapshots replace whole-list invalidations.
- H6159 ReadbackSession validates exact 20-byte XOR replies, rejects query echoes, resets power evidence per connection, and parses only explicit power/nonzero brightness/legacy RGB/raw mode/printable firmware. White mode clears stale RGB without inventing Kelvin. Observed fields are separate from requested command status; old job IDs cannot overwrite newer requests.
- Connections are short-lived. Only notifications received while connected can update observations. Refresh is explicit; disconnected external-button changes are not continuously synchronized.
- LocalProfiles keeps bounded versioned backups, favorites, RGB presets and groups. Duplicate/unknown fields, invalid addresses/RGB/names/counts, malformed UTF-8 and >64-KiB imports fail before replacement. Backups never grant authority or send commands. A bounded worker performs file-provider I/O.
- Diagnostics retains 200 events with ephemeral aliases and safe public packet families. No real device was contacted during audit. Firmware/negotiated MTU stay unknown unless observed; default MTU 23 fits all published 20-byte frames.

No network/analytics/cloud SDK was added. Both merged manifests and APK permissions are reviewed, and automatic backup/device transfer is excluded. Pure/fake transport tests are not Android/CoreBluetooth platform or physical radio tests. See audit/FINAL_REPORT.md for results and PUBLICATION_REVIEW.md for withheld material.
