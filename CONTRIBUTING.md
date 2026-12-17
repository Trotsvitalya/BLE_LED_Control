# Contributing to BLE LED Control

Thank you for helping build an open, privacy-first Bluetooth lighting controller! Please keep all code, comments, commit messages, issues, and pull requests in **English** so the international community can collaborate easily.

---

## Adding Support for a New BLE LED Controller

1. **Inspect GATT Services & Characteristics**
   - Record the advertised BLE device name prefix, Manufacturer Specific Data (if any), Service UUID, and Write / Notify Characteristic UUIDs (e.g. using *nRF Connect*).
   - Document the wire specification in [`docs/protocols/`](docs/protocols/README.md) and update [`docs/SUPPORTED_DEVICES.md`](docs/SUPPORTED_DEVICES.md).

2. **Implement Packet Builders & Catalog Routing**
   - **Android:** Update [`GoveeDeviceCatalog.kt`](app/src/main/java/com/govee/withoutapp/GoveeDeviceCatalog.kt), [`GoveePackets.kt`](app/src/main/java/com/govee/withoutapp/GoveePackets.kt), [`GoveeBleManager.kt`](app/src/main/java/com/govee/withoutapp/GoveeBleManager.kt), and scene picker dialogs in [`MainActivity.kt`](app/src/main/java/com/govee/withoutapp/MainActivity.kt).
   - **iOS 15+ (if applicable):** Mirror the catalog entry and packet builders in [`DeviceCatalog.swift`](ios/BLELEDControl/Models/DeviceCatalog.swift), [`LedPackets.swift`](ios/BLELEDControl/Protocols/LedPackets.swift), and [`BleLedManager.swift`](ios/BLELEDControl/BLE/BleLedManager.swift).

3. **Add Automated Protocol Unit Tests**
   - Add wire-level hex assertions for Power, Brightness, RGB, CCT, Speed, and Scenes in [`LedProtocolVerificationTest.kt`](app/src/test/java/com/govee/withoutapp/LedProtocolVerificationTest.kt).

4. **Keep Localization in Sync**
   - Whenever adding UI labels, update `app/src/main/res/values/strings.xml`, `values-en/strings.xml`, all translated `values-*/strings.xml` files, and `ios/BLELEDControl/Resources/*.lproj/Localizable.strings`.

---

## Running Tests & Building Locally

Requirements: **JDK 17+** and **Android SDK API 34**.

```bash
./gradlew testDebugUnitTest assembleDebug --no-daemon
```

---

## Community Standards

By participating in this project, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md) and [Responsible BLE Use Policy](SECURITY.md).
