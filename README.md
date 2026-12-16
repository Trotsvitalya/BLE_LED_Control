<div align="center">

<img src="docs/assets/banner.svg" width="100%" alt="BLE LED Control — Your lights. Your control.">

# BLE LED Control

**Your lights. Your control.**
*Local. Private. Open Source.*

[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)](app/)
[![Build](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml/badge.svg)](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/Trotsvitalya/BLE_LED_Control?color=B7F300&label=Release)](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest)
[![BLE](https://img.shields.io/badge/BLE-Supported-0082FC?logo=bluetooth&logoColor=white)](docs/protocols/README.md)
[![Cloud](https://img.shields.io/badge/Cloud-Not%20Required-22C55E)](SECURITY.md)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**English** · [Українська](README.uk.md)

[**Download Latest APK**](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest) · [**Supported Devices**](docs/SUPPORTED_DEVICES.md) · [**Protocol Specs**](docs/protocols/README.md) · [**Report a Bug**](https://github.com/Trotsvitalya/BLE_LED_Control/issues) · [**Request a Device**](https://github.com/Trotsvitalya/BLE_LED_Control/issues)

</div>

---

## Overview

**BLE LED Control** is a universal, privacy-first Android application for controlling Bluetooth Low Energy lighting devices directly from your smartphone — a clean open-source replacement for bloated vendor apps.

No proprietary apps. No cloud services. No accounts. No telemetry.
Just you and your lights.

---

## Screenshots

<div align="center">

| Device Discovery | HSV & RGB Color Control | Scenes & RGBIC Effects |
|:---:|:---:|:---:|
| <img src="docs/screenshots/discovery.svg" width="250" alt="Device Discovery"> | <img src="docs/screenshots/color-control.svg" width="250" alt="HSV and RGB Color Control"> | <img src="docs/screenshots/effects.svg" width="250" alt="Lighting Effects and RGBIC"> |

</div>

---

## Features

- **100% Local BLE Communication** — Direct GATT control with zero internet permissions (`INTERNET` permission is completely omitted).
- **8 Lighting Ecosystems in One App** — Controls **392 cataloged Govee SKUs** (including `0xE7` `AES-ECB + RC4` encrypted controllers), **LotusLamp X / ELK-BLEDOM**, **MELK Symphony**, **MohuanLED**, **Triones / HappyLighting**, **SP1xx**, **BanlanX (`SP6xxE`)**, and **MiPow Playbulb**.
- **Precision HSV & RGB Color Picker** — Live 7-stop Hue spectrum, dynamic Saturation/Value gradient sliders, and 8 one-tap color swatches.
- **Brightness & Color Temperature** — Smooth dimming (with hardware-accurate scaling) and tunable `2000K–9000K` warm-to-cool white control.
- **Dynamic Scenes, Speed & RGBIC Zones** — Per-segment RGBIC rainbows and split-zone presets, addressable IC chasing modes, effect speed control, microphone reactive modes, and TV camera Ambilight modes.
- **Resilient BLE Connection Engine** — Automatic scan-stop before connecting, `1.15 s` reconnect cooldown, serialized GATT packet queue, and 3-attempt auto-retry.
- **8 Interface Languages + In-App Switcher** — Automatically matches your phone's language or switches instantly in-app between **English**, **Українська**, **Deutsch**, **Español**, **Français**, **Polski**, **Português**, and **中文**.
- **Obsidian & Neon-Lime Dark UI** — High-contrast `#0B0D10` / `#181C22` / `#B7F300` interface built for comfortable nighttime lighting control.

---

## Download

### Android (`7.0+`, API 24–34)

1. Go to [**GitHub Releases**](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest) and download **`BLE-LED-Control-v1.5.0.apk`**.
2. Open the `.apk` on your Android device and install it.
3. Prefer bleeding-edge commits? Grab the latest automated build artifact from [**GitHub Actions**](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml).

> **iOS 15+ Experimental Build:** An unsigned iOS 15+ SwiftUI companion `.ipa` is also built automatically for sideloading (AltStore / SideStore / Sideloadly / TrollStore). See [**docs/IOS.md**](docs/IOS.md) for details.

---

## Supported Devices

| Ecosystem / Brand | Example Models & BLE Prefixes | Status |
|---|---|---|
| **Govee / ihoment / Minger** (Legacy & Camera) | `H6104`, `H6127`, `H6159`, `H6199`, `Minger_*` | **Tested** |
| **Govee Encrypted & RGBIC** (`AES-ECB + RC4`) | `H70D2`, `H6076`, `H617A`, `H60A6` | **Tested** |
| **LotusLamp X / ELK-BLEDOM** | `ELK-BLEDOM`, `ELBU-*`, `JACKYLED`, `KS03`, `BLEDOM`, `duoCo` | **Tested** |
| **MELK Symphony & TVLED** | `MELK-OA*`, `ELK-BLEDDM`, `SXY-*`, `MELK-TVLED` | **Tested** |
| **MohuanLED** | `BJ_LED`, `BJ_LED_M` | **Tested** |
| **Govee Extended Catalog (392 SKUs)** | `H6006`, `H6188`, `H61A8`, `H6061` (Hexa), `H70BC` (`0xA3`), `B708x`, `R617x` | **Experimental** |
| **Triones / HappyLighting / Magic Home BLE** | `Triones*`, `LEDBlue*`, `QHM-*`, `Dream~*`, `Zengge`, `SurpLife` | **Experimental** |
| **SP1xx Pixel Controllers** | `SP110E`, `SP105E`, `SP107E`, `SP108E` | **Experimental** |
| **BanlanX Pixel & Music Controllers** | `SP611E`, `SP601E`, `SP602E`, `SP608E`, `SP621E`, `SP630E`, `SP511E` | **Experimental** |
| **MiPow Playbulb** | `PLAYBULB*`, `MIPOW*` | **Experimental** |

Available features depend on the controller model and firmware. See the full compatibility matrix in [**docs/SUPPORTED_DEVICES.md**](docs/SUPPORTED_DEVICES.md).

---

## Getting Started

1. Power on your Bluetooth LED strip, bulb, or icicle lights (and close any official vendor app holding an active BLE connection).
2. Enable **Bluetooth** on your phone and tap **Scan BLE**.
3. Use **Quick control (all)** to toggle all discovered lights at once, or control each device individually via its card (**ON / OFF**, **Scenes**, **Color**, **Brightness**, **Temperature**, **Effect Speed**).
4. Tap the **🌐 language badge** in the top-right corner anytime to switch the interface language.

> **Responsible Use:** Many Bluetooth LED controllers do not require a pairing PIN. **Connect only to lighting devices that you own** or have explicit permission to control.

---

## Build from Source

Requirements:
- **JDK 17+**
- **Android SDK API 34**

```bash
git clone https://github.com/Trotsvitalya/BLE_LED_Control.git
cd BLE_LED_Control

# Run BLE protocol & cryptography unit tests + assemble Debug APK
./gradlew testDebugUnitTest assembleDebug --no-daemon
```

The compiled APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

---

## Roadmap

- [x] Multi-protocol BLE engine across 8 ecosystems & 392 Govee SKUs
- [x] Govee `0xE7` `AES-ECB + RC4` encrypted session handshake
- [x] 8 interface languages with in-app language picker
- [x] Automated protocol unit tests & tag-driven GitHub Releases
- [ ] Favorites, custom room nicknames & device pinning
- [ ] Interactive per-segment visual RGBIC strip editor
- [ ] Android Quick Settings tile & home screen widgets

See [**ROADMAP.md**](ROADMAP.md) for the full development plan.

---

## Documentation

| Document | Description |
|---|---|
| [**Supported Devices**](docs/SUPPORTED_DEVICES.md) | `Tested`, `Experimental`, and `Planned` hardware compatibility tiers |
| [**BLE Protocol Specs**](docs/protocols/README.md) | GATT UUIDs, packet framing, checksums, and `AES-ECB + RC4` session handshake |
| [**Architecture**](docs/ARCHITECTURE.md) | BLE queue pipeline, retry state machine, and multilingual architecture |
| [**iOS 15+ Guide**](docs/IOS.md) | CoreBluetooth companion app & unsigned `.ipa` sideloading instructions |
| [**Changelog**](CHANGELOG.md) | Release history and protocol fixes |
| [**Security Policy**](SECURITY.md) | Offline privacy guarantees & responsible Bluetooth use |

---

## Privacy

All communication happens **locally over Bluetooth Low Energy**. The app requests zero network permissions, collects zero analytics, and works permanently offline — even if a manufacturer shuts down its cloud servers.

---

## Contributing

Contributions, hardware test reports, translations, and new BLE protocol implementations are warmly welcome! Please read [**CONTRIBUTING.md**](CONTRIBUTING.md) and our [**Code of Conduct**](CODE_OF_CONDUCT.md) before submitting a Pull Request.

---

## License

This project is licensed under the [**MIT License**](LICENSE).

---

<div align="center">

Made with ❤️ for the open-source community.
**Local. Private. Open Source.**

</div>
