# BLE LED Control

[🇺🇦 Українська версія](README.uk.md)

A lightweight native Android BLE controller for **Govee / ihoment / Minger**, **MohuanLED (`BJ_LED*`)**, **LotusLamp X / JACKYLED (`ELK-*`, `MELK-*`, `ELBU-*`)**, **Triones / LEDBlue / Zengge (`Triones*`, `LEDBLE*`, `QHM-*`, `LEDnetWF*`)**, and **SP110E** LED strips — works **100% locally over Bluetooth Low Energy**, with no vendor app, no cloud account, and no internet connection required.

> [!IMPORTANT]
> **Only connect to and control your own LED strips and lighting devices.** Do not connect to or send commands to devices you do not own.

## Features
- **Automatic BLE Discovery:** Scans nearby `Govee_*`, `ihoment_*`, `Minger_*`, `GBK_*` devices and devices advertising Govee's BLE service/manufacturer ID (`0x8843`).
- **336 Models Supported (`GoveeDeviceCatalog`):** Automatically selects the right protocol per SKU:
  - **RGBIC models** (`h60a6`, `h6061`, `h3010`, including `H70D2`): `0x33 0x05 0x15 0x01` frames with exact per-model segment bitmasks (e.g., `FF 03` for 10-segment `H70D2`).
  - **Classic RGB/RGBW models** (`h6006`, `legacy_02`, `kelvin_v9`, `h6188`, including `H6104`, `H6127`): `0x33 0x05 0x02` frames and built-in scene codes (`0x33 0x05 0x04`).
  - **Auto GATT Detection:** Automatically writes to `00010203-0405-0607-0809-0a0b0c0d2b11` or legacy `0000ffe1-0000-1000-8000-00805f9b34fb`.
- **Full Controls:**
  - Individual & "All Devices" Power ON / OFF
  - Quick color swatches + custom RGB slider picker
  - Brightness slider (auto-scaled to `1..100` or `1..255` per model)
  - Color Temperature slider (`2000K–9000K`)
  - Multi-segment Rainbow & built-in Scenes

## Download APK
1. Open the **Actions** tab in this repository.
2. Select the latest successful **Build Android APK** workflow run.
3. Download the **`Govee-Without-App-debug`** artifact and install `app-debug.apk` on your Android device (Android 7.0+).

## Build Locally
```bash
gradle assembleDebug --no-daemon
```
The output APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
