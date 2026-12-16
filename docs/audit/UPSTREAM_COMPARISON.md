# Upstream comparison

Inspected 2026-12-16 via shallow public Git checkouts outside this repository. Commit IDs pin the actual inspected snapshots. Licenses were read from each checkout, not inferred from repository descriptions. No upstream source files were copied into the app. Factual protocol observations informed independently written fixes. No upstream hardware report counts as a project hardware test.

## lasswellt/govee-homeassistant

- Source: https://github.com/lasswellt/govee-homeassistant/tree/1bc6e2faf31da8b8fc8edb40083ee9e881a82919
- Commit: `1bc6e2faf31da8b8fc8edb40083ee9e881a82919`. License: **MIT** (root license checked).
- Compared upstream files: `custom_components/govee/api/ble.py; ble_status.py; ble_crypto.py`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: Local lighting transport scopes H6104 UART FFE1 separately; only H6199 and H1270 are in its command-supported allowlist. H1270 is noted as encryption-required. H6072 can advertise but ignore writes. The status decoder handles AA01/04/05 and EE20 selectively. Connection cleanup, query waits and device-reported state are separated from optimistic command state.
- Decision: Added H6104-only UART routing, scoped endpoints, fail-closed encryption metadata behavior and cautious statuses. No cloud API/client code imported.

## Mezzle/govee-bluetooth

- Source: https://github.com/Mezzle/govee-bluetooth/tree/fe954d3ba6914750febf7d363e4cb2d4ac829339
- Commit: `fe954d3ba6914750febf7d363e4cb2d4ac829339`. License: **MIT** (root license checked).
- Compared upstream files: `custom_components/govee_bluetooth/protocol.py; models.py; readback.py; device.py`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: 20-byte XOR frames, AA01 power and AA04 brightness queries agree with existing framing. H6159 is legacy 02 with brightness 255, contradicting the original local h6006/100 assignment. H617A uses 15 on captured pact 10/1, firmware 3.02.24; segment readback is firmware-qualified. AA05 has mode-dependent layouts. EE20 brightness is enabled for H60A6 rather than every model.
- Decision: Corrected H6159 on both platforms. Independently added exact-length/checksum validation and H6159-only partial AA01/04/05/06 readback on Android. Phase 2 now enables H6159-only legacy AA05 explicit RGB/raw mode plus AA06 ASCII firmware; white clears stale RGB and no Kelvin is inferred. EE20 and segment parsers remain disabled without an adequate local firmware/profile qualifier.

## Jaano/govee_lights

- Source: https://github.com/Jaano/govee_lights/tree/52461db4b5834754f4551a1a284aaf4cec8d70e8
- Commit: `52461db4b5834754f4551a1a284aaf4cec8d70e8`. License: **MIT** (root license checked).
- Compared upstream files: `custom_components/govee_lights/govee_ble.py; models.py; GOVEE_BLE.md`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: Separates query frames from commands; caps concurrent connections, bounds connect/disconnect and repeats power writes without response. Advertisement power parsing is model-qualified. Segment A5 grouping and paired readback are family-dependent. State synchronization has more coverage than this app.
- Decision: Adopted bounded retry and partial-state principles. Did not copy repeated-write behavior: even current basic jobs should not replay after control submission. No cloud coordinator dependencies imported.

## Bluetooth-Devices/led-ble

- Source: https://github.com/Bluetooth-Devices/led-ble/tree/978eb8ab82bbb263765adf5dad2cab59fcdd4ae0
- Commit: `978eb8ab82bbb263765adf5dad2cab59fcdd4ae0`. License: **Apache-2.0** (root license checked).
- Compared upstream files: `src/led_ble/led_ble.py; const.py; model_db.py; protocols/`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: LED-BLE uses ef0177 state queries, notification-driven model/version selection, multiple read/write endpoints and model-specific protocol implementations. Shared UUIDs alone do not identify a Triones dialect. The inherited app assumed one Triones frame family for many aliases and lacked these negotiations.
- Decision: Restricted runtime control to explicit prefixes/profiles and scoped endpoint pairs. Did not import the Python transport or blanket model support. Phase 2 excludes these unqualified vendor builders entirely; names may be discovered but have no controls.

