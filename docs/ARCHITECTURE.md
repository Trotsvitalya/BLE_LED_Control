# Technical Architecture

`BLE LED Control` is engineered around three principles: **Local**, **Private**, and **Open Source**. Neither the Android app nor the iOS app contains network permissions (`android.permission.INTERNET` is intentionally absent from `AndroidManifest.xml`), analytics SDKs, or background cloud services.

---

## 1. Repository Layout

```text
.
├── .github/workflows/       # CI pipelines (Android tests + APK, iOS 15+ IPA, tag-driven Releases)
├── app/                     # Primary Android application (Kotlin, minSdk 24 / targetSdk 34)
│   ├── src/main/java/...    # BLE engine, protocol encoders, AES+RC4 session crypto, UI
│   ├── src/main/res/        # Dark UI layouts + 8 localized string bundles (en, uk, de, es, fr, pl, pt, zh)
│   └── src/test/java/...    # JVM JUnit 4 verification tests for all protocols & 392 SKUs
├── ios/                     # Experimental iOS 15+ SwiftUI + CoreBluetooth companion app
│   ├── project.yml          # XcodeGen project specification (unsigned IPA friendly)
│   └── BLELEDControl/       # Swift BLE manager, protocol parity encoders, SwiftUI views, 8 .lproj bundles
└── docs/                    # Architecture, device compatibility, iOS guide, and BLE wire specs
```

---

## 2. BLE Session & Write Pipeline

```mermaid
flowchart LR
    UI["User Action (UI)"] --> ENC["Packet Encoder & Catalog Spec"]
    ENC --> Q["Serialized WriteJob Queue"]
    Q --> GAP["1.15s Per-Device Cooldown"]
    GAP --> GATT["GATT Connect & Service Discovery"]
    GATT --> BGC{"Govee 2b12 / 0x884x Encrypted?"}
    BGC -- "Yes (v1)" --> HS["2-Step 0xE7 Handshake (AES-ECB + RC4)"]
    BGC -- "No" --> TX["Write Frames (220ms pacing)"]
    HS --> TX
    TX --> DISC["Graceful Disconnect & Next Job"]
```

### Key Reliability Mechanisms
1. **Scan-Before-Connect Guard:** Active BLE scans are stopped automatically (`180 ms` settle window) before initiating `connectGatt` / `CBCentralManager.connect`, preventing Android GATT `status=133` radio contention.
2. **Per-Device Cooldown (`1.15 s`):** Enforces a minimum `1150 ms` gap after `disconnect()` before reconnecting to the same controller, eliminating `status=147` (`GATT_CONNECTION_CONGESTED` / connection timeout) on Govee `H70D2` and `ELK-BLEDOM` controllers.
3. **Serialized Characteristic Queue:** Handshake frames (`0xE7 01`, `0xE7 02`) and multi-packet sequences (`h3010` `0xA3` 3-frame units and per-segment RGBIC rainbows) are queued and drained strictly sequentially.
4. **Automatic 3-Attempt Retry:** Transient BLE stack errors (`status` `8`, `19`, `22`, `62`, `133`, `147`) automatically retry up to 3 times, switching to `TRANSPORT_AUTO` on the final Android attempt.

---

## 3. Multilingual System

- **Android (`AppCompatDelegate.setApplicationLocales`):** Supports automatic OS locale matching plus an instant in-app language picker persisted via `AppLocalesMetadataHolderService` (`autoStoreLocales = true`). Dedicated `values-en/strings.xml` prevents multi-locale fallback glitches when selecting English on non-English phones.
- **iOS 15+ (`LocalizationManager`):** Live `@Published` `.lproj` bundle resolver stored in `UserDefaults`, switching all SwiftUI views and BLE status logs immediately without restarting the app.

---

## 4. Naming Evolution Note

The Android package originated as a Govee-only controller (`com.govee.withoutapp`, `GoveeBleManager`, `GoveePackets`, `GoveeDeviceCatalog`), while the iOS codebase already uses ecosystem-neutral names (`BleLedManager`, `LedPackets`, `DeviceCatalog`). A gradual refactor of the internal Android class names to `BleLedManager` / `LedPackets` / `DeviceCatalog` (while preserving `applicationId` for seamless APK upgrades) is tracked in [`ROADMAP.md`](../ROADMAP.md).
