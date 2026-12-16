# Security & Responsible Use Policy

## Local-Only Privacy Architecture

`BLE LED Control` is strictly offline by design:

- **No Internet Permission:** The Android manifest does **not** request `android.permission.INTERNET`.
- **Zero Telemetry:** No analytics, crash reporters, cloud logins, or remote servers exist in the project.
- **Direct BLE Only:** Bluetooth permissions are used exclusively to scan for nearby LED controllers and exchange local GATT commands initiated by the user.

---

## Responsible Bluetooth Use

Many budget Bluetooth Low Energy LED controllers do not implement link-layer pairing PINs and accept commands from any nearby central device while powered on.

> **Important:** Only connect to and control lighting devices that **you own** or have **explicit permission** to operate. Never use this software to interfere with neighbors', public, or third-party lighting installations.

---

## Supported Versions

| Version | Supported |
|---|---|
| `1.5.x` (latest `main`) | Yes |
| `< 1.5.0` | Upgrade to latest release |

---

## Reporting a Vulnerability

If you discover a security issue in `BLE LED Control` (for example, an input-handling flaw in BLE advertisement parsing, GATT response decoding, or CI workflows):

1. Please **do not** post exploit payloads in public issues if they could put users at risk.
2. Use GitHub's **Report a vulnerability** (Private Vulnerability Reporting) tab on [`Trotsvitalya/BLE_LED_Control`](https://github.com/Trotsvitalya/BLE_LED_Control/security) or open a minimal issue requesting private maintainer contact.
3. Include steps to reproduce, affected platform (Android / iOS), and relevant logs. We aim to review reports within 7 days.