## Bluetooth-Devices/govee-ble

- Source: https://github.com/Bluetooth-Devices/govee-ble/tree/3d0bd84b9bd90c71a399a0c77d6e85a4d79dbda6
- Commit: `3d0bd84b9bd90c71a399a0c77d6e85a4d79dbda6`. License: **Apache-2.0 root; parser.py declares MIT-origin attribution** (root license checked).
- Compared upstream files: `src/govee_ble/parser.py; tests/`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: Primarily parses Govee sensor advertisements: temperature, humidity, battery, probes and other sensor state. Manufacturer recognition and length checks are relevant, but it does not establish lighting GATT command or encrypted-session compatibility. parser.py explicitly credits an MIT bleparser source.
- Decision: No sensor cipher/key or protocol copied. Govee manufacturer advertising is discovery evidence only; it never grants control capabilities.

## Beshelmek/govee_ble_lights

- Source: https://github.com/Beshelmek/govee_ble_lights/tree/fc13097ef54c7b4a77f044659c138965e8b2d91a
- Commit: `fc13097ef54c7b4a77f044659c138965e8b2d91a`. License: **MIT** (root license checked).
- Compared upstream files: `custom_components/govee-ble-lights/light.py; govee_utils.py; govee_api.py`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: light.py defines 2b11, 33/01 power, 04 brightness and 05 color; segmented models include H6053, H6072, H6102 and H6199. govee_utils.py builds indexed multi-packet units and XOR signatures. Its govee_api.py uses manufacturer HTTP/account APIs, which are outside the project mission.
- Decision: Used public packet facts as a cross-check; no cloud code, API keys, scene cloud download or account requirements imported. Catalog presence remains separate from physical support.

## bwp91/homebridge-govee

- Source: https://github.com/bwp91/homebridge-govee/tree/1fea70f62d2c362e50eca78f110d6ea70a5f7743
- Commit: `1fea70f62d2c362e50eca78f110d6ea70a5f7743`. License: **MIT** (root license checked).
- Compared upstream files: `lib/connection/ble.js; lib/utils/command-builder.js; lib/connection/ble-connect.test.js; ble-scan.test.js`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: Repository resolves the former bwp91 path to the Homebridge project. BLE transport, command builder and connection/scan regression tests are useful references. LAN, HTTP, OpenAPI and AWS clients are separate modules. Command metadata may come from vendor services and cannot establish standalone local availability.
- Decision: No AWS/LAN/HTTP modules, certificate assets or account dependencies imported. Retained a Bluetooth-only application and added safe queue/connection regression coverage.

## wez/govee2mqtt

- Source: https://github.com/wez/govee2mqtt/tree/6f5a8449ca63da8bdc7cc696288a993681ff2a69
- Commit: `6f5a8449ca63da8bdc7cc696288a993681ff2a69`. License: **MIT** (root license checked).
- Compared upstream files: `src/ble.rs; src/lan_api.rs; src/platform_api.rs; src/iot.rs`.
- Local comparison: `GoveePackets.kt` / `LedPackets.swift`, catalogs, BLE managers and `DeviceSupport`.
- Findings: ble.rs registers packet codecs by SKU/type, checks decode structure and represents unknown payloads as generic bytes. These BLE-formatted payloads also travel inside non-BLE/cloud transports; file naming does not prove direct GATT transport. LAN/platform/IoT integrations are outside scope.
- Decision: Used the SKU-qualified codec approach as a design reference, without porting code or any MQTT/cloud dependency. Unknown notifications remain unconfirmed rather than treated as execution acknowledgements.

## Model investigation decisions

| Model | Evidence and runtime decision |
|---|---|
| H6104 | Legacy 02 RGB; alternate FFE1 UART endpoint documented upstream. Basic control profile retained, no universal camera/CCT/scene support inferred. |
| H6199 | 15 segmented color in current catalog and multiple upstream sources; basic controls only. Upstream reports lag and firmware differences; no hardware claim here. |
| H1270 | Upstream notes encryption-required, segmented commands. Excluded from the current catalog and unsupported while crypto provenance and firmware qualification are unresolved. |
| H6072 | Missing from local catalog; contradictory advertising-vs-command behavior upstream. Remains unsupported, no guessed fallback. |
| H617A | 15 color and percentage brightness match captured source profile. Basic controls only; no universal encryption or segment-state claim. |

