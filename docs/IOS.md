# iOS 15+ Companion App (Experimental)

In addition to the primary Android application, this repository includes a native **SwiftUI + CoreBluetooth** implementation for **iOS 15.0+** under [`ios/`](../ios/).

> [!NOTE]
> Because Apple requires a paid Apple Developer certificate for App Store / notarized distribution, the automated CI builds an **unsigned `.ipa`** (`BLE-LED-Control-<version>-ios15-unsigned.ipa`) designed for standard self-signing / sideloading tools. Full hardware testing across all non-Govee controllers on iOS is ongoing.

---

## Features & Parity

- Full protocol parity with Android across all **392 Govee SKUs** (including `0xE7` `AES-ECB + RC4` encrypted sessions via `CommonCrypto`), **LotusLamp X**, **MELK Symphony**, **MohuanLED**, **Triones**, **SP110E**, **BanlanX**, and **MiPow Playbulb**.
- Native Obsidian & Neon-Lime (`#0B0D10` / `#181C22` / `#B7F300`) dark SwiftUI interface.
- Live in-app language switcher (`System Default` + 8 languages: `en`, `uk`, `de`, `es`, `fr`, `pl`, `pt`, `zh-Hans`).
- Complete 13-size opaque `AppIcon.appiconset` compiled into `Assets.car` for iOS 15–18 home screens.

---

## Installing the Unsigned `.ipa`

Download `BLE-LED-Control-<version>-ios15-unsigned.ipa` from [**GitHub Releases**](https://github.com/Trotsvitalya/BLE_LED_Control/releases) (or the `Build iOS IPA (iOS 15+)` workflow artifact) and install it with your preferred sideloading tool:

1. **AltStore / SideStore** (macOS / Windows + free Apple ID)
2. **Sideloadly** (macOS / Windows + free Apple ID)
3. **TrollStore** (supported iOS 15.0–17.0 devices, permanent install without 7-day re-signing)

After installation, grant **Bluetooth** permission when prompted on first launch.

---

## Building from Source on macOS

Requirements:
- macOS with **Xcode 15.4+**
- [**XcodeGen**](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen`)

```bash
cd ios
xcodegen generate
open BLELEDControl.xcodeproj
```

To build an unsigned `.app` / `.ipa` from the command line:

```bash
cd ios
xcodegen generate
xcodebuild \
  -project BLELEDControl.xcodeproj \
  -scheme BLELEDControl \
  -configuration Release \
  -sdk iphoneos \
  -derivedDataPath build \
  IPHONEOS_DEPLOYMENT_TARGET=15.0 \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY="" \
  build
```
