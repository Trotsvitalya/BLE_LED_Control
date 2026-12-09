# BLE LED Control

[🇺🇦 Українська версія](README.uk.md)

[![Build Android APK](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml/badge.svg)](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml)
![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-B7F300?style=flat-square&logo=android&logoColor=black)
![Protocol](https://img.shields.io/badge/Protocol-100%25%20Local%20BLE-0B0D10?style=flat-square)
![Languages](https://img.shields.io/badge/Languages-8%20Auto-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

**BLE LED Control** is a fast, modern, open-source Android controller for Bluetooth Low Energy (BLE) LED strips, icicle lights, pixel controllers, and smart bulbs. It communicates **100% locally over BLE GATT** — with **no vendor app, no cloud account, no telemetry, and no internet connection required**.

> [!IMPORTANT]
> **Only connect to and control your own LED strips and lighting devices.** Do not connect to or send commands to devices you do not own.

---

## Supported Ecosystems & Protocols

| Family / App | Device Name Prefixes | GATT Service / Write UUID | Packet Format | Features |
| :--- | :--- | :--- | :--- | :--- |
| **Govee / ihoment / Minger** | `Govee_*`, `ihoment_*`, `Minger_*`, `GBK_*` (`336+` SKUs) | `00010203-...1910` / `2b11` (+ `2b10` notify) & `ffe0` / `ffe1` | 20-byte XOR (`0x33 ...`) | Power, RGB/HSV, Brightness (`1..100` / `1..255`), CCT (`2000K–9000K`), RGBIC Segment Masks, Rainbow, **Camera / Video Mode (`H6104`, `H6199` — `0x33 0x05 0x00`)**, Music Mode, Legacy Scenes |
| **MELK Symphony (Addressable)** | `MELK*`, `ELBU*`, `SHY-LAMPL`, `BYC-*`, `SXY-*`, `GLX-*`, `HELK*` | `0000fff0` / `0000fff3` (+ `fff4` notify) | 9-byte frames (`0x7E ... 0xEF`) | Power, RGB/HSV, Brightness, CCT, **Speed**, 21 Symphony Modes (`0x06`, incl. **Magic Forward / Magic Back**), 12 Scenes (`0x31`), **TV Camera Ambilight & Direction** |
| **LotusLamp X / ELK-BLEDOM / JACKYLED** | `ELK-*`, `KS03*`, `BLEDOM*`, `HILIGHT*`, `DUOCO*`, `LOTUS*`, `JACKYLED*`, `LED LIGHT STRIP` | `0000fff0` / `0000fff3` (+ `fff4` notify) & `ffe0` / `ffe1` | 9-byte frames (`0x7E ... 0xEF`) | Power, RGB/HSV, Brightness, CCT, **Speed**, 33 Verified `ELKRGBMode` Effects (`0x87`–`0xE4`) |
| **MohuanLED** | `BJ_LED`, `BJ_LED_M`, `BJ_LED_HC`, `BJ_LED_MHC`, `Mohuan*` | `0000eea0` / `0000ee01` | `0x69 0x96 ...` | Power, RGB/HSV, Software Brightness Scaling, CCT, **Speed**, 9 Dynamic Modes |
| **Triones / Magic Home / Zengge / iDeal LED** | `Triones*`, `LEDBlue*`, `LEDBLE*`, `Dream~*`, `QHM-*`, `LEDnet*`, `HappyLighting*`, `Zengge*`, `SurpLife*`, `MagicHue*`, `LED_DMX*`, `DMX-*`, `IDL-*`, `ISP-*` | `ff01`, `ffd5`, `ffd9`, `ffe9`, `ffe5` | `CC 23/24 33`, `56 R G B 00 F0 AA`, `BB [mode] [speed] 44` | Power, RGB/HSV, Software Brightness Scaling, CCT, **Speed**, 20 Verified Modes (`0x25`–`0x38`) |
| **SP1xx Pixel Controllers** | `SP110E`, `SP105E`, `SP107E`, `SP108E` | `0000ffe0` / `0000ffe1` | 4-byte `[p1, p2, p3, cmd]` | Power (`AA`/`AB`), RGB/HSV (`1E`), Brightness (`2A`), **Speed** (`03`), Pixel Effects (`2C`) |
| **BanlanX (SP6xx)** | `SP611E`, `SP601E`, `SP630E`, `SP511E`, `SP621E`, `BanlanX*` | `0000ffe0` / `0000ffe1` | `0xA0` + CRC-16/MODBUS (LE) | Power (`0x11`), Brightness (`0x13`), RGB/HSV (`0x15`), CCT |
| **MiPow Playbulb** | `PLAYBULB*` | `0000fffc` | 4-byte `[W, R, G, B]` / 8-byte effect | Power, RGB/HSV, Brightness Scaling, CCT, **Speed**, Effects |

---

## Key Features

- **Modern Dark UI (`#0B0D10` + Neon Lime `#B7F300`):** Clean single-line pill buttons, per-device RSSI indicator, quick color swatches, and live BLE status log.
- **Dual Color Picker (`HSV` & `RGB`):**
  - Full 7-stop **Hue** spectrum bar (`0–360°`) + live dynamic **Saturation** and **Value** gradient bars with vertical line sliders.
  - Real-time bidirectional sync with **RGB (`0–255`)** and `#HEX` readout.
- **Adaptive Device Controls:**
  - **Brightness** (`1–100%` or `1–255` hardware scaling / software RGB scaling).
  - **Color Temperature** (`2000K–9000K`).
  - **Effect Speed** slider (automatically shown for controllers supporting speed: MohuanLED, LotusLamp X, Triones, SP1xx, Playbulb).
  - **TV Camera Ambilight Controls** (for `MELK-TVLed` / `SXY-TVled` camera strips: Picker Mode, Camera Sync Request, CW/CCW Direction).
  - **Global Quick Actions:** Turn ON / OFF / Red / Rainbow for all discovered devices at once.
- **Reliable Android BLE Engine:**
  - Automatically stops active scanning before `connectGatt` to avoid Android `status=147/133` collisions.
  - Subscribes to GATT notifications (`2b10` / `fff4`) when required by newer controllers (e.g. `H70D2`).
  - Automatic 3-attempt retry with cooldown and 10s connection watchdog.
- **Automatic Multi-Language UI (8 Languages):**
  - Default **English** (`values/strings.xml`), automatically switching to **Ukrainian**, **Spanish**, **German**, **French**, **Polish**, **Portuguese**, or **Simplified Chinese** based on phone system language.

---

## Download APK

1. Open the [**Actions**](https://github.com/Trotsvitalya/BLE_LED_Control/actions) tab in this repository.
2. Click the latest successful **Build Android APK** workflow run.
3. Scroll to **Artifacts** at the bottom and download **`BLE-LED-Control-debug`**.
4. Extract and install `app-debug.apk` on Android 7.0+ (allow *Install unknown apps* if prompted).

---

## Project Structure

```text
BLE_LED_Control/
├── .github/
│   ├── ISSUE_TEMPLATE/         # Bug report & feature request templates
│   └── workflows/build.yml     # CI workflow building debug APK on every push
├── app/src/main/
│   ├── java/com/govee/withoutapp/
│   │   ├── GoveeDeviceCatalog.kt   # 336+ Govee SKUs + Mohuan/Lotus/Triones/SP/BanlanX/Playbulb
│   │   ├── GoveePackets.kt         # Protocol packet builders, CRC-16, XOR, HSV/RGB/CCT
│   │   ├── GoveeBleManager.kt      # BLE scanner, GATT queue, notify handshake, auto-retry
│   │   └── MainActivity.kt         # RecyclerView UI, HSV/RGB picker, Scenes, TV Camera
│   └── res/
│       ├── layout/                 # activity_main.xml, item_device.xml
│       ├── drawable/               # Gradient bars, thumbs, icons
│       └── values*/strings.xml     # EN (default), UK, ES, DE, FR, PL, PT, ZH
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
└── README.uk.md
```

---

## Build Locally

Requirements: **JDK 17+**, **Android SDK (API 34)**, **Gradle 8.7+**.

```bash
gradle assembleDebug --no-daemon
```

The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