## Access and provenance limits

The public project issue endpoint returned an empty open-issue list on the audit date; no unseen issue history is inferred. The additional historical `Brady-Woods/govee-ble-local` source URL cited by upstream could not be cloned (repository not found). This prevents validating the existing crypto port attribution. Vendor-attributed implementations/tables and crypto have been excluded from the current tree; inherited history and generic assets still require review. No proprietary APKs, credentials or decompiled source from the parent workspace were imported.

## Phase-2 function-level comparison

Each row uses the pinned revision/license above; links identify the exact inspected source rather than a moving default branch. All eight clones were fetched again during phase 2 and their inspected HEADs remained unchanged. Local implementation is independently composed; no copied source or new runtime dependency was introduced.

| Upstream source / relevant function | Local implementation and difference | Missing behavior / decision / evidence |
|---|---|---|
| [lasswellt ble_status.py](https://github.com/lasswellt/govee-homeassistant/blob/1bc6e2faf31da8b8fc8edb40083ee9e881a82919/custom_components/govee/api/ble_status.py): `decode_h6104_status` | `GoveeReadback.decode`, `ReadbackSession`: query-equal AA01 OFF is ambiguous. Our parser is H6159-only, not a universal H6104 parser. | Fixed false OFF confirmation: require same-session non-echo ON evidence; reset each session. Echo/reset regression tests. First OFF may remain unknown deliberately. |
| [lasswellt ble.py](https://github.com/lasswellt/govee-homeassistant/blob/1bc6e2faf31da8b8fc8edb40083ee9e881a82919/custom_components/govee/api/ble.py): `_build_brightness_frame`, `_build_rgb_single_frame`, `_build_rgb_segmented_frame`, `_ensure_connected` | `GoveePackets`, `LedPackets`, both managers: basic frame facts agree; H6104 alternate FFE1 scoped separately. | Upstream read decoder scales brightness 254 while general writes use 255: retain 255 profile with uncertainty documented, no hardware proof. H1270 encryption-required and H6072 unreliable writes are not promoted to support. |
| [Mezzle protocol.py](https://github.com/Mezzle/govee-bluetooth/blob/fe954d3ba6914750febf7d363e4cb2d4ac829339/custom_components/govee_bluetooth/protocol.py): `build_frame`, `power_frame`, `brightness_frame`, `rgb_frame`, `control_write_response`, `_parse_reply`, `_parse_mode` | Plaintext builders and strict H6159 readback: exact 20 bytes/XOR, query/command separation, prefer write response if available. | Corrected H6159 02/255. Added AA05 selector01 explicit RGB/white flag/raw mode and AA06 printable firmware. Tests cover malformed bytes, white clears RGB, frame corruption, finite HSV and brightness bounds. No white-tint-to-Kelvin inference. |
| [Mezzle readback.py](https://github.com/Mezzle/govee-bluetooth/blob/fe954d3ba6914750febf7d363e4cb2d4ac829339/custom_components/govee_bluetooth/readback.py): `resolve` | `DeviceSupport`, five profiles, H6159-only query list. Upstream qualifies segment pages by model/pact/firmware. | H617A pages require captured pact10/1, firmware3.02.24; EE20 is H60A6-specific evidence, not universal. Both remain unsupported here. No hardware evidence supplied by mocks. |
| [Jaano govee_ble.py](https://github.com/Jaano/govee_lights/blob/52461db4b5834754f4551a1a284aaf4cec8d70e8/custom_components/govee_lights/govee_ble.py): `GoveeBLE.build_single_packet`, `sign_payload`, `query_state`; coordinator methods `_start_notify`, `_notify_callback`, `_send_state_queries`, `_query_state_after_command`, `_ensure_connected`, `disconnect`, `_handle_ble_unavailable` | Android CCCD setup/queries/cleanup and `GattWriteGate` separate observations from requested values; app sessions are short rather than persistent coordinator state. | No universal advertisement state or repeated write port. Continuous state/button synchronization and expected-command matching remain missing. Deterministic fake verifies serialization, timeout/no-replay and isolated device gates; not OS callback integration. |
| [led-ble led_ble.py](https://github.com/Bluetooth-Devices/led-ble/blob/978eb8ab82bbb263765adf5dad2cab59fcdd4ae0/src/led_ble/led_ble.py): `LEDBLE._notification_handler`, `_resolve_characteristics`, `_resolve_protocol`, `_send_command_locked`, `_release_dropped_client`, `_execute_disconnect` | The old blanket LED-BLE/Triones mapping lacked version-dependent negotiation. Current app publishes no such builder. | Upstream negotiates model/version/endpoints. Exclusion avoids guessed aliases/CRC/layouts. Additional research-only flux_led comparison below confirms different packet lengths. No Python/library port. |
| [govee-ble parser.py](https://github.com/Bluetooth-Devices/govee-ble/blob/3d0bd84b9bd90c71a399a0c77d6e85a4d79dbda6/src/govee_ble/parser.py): `GoveeBluetoothDeviceData._start_update`, `_process_mfr_data` | Both scanners treat manufacturer advertisements as discovery/encryption metadata, not permission or capability. | Sensor advertising formats do not establish lighting GATT support. No sensor keys/ciphers imported. Tests confirm unknown models have no capability even when names look related. |
| [Beshelmek light.py](https://github.com/Beshelmek/govee_ble_lights/blob/fc13097ef54c7b4a77f044659c138965e8b2d91a/custom_components/govee-ble-lights/light.py): `GoveeBluetoothLight._prepareSinglePacketData`, `_connectBluetooth`, `async_turn_on`; `govee_utils.py.sign_payload` | Independent power/brightness/RGB frame builders cross-checked against public 33/01/04/05 and XOR facts. | Its cloud GoveeAPILight is outside scope. An upstream model list alone does not qualify every firmware or resolve conflicting H6072 behavior. Full-vector and profile-boundary tests exercise retained layouts. |
| [homebridge ble.js](https://github.com/bwp91/homebridge-govee/blob/1fea70f62d2c362e50eca78f110d6ea70a5f7743/lib/connection/ble.js): `BLEConnection`, `setupEventListeners`, `handleAdapterPowerLoss` | Local bounded queue and adapter/lifecycle cancellation follow the same need for explicit transport teardown. Upstream credits govee-led-client. | No account-derived command metadata, AWS/HTTP/LAN/certificate assets imported. App has no cloud dependency; physical adapter recovery still needs hardware testing. |
| [wez ble.rs](https://github.com/wez/govee2mqtt/blob/6f5a8449ca63da8bdc7cc696288a993681ff2a69/src/ble.rs): `PacketManager.encode_for_sku`, `decode_for_sku`, `PacketCodec` registration | `DeviceSupport` and model-qualified decoder reject unsupported layout assumptions. | SKU-qualified payload codec is not evidence of direct GATT transport or universal acknowledgements. No MQTT/LAN/platform/IoT dependency imported; unknown payloads remain unconfirmed. |

Additional source: [beville/flux_led](https://github.com/beville/flux_led/tree/c75db8ad5de5aef0eb17b4187e0b08b09904c96a), **LGPL-3.0**, research only. Source protocol implementations distinguish five-byte original LEDENET layouts from RGBW variants, reinforcing why one blanket Triones mapping is unsafe. No code/library was copied, linked or redistributed. Historical `Brady-Woods/govee-ble-local` attribution could not be resolved (repository not found); encrypted functionality therefore stays excluded.

## Bidirectional coverage after phase 2

Notification subscription and Android CCCD completion precede qualified queries. H6159 AA01/AA04/AA05/AA06 are partial snapshots; malformed/query-equal packets are not evidence of execution. Active mode is a raw device-reported value, firmware is printable ASCII, and explicit RGB requires the legacy white flag to be zero. Color temperature, segment geometry/pages and EE20 are unavailable. Physical button/external updates are only potentially observable during a short connection, not promised continuous synchronization. No parser claims a write callback as physical ACK. iOS notifications are not promoted to observed state and readback parity remains missing.
